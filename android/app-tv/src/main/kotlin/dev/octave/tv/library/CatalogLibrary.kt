package dev.octave.tv.library

import dev.octave.catalog.Catalog
import dev.octave.catalog.CatalogOrder
import dev.octave.catalog.CatalogRequest
import dev.octave.catalog.CatalogResult
import dev.octave.catalog.CatalogSort
import dev.octave.catalog.TitleDetails
import dev.octave.contract.Action
import dev.octave.contract.Film
import dev.octave.contract.FilmDetails
import dev.octave.contract.Season
import dev.octave.contract.Show
import dev.octave.contract.ShowDetails
import dev.octave.contract.Track
import dev.octave.contract.Version
import dev.octave.tv.sample.SampleArt
import dev.octave.tv.sample.SampleCard
import dev.octave.tv.sample.SampleEpisodeFacts
import dev.octave.tv.sample.SampleFilmPage
import dev.octave.tv.sample.SampleKind
import dev.octave.tv.sample.SampleRow
import dev.octave.tv.sample.SampleSeason
import dev.octave.tv.sample.SampleShowPage
import dev.octave.tv.sample.SampleTitle
import dev.octave.tv.sample.SampleTracks
import java.util.Locale
import dev.octave.design.R as SharedR

private val newestFirst = CatalogRequest(sort = CatalogSort.ADDED, order = CatalogOrder.DESC)

// How many of the newest films, and of the newest shows, Recently added holds.
private const val RECENTLY_ADDED_EACH = 12

private const val MINUTE_MS = 60_000

// The server's titles, through the Catalog library and so through the one client the app shell gives it. Only what
// the server reports is shown: it serves no notes, pictures, watched state or running times in its lists.
// shortcut: no pictures until the contract says how they are reached; every card is a type card.
internal class CatalogLibrary(private val catalog: Catalog, override val plays: Plays = Plays.Nothing) : Library {
    override val atHand = false

    // shortcut: jellyscale names no account yet, so the account button shows the account icon; an initial follows once
    // the server gives a name.
    override val accountInitial: String? = null

    // Recently added: the newest films, then the newest shows. Continue watching waits for watch history.
    // shortcut: the lists don't say when each title was added, so films and shows can't share one order, and the row
    // says no order; merge them once the server gives one.
    override fun home(): Loaded<List<SampleRow>> {
        val newest = newestFirst.copy(limit = RECENTLY_ADDED_EACH)
        val films = catalog.filmPage(newest).loaded { page -> page.films.map(::filmCard) }
        val shows = catalog.showPage(newest).loaded { page -> page.shows.map(::showCard) }
        (films as? Loaded.Problem)?.let { return it }
        (shows as? Loaded.Problem)?.let { return it }
        val cards = films.readyValue().orEmpty() + shows.readyValue().orEmpty()
        if (cards.isEmpty()) return Loaded.Ready(emptyList())
        return Loaded.Ready(listOf(SampleRow(SharedR.string.heading_recently_added, wide = false, cards = cards)))
    }

    // shortcut: every page of the list is asked for before it shows; load pages as the grid scrolls once a library
    // is large enough for the wait to show.
    override fun films(): Loaded<List<SampleTitle>> = catalog.allFilms(newestFirst).loaded { it.map(::filmTitle) }

    override fun shows(): Loaded<List<SampleTitle>> = catalog.allShows(newestFirst).loaded { it.map(::showTitle) }

    override fun title(id: String): Loaded<TitleData> = catalog.getTitle(id).loaded { details ->
        when (details) {
            is TitleDetails.Film -> TitleData.Film(filmPage(details.details))
            is TitleDetails.Show -> TitleData.Show(showPage(details.details))
            // Lists open films and shows only.
            is TitleDetails.Season, is TitleDetails.Episode -> return Loaded.Problem(GENERAL_REASON, Action.RETRY)
        }
    }
}

private inline fun <T, R> CatalogResult<T>.loaded(transform: (T) -> R): Loaded<R> = when (this) {
    is CatalogResult.Ok -> Loaded.Ready(transform(value))
    is CatalogResult.Refused -> Loaded.Problem(reason, action)
    CatalogResult.Failed -> Loaded.Problem(GENERAL_REASON, Action.RETRY)
}

private fun filmTitle(film: Film) = SampleTitle.Film(film.name, film.year, minutes = null, id = film.id)

private fun showTitle(show: Show) =
    SampleTitle.Show(show.name, seasons = null, episodeMinutes = null, id = show.id, year = show.year)

private fun filmCard(film: Film) = SampleCard(film.name, SampleKind.Film(film.year), note = null, id = film.id)

private fun showCard(show: Show) =
    SampleCard(show.name, SampleKind.Show(seasons = null, year = show.year), note = null, id = show.id)

// The first version that can play gives the running time and the tracks.
// shortcut: the Version choice waits for approved words for a version's name; the first that can play is the one shown.
private fun filmPage(details: FilmDetails): SampleFilmPage {
    val version = details.versions.firstOrNull { it.state == "ready" } ?: details.versions.firstOrNull()
    val minutes = version?.lengthMs?.let { (it + MINUTE_MS / 2) / MINUTE_MS }
    val film = SampleTitle.Film(details.name, details.year, minutes, id = details.id)
    return SampleFilmPage(film, note = null, art = SampleArt(), tracks = version?.let(::tracksOf), playable = details.ready)
}

// The sound tracks with the one that plays by default first, and the subtitles with the one on by default.
private fun tracksOf(version: Version): SampleTracks? {
    val tracks = version.tracks ?: return null
    // A track the server gives no name or language for is left out: the page shows only what is reported.
    val named = tracks.filter { trackName(it) != null }
    val audio = named.filter { it.kind == "audio" }.sortedByDescending { it.default }
    val subtitles = named.filter { it.kind == "subtitle" }
    val on = subtitles.indexOfFirst { it.default }.takeIf { it >= 0 }
    return SampleTracks(audio.mapNotNull(::trackName), subtitles.mapNotNull(::trackName), on)
}

// shortcut: the server's title, else its language's name; the track marks (forced, for the deaf and hard of hearing,
// commentary) wait for the title page redesign.
private fun trackName(track: Track): String? {
    track.title?.let { return it }
    val language = track.language ?: return null
    return Locale.forLanguageTag(language).displayLanguage.takeIf { it.isNotBlank() && it != language }
}

// A show with no episode yet has no season to show.
// shortcut: a season's own name and an episode's last number (a double episode) aren't shown yet, and an episode
// with no number takes its place in the season.
private fun showPage(details: ShowDetails): SampleShowPage {
    val seasons = details.seasons.filter { it.episodes.isNotEmpty() }.map(::season)
    val show = SampleTitle.Show(details.name, seasons.size, episodeMinutes = null, id = details.id)
    return SampleShowPage(
        show,
        note = null,
        art = SampleArt(),
        firstYear = details.year,
        lastYear = null,
        seasons = seasons,
        tracks = null,
        lastYearKnown = false,
    )
}

// Specials are numbered 0, which the page names Specials.
private fun season(season: Season): SampleSeason {
    val number = if (season.specials) 0 else season.number
    val episodes = season.episodes.mapIndexed { index, episode ->
        SampleEpisodeFacts(number = episode.number ?: (index + 1), title = episode.name, minutes = null, id = episode.id)
    }
    return SampleSeason(number, episodes)
}
