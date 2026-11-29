package dev.octave.tv.sample

import androidx.annotation.StringRes
import dev.octave.design.R as SharedR

// All of Home's invented content, in one place, to be replaced by jellyscale's answers.
data class SampleEpisode(val season: Int, val number: Int)

data class SampleProgress(val watched: Float, val minutesLeft: Int)

sealed interface SampleKind {
    data class Film(val year: Int) : SampleKind
    data class Show(val seasons: Int) : SampleKind
    data class Episode(val episode: SampleEpisode) : SampleKind
}

data class SampleCard(
    val title: String,
    val kind: SampleKind,
    val note: String,
    val progress: SampleProgress? = null,
)

data class SampleRow(
    @StringRes val heading: Int,
    // Wide cards for Continue watching; posters elsewhere.
    val wide: Boolean,
    val cards: List<SampleCard>,
)

object SampleHomeData {
    const val ACCOUNT_INITIAL = "O"

    val rows: List<SampleRow> = listOf(
        SampleRow(
            heading = SharedR.string.heading_continue_watching,
            wide = true,
            cards = listOf(
                SampleCard(
                    "Saltmarsh Radio",
                    SampleKind.Episode(SampleEpisode(2, 4)),
                    "A night presenter on the coast starts getting calls from a station that closed years ago.",
                    SampleProgress(0.25f, 38),
                ),
                SampleCard(
                    "Harbour of Small Lights",
                    SampleKind.Film(2021),
                    "Two ferry pilots share one last winter on a route nobody else wants.",
                    SampleProgress(0.63f, 41),
                ),
                SampleCard(
                    "Marrow Point",
                    SampleKind.Episode(SampleEpisode(1, 7)),
                    "The lighthouse log has a page missing, and the new keeper wants it back.",
                    SampleProgress(0.1f, 49),
                ),
                SampleCard(
                    "Under the Pylons",
                    SampleKind.Film(2019),
                    "A surveyor walks the length of a power line and finds a village that is not on her map.",
                    SampleProgress(0.3f, 64),
                ),
                SampleCard(
                    "Nine Winters North",
                    SampleKind.Film(2021),
                    "A retired mapmaker retraces the crossing that made her name.",
                    SampleProgress(0.46f, 72),
                ),
            ),
        ),
        SampleRow(
            heading = SharedR.string.heading_recently_added,
            wide = false,
            cards = listOf(
                SampleCard(
                    "Velvet Interval",
                    SampleKind.Film(2020),
                    "A stage manager keeps a failing theatre open for one last season.",
                ),
                SampleCard("Low Orbit Café", SampleKind.Show(2), "The night shift at a café above the tram line."),
                SampleCard("Neon Allotment", SampleKind.Film(2024), "Six gardeners fight to keep their plots."),
                SampleCard("Blossom Freight", SampleKind.Film(2023), "A slow train, an orchard and a lost parcel."),
                SampleCard("The Tideline Choir", SampleKind.Show(1), "A choir that only meets at low water."),
                SampleCard("Amber Crossing", SampleKind.Film(2021), "A border guard's longest quiet night."),
                SampleCard("Moth and Meridian", SampleKind.Film(2014), "An astronomer and a forger share a flat."),
                SampleCard("Rust Valley Lullaby", SampleKind.Film(2018), "A foundry town sings its last shift home."),
            ),
        ),
    )
}
