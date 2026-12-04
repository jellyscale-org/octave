package dev.octave.tv.library

import android.content.Context
import android.content.Intent
import dev.octave.catalog.Catalog

// Opened with this extra set to "examples", a debug build shows the server the pinned contract's example answers
// describe, through the Catalog library. Without it, the sample (README, Server titles).
internal const val LIBRARY_EXTRA = "dev.octave.tv.library"
private const val EXAMPLES = "examples"

// The contract, copied into the debug build's assets from `shared/contract/`.
private const val CONTRACT_ASSET = "contract.json"

internal fun buildLibrary(context: Context, intent: Intent?): Library {
    if (intent?.getStringExtra(LIBRARY_EXTRA) != EXAMPLES) return SampleLibrary
    val contract = context.assets.open(CONTRACT_ASSET).bufferedReader().use { it.readText() }
    return CatalogLibrary(Catalog(ContractExamples(contract)))
}
