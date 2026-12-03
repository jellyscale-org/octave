import type { KeyboardEvent } from "react";
import { Link } from "react-router";
import type { DisplayTitle, Episode, Place, Season } from "../data/display.ts";
import { durationWord, episodeKey, episodeName, timeLeft } from "../data/display.ts";
import { onContinue } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Icon } from "./Icons.tsx";
import { TitleMenu } from "./TitleMenu.tsx";
import { endsAt } from "./useClock.ts";

// Longer names may be cut at two lines, so the whole name also shows in a tooltip.
const tooltipFrom = 40;

interface EpisodeRowProps {
  title: DisplayTitle;
  season: Season;
  episode: Episode;
  index: number;
  active: boolean;
  now: number;
  onKeyDown: (event: KeyboardEvent<HTMLElement>, index: number) => void;
}

interface RowState {
  watched: boolean;
  place?: Place;
  now: number;
}

// The meta line says one thing: watched, the time left and when it ends, new, or the running time.
function rowMeta(episode: Episode, { watched, place, now }: RowState): string {
  if (watched) return words["state.watched"]();
  if (place) return words["format.endsAt"]({ length: timeLeft(place), time: endsAt(now, place.leftMinutes) });
  if (episode.isNew) return words["format.newWithDuration"]({ duration: durationWord(episode.minutes) });
  return durationWord(episode.minutes);
}

export function EpisodeRow({ title, season, episode, index, active, now, onKeyDown }: EpisodeRowProps) {
  const viewer = useViewer();
  const key = episodeKey(title, season, episode);
  const watched = viewer.isWatched(key, episode.watched);
  const place = viewer.hasPlace(key, Boolean(episode.place)) ? episode.place : undefined;
  const name = episodeName(episode);
  const meta = rowMeta(episode, { watched, place, now });
  const said = place && !watched ? words["state.youStoppedHere"]({ timeLeft: meta }) : meta;
  const to = {
    pathname: `/watch/${title.id}`,
    search: `?${new URLSearchParams({ season: String(season.number ?? "specials"), episode: String(episode.number) })}`,
  };

  return (
    <li className={place && !watched ? "episode episode--current" : "episode"}>
      <TitleMenu
        target={{
          title,
          season,
          episode,
          key,
          watched,
          onContinue: Boolean(episode.place) && onContinue(title.id, viewer.historyOf),
          hasPlace: Boolean(episode.place),
          showDetails: false,
        }}
      >
        <div className="episode__row">
          <span className="episode__number" aria-hidden="true">{episode.number}</span>
          <span className="episode__still" aria-hidden="true">
            {episode.still && <img src={episode.still} alt="" width={1280} height={720} loading="lazy" decoding="async" />}
          </span>
          <Link
            className="episode__play"
            to={to}
            data-focus-key={`${title.id}/episode/${index}`}
            tabIndex={active ? 0 : -1}
            onKeyDown={(event) => onKeyDown(event, index)}
          >
            {/* Read as one sentence, "4, Storm Signal, 38 min left, ends at 23:14, you stopped here", from the row's own words. */}
            <span className="visually-hidden">{`${episode.number}, ${name}, ${said}`}</span>
            <span className="episode__name" aria-hidden="true" title={name.length > tooltipFrom ? name : undefined}>{name}</span>
            <span className="episode__meta" aria-hidden="true">
              {watched && <Icon name="check" />}
              {meta}
            </span>
          </Link>
          {place && !watched && (
            <progress
              className="place__bar episode__place"
              max={place.durationMinutes}
              value={place.durationMinutes - place.leftMinutes}
              aria-label={words["a11y.progress"]({ title: name, timeLeft: timeLeft(place) })}
              aria-valuetext={timeLeft(place)}
            />
          )}
          {episode.note && <p className="episode__note">{episode.note}</p>}
          <button
            className="icon-button episode__more"
            type="button"
            aria-label={`${words["action.more"]()}, ${name}`}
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
