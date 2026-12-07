import { useEffect, useState, type ReactNode } from "react";
import type { NamedTrack } from "../data/titleDetails.ts";
import { words } from "../words.ts";
import { ChoiceMenu, type Choice, type ChoiceGroup } from "./ChoiceMenu.tsx";
import { Icon } from "./Icons.tsx";
import { usePatience } from "./usePatience.ts";

export const subtitlesOff = "off";

// The track that will play: the one chosen, else the file's default, else the first.
export function chosenTrack(tracks: readonly NamedTrack[], chosen: string | undefined): NamedTrack | undefined {
  return tracks.find((named) => named.track.id === chosen) ?? tracks.find((named) => named.track.default) ?? tracks[0];
}

// Subtitles are off unless chosen, or the file turns one on.
export function chosenSubtitle(tracks: readonly NamedTrack[], chosen: string | undefined): string {
  if (chosen === subtitlesOff) return subtitlesOff;
  return (tracks.find((named) => named.track.id === chosen) ?? tracks.find((named) => named.track.default))?.track.id ?? subtitlesOff;
}

// Whether the display shows HDR: only then is a version named by it.
export function useDisplayShowsHdr(): boolean {
  const query = "(dynamic-range: high)";
  const [shows, setShows] = useState(() => window.matchMedia(query).matches);
  useEffect(() => {
    const media = window.matchMedia(query);
    const update = () => setShows(media.matches);
    media.addEventListener("change", update);
    return () => media.removeEventListener("change", update);
  }, []);
  return shows;
}

export interface ChoiceRowProps {
  label: string;
  value: string;
  choices: readonly Choice[];
  onPick: (id: string) => void;
}

// A choice row names what it chooses and what will play; with nothing else to choose it is only words.
export function ChoiceRow({ label, value, choices, onPick }: ChoiceRowProps) {
  if (choices.length < 2) {
    return (
      <li className="choice choice--fixed">
        <span className="choice__label">{label}</span>
        <span className="choice__value">{value}</span>
      </li>
    );
  }
  return (
    <li>
      <ChoiceMenu
        name={label}
        className="choice"
        closesOnTab
        button={(
          <>
            <span className="choice__label">{label}</span>{" "}
            <span className="choice__value">{value}</span>
            <Icon name="down" />
          </>
        )}
        choices={choices}
        onPick={onPick}
      />
    </li>
  );
}

interface TrackRowsProps {
  audio: readonly NamedTrack[];
  subtitles: readonly NamedTrack[];
  chosenAudio: string | undefined;
  chosenSubtitles: string | undefined;
  onAudio: (id: string) => void;
  onSubtitles: (id: string) => void;
  // How each choice is drawn: a row in the play group, or a quiet button on a title's card.
  Row?: (props: ChoiceRowProps) => ReactNode;
}

// Audio and Subtitles, as the version that will play has them.
export function TrackRows({ audio, subtitles, chosenAudio, chosenSubtitles, onAudio, onSubtitles, Row = ChoiceRow }: TrackRowsProps) {
  const playingAudio = chosenTrack(audio, chosenAudio);
  const subtitle = chosenSubtitle(subtitles, chosenSubtitles);
  const off = words["tracks.off"]();
  const subtitleName = subtitles.find((named) => named.track.id === subtitle)?.name ?? off;
  return (
    <>
      {playingAudio && (
        <Row
          label={words["heading.audio"]()}
          value={playingAudio.name}
          choices={audio.map((named) => ({ id: named.track.id, label: named.name, selected: named === playingAudio }))}
          onPick={onAudio}
        />
      )}
      {audio.length > 0 && (
        <Row
          label={words["heading.subtitles"]()}
          value={subtitles.length === 0 ? words["details.noSubtitlesInFile"]() : subtitleName}
          choices={subtitles.length === 0 ? [] : [
            { id: subtitlesOff, label: off, selected: subtitle === subtitlesOff },
            ...subtitles.map((named) => ({ id: named.track.id, label: named.name, selected: named.track.id === subtitle })),
          ]}
          onPick={onSubtitles}
        />
      )}
    </>
  );
}

// The compact stage's groups: Audio, Subtitles and, where there is more than one ready version, Version, each with
// the choice in use checked.
export function trackGroups(
  audio: readonly NamedTrack[],
  subtitles: readonly NamedTrack[],
  chosenAudio: string | undefined,
  chosenSubtitles: string | undefined,
  onAudio: (id: string) => void,
  onSubtitles: (id: string) => void,
): ChoiceGroup[] {
  const playingAudio = chosenTrack(audio, chosenAudio);
  const subtitle = chosenSubtitle(subtitles, chosenSubtitles);
  const groups: ChoiceGroup[] = [];
  if (playingAudio) {
    groups.push({
      name: words["heading.audio"](),
      onPick: onAudio,
      choices: audio.map((named) => ({ id: named.track.id, label: named.name, selected: named === playingAudio })),
    });
  }
  if (playingAudio || subtitles.length > 0) {
    groups.push({
      name: words["heading.subtitles"](),
      onPick: onSubtitles,
      choices: subtitles.length === 0
        ? [{ id: "none", label: words["details.noSubtitlesInFile"](), selected: true, disabled: true }]
        : [
            { id: subtitlesOff, label: words["tracks.off"](), selected: subtitle === subtitlesOff },
            ...subtitles.map((named) => ({ id: named.track.id, label: named.name, selected: named.track.id === subtitle })),
          ],
    });
  }
  return groups;
}

// The compact stage's one choice: Subtitles and audio opens every group in one menu.
export function SubtitlesAndAudio({ groups }: { groups: readonly ChoiceGroup[] }) {
  return (
    <ChoiceMenu
      name={words["heading.subtitlesAndAudio"]()}
      className="card-choice"
      closesOnTab
      button={<><Icon name="subtitles-and-audio" /><span>{words["action.subtitlesAndAudio"]()}</span></>}
      groups={groups}
    />
  );
}

// The room Audio and Subtitles take while the episode's own answer is on its way, so nothing below moves when it
// comes. After a moment each shows its name, and its value's place as a placeholder that never shimmers.
export function TrackRowsWaiting() {
  const shown = usePatience();
  return [words["heading.audio"](), words["heading.subtitles"]()].map((label) => (
    <li className="choice choice--fixed choice--waiting" key={label} aria-hidden="true" data-placeholders={shown ? "" : undefined}>
      <span className="choice__label">{label}</span>
      <span className="choice__value"><span className="choice__placeholder" /></span>
    </li>
  ));
}

interface PlayGroupProps {
  // The primary action, or the words that take its place.
  action?: ReactNode;
  // When it ends, under the choices.
  time?: ReactNode;
  children?: ReactNode;
}

// Play, the choices and when it ends, together on the raised tone: a change shows where it is made.
export function PlayGroup({ action, time, children }: PlayGroupProps) {
  if (!action && !time && !children) return null;
  return (
    <div className="play-group">
      {action}
      {children && <ul className="choices">{children}</ul>}
      {time && <div className="play-group__time">{time}</div>}
    </div>
  );
}
