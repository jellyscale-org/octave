package dev.octave.tv.library

import android.content.Context
import android.content.Intent
import dev.octave.catalog.Catalog
import dev.octave.tv.signin.serverSignIns
import dev.octave.tv.signin.signsInToServer

// Opened with this extra set to "examples", a debug build shows the server the pinned contract's example answers
// describe, through the Catalog library. Opened to sign in to a development server, it shows that server's titles once
// signed in, and plays their own films from it. Otherwise, the sample (README, Server titles).
internal const val LIBRARY_EXTRA = "dev.octave.tv.library"
private const val EXAMPLES = "examples"

// The contract, copied into the debug build's assets from `shared/contract/`.
private const val CONTRACT_ASSET = "contract.json"

internal fun buildLibrary(context: Context, intent: Intent?): Library {
    if (signsInToServer(intent)) {
        return CatalogLibrary(Catalog(SignedInCall(serverSignIns)), Plays.FromServer(serverSignIns))
    }
    if (intent?.getStringExtra(LIBRARY_EXTRA) != EXAMPLES) return SampleLibrary
    val contract = context.assets.open(CONTRACT_ASSET).bufferedReader().use { it.readText() }
    return CatalogLibrary(Catalog(ContractExamples(contract)))
}
