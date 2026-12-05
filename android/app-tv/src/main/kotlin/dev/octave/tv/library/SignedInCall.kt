package dev.octave.tv.library

import dev.octave.catalog.ServerAnswer
import dev.octave.catalog.ServerCall
import dev.octave.contract.decodeRefusal
import dev.octave.session.ServerReply
import dev.octave.session.SignIns

private const val NOT_SIGNED_IN = "not-signed-in"

// What the server says once a sign-in has ended, given here when this TV holds none.
private const val NOT_SIGNED_IN_ANSWER = """{"action":"sign-in","reason":"not-signed-in","service":"jellyscale"}"""
private const val UNAUTHORIZED = 401

// The Catalog library's requests, sent through the one signed-in client Session gives: the TV's latest sign-in.
// Paths go on as the Catalog library encoded them. The calls block, as the Catalog library's do.
internal class SignedInCall(private val signIns: SignIns) : ServerCall {
    override fun get(path: String, query: Map<String, String>): ServerAnswer {
        // None is held after Android ended Octave and brought its screen back: the sign-in lived in memory only.
        val server = signIns.signedIn.value.lastOrNull()
            ?: return ServerAnswer.Answer(UNAUTHORIZED, NOT_SIGNED_IN_ANSWER)
        val reply = server.get(path, query)
        if (reply !is ServerReply.Answer) return ServerAnswer.NoAnswer
        // The server has ended this sign-in: forget it, so nothing more is sent with it.
        if (isNotSignedIn(reply)) server.signOut()
        return ServerAnswer.Answer(reply.status, reply.body)
    }
}

private fun isNotSignedIn(reply: ServerReply.Answer): Boolean {
    if (reply.status != UNAUTHORIZED) return false
    return runCatching { decodeRefusal(reply.body).reason == NOT_SIGNED_IN }.getOrDefault(false)
}
