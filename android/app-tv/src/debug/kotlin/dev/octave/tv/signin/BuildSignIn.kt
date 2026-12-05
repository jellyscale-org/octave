package dev.octave.tv.signin

import android.content.Intent
import android.os.Build
import dev.octave.session.ApprovalSignIn
import dev.octave.session.SignIns
import dev.octave.session.TvSignIn

// Opened with this extra, a debug build signs in first: "fake" against the stand-in sign-in, "server" against a
// development server on this computer (README, Signing in). Without it, no sign-in, as in every other build.
internal const val SIGN_IN_EXTRA = "dev.octave.tv.signin"
private const val FAKE = "fake"
private const val SERVER = "server"

// One for the app's life, so a sign-in outlasts a rebuilt activity. Held in memory only: none outlasts the app.
internal val serverSignIns = SignIns()

private val serverSignIn: TvSignIn by lazy { ThisComputerOnly(ApprovalSignIn(Build.MODEL, serverSignIns)) }

// Whether Octave signs in to a development server first, and so shows that server's titles.
internal fun signsInToServer(intent: Intent?): Boolean = intent?.getStringExtra(SIGN_IN_EXTRA) == SERVER

internal fun buildSignIn(intent: Intent?): TvSignIn? = when (intent?.getStringExtra(SIGN_IN_EXTRA)) {
    FAKE -> FakeTvSignIn()
    SERVER -> serverSignIn
    else -> null
}
