package dev.octave.tv.library

import android.content.Context
import android.content.Intent

// Every build but debug shows the sample until a TV can sign in and the Catalog library has a server to ask.
// shortcut: release keeps the sample titles the current dogfood build shows; plan 005 keeps sample data to development
// builds, so this changes once TV sign-in exists or the Product Owner decides otherwise.
@Suppress("UNUSED_PARAMETER")
internal fun buildLibrary(context: Context, intent: Intent?): Library = SampleLibrary
