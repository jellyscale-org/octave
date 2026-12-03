package dev.octave.tv.sample

// What a film's or show's page shows beyond its card, to be replaced by jellyscale's answers. A title's note and
// pictures are Home's where Home has the title, so the two never disagree.

// The subtitles a film starts with: off, a track the viewer picked, or none at all in its file.
sealed interface SampleSubtitles {
    data object Off : SampleSubtitles

    data object NoneInFile : SampleSubtitles

    data class Track(val name: String) : SampleSubtitles
}

data class SampleFilmPage(
    val film: SampleTitle.Film,
    val note: String?,
    val art: SampleArt,
    // The sound track it starts with, in the server's words.
    val audio: String,
    val subtitles: SampleSubtitles,
    val originalTitle: String? = null,
)

data class SampleEpisodeFacts(
    val number: Int,
    // None for an episode known by its number alone.
    val title: String?,
    val minutes: Int,
    val note: String? = null,
    // The still's name in the app's `sample-art` assets.
    val still: String? = null,
    val watched: Boolean = false,
    val place: SampleProgress? = null,
    // Added since the viewer last watched the show.
    val isNew: Boolean = false,
)

data class SampleSeason(val number: Int, val episodes: List<SampleEpisodeFacts>)

data class SampleShowPage(
    val show: SampleTitle.Show,
    val note: String?,
    val art: SampleArt,
    val firstYear: Int,
    // None while it is still running.
    val lastYear: Int?,
    val seasons: List<SampleSeason>,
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
    "Tape 7" to { film -> filmPage(film, audio = "English stereo, original", subtitles = SampleSubtitles.NoneInFile) },
    "Moth and Meridian" to { film ->
        filmPage(
            film,
            audio = "Japanese 5.1, original",
            subtitles = SampleSubtitles.Track("English"),
            originalTitle = "蛾と子午線",
            note = "Two clockmakers on opposite sides of a river agree on everything but the time.",
        )
    },
    "潮見坂の郵便番号" to { film -> filmPage(film, audio = "Japanese 5.1, original") },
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

private fun filmPage(
    film: SampleTitle.Film,
    audio: String = "English 5.1, original",
    subtitles: SampleSubtitles = SampleSubtitles.Off,
    originalTitle: String? = null,
    note: String? = null,
): SampleFilmPage {
    val card = homeCard(film.title)
    val art = SampleArt(wide = card?.art?.wide, poster = film.poster)
    return SampleFilmPage(film, note ?: card?.note, art, audio, subtitles, originalTitle)
}

// A show the sample has no episodes written for: six to a season, each known by its number and running the show's
// usual time, watched as its card says.
private fun numbersOnly(show: SampleTitle.Show, place: EpisodeAt?): List<SampleSeason> =
    (1..show.seasons).map { season ->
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
        return SampleShowPage(show, card?.note, art, firstYear = 2023, lastYear = null, seasons = saltmarshSeasons)
    }
    val named = placeEpisodes[show.title]
    val seasons = numbersOnly(show, named?.first).named(named)
    val firstYear = LATEST_YEAR - show.seasons
    // A show with a new episode is still running.
    val lastYear = if (show.newEpisode) null else firstYear + show.seasons - 1
    return SampleShowPage(show, card?.note, art, firstYear, lastYear, seasons)
}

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
