import { useState, type ReactNode } from "react";
import type { DisplayTitle } from "../data/display.ts";
import { words } from "../words.ts";
import { ChoiceMenu } from "./ChoiceMenu.tsx";
import { Icon } from "./Icons.tsx";
import { endsAt, useMinuteClock } from "./useClock.ts";

interface BeforeYouPlayProps {
  title: DisplayTitle;
  // Minutes from the viewer's place, or the whole film when there is none.
  minutesLeft: number;
  fromPlace: boolean;
}

function unique(values: readonly string[]): string[] {
  return values.filter((value, index) => values.indexOf(value) === index);
}

function Fact({ name, children }: { name: string; children: ReactNode }) {
  return (
    <div className="facts__item">
      <dt className="facts__name">{name}</dt>
      <dd className="facts__value">{children}</dd>
    </div>
  );
}

interface TrackProps {
  name: string;
  tracks: readonly string[];
  chosen: string;
  onPick: (track: string) => void;
}

// Only the tracks in the file: one shows as words, more than one as a menu.
function Track({ name, tracks, chosen, onPick }: TrackProps) {
  if (tracks.length < 2) return <>{chosen}</>;
  return (
    <ChoiceMenu
      name={name}
      buttonName={`${name}, ${chosen}`}
      className="button button--quiet facts__menu"
      button={<><span>{chosen}</span><Icon name="down" /></>}
      choices={tracks.map((track) => ({ id: track, label: track, selected: track === chosen }))}
      onPick={onPick}
    />
  );
}

// The facts a viewer checks before starting, each once, between two subtle lines.
export function BeforeYouPlay({ title, minutesLeft, fromPlace }: BeforeYouPlayProps) {
  const now = useMinuteClock();
  const off = words["tracks.off"]();
  const audioTracks = unique([...(title.audio ? [title.audio] : []), ...(title.audioTracks ?? [])]);
  const subtitleTracks = unique([...(title.subtitles ? [title.subtitles] : []), ...(title.subtitleTracks ?? [])]);
  // A file's tracks come together: with no audio track known, neither fact is served.
  const tracksServed = audioTracks.length > 0;
  const [audio, setAudio] = useState(audioTracks[0] ?? "");
  const [subtitles, setSubtitles] = useState(title.subtitles ?? off);
  const time = endsAt(now, minutesLeft);

  return (
    <section className="facts" aria-labelledby="before-you-play">
      <h2 className="visually-hidden" id="before-you-play">{words["heading.beforeYouPlay"]()}</h2>
      <dl className="facts__list">
        <Fact name={words["details.endsAt"]()}>
          {fromPlace ? words["details.fromYourPlace"]({ time }) : words["details.ifYouStartNow"]({ time })}
        </Fact>
        {tracksServed && (
          <Fact name={words["heading.audio"]()}>
            <Track name={words["heading.audio"]()} tracks={audioTracks} chosen={audio} onPick={setAudio} />
          </Fact>
        )}
        {tracksServed && (
          <Fact name={words["heading.subtitles"]()}>
            {subtitleTracks.length === 0
              ? words["details.noSubtitlesInFile"]()
              : <Track name={words["heading.subtitles"]()} tracks={[off, ...subtitleTracks]} chosen={subtitles} onPick={setSubtitles} />}
          </Fact>
        )}
        {title.originalTitle && <Fact name={words["heading.originalTitle"]()}>{title.originalTitle}</Fact>}
      </dl>
    </section>
  );
}
