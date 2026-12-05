package dev.octave.tv.library

import dev.octave.catalog.posterAddress
import dev.octave.contract.Action
import dev.octave.contract.decodeRefusal
import dev.octave.contract.nextAction
import dev.octave.session.ServerAddress
import dev.octave.session.SignIns
import dev.octave.session.serverClient
import dev.octave.tv.pictures.Fetched
import dev.octave.tv.pictures.PictureSource
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

private const val OK = 200

// The server may hold a poster's request up to 10 seconds at each step before it answers.
private const val ANSWER_TIMEOUT_SECONDS = 20L
private const val CALL_LIMIT_SECONDS = 60L

// A poster larger than this is not drawn: its bytes would crowd a TV's memory before it is decoded.
private const val LARGEST_PICTURE_BYTES = 12L * 1024 * 1024

// A refusal is a few lines; anything longer is no refusal.
private const val LARGEST_REFUSAL_BYTES = 16L * 1024

// The posters of the server the TV is latest signed in to. A poster loads without a sign-in (the contract), so its
// request goes through Session's client for that server that holds no credential: it reaches only the server's
// origin, follows no redirect and keeps nothing. The credential is never sent with a poster. A poster's address is
// never logged. A poster no longer wanted stops downloading at once.
internal class ServerPictures(private val signIns: SignIns) : PictureSource {
    private class HeldClient(val server: ServerAddress, val client: OkHttpClient)

    @Volatile
    private var held: HeldClient? = null

    // A picture's name is its poster path, as the server gave it.
    override suspend fun fetch(name: String): Fetched {
        val server = signIns.signedIn.value.lastOrNull()?.server ?: return Fetched.Missing
        val address = posterAddress(name, server.url)?.toHttpUrlOrNull() ?: return Fetched.Missing
        return clientFor(server).newCall(Request.Builder().url(address).build()).picture()
    }

    // One client per server, so its connections are kept between posters.
    private fun clientFor(server: ServerAddress): OkHttpClient {
        held?.takeIf { it.server === server }?.let { return it.client }
        val client = serverClient(server).newBuilder()
            .readTimeout(ANSWER_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(CALL_LIMIT_SECONDS, TimeUnit.SECONDS)
            .build()
        held = HeldClient(server, client)
        return client
    }
}

// Cancelling the caller cancels the call, which closes its connection mid-answer.
private suspend fun Call.picture(): Fetched = suspendCancellableCoroutine { waiting ->
    waiting.invokeOnCancellation { cancel() }
    enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) = waiting.resume(Fetched.Missing)

        override fun onResponse(call: Call, response: Response) {
            val fetched = try {
                response.use(::pictureIn)
            } catch (cut: IOException) {
                Fetched.Missing
            }
            waiting.resume(fetched)
        }
    })
}

// The picture, or later where the server says to try again (too busy, unavailable, failed); any other answer is no
// picture, and a redirect is never followed.
private fun pictureIn(response: Response): Fetched {
    if (response.code != OK) return if (asksToRetry(response)) Fetched.Later else Fetched.Missing
    val source = response.body.source()
    // True only when more than the largest picture has arrived.
    if (source.request(LARGEST_PICTURE_BYTES + 1)) return Fetched.Missing
    return Fetched.Bytes(source.buffer.readByteArray())
}

private fun asksToRetry(response: Response): Boolean {
    val source = response.body.source()
    if (source.request(LARGEST_REFUSAL_BYTES + 1)) return false
    val body = source.buffer.readUtf8()
    return runCatching { decodeRefusal(body).nextAction() == Action.RETRY }.getOrDefault(false)
}
