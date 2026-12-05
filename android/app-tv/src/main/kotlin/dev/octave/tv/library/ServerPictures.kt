package dev.octave.tv.library

import dev.octave.catalog.posterAddress
import dev.octave.session.ServerAddress
import dev.octave.session.SignIns
import dev.octave.session.serverClient
import dev.octave.tv.pictures.Fetched
import dev.octave.tv.pictures.PictureSource
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val OK = 200
private const val TOO_BUSY = 429

// The server may hold a poster's request up to 10 seconds at each step before it answers.
private const val ANSWER_TIMEOUT_SECONDS = 20L
private const val CALL_LIMIT_SECONDS = 60L

// A poster larger than this is not drawn: its bytes would crowd a TV's memory before it is decoded.
private const val LARGEST_PICTURE_BYTES = 12L * 1024 * 1024

// The posters of the server the TV is latest signed in to. A poster loads without a sign-in (the contract), so its
// request goes through Session's client for that server that holds no credential: it reaches only the server's
// origin, follows no redirect and keeps nothing. The credential is never sent with a poster. A poster's address is
// never logged.
internal class ServerPictures(private val signIns: SignIns) : PictureSource {
    private class HeldClient(val server: ServerAddress, val client: OkHttpClient)

    @Volatile
    private var held: HeldClient? = null

    // A picture's name is its poster path, as the server gave it.
    override fun fetch(name: String): Fetched {
        val server = signIns.signedIn.value.lastOrNull()?.server ?: return Fetched.Missing
        val address = posterAddress(name, server.url)?.toHttpUrlOrNull() ?: return Fetched.Missing
        val request = Request.Builder().url(address).build()
        return try {
            clientFor(server).newCall(request).execute().use(::pictureIn)
        } catch (unreachable: IOException) {
            Fetched.Missing
        }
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

// Any answer but the picture or too-busy is no picture; a redirect is never followed.
private fun pictureIn(response: Response): Fetched {
    if (response.code == TOO_BUSY) return Fetched.Busy
    if (response.code != OK) return Fetched.Missing
    val source = response.body.source()
    // True only when more than the largest picture has arrived.
    if (source.request(LARGEST_PICTURE_BYTES + 1)) return Fetched.Missing
    return Fetched.Bytes(source.buffer.readByteArray())
}
