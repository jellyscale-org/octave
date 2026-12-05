package dev.octave.session

import dev.octave.contract.Me
import dev.octave.contract.decodeMe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import okhttp3.Dns
import okhttp3.Interceptor
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

// The contract asks an app to wait at least 15 seconds for an answer.
private const val ANSWER_TIMEOUT_SECONDS = 20L

// The most one request may take, its answer read whole.
private const val CALL_LIMIT_SECONDS = 60L

private const val ME_PATH = "/api/v1/me"
private const val SIGN_OUT_PATH = "/api/v1/sign-out"
private const val NOT_SIGNED_IN = "not-signed-in"

/** One answer from the server: its status and body, or that there was none. */
sealed interface ServerReply {
    /** A body may hold a media link, so it is never printed. A redirect's body is never kept. */
    class Answer(val status: Int, val body: String) : ServerReply {
        override fun toString(): String = "Answer($status, [redacted])"
    }

    data object NoAnswer : ServerReply
}

/** What the server answered to one of Session's own requests. */
sealed interface Answered<out T> {
    data class Ok<T>(val value: T) : Answered<T>

    /** The contract's reason and action, as the server sent them, known to Octave or not. */
    data class Refused(val reason: String, val action: String) : Answered<Nothing>

    /** The server answered as something else, or not at all. */
    data object Failed : Answered<Nothing>
}

/** The sign-ins this app holds, oldest first. They live in memory only: none outlasts the app. */
class SignIns {
    private val held = MutableStateFlow<List<SignedInServer>>(emptyList())

    val signedIn: StateFlow<List<SignedInServer>> = held.asStateFlow()

    internal fun add(server: ServerAddress, credential: String, resolver: Dns): SignedInServer {
        val signedIn = SignedInServer(server, credential, resolver) { gone -> held.update { it - gone } }
        held.update { it + signedIn }
        return signedIn
    }
}

/**
 * The one signed-in client: every request that needs the sign-in goes through one of these. It sends the credential
 * as a Bearer only to [server]'s origin, follows no redirect, and gives no way to read the credential.
 *
 * Every call blocks: make none on the main thread. Each path is the server's own, already percent-encoded, and goes
 * after the address's base path.
 */
class SignedInServer internal constructor(
    val server: ServerAddress,
    credential: String,
    resolver: Dns,
    private val forget: (SignedInServer) -> Unit,
) {
    // Null once signed out, so nothing more is sent with it.
    @Volatile
    private var credential: String? = credential

    // The base client refuses any other origin before this adds the credential.
    private val http = serverClient(server, resolver).newBuilder()
        .readTimeout(ANSWER_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(CALL_LIMIT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(Interceptor { chain -> chain.proceed(withCredential(chain.request())) })
        .build()

    /** [query]'s values are not encoded yet. */
    fun get(path: String, query: Map<String, String> = emptyMap()): ServerReply {
        val url = server.at(path).newBuilder()
        query.forEach { (name, value) -> url.addQueryParameter(name, value) }
        return send(getRequest(url.build()))
    }

    /** Sends [json], a JSON object. */
    fun post(path: String, json: String): ServerReply = send(postRequest(server.at(path), json))

    fun delete(path: String): ServerReply = send(deleteRequest(server.at(path)))

    /** Who this device is signed in as. */
    fun me(): Answered<Me> {
        val reply = http.exchangeNow(getRequest(server.at(ME_PATH)))
        if (reply?.status != 200) return failureOf(reply)
        val me = runCatching { decodeMe(reply.body) }.getOrNull() ?: return Answered.Failed
        return Answered.Ok(me)
    }

    /**
     * Ends this sign-in on the server and forgets it here, whatever the server answers: nothing is sent with it
     * again. [Answered.Ok] means the server has ended it, or had already; otherwise it may still be in the
     * person's list of devices, where they can sign it out.
     */
    fun signOut(): Answered<Unit> {
        val reply = http.exchangeNow(postRequest(server.at(SIGN_OUT_PATH), "{}"))
        credential = null
        forget(this)
        if (reply?.status == 204) return Answered.Ok(Unit)
        val failure = failureOf(reply)
        if (failure is Answered.Refused && failure.reason == NOT_SIGNED_IN) return Answered.Ok(Unit)
        return failure
    }

    override fun toString(): String = "SignedInServer([redacted])"

    private fun send(request: Request): ServerReply {
        val reply = http.exchangeNow(request) ?: return ServerReply.NoAnswer
        // A redirect is a failure, and nothing it says is read.
        if (reply.isRedirect) return ServerReply.Answer(reply.status, "")
        return ServerReply.Answer(reply.status, reply.body)
    }

    private fun withCredential(request: Request): Request {
        val held = credential ?: throw IOException("Signed out")
        return request.newBuilder().header("Authorization", "Bearer $held").build()
    }
}

private fun failureOf(reply: Reply?): Answered<Nothing> {
    val refusal = reply?.let(::refusalIn) ?: return Answered.Failed
    return Answered.Refused(refusal.reason, refusal.action)
}
