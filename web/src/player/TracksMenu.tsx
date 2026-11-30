import { words } from "../words.ts";
import type { PlayerTrack, Tracks } from "./engine.ts";
import { Popover } from "./Popover.tsx";

const off = "off";

function Choices({ name, heading, options, chosen, onChoose }: {
  name: string;
  heading: string;
  options: readonly PlayerTrack[];
  chosen: string;
  onChoose: (id: string) => void;
}) {
  return (
    <fieldset className="player-choices">
      <legend className="player-choices__heading">{heading}</legend>
      {options.map((option) => (
        <label key={option.id} className="player-choice">
          <input
            type="radio"
            name={name}
            value={option.id}
            checked={option.id === chosen}
            onChange={() => onChoose(option.id)}
          />
          <span>{option.label}</span>
        </label>
      ))}
    </fieldset>
  );
}

// Subtitles and audio: opens on the subtitle in use; a choice applies at once and never pauses the picture.
export function TracksMenu({ tracks, onSubtitles, onAudio, onClose }: {
  tracks: Tracks;
  onSubtitles: (id: string | undefined) => void;
  onAudio: (id: string) => void;
  onClose: () => void;
}) {
  const subtitles = [{ id: off, label: words["tracks.off"]() }, ...tracks.subtitles];
  return (
    <Popover label={words["heading.subtitlesAndAudio"]()} onClose={onClose} initialFocus="input[name=subtitles]:checked">
      <div className="player-tracks">
        <Choices
          name="subtitles"
          heading={words["heading.subtitles"]()}
          options={subtitles}
          chosen={tracks.subtitleId ?? off}
          onChoose={(id) => onSubtitles(id === off ? undefined : id)}
        />
        {tracks.audio.length > 0 && (
          <Choices
            name="audio"
            heading={words["heading.audio"]()}
            options={tracks.audio}
            chosen={tracks.audioId ?? ""}
            onChoose={onAudio}
          />
        )}
      </div>
      <p className="player-panel__note">{words["player.captionSettings"]()}</p>
    </Popover>
  );
}
