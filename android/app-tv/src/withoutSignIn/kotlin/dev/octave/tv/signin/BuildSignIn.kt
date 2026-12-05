package dev.octave.tv.signin

import dev.octave.session.TvSignIn
import android.content.Intent

// Every build but debug opens without sign-in: a TV can't sign in to a real server until the Session library's sign-in
// by approval exists. shortcut: release keeps the sample titles the current dogfood build shows (plan 005); this
// changes once TV sign-in really works.
@Suppress("UNUSED_PARAMETER", "FunctionOnlyReturningConstant")
internal fun buildSignIn(intent: Intent?): TvSignIn? = null
