import { useLayoutEffect, useState, type KeyboardEvent } from "react";
import { useLocation, useNavigate, useNavigationType } from "react-router";
import type { DisplayTitle, Episode, Season } from "../data/display.ts";
import { episodeKey, episodesFrom, findSeason, nextEpisode, placeKey, seasonName, seasonPath, titleFacts } from "../data/display.ts";
import { onContinue, serverCan } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { EpisodeRow } from "../components/EpisodeRow.tsx";
import { Icon } from "../components/Icons.tsx";
import { Picture } from "../components/Picture.tsx";
import { PlaceLine } from "../components/PlaceLine.tsx";
import { Seasons, seasonKey, seasonsAsTabs, seasonTabId } from "../components/Seasons.tsx";
import { TitleMenu } from "../components/TitleMenu.tsx";
import { Tonight } from "../components/Tonight.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { endsAt, useMinuteClock } from "../components/useClock.ts";
import { useFitsWindow } from "../components/useFitsWindow.ts";
import { TitleName } from "../components/TitleName.tsx";

interface ShowPageProps {
  title: DisplayTitle;
  seasonId?: string;
}

const panelId = "season-episodes";
// Room kept above and below the show's words when they stay in view.
const sideSpare = 48;

function episodeActionLabel(season: Season, episode: Episode, hasPlace: boolean): string {
  const values = { season: season.number ?? "specials", episode: episode.number };
  return hasPlace ? words["action.resumeEpisode"](values) : words["action.playEpisode"](values);
}

export function ShowPage({ title, seasonId }: ShowPageProps) {
  const heading = useFocusOnNavigate();
  const navigate = useNavigate();
  const location = useLocation();
  const navigationType = useNavigationType();
  const viewer = useViewer();
  const now = useMinuteClock();
  const season = findSeason(title, seasonId);
  const seasons = title.seasons ?? [];
  const next = nextEpisode(title);
  const [activeEpisode, setActiveEpisode] = useState(0);
  const side = useFitsWindow<HTMLDivElement>(sideSpare);

  const showOnContinue = viewer.isOnContinue(title.id, onContinue(title.id, viewer.historyOf));
  const showMore = (showOnContinue && serverCan.placeActions) || (serverCan.placeActions && serverCan.markWholeShow);
  const hasPlace = next ? viewer.hasPlace(episodeKey(title, next.season, next.episode), Boolean(next.episode.place)) : false;
  const place = hasPlace ? next?.episode.place : undefined;
  const episodeCount = season.episodes.length;
  const selected = Math.min(activeEpisode, Math.max(0, episodeCount - 1));
  const tabs = seasonsAsTabs(seasons);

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
    navigate(seasonPath(title, chosen), { replace: true, state: { sameView: true, focusSeason: seasonKey(chosen) } });
    setActiveEpisode(0);
  }

  function onEpisodeKeyDown(event: KeyboardEvent<HTMLElement>, index: number) {
    const moves: Record<string, number> = {
      ArrowDown: index + 1,
      ArrowUp: index - 1,
      Home: 0,
      End: episodeCount - 1,
    };
    const target = moves[event.key];
    if (target === undefined) return;
    event.preventDefault();
    const clamped = Math.max(0, Math.min(target, episodeCount - 1));
    setActiveEpisode(clamped);
    document.querySelector<HTMLElement>(`[data-focus-key="${CSS.escape(`${title.id}/episode/${clamped}`)}"]`)?.focus();
  }

  function playNext() {
    if (!next) return;
    const search = new URLSearchParams({ season: String(next.season.number ?? "specials"), episode: String(next.episode.number) });
    navigate({ pathname: `/watch/${title.id}`, search: `?${search}` });
  }

  return (
    <article className="title-page title-page--show">
      <div className="title-page__side" ref={side.ref} data-stays={side.fits || undefined}>
        <div className="title-page__picture">
          <Picture title={title} shape="wide" priority initialOnly />
        </div>
        <TitleName title={title} headingRef={heading} />
        <p className="title-page__meta">{titleFacts(title)}</p>
        {place && (
          <div className="title-page__place">
            <PlaceLine title={title} place={place} endsAt={endsAt(now, place.leftMinutes)} />
          </div>
        )}
        {(next || showMore) && (
          <div className="title-page__actions">
            {next && (
              <button className="button button--primary" type="button" data-focus-key="title/primary" onClick={playNext}>
                <Icon name="play" />
                <span>
                  <span className="visually-hidden">{title.name}, </span>
                  {episodeActionLabel(next.season, next.episode, hasPlace)}
                </span>
              </button>
            )}
            {showMore && (
              <TitleMenu
                target={{
                  title,
                  key: placeKey(title),
                  hasPlace: Boolean(title.place),
                  watched: viewer.isWatched(title.id, title.watched),
                  onContinue: showOnContinue,
                  showDetails: false,
                }}
              >
                <button className="icon-button title-page__more" type="button" data-menu-open aria-label={words["action.more"]()} title={words["action.more"]()}>
                  <Icon name="more" />
                </button>
              </TitleMenu>
            )}
          </div>
        )}
        {next && <Tonight upcoming={episodesFrom(title, next)} firstMinutes={place?.leftMinutes ?? next.episode.minutes} now={now} />}
        {title.note && <p className="title-page__note">{title.note}</p>}
      </div>

      <section className="title-page__episodes" aria-labelledby="episodes-heading">
        <h2 className="visually-hidden" id="episodes-heading">{`${words["heading.episodes"]()}, ${seasonName(season)}`}</h2>
        <Seasons seasons={seasons} selected={season} panelId={panelId} onChoose={chooseSeason} />
        <div
          className="episodes"
          id={panelId}
          role={tabs ? "tabpanel" : undefined}
          aria-labelledby={tabs ? seasonTabId(season) : undefined}
        >
          <p className="episodes__count">{words["format.episodeCount"]({ count: episodeCount })}</p>
          {episodeCount === 0 ? (
            <div className="episodes__empty" role="status">
              <p className="episodes__empty-title">{words["empty.seasonTitle"]()}</p>
              <p>{words["empty.seasonBody"]()}</p>
            </div>
          ) : (
            <ol className="episodes__list">
              {season.episodes.map((item, index) => (
                <EpisodeRow
                  key={episodeKey(title, season, item)}
                  title={title}
                  season={season}
                  episode={item}
                  index={index}
                  active={selected === index}
                  now={now}
                  onKeyDown={onEpisodeKeyDown}
                />
              ))}
            </ol>
          )}
        </div>
      </section>
    </article>
  );
}
