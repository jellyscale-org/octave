import { words } from "../words.ts";
import type { EngineFacts, Tracks } from "./engine.ts";
import { Popover } from "./Popover.tsx";
import type { VideoState } from "./useVideoState.ts";

const number = new Intl.NumberFormat(undefined, { maximumFractionDigits: 3 });
const megabits = new Intl.NumberFormat(undefined, { maximumFractionDigits: 1 });

function picture(state: VideoState, asItIs: boolean): string | undefined {
  if (!state.width || !state.height) return undefined;
  const resolution = `${state.width} × ${state.height}`;
  return asItIs ? words["info.asItIs"]({ resolution }) : resolution;
}

function chosenLabel(options: Tracks["audio"], id: string | undefined): string | undefined {
  return options.find((option) => option.id === id)?.label;
}

// Any fact the player did not report says Unknown. HDR is left out: no display report is read yet.
// The title shows whole here, where the band stops it at one line.
export function HowItPlays({ title, episode, state, facts, tracks, asItIs, onClose }: {
  title: string;
  episode: string | undefined;
  state: VideoState;
  facts: EngineFacts;
  tracks: Tracks;
  asItIs: boolean;
  onClose: () => void;
}) {
  const unknown = words["info.unknown"]();
  const subtitles = tracks.subtitleId === undefined ? words["tracks.off"]() : chosenLabel(tracks.subtitles, tracks.subtitleId);
  const rows: [string, string | undefined][] = [
    [words["info.picture"](), picture(state, asItIs)],
    [words["heading.audio"](), chosenLabel(tracks.audio, tracks.audioId)],
    [words["heading.subtitles"](), subtitles],
    [words["info.frameRate"](), facts.frameRate ? words["info.frameRateValue"]({ rate: number.format(facts.frameRate) }) : undefined],
    [words["info.connection"](), facts.bitsPerSecond ? words["info.connectionValue"]({ rate: megabits.format(facts.bitsPerSecond / 1e6) }) : undefined],
  ];
  return (
    <Popover name="info" label={words["heading.howItPlays"]()} onClose={onClose}>
      <h2 className="player-panel__heading">{words["heading.howItPlays"]()}</h2>
      <p className="player-panel__title">{title}</p>
      {episode && <p className="player-panel__note">{episode}</p>}
      <p className="player-panel__how">{asItIs ? words["player.playingAsItIs"]() : words["player.convertedFor"]({ what: unknown })}</p>
      <dl className="player-facts">
        {rows.map(([name, value]) => (
          <div key={name} className="player-facts__row">
            <dt>{name}</dt>
            <dd>{value ?? unknown}</dd>
          </div>
        ))}
      </dl>
    </Popover>
  );
}
