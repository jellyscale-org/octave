package dev.octave.tv.signin

import android.content.Intent
import dev.octave.session.TvSignIn

// Opened with this extra set to "fake", a debug build signs in first, against the stand-in sign-in (README, Signing
// in). Without it, no sign-in, as in every other build.
internal const val SIGN_IN_EXTRA = "dev.octave.tv.signin"
private const val FAKE = "fake"

internal fun buildSignIn(intent: Intent?): TvSignIn? {
    if (intent?.getStringExtra(SIGN_IN_EXTRA) != FAKE) return null
    return FakeTvSignIn()
}
