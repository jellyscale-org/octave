import type { KeyboardEvent } from "react";
import { Link } from "react-router";
import type { Episode as ServerEpisode } from "../contract/models.ts";
import type { DisplayTitle, EpisodeAt, Place } from "../data/display.ts";
import { durationWord, episodeKey, timeLeft } from "../data/display.ts";
import { onContinue } from "../data/home.ts";
import { episodeNumbers, episodeTitle, episodeWatchAddress, spansNumbers } from "../data/titleDetails.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Icon } from "./Icons.tsx";
import { TitleMenu } from "./TitleMenu.tsx";
import { endsAt } from "./useClock.ts";

// Longer names may be cut at two lines, so the whole name also shows in a tooltip.
const tooltipFrom = 40;

interface RowState {
  ready: boolean;
  minutes: number | undefined;
  watched: boolean;
  place?: Place;
  isNew?: boolean;
  now: number;
}

// The meta line says one thing: watched, the time left and when it ends, not ready, new, or the running time once known.
function rowMeta({ ready, minutes, watched, place, isNew, now }: RowState): string {
  if (watched) return words["state.watched"]();
  if (place) return words["format.endsAt"]({ length: timeLeft(place), time: endsAt(now, place.leftMinutes) });
  if (!ready) return words["episode.notReady"]();
  if (minutes === undefined) return "";
  if (isNew) return words["format.newWithDuration"]({ duration: durationWord(minutes) });
  return durationWord(minutes);
}

function numberClass(episode: ServerEpisode): string {
  return spansNumbers(episode) ? "episode__number episode__number--span" : "episode__number";
}

function spoken(parts: readonly (string | undefined)[]): string {
  return parts.filter((part) => part !== undefined && part !== "").join(", ");
}

interface EpisodeRowProps {
  episode: ServerEpisode;
  // From the episode's own details, once asked for.
  minutes: number | undefined;
  // Its details are still on their way, so the line its running time will take stays.
  timePending?: boolean;
  // A sample build's own episode: its still, note, place, and that it plays.
  sample?: { title: DisplayTitle; at: EpisodeAt };
  showId: string;
  index: number;
  active: boolean;
  now: number;
  onKeyDown: (event: KeyboardEvent<HTMLElement>, index: number) => void;
}

// A server's episode plays from its row once ready; it has no still, place or menu yet.
export function EpisodeRow({ episode, minutes, timePending = false, sample, ...rest }: EpisodeRowProps) {
  if (sample) return <PlayableRow episode={episode} minutes={minutes} sample={sample} {...rest} />;
  const { showId, index, active, now, onKeyDown } = rest;
  const numbers = episodeNumbers(episode);
  const name = episodeTitle(episode);
  const meta = rowMeta({ ready: episode.ready, minutes, watched: false, now });
  const said = (
    <>
      <span className="visually-hidden">{spoken([numbers, name, meta])}</span>
      <span className="episode__name" aria-hidden="true" title={name.length > tooltipFrom ? name : undefined}>{name}</span>
      {(meta || timePending) && <span className="episode__meta" aria-hidden="true">{meta || " "}</span>}
    </>
  );
  return (
    <li className="episode">
      <div className="episode__row episode__row--still-less">
        <span className={numberClass(episode)} aria-hidden="true">{numbers}</span>
        {episode.ready ? (
          <Link
            className="episode__play"
            to={episodeWatchAddress(episode)}
            data-focus-key={`${showId}/episode/${index}`}
            tabIndex={active ? 0 : -1}
            onKeyDown={(event) => onKeyDown(event, index)}
          >
            {said}
          </Link>
        ) : (
          <div className="episode__play">{said}</div>
        )}
      </div>
    </li>
  );
}

function PlayableRow({ episode, minutes, sample, index, active, now, onKeyDown }: EpisodeRowProps & { sample: { title: DisplayTitle; at: EpisodeAt } }) {
  const viewer = useViewer();
  const { title, at } = sample;
  const key = episodeKey(title, at.season, at.episode);
  const watched = viewer.isWatched(key, at.episode.watched);
  const place = viewer.hasPlace(key, Boolean(at.episode.place)) ? at.episode.place : undefined;
  const numbers = episodeNumbers(episode);
  const name = episodeTitle(episode);
  const meta = rowMeta({ ready: episode.ready, minutes, watched, place, isNew: at.episode.isNew, now });
  const said = place && !watched ? words["state.youStoppedHere"]({ timeLeft: meta }) : meta;
  const to = {
    pathname: `/watch/${title.id}`,
    search: `?${new URLSearchParams({ season: String(at.season.number ?? "specials"), episode: String(at.episode.number) })}`,
  };

  return (
    <li className={place && !watched ? "episode episode--current" : "episode"}>
      <TitleMenu
        target={{
          title,
          season: at.season,
          episode: at.episode,
          key,
          watched,
          onContinue: Boolean(at.episode.place) && onContinue(title.id, viewer.historyOf),
          hasPlace: Boolean(at.episode.place),
          showDetails: false,
        }}
      >
        <div className="episode__row">
          <span className={numberClass(episode)} aria-hidden="true">{numbers}</span>
          <span className="episode__still" aria-hidden="true">
            {at.episode.still && <img src={at.episode.still} alt="" width={1280} height={720} loading="lazy" decoding="async" />}
          </span>
          <Link
            className="episode__play"
            to={to}
            data-focus-key={`${title.id}/episode/${index}`}
            tabIndex={active ? 0 : -1}
            onKeyDown={(event) => onKeyDown(event, index)}
          >
            {/* Read as one sentence, "4, Storm Signal, 38 min left, ends at 23:14, you stopped here", from the row's own words. */}
            <span className="visually-hidden">{spoken([numbers, name, said])}</span>
            <span className="episode__name" aria-hidden="true" title={name.length > tooltipFrom ? name : undefined}>{name}</span>
            {meta && (
              <span className="episode__meta" aria-hidden="true">
                {watched && <Icon name="check" />}
                {meta}
              </span>
            )}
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
          {at.episode.note && <p className="episode__note">{at.episode.note}</p>}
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
