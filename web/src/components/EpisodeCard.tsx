import { Link } from "react-router";
import type { Episode as ServerEpisode } from "../contract/models.ts";
import type { DisplayTitle, EpisodeAt, Place } from "../data/display.ts";
import { dotted, durationWord, episodeKey, timeLeft } from "../data/display.ts";
import { onContinue } from "../data/home.ts";
import { episodeNumbers, episodeTitle, episodeWatchAddress, spansNumbers } from "../data/titleDetails.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Icon } from "./Icons.tsx";
import { TitleMenu } from "./TitleMenu.tsx";

interface CardState {
  ready: boolean;
  minutes: number | undefined;
  watched: boolean;
  place?: Place;
}

// "Episode 4" or "Episodes 4 and 5"; nothing for an episode with no number.
function episodeLabel(episode: ServerEpisode): string | undefined {
  const numbers = episodeNumbers(episode);
  if (numbers === undefined) return undefined;
  if (spansNumbers(episode)) return words["episode.untitledNumbers"]({ numbers });
  return words["format.episodeUntitled"]({ episode: numbers });
}

// What follows the episode's number: its time left, else not ready, else its running time, and whether it's watched.
function cardFacts({ ready, minutes, watched, place }: CardState): (string | undefined)[] {
  if (place && !watched) return [timeLeft(place)];
  if (!ready) return [words["episode.notReady"]()];
  const length = minutes === undefined ? undefined : durationWord(minutes);
  if (watched) return [length, words["state.watched"]()];
  return [length];
}

interface EpisodeCardProps {
  episode: ServerEpisode;
  // From the episode's own details, once asked for.
  minutes: number | undefined;
  // A sample build's own episode: its still, description, place, and that it plays.
  sample?: { title: DisplayTitle; at: EpisodeAt };
}

// One of a season's episodes, five across under a show's card.
export function EpisodeCard({ episode, minutes, sample }: EpisodeCardProps) {
  if (sample) return <PlayableCard episode={episode} minutes={minutes} sample={sample} />;
  const name = episodeTitle(episode);
  const label = episodeLabel(episode);
  const facts = cardFacts({ ready: episode.ready, minutes, watched: false });
  const meta = dotted([label, ...facts]);
  // A server's episode plays from its card once ready; it has no still, place or menu yet.
  if (!episode.ready) {
    return (
      <li className="episode-card">
        <div className="episode-card__picture">
          <span className="episode-card__still" aria-hidden="true" />
        </div>
        <p className="episode-card__meta">{meta}</p>
        <h3 className="episode-card__name">{name}</h3>
      </li>
    );
  }
  return (
    <li className="episode-card">
      <div className="episode-card__picture">
        <span className="episode-card__still" aria-hidden="true" />
      </div>
      <p className="episode-card__meta" aria-hidden="true">{meta}</p>
      <h3 className="episode-card__name">
        <Link className="episode-card__play" to={episodeWatchAddress(episode)} data-focus-key={`episode/${episode.id}`}>
          <span className="visually-hidden">{[label, name, ...facts].filter(Boolean).join(", ")}</span>
          <span aria-hidden="true">{name}</span>
        </Link>
      </h3>
    </li>
  );
}

function PlayableCard({ episode, minutes, sample }: EpisodeCardProps & { sample: { title: DisplayTitle; at: EpisodeAt } }) {
  const viewer = useViewer();
  const { title, at } = sample;
  const key = episodeKey(title, at.season, at.episode);
  const watched = viewer.isWatched(key, at.episode.watched);
  const place = viewer.hasPlace(key, Boolean(at.episode.place)) ? at.episode.place : undefined;
  const name = episodeTitle(episode);
  const label = episodeLabel(episode);
  const facts = cardFacts({ ready: episode.ready, minutes, watched, place });
  const meta = dotted([label, ...facts]);
  const status = facts.filter(Boolean).join(", ");
  const said = place && !watched ? words["state.youStoppedHere"]({ timeLeft: status }) : status;
  const to = {
    pathname: `/watch/${title.id}`,
    search: `?${new URLSearchParams({ season: String(at.season.number ?? "specials"), episode: String(at.episode.number) })}`,
  };

  return (
    <li className="episode-card">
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
        <div className="episode-card__picture">
          <span className="episode-card__still" aria-hidden="true">
            {at.episode.still && <img src={at.episode.still} alt="" width={1280} height={720} loading="lazy" decoding="async" />}
          </span>
          {place && !watched && (
            <progress
              className="place__bar episode-card__place"
              max={place.durationMinutes}
              value={place.durationMinutes - place.leftMinutes}
              aria-label={words["a11y.progress"]({ title: name, timeLeft: timeLeft(place) })}
              aria-valuetext={timeLeft(place)}
            />
          )}
          {watched && <progress className="place__bar episode-card__place" max={1} value={1} aria-hidden="true" />}
        </div>
        <p className="episode-card__meta" aria-hidden="true">{meta}</p>
        <div className="episode-card__head">
          <h3 className="episode-card__name">
            <Link className="episode-card__play" to={to}>
              {/* Read as one sentence, "Episode 4, Storm Signal, 38 min left, you stopped here", from the card's own words. */}
              <span className="visually-hidden">{[label, name, said].filter(Boolean).join(", ")}</span>
              <span aria-hidden="true">{name}</span>
            </Link>
          </h3>
          <button
            className="icon-button episode-card__more"
            type="button"
            aria-label={words["action.moreForEpisode"]({ episode: name })}
            data-menu-open
          >
            <Icon name="more" />
          </button>
        </div>
        {at.episode.note && <p className="episode-card__about">{at.episode.note}</p>}
      </TitleMenu>
    </li>
  );
}
