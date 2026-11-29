import { useState } from "react";
import type { DisplayTitle } from "../data/display.ts";
import { words } from "../words.ts";

// Native selects are the two menus on a title's page: no injected styles, no announcer.
export function TrackSelects({ title }: { title: DisplayTitle }) {
  const unknown = words["info.unknown"]();
  const off = words["tracks.off"]();
  const [audio, setAudio] = useState(title.audio ?? unknown);
  const [subtitles, setSubtitles] = useState(title.subtitles ?? off);
  const audioOptions = unique([audio, ...(title.audioTracks ?? [])]);
  const subtitleOptions = unique([off, subtitles, ...(title.subtitleTracks ?? [])]);

  return (
    <div className="tracks">
      <label className="track">
        <span className="track__name">{words["heading.audio"]()}</span>
        <select className="track__menu" value={audio} onChange={(event) => setAudio(event.target.value)}>
          {audioOptions.map((option) => <option key={option} value={option}>{option}</option>)}
        </select>
      </label>
      <label className="track">
        <span className="track__name">{words["heading.subtitles"]()}</span>
        <select className="track__menu" value={subtitles} onChange={(event) => setSubtitles(event.target.value)}>
          {subtitleOptions.map((option) => <option key={option} value={option}>{option}</option>)}
        </select>
      </label>
      <p className="tracks__summary">{words["details.languagesSummary"]({ audio, subtitles })}</p>
    </div>
  );
}

function unique(values: readonly string[]): string[] {
  return values.filter((value, index) => values.indexOf(value) === index);
}
