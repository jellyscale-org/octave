import { useEffect, useRef, useState, type KeyboardEvent } from "react";
import { Link, useNavigate } from "react-router";
import type { DisplayTitle, Episode, Season } from "../data/display.ts";
import {
  episodeKey,
  episodeMeta,
  episodeName,
  findSeason,
  nextEpisode,
  seasonName,
  seasonPath,
  timeLeft,
} from "../data/display.ts";
import { onContinue, serverCan } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Artwork } from "../components/Artwork.tsx";
import { Icon } from "../components/Icons.tsx";
import { TitleMenu } from "../components/TitleMenu.tsx";
import { TrackSelects } from "../components/TrackSelects.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";

interface ShowPageProps {
  title: DisplayTitle;
  seasonId?: string;
}

export function ShowPage({ title, seasonId }: ShowPageProps) {
  const heading = useFocusOnNavigate();
  const navigate = useNavigate();
  const viewer = useViewer();
  const season = findSeason(title, seasonId);
  const seasons = title.seasons ?? [];
  const current = nextEpisode(title);
  const [activeEpisode, setActiveEpisode] = useState(0);
  const [seasonListOpen, setSeasonListOpen] = useState(false);
  const seasonButton = useRef<HTMLButtonElement>(null);
  const seasonMenu = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (seasonListOpen) seasonMenu.current?.querySelector<HTMLElement>('[aria-current="true"]')?.focus();
  }, [seasonListOpen]);
  const showOnContinue = viewer.isOnContinue(title.id, onContinue(title.id));
  const showMarkWatched = serverCan.placeActions && serverCan.markWholeShow;

  const actionEpisode = current?.episode;
  const actionSeason = current?.season;
  const hasPlace = actionEpisode && actionSeason
    ? viewer.hasPlace(episodeKey(title, actionSeason, actionEpisode), Boolean(actionEpisode.place))
    : false;
  const actionLabel = actionEpisode && actionSeason
    ? episodeActionLabel(actionSeason, actionEpisode, hasPlace)
    : words["action.play"]();
  const watchTo = actionSeason && actionEpisode
    ? { pathname: `/watch/${title.id}`, search: `?${new URLSearchParams({ season: String(actionSeason.number ?? "specials"), episode: String(actionEpisode.number) })}` }
    : `/watch/${title.id}`;
  const episodeCount = season.episodes.length;
  const selected = Math.min(activeEpisode, Math.max(0, episodeCount - 1));

  function chooseSeason(next: Season) {
    setSeasonListOpen(false);
    navigate(seasonPath(title, next), { replace: false });
    setActiveEpisode(0);
    window.requestAnimationFrame(() => {
      document.querySelector<HTMLElement>(`[data-season-key="${CSS.escape(String(next.number ?? "specials"))}"]`)?.focus();
    });
  }

  function onSeasonKeyDown(event: KeyboardEvent<HTMLButtonElement>, index: number) {
    if (event.key !== "ArrowRight" && event.key !== "ArrowLeft") return;
    event.preventDefault();
    const next = seasons[index + (event.key === "ArrowRight" ? 1 : -1)];
    if (next) chooseSeason(next);
  }

  function onSeasonMenuKeyDown(event: KeyboardEvent<HTMLDivElement>) {
    if (event.key === "Escape" || event.key === "Tab") {
      event.preventDefault();
      setSeasonListOpen(false);
      seasonButton.current?.focus();
      return;
    }
    if (event.key !== "ArrowDown" && event.key !== "ArrowUp") return;
    event.preventDefault();
    const items = Array.from(seasonMenu.current?.querySelectorAll<HTMLElement>("[role='menuitem']") ?? []);
    const index = items.indexOf(document.activeElement as HTMLElement);
    const step = event.key === "ArrowDown" ? 1 : -1;
    items[(index + step + items.length) % items.length]?.focus();
  }

  function onEpisodeKeyDown(event: KeyboardEvent<HTMLElement>, index: number) {
    const moves: Record<string, number> = {
      ArrowDown: index + 1,
      ArrowUp: index - 1,
      Home: 0,
      End: episodeCount - 1,
    };
    const next = moves[event.key];
    if (next === undefined) return;
    event.preventDefault();
    const target = Math.max(0, Math.min(next, episodeCount - 1));
    setActiveEpisode(target);
    document.querySelector<HTMLElement>(`[data-focus-key="${CSS.escape(`${title.id}/episode/${target}`)}"]`)?.focus();
  }

  return (
    <div className="detail detail--show">
      <aside className="detail__side">
        <h1 className="detail__title detail__title--show" tabIndex={-1} ref={heading}>{title.name}</h1>
        <p className="detail__meta">{title.year} · {words["format.seasonCount"]({ count: seasons.length })}</p>
        <div className="detail__actions">
          {actionEpisode && (
            <button
              className="button button--primary"
              type="button"
              data-focus-key="title/primary"
              onClick={() => navigate(watchTo)}
            >
              <span className="visually-hidden">{title.name}, </span>
              {actionLabel}
              {actionEpisode.place && hasPlace && <> <span className="button__time">{timeLeft(actionEpisode.place)}</span></>}
            </button>
          )}
          {(showOnContinue && serverCan.placeActions) || showMarkWatched ? (
            <TitleMenu
              target={{
                title,
                key: title.id,
                watched: viewer.isWatched(title.id, title.watched),
                onContinue: showOnContinue,
                showDetails: false,
              }}
            >
              <button className="button button--secondary detail__more" type="button" data-menu-open aria-label={words["action.more"]()} title={words["action.more"]()}>
                <Icon name="more" />
              </button>
            </TitleMenu>
          ) : null}
        </div>
        <div className="detail__art detail__art--side">
          <Artwork seed={title.seed} shape="wide" />
        </div>
        {title.note && <p className="detail__note">{title.note}</p>}
        <TrackSelects title={title} />
      </aside>

      <div className="episodes">
        <h2 className="detail__section">{words["heading.seasons"]()}</h2>
        {seasons.length <= 5 ? (
          <div className="seasons" role="tablist" aria-label={words["heading.seasons"]()}>
            {seasons.map((item, index) => (
              <button
                className="seasons__tab"
                role="tab"
                type="button"
                key={String(item.number ?? "specials")}
                data-season-key={item.number ?? "specials"}
                aria-selected={item === season}
                onClick={() => chooseSeason(item)}
                onKeyDown={(event) => onSeasonKeyDown(event, index)}
              >
                {seasonName(item)}
              </button>
            ))}
          </div>
        ) : (
          <div className="seasons seasons--many">
            <button
              className="button button--secondary"
              type="button"
              ref={seasonButton}
              aria-expanded={seasonListOpen}
              onClick={() => setSeasonListOpen((wasOpen) => !wasOpen)}
            >
              {seasonName(season)}
            </button>
            {seasonListOpen && (
              <div
                className="menu menu--seasons"
                role="menu"
                aria-label={words["heading.seasons"]()}
                ref={seasonMenu}
                onKeyDown={onSeasonMenuKeyDown}
              >
                <ul className="menu__list">
                  {seasons.map((item) => (
                    <li key={String(item.number ?? "specials")}>
                      <button
                        className="menu__item"
                        role="menuitem"
                        type="button"
                        aria-current={item === season ? "true" : undefined}
                        onClick={() => chooseSeason(item)}
                      >
                        {seasonName(item)}
                      </button>
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        )}

        <h2 className="detail__section">{words["heading.episodes"]()}</h2>
        <p className="episodes__count">{words["format.episodeCount"]({ count: episodeCount })}</p>
        {episodeCount === 0 ? (
          <div className="empty">
            <p>{words["empty.seasonTitle"]()}</p>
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
                onKeyDown={onEpisodeKeyDown}
              />
            ))}
          </ol>
        )}
      </div>
    </div>
  );
}

function episodeActionLabel(season: Season, episode: Episode, hasPlace: boolean): string {
  const values = { season: season.number ?? "specials", episode: episode.number };
  return hasPlace ? words["action.resumeEpisode"](values) : words["action.playEpisode"](values);
}

interface EpisodeRowProps {
  title: DisplayTitle;
  season: Season;
  episode: Episode;
  index: number;
  active: boolean;
  onKeyDown: (event: KeyboardEvent<HTMLElement>, index: number) => void;
}

function EpisodeRow({ title, season, episode, index, active, onKeyDown }: EpisodeRowProps) {
  const viewer = useViewer();
  const key = episodeKey(title, season, episode);
  const watched = viewer.isWatched(key, episode.watched);
  const hasPlace = viewer.hasPlace(key, Boolean(episode.place));
  const meta = watched ? words["state.watched"]() : episodeMeta(episode, hasPlace);
  const to = {
    pathname: `/watch/${title.id}`,
    search: `?${new URLSearchParams({ season: String(season.number ?? "specials"), episode: String(episode.number) })}`,
  };

  return (
    <li className={`episode${episode.place && hasPlace ? " episode--current" : ""}`}>
      <TitleMenu
        target={{
          title,
          season,
          episode,
          key,
          watched,
          onContinue: Boolean(episode.place) && onContinue(title.id),
          hasPlace: Boolean(episode.place),
          showDetails: false,
        }}
      >
        <div className="episode__row">
          <Link
            className="episode__play"
            to={to}
            data-focus-key={`${title.id}/episode/${index}`}
            tabIndex={active ? 0 : -1}
            onKeyDown={(event) => onKeyDown(event, index)}
          >
            <span className="episode__number">{episode.number}</span>
            <span className="episode__still"><Artwork seed={episode.seed} shape="wide" /></span>
            <span className="episode__words">
              <span className="episode__name">{episodeName(episode)}</span>
              <span className="episode__meta">{meta}</span>
              {episode.note && <span className="episode__note">{episode.note}</span>}
              {episode.place && hasPlace && (
                <progress
                  className="place__bar"
                  max={episode.place.durationMinutes}
                  value={episode.place.durationMinutes - episode.place.leftMinutes}
                  aria-label={words["a11y.progress"]({ title: episodeName(episode), timeLeft: timeLeft(episode.place) })}
                  aria-valuetext={timeLeft(episode.place)}
                />
              )}
            </span>
          </Link>
          <button
            className="icon-button episode__more"
            type="button"
            aria-label={`${words["action.more"]()}, ${episodeName(episode)}`}
            title={words["action.more"]()}
            data-menu-open
            tabIndex={active ? 0 : -1}
            onKeyDown={(event) => onKeyDown(event, index)}
          >
            <Icon name="more" />
          </button>
        </div>
      </TitleMenu>
    </li>
  );
}
