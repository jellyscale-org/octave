import { useLayoutEffect, useState, type KeyboardEvent } from "react";
import { useLocation, useNavigate, useNavigationType } from "react-router";
import type { Episode, Season, ShowDetails } from "../contract/models.ts";
import type { DisplayTitle, EpisodeAt } from "../data/display.ts";
import { dotted, episodeKey, factLine, nextEpisode, placeKey } from "../data/display.ts";
import { onContinue, serverCan } from "../data/home.ts";
import { displayed } from "../data/serverLists.ts";
import { sampleEpisodes } from "../data/sampleDetails.ts";
import {
  episodeAction,
  episodeNotReady,
  episodeTitle,
  lengthMinutes,
  namedTracks,
  orderedEpisodes,
  orderedSeasons,
  readyVersions,
  seasonAt,
  seasonLabel,
  seasonSlug,
  spansNumbers,
} from "../data/titleDetails.ts";
import { useEpisodeDetails } from "../data/titles.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { EpisodeCard } from "../components/EpisodeCard.tsx";
import { EpisodeRow } from "../components/EpisodeRow.tsx";
import { Icon } from "../components/Icons.tsx";
import { Picture } from "../components/Picture.tsx";
import { PlaceLine } from "../components/PlaceLine.tsx";
import { playDetail, PlayButton } from "../components/PlayButton.tsx";
import { chosenSubtitle, chosenTrack, PlayGroup, SubtitlesAndAudio, trackGroups, TrackRows, TrackRowsWaiting } from "../components/PlayGroup.tsx";
import { RoundButton } from "../components/RoundButton.tsx";
import { SeasonMenu, Seasons, seasonsAsTabs, seasonTabId } from "../components/Seasons.tsx";
import { CardChoice, TitleCard } from "../components/TitleCard.tsx";
import { TitleMenu } from "../components/TitleMenu.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { endsAt, useMinuteClock } from "../components/useClock.ts";
import { TitleName } from "../components/TitleName.tsx";

interface ShowPageProps {
  details: ShowDetails;
  // A sample build's own extras: its pictures, note, and the viewer's places in it. A server gives none of them yet.
  sample?: DisplayTitle;
  seasonId?: string;
  // A wide window draws the wide stage; a compact one, the same stage filling the window; a narrow one, the one-column layout.
  wide: boolean;
  compact: boolean;
}

interface Located {
  season: Season;
  episode: Episode;
}

const panelId = "season-episodes";
const noSampleEpisodes: ReadonlyMap<string, EpisodeAt> = new Map();

function locate(seasons: readonly Season[], id: string | undefined): Located | undefined {
  for (const season of seasons) {
    const episode = season.episodes.find((item) => item.id === id);
    if (episode) return { season, episode };
  }
  return undefined;
}

// What the action plays: the episode at the viewer's place in a sample build; else the first episode listed.
function episodeToPlay(seasons: readonly Season[], sample: DisplayTitle | undefined): Located | undefined {
  const next = sample ? nextEpisode(sample) : undefined;
  const found = sample && next ? locate(seasons, episodeKey(sample, next.season, next.episode)) : undefined;
  if (found) return found;
  const season = seasons.find((item) => item.episodes.length > 0);
  const [episode] = orderedEpisodes(season?.episodes ?? []);
  return season && episode ? { season, episode } : undefined;
}

export function ShowPage({ details, sample, seasonId, wide, compact }: ShowPageProps) {
  const heading = useFocusOnNavigate();
  const navigate = useNavigate();
  const location = useLocation();
  const navigationType = useNavigationType();
  const viewer = useViewer();
  const now = useMinuteClock();
  const [activeEpisode, setActiveEpisode] = useState(0);
  const [chosenAudio, setChosenAudio] = useState<string>();
  const [chosenSubtitles, setChosenSubtitles] = useState<string>();

  const seasons = orderedSeasons(details.seasons);
  const facts = factLine({ kind: "show", genre: sample?.genre, year: details.year, extent: words["format.seasonCount"]({ count: seasons.length }) });
  const own = sample ? sampleEpisodes(sample) : noSampleEpisodes;
  const toPlay = episodeToPlay(seasons, sample);
  const staged = wide || compact;
  const season = seasonAt(seasons, seasonId ?? (toPlay ? seasonSlug(toPlay.season) : undefined));
  const episodes = orderedEpisodes(season?.episodes ?? []);
  const episodeCount = episodes.length;
  // A sample's own episode always has its row's controls; a server's only once ready.
  const reachable = episodes.flatMap((episode, index) => (episode.ready || (sample && own.has(episode.id)) ? [index] : []));
  const selected = reachable.includes(activeEpisode) ? activeEpisode : reachable[0];
  const tabs = seasonsAsTabs(seasons);

  const { known, answered } = useEpisodeDetails([...(toPlay ? [toPlay.episode.id] : []), ...episodes.map((episode) => episode.id)], viewer.historyOf);
  const minutesOf = (id: string) => lengthMinutes(readyVersions(known.get(id)?.versions ?? [])[0]);
  const playVersion = toPlay ? readyVersions(known.get(toPlay.episode.id)?.versions ?? [])[0] : undefined;
  const audio = namedTracks(playVersion, "audio");
  const subtitles = namedTracks(playVersion, "subtitle");
  // Audio and subtitles come with the episode's own answer, after the show's.
  const settling = Boolean(toPlay?.episode.ready) && !answered.has(toPlay?.episode.id ?? "");
  // An episode's running time, too: until then its row keeps room for it.
  const timePending = (episode: Episode) => episode.ready && !answered.has(episode.id);

  const playAt = toPlay ? own.get(toPlay.episode.id) : undefined;
  const playKey = sample && playAt ? episodeKey(sample, playAt.season, playAt.episode) : undefined;
  const place = playKey && playAt && viewer.hasPlace(playKey, Boolean(playAt.episode.place)) ? playAt.episode.place : undefined;
  const showOnContinue = sample ? viewer.isOnContinue(sample.id, onContinue(sample.id, viewer.historyOf)) : false;
  const showMore = Boolean(sample) && serverCan.placeActions && (showOnContinue || serverCan.markWholeShow);
  // The card's check marks the episode its action plays, as the show's card on Home does.
  const playWatched = playKey && playAt ? viewer.isWatched(playKey, playAt.episode.watched) : false;
  const canMark = Boolean(playKey) && serverCan.placeActions && (serverCan.keepPlaceWhenMarking || !place);

  // Focus moves to the chosen season once its episodes are drawn, never before: the address changes first, and a
  // key pressed in between would land in the season being replaced. The first change of address mounts the page afresh.
  // Only right after choosing: a reload, Back or Forward to the same entry leaves focus where loading puts it.
  const focusSeason = navigationType === "REPLACE" ? (location.state as { focusSeason?: string } | null)?.focusSeason : undefined;
  useLayoutEffect(() => {
    if (!focusSeason) return;
    document.querySelector<HTMLElement>(`[data-season-key="${CSS.escape(focusSeason)}"]`)?.focus();
  }, [focusSeason, location.key]);

  function chooseSeason(chosen: Season) {
    // A season replaces the page's entry, so one Back leaves the show.
    const slug = seasonSlug(chosen);
    navigate(`/title/${details.id}/season/${slug}`, { replace: true, state: { sameView: true, focusSeason: slug } });
    setActiveEpisode(0);
  }

  // Up, Down, Home and End move among the rows that can be chosen; a row not ready is passed over.
  function onEpisodeKeyDown(event: KeyboardEvent<HTMLElement>, index: number) {
    const here = reachable.indexOf(index);
    const moves: Record<string, number> = { ArrowDown: here + 1, ArrowUp: here - 1, Home: 0, End: reachable.length - 1 };
    const target = moves[event.key];
    if (target === undefined) return;
    event.preventDefault();
    const chosen = reachable[Math.max(0, Math.min(target, reachable.length - 1))];
    if (chosen === undefined) return;
    setActiveEpisode(chosen);
    document.querySelector<HTMLElement>(`[data-focus-key="${CSS.escape(`${details.id}/episode/${chosen}`)}"]`)?.focus();
  }

  // A sample plays its own episode; a server plays the episode itself, by its id.
  function playNext() {
    if (!toPlay) return;
    if (!sample) return navigate(`/watch/${toPlay.episode.id}`);
    if (!playAt) return;
    const search = new URLSearchParams({ season: String(playAt.season.number ?? "specials"), episode: String(playAt.episode.number) });
    navigate({ pathname: `/watch/${sample.id}`, search: `?${search}` });
  }

  function action() {
    if (!toPlay) return undefined;
    if (!toPlay.episode.ready) return <p className="title-page__not-ready" role="status">{episodeNotReady(toPlay.episode)}</p>;
    if (sample && !playAt) return undefined;
    const otherSeason = season === toPlay.season ? undefined : toPlay.season;
    const playWords = episodeAction(toPlay.episode, Boolean(place), otherSeason);
    if (staged) {
      return (
        <PlayButton
          action={playWords}
          title={details.name}
          titleFirst
          detail={playDetail(now, place, minutesOf(toPlay.episode.id))}
          place={place}
          focusKey="title/primary"
          onClick={playNext}
        />
      );
    }
    return (
      <button className="button button--primary" type="button" data-focus-key="title/primary" onClick={playNext}>
        <Icon name="play" />
        <span>
          <span className="visually-hidden">{details.name}, </span>
          {playWords}
        </span>
      </button>
    );
  }

  const menu = sample && showMore && (
    <TitleMenu
      target={{
        title: sample,
        key: placeKey(sample),
        hasPlace: Boolean(sample.place),
        watched: viewer.isWatched(sample.id, sample.watched),
        onContinue: showOnContinue,
        showDetails: false,
      }}
    >
      {staged ? (
        <RoundButton icon="more" label={words["action.more"]()} opens="right" data-focus-key="title/more" data-menu-open />
      ) : (
        <button className="icon-button title-page__more" type="button" data-focus-key="title/more" data-menu-open aria-label={words["action.more"]()} title={words["action.more"]()}>
          <Icon name="more" />
        </button>
      )}
    </TitleMenu>
  );
  const episodesHeading = (
    <h2 className="visually-hidden" id="episodes-heading">
      {season ? `${words["heading.episodes"]()}, ${seasonLabel(season)}` : words["heading.episodes"]()}
    </h2>
  );
  const noEpisodes = (
    <div className="episodes__empty" role="status">
      <p className="episodes__empty-title">{words["empty.seasonTitle"]()}</p>
      <p>{words["empty.seasonBody"]()}</p>
    </div>
  );
  // The compact stage keeps every choice one step away, behind one button.
  const compactGroups = compact
    ? trackGroups(audio, subtitles, chosenAudio, chosenSubtitles, setChosenAudio, setChosenSubtitles)
    : [];

  if (staged) {
    const primary = action();
    // Its audio and subtitles can wrap the action row, so the words wait for them.
    return (
      <article className="title-page title-page--card">
        <TitleCard
          name={details.name}
          headingRef={heading}
          title={sample ?? displayed(details, "show")}
          facts={facts}
          description={sample?.note}
          note={place && toPlay ? dotted([episodeTitle(toPlay.episode)]) : undefined}
          people={sample?.people}
          settling={settling}
          compact={compact}
          actions={(
            <>
              {primary}
              {primary && audio.length > 0 && toPlay?.episode.ready && (
                compact ? <SubtitlesAndAudio groups={compactGroups} /> : (
                  <div className="card-choices">
                    <TrackRows
                      audio={audio}
                      subtitles={subtitles}
                      chosenAudio={chosenTrack(audio, chosenAudio)?.track.id}
                      chosenSubtitles={chosenSubtitle(subtitles, chosenSubtitles)}
                      onAudio={setChosenAudio}
                      onSubtitles={setChosenSubtitles}
                      Row={CardChoice}
                    />
                  </div>
                )
              )}
            </>
          )}
          rounds={(
            <>
              {playKey && canMark && (
                <RoundButton
                  icon={playWatched ? "mark-not-watched" : "check"}
                  label={playWatched ? words["action.markNotWatched"]() : words["action.markWatched"]()}
                  opens="left"
                  data-focus-key="title/mark"
                  onClick={() => viewer.mark(playKey, !playWatched)}
                />
              )}
              {menu}
            </>
          )}
        />
        <section className="title-section" aria-labelledby="episodes-heading">
          {episodesHeading}
          {season && seasons.length > 1 && (
            <SeasonMenu seasons={seasons} selected={season} onChoose={chooseSeason} className="title-section__heading season-heading" />
          )}
          {season && seasons.length < 2 && <p className="title-section__heading" aria-hidden="true">{seasonLabel(season)}</p>}
          {episodeCount === 0 ? noEpisodes : (
            <ol className="episode-cards">
              {episodes.map((episode) => {
                const at = own.get(episode.id);
                return <EpisodeCard key={episode.id} episode={episode} minutes={minutesOf(episode.id)} sample={sample && at ? { title: sample, at } : undefined} />;
              })}
            </ol>
          )}
        </section>
      </article>
    );
  }

  return (
    <article className="title-page title-page--show">
      <div className="title-page__side">
        <div className="title-page__picture">
          <Picture title={sample ?? displayed(details, "show")} shape="wide" priority initialOnly />
        </div>
        <TitleName name={details.name} headingRef={heading} />
        <p className="title-page__meta">{facts}</p>
        {sample?.note && <p className="title-page__note">{sample.note}</p>}
        <PlayGroup
          action={action()}
          time={place && sample && <PlaceLine title={sample} place={place} endsAt={endsAt(now, place.leftMinutes)} />}
        >
          {settling ? <TrackRowsWaiting /> : audio.length > 0 && (
            <TrackRows
              audio={audio}
              subtitles={subtitles}
              chosenAudio={chosenTrack(audio, chosenAudio)?.track.id}
              chosenSubtitles={chosenSubtitle(subtitles, chosenSubtitles)}
              onAudio={setChosenAudio}
              onSubtitles={setChosenSubtitles}
            />
          )}
        </PlayGroup>
      </div>

      <section className="title-page__episodes" aria-labelledby="episodes-heading">
        {episodesHeading}
        <div className="seasons-line">
          {season && <Seasons seasons={seasons} selected={season} panelId={panelId} onChoose={chooseSeason} />}
          {menu}
        </div>
        <div
          className="episodes"
          id={panelId}
          role={tabs && season ? "tabpanel" : undefined}
          aria-labelledby={tabs && season ? seasonTabId(seasons, season) : undefined}
        >
          <p className="episodes__count">{words["format.episodeCount"]({ count: episodeCount })}</p>
          {episodeCount === 0 ? noEpisodes : (
            <ol className={episodes.some(spansNumbers) ? "episodes__list episodes__list--spans" : "episodes__list"}>
              {episodes.map((episode, index) => {
                const at = own.get(episode.id);
                return (
                  <EpisodeRow
                    key={episode.id}
                    episode={episode}
                    minutes={minutesOf(episode.id)}
                    timePending={timePending(episode)}
                    sample={sample && at ? { title: sample, at } : undefined}
                    showId={details.id}
                    index={index}
                    active={selected === index}
                    now={now}
                    onKeyDown={onEpisodeKeyDown}
                  />
                );
              })}
            </ol>
          )}
        </div>
      </section>
    </article>
  );
}
