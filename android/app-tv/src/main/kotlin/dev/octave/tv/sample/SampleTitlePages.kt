package dev.octave.tv.sample

// What a film's or show's page shows beyond its card, to be replaced by jellyscale's answers. A title's note and
// pictures are Home's where Home has the title, so the two never disagree.

// A person in a film's cast or crew, once, with every role. `photo` names a headshot in `sample-art`.
data class SamplePerson(val name: String, val roles: List<String>, val photo: String? = null)

// What jellyscale doesn't serve yet: Sample features, which only a debug build holds (`SampleFeatures`).
data class SampleFilmExtras(
    // In lower case, as the fact line runs them on: "drama", "adventure".
    val genres: List<String>,
    val ageRating: String?,
    val people: List<SamplePerson>,
)

// The pictures a playback can take: the original's, then each lighter one the server offers, heaviest first. A
// Sample feature until jellyscale serves picture steps.
data class SampleQualities(val original: String, val steps: List<Int>)

// What a title's file offers to play, in the server's words, and what plays as the page opens.
data class SampleTracks(
    // The sound tracks; the first plays. None where the file has none.
    val audio: List<String>,
    // The subtitle tracks; none where the file has none.
    val subtitles: List<String>,
    // The subtitle track that starts on, or none for Off.
    val subtitlesOn: Int? = null,
)

data class SampleFilmPage(
    val film: SampleTitle.Film,
    val note: String?,
    val art: SampleArt,
    // None where the server doesn't say what the file offers.
    val tracks: SampleTracks?,
    // Each version's name, the one that plays first. A film with one version has none listed.
    val versions: List<String> = emptyList(),
    val originalTitle: String? = null,
    val extras: SampleFilmExtras? = null,
    // False while the server says the film can't play yet.
    val playable: Boolean = true,
    val qualities: SampleQualities? = null,
)

data class SampleEpisodeFacts(
    val number: Int,
    // None for an episode known by its number alone.
    val title: String?,
    val minutes: Int?,
    val note: String? = null,
    // The still's name in the app's `sample-art` assets.
    val still: String? = null,
    val watched: Boolean = false,
    val place: SampleProgress? = null,
    // Added since the viewer last watched the show.
    val isNew: Boolean = false,
    // The server's id for the episode; none for a sample episode.
    val id: String? = null,
)

data class SampleSeason(val number: Int, val episodes: List<SampleEpisodeFacts>)

data class SampleShowPage(
    val show: SampleTitle.Show,
    val note: String?,
    val art: SampleArt,
    // None where the server doesn't say.
    val firstYear: Int?,
    // None while it is still running.
    val lastYear: Int?,
    val seasons: List<SampleSeason>,
    // None where the server doesn't say what the episodes offer.
    val tracks: SampleTracks? = SHOW_TRACKS,
    // False where the server gives only the first year, so the page can't say whether it is still running.
    val lastYearKnown: Boolean = true,
    val qualities: SampleQualities? = null,
)

private val SHOW_TRACKS = SampleTracks(
    audio = listOf("English 5.1, original", "English stereo"),
    subtitles = listOf("English", "English for deaf and hard of hearing"),
)

// Where an episode is: its season's place in the show's list and its own in the season's.
data class EpisodeAt(val season: Int, val episode: Int)

// The episode jellyscale names as next: the one under way, else the first not watched, else the first of all.
fun SampleShowPage.nextEpisode(): EpisodeAt {
    episodeWhere { it.place != null && !it.watched }?.let { return it }
    return episodeWhere { !it.watched } ?: EpisodeAt(0, 0)
}

private fun SampleShowPage.episodeWhere(test: (SampleEpisodeFacts) -> Boolean): EpisodeAt? {
    seasons.forEachIndexed { seasonIndex, season ->
        val episode = season.episodes.indexOfFirst(test)
        if (episode >= 0) return EpisodeAt(seasonIndex, episode)
    }
    return null
}

fun SampleShowPage.episode(at: EpisodeAt): SampleEpisodeFacts = seasons[at.season].episodes[at.episode]

private val homeCards: List<SampleCard> by lazy { SampleHomeData.rows.flatMap { it.cards } }

private fun homeCard(title: String) = homeCards.firstOrNull { it.title == title }

private fun still(number: Int) = "e-saltmarsh-$number.webp"

private val saltmarshSeasons = listOf(
    SampleSeason(
        1,
        listOf(
            SampleEpisodeFacts(1, "Dead Air", 52, watched = true),
            SampleEpisodeFacts(2, "The Shipping Forecast", 49, watched = true),
            SampleEpisodeFacts(3, "Long Wave", 55, watched = true),
            SampleEpisodeFacts(4, "Static on the Line", 50, watched = true),
            SampleEpisodeFacts(5, "High Water", 53, watched = true),
            SampleEpisodeFacts(6, "Sign-off", 58, watched = true),
        ),
    ),
    SampleSeason(
        2,
        listOf(
            SampleEpisodeFacts(
                1, "Back on Air", 51,
                "The station reopens, and the first caller asks for a song nobody has played in forty years.",
                still(1), watched = true,
            ),
            SampleEpisodeFacts(
                2, "Spring Tide", 53,
                "Flood warnings for the whole coast, and a fisherman who refuses to leave his boat.",
                still(2), watched = true,
            ),
            SampleEpisodeFacts(
                3, "The Lighthouse Keeper", 49,
                "A request line call from the lighthouse, which has been empty since the war.",
                still(3), watched = true,
            ),
            SampleEpisodeFacts(
                4, "The Night Ferry", 54,
                "The night ferry hasn’t run in twenty years. Tonight someone is waiting for it on the slipway.",
                still(4), place = SampleProgress(0.6f, 22),
            ),
            SampleEpisodeFacts(
                5, "Interference", 54,
                "A second signal breaks into the broadcast, on a frequency the station doesn’t own.",
                still(5),
            ),
            SampleEpisodeFacts(
                6, "Last Request", 51,
                "The village gathers round the one wireless that still works, to hear who the last request is for.",
            ),
            SampleEpisodeFacts(7, "Low Pressure", 56, "The storm turns, and the station goes dark for the first time."),
        ),
    ),
    SampleSeason(
        3,
        listOf(
            SampleEpisodeFacts(1, "New Frequency", 55, isNew = true),
            SampleEpisodeFacts(2, "The Second Caller", 52, isNew = true),
        ),
    ),
)

// Films with more than their card says. Every other film starts in English 5.1 with subtitles off.
private val filmDetails: Map<String, (SampleTitle.Film) -> SampleFilmPage> = mapOf(
    "Nine Winters North" to { film ->
        filmPage(
            film,
            tracks = SampleTracks(
                audio = listOf("English 5.1, original", "English stereo", "English, audio description", "French 5.1"),
                subtitles = listOf("English", "English for deaf and hard of hearing", "French"),
            ),
            versions = listOf("4K HDR, original", "1080p"),
            originalTitle = "Ni vintrar nord",
            note = NINE_WINTERS_NORTH,
        )
    },
    "Tape 7" to { film ->
        filmPage(film, tracks = SampleTracks(audio = listOf("English stereo, original"), subtitles = emptyList()))
    },
    "Moth and Meridian" to { film ->
        filmPage(
            film,
            tracks = SampleTracks(
                audio = listOf("Japanese 5.1, original", "English 5.1"),
                subtitles = listOf("English", "French"),
                subtitlesOn = 0,
            ),
            originalTitle = "蛾と子午線",
            note = "Two clockmakers on opposite sides of a river agree on everything but the time.",
        )
    },
    "潮見坂の郵便番号" to { film ->
        filmPage(film, tracks = SampleTracks(audio = listOf("Japanese 5.1, original"), subtitles = listOf("English")))
    },
    LONG_TITLE to { film ->
        filmPage(
            film,
            note = "For one winter the harbour clock of a small northern port runs backwards, an hour lost for every " +
                "hour gone. The harbourmaster's daughter keeps a ledger of what the town gets back: a drowned " +
                "trawler, a burnt chapel, a brother who left for the south and never wrote. By spring she has to " +
                "decide whether to wind it forward again, and what the town will lose a second time if she does.",
        )
    },
)

private const val LONG_TITLE = "The Unabridged and Complete Account of the Winter the Harbour Clock Ran Backwards"

// Longer than Home's summary of it, so the page cuts it and offers More.
private const val NINE_WINTERS_NORTH =
    "A surveyor sent to map an Arctic coastline loses her team, her bearings and nearly her mind over a single " +
        "impossible winter. Told in letters she never sends. Years later her daughter finds them in a sealed tin " +
        "and follows the map north, one letter at a time, to the hut where the last one was written. Between the " +
        "two winters, the coastline she drew has moved, the hut has a new owner, and the pilot who flew her out is " +
        "the only one left who remembers the route."

private val FILM_TRACKS = SampleTracks(
    audio = listOf("English 5.1, original", "English stereo"),
    subtitles = listOf("English", "French"),
)

private fun filmPage(
    film: SampleTitle.Film,
    tracks: SampleTracks = FILM_TRACKS,
    versions: List<String> = emptyList(),
    originalTitle: String? = null,
    note: String? = null,
): SampleFilmPage {
    val card = homeCard(film.title)
    val art = SampleArt(wide = card?.art?.wide, poster = film.poster)
    val extras = SampleFeatures.film(film.title)
    val qualities = SampleFeatures.qualities(film.title)
    return SampleFilmPage(film, note ?: card?.note, art, tracks, versions, originalTitle, extras, qualities = qualities)
}

// A show the sample has no episodes written for: six to a season, each known by its number and running the show's
// usual time, watched as its card says.
private fun numbersOnly(show: SampleTitle.Show, place: EpisodeAt?): List<SampleSeason> =
    (1..show.seasonCount).map { season ->
        val episodes = (1..EPISODES_A_SEASON).map { number ->
            val at = EpisodeAt(season - 1, number - 1)
            val partWayWatched = show.partWay && season == 1 && number <= EPISODES_A_SEASON / 2
            SampleEpisodeFacts(
                number = number,
                title = null,
                minutes = show.episodeMinutes,
                watched = show.watched || partWayWatched || at.isBefore(place),
                place = if (at == place) show.place else null,
                isNew = show.newEpisode && season == show.seasons && number == EPISODES_A_SEASON,
            )
        }
        SampleSeason(season, episodes)
    }

private const val EPISODES_A_SEASON = 6
private const val LATEST_YEAR = 2026

private fun EpisodeAt.isBefore(other: EpisodeAt?): Boolean {
    if (other == null) return false
    if (season != other.season) return season < other.season
    return episode < other.episode
}

// Where a show's card puts the viewer, for the shows whose episode under way Home names.
private val placeEpisodes = mapOf(
    "Harbour Lights" to (EpisodeAt(0, 2) to "Slack Water"),
    "Signal Fires" to (EpisodeAt(0, 5) to "The Last Beacon"),
)

private fun showPage(show: SampleTitle.Show): SampleShowPage {
    val card = homeCard(show.title)
    val art = SampleArt(wide = card?.art?.wide, poster = show.poster)
    if (show.title == "Saltmarsh Radio") {
        val qualities = SampleFeatures.qualities(show.title)
        return SampleShowPage(
            show, card?.note, art, firstYear = 2023, lastYear = null, seasons = saltmarshSeasons, qualities = qualities,
        )
    }
    val named = placeEpisodes[show.title]
    val seasons = numbersOnly(show, named?.first).named(named)
    val firstYear = LATEST_YEAR - show.seasonCount
    // A show with a new episode is still running.
    val lastYear = if (show.newEpisode) null else firstYear + show.seasonCount - 1
    return SampleShowPage(show, card?.note, art, firstYear, lastYear, seasons)
}

// Every sample show says how many seasons it has.
private val SampleTitle.Show.seasonCount: Int get() = seasons ?: 0

private fun List<SampleSeason>.named(named: Pair<EpisodeAt, String>?): List<SampleSeason> {
    val (at, title) = named ?: return this
    return mapIndexed { index, season ->
        if (index != at.season) return@mapIndexed season
        season.copy(episodes = season.episodes.mapIndexed { number, episode ->
            if (number == at.episode) episode.copy(title = title) else episode
        })
    }
}

object SampleTitlePages {
    fun film(title: String): SampleFilmPage? {
        val film = SampleGridData.films.firstOrNull { it.title == title } as? SampleTitle.Film ?: return null
        return filmDetails[title]?.invoke(film) ?: filmPage(film)
    }

    fun show(title: String): SampleShowPage? {
        val show = SampleGridData.shows.firstOrNull { it.title == title } as? SampleTitle.Show ?: return null
        return showPage(show)
    }
}
