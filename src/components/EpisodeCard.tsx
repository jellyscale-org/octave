import type { KeyboardEvent } from "react";
import { Link, type To } from "react-router";
import type { Episode as ServerEpisode } from "../contract/models.ts";
import type { DisplayTitle, EpisodeAt } from "../data/display.ts";
import { durationWord } from "../data/display.ts";
import { episodeNumbers, episodeTitle, episodeWatchAddress, spansNumbers } from "../data/titleDetails.ts";
import { words } from "../words.ts";

// "Episode 4" or "Episodes 4 and 5", heard before the name; nothing for an episode with no number.
function episodeLabel(episode: ServerEpisode): string | undefined {
  const numbers = episodeNumbers(episode);
  if (numbers === undefined) return undefined;
  if (spansNumbers(episode)) return words["episode.untitledNumbers"]({ numbers });
  return words["format.episodeUntitled"]({ episode: numbers });
}

// "1 · The Crossing", as shown; the name alone for an episode with no number.
function caption(episode: ServerEpisode): string {
  const numbers = episodeNumbers(episode);
  const name = episodeTitle(episode);
  if (numbers === undefined) return name;
  return words["format.factPair"]({ first: numbers, rest: name });
}

// Not ready, else its running time once known.
function cardMeta(ready: boolean, minutes: number | undefined): string {
  if (!ready) return words["episode.notReady"]();
  if (minutes === undefined) return "";
  return durationWord(minutes);
}

// A sample plays its own episode; a server's plays by its id.
function playAddress(episode: ServerEpisode, sample: EpisodeCardProps["sample"]): To {
  if (!sample) return episodeWatchAddress(episode);
  const { title, at } = sample;
  const search = new URLSearchParams({ season: String(at.season.number ?? "specials"), episode: String(at.episode.number) });
  return { pathname: `/watch/${title.id}`, search: `?${search}` };
}

interface EpisodeCardProps {
  episode: ServerEpisode;
  // From the episode's own details, once asked for.
  minutes: number | undefined;
  // Its details are still on their way, so the line its running time will take stays.
  timePending: boolean;
  // A sample build's own episode: its still and description, and that it plays.
  sample?: { title: DisplayTitle; at: EpisodeAt };
  focusKey: string;
  // The grid's one Tab stop.
  active: boolean;
  onKeyDown: (event: KeyboardEvent<HTMLElement>) => void;
}

// One of a season's episodes: its still, its number and name, its running time and its description.
export function EpisodeCard({ episode, minutes, timePending, sample, focusKey, active, onKeyDown }: EpisodeCardProps) {
  const plays = episode.ready || Boolean(sample);
  const name = episodeTitle(episode);
  const meta = cardMeta(plays, minutes);
  const still = sample?.at.episode.still;
  const note = sample?.at.episode.note;
  const heard = [episodeLabel(episode), name, meta].filter(Boolean).join(", ");
  return (
    <li className="episode-card">
      <div className="episode-card__picture">
        <span className="episode-card__still" aria-hidden="true">
          {still && <img src={still} alt="" width={1280} height={720} loading="lazy" decoding="async" />}
        </span>
      </div>
      <h3 className="episode-card__name">
        {plays ? (
          <Link className="episode-card__play" to={playAddress(episode, sample)} data-focus-key={focusKey} tabIndex={active ? 0 : -1} onKeyDown={onKeyDown}>
            <span className="visually-hidden">{heard}</span>
            <span aria-hidden="true">{caption(episode)}</span>
          </Link>
        ) : (
          <>
            <span className="visually-hidden">{heard}</span>
            <span aria-hidden="true">{caption(episode)}</span>
          </>
        )}
      </h3>
      {(meta || timePending) && <p className="episode-card__meta" aria-hidden="true">{meta || " "}</p>}
      {note && <p className="episode-card__about">{note}</p>}
    </li>
  );
}
