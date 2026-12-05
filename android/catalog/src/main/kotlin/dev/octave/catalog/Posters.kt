package dev.octave.catalog

import okhttp3.HttpUrl

// The only shape a poster's path takes. Matched as written, so nothing in it can name another host or folder.
private val picturePath = Regex("""/api/stream/[A-Za-z0-9]+/pictures/[A-Za-z0-9_-]+/[A-Za-z0-9_-]{43}""")

/**
 * Where a title's poster loads, on the origin of [server] (the signed-in server's address), as the player's media link is resolved. Null when the title
 * has none, or when [poster] is anything but a picture's path. It loads without the credential.
 */
fun posterAddress(poster: String?, server: HttpUrl): String? {
    if (poster == null || !picturePath.matches(poster)) return null
    return server.newBuilder().encodedPath(poster).build().toString()
}
