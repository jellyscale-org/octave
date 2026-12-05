package dev.octave.tv.signin

import dev.octave.session.ParsedAddress
import dev.octave.session.ServerAddress

private const val HTTPS = "https://"

// An address typed without a scheme is an https one: "media.example.com" is what the hint asks for.
internal fun withScheme(typed: String): String {
    val written = typed.trim()
    if (written.contains("://")) return written
    return HTTPS + written
}

// An address as a viewer reads it: https is left out, plain http shown, and no lone slash at the end.
internal fun shownAddress(address: ServerAddress): String =
    address.url.toString().removeSuffix("/").removePrefix(HTTPS)

// The server's approval page, when the TV may send a phone there: https, or plain http on this device or the home
// network, by the same rule as the server's own address (screen 01, B5). Anything else is never shown or linked.
internal fun approvalPage(approveAt: String): ServerAddress? = when (val parsed = ServerAddress.parse(approveAt)) {
    is ParsedAddress.Ready -> parsed.address
    is ParsedAddress.NeedsWarning -> parsed.address
    ParsedAddress.PublicPlainHttp, ParsedAddress.Invalid -> null
}

// The QR code's link: the approval page with the code in its fragment, which no browser sends to a server.
internal fun approvalLink(page: ServerAddress, code: String): String =
    page.url.newBuilder().fragment("code=$code").build().toString()
