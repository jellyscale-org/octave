import type { CSSProperties, Ref } from "react";
import type { How } from "../contract/models.ts";
import { endsAt, useMinuteClock } from "../components/useClock.ts";
import { words } from "../words.ts";
import type { EngineFacts, Tracks } from "./engine.ts";
import { HowItPlays } from "./HowItPlays.tsx";
import { IconButton, IconLink } from "./IconButton.tsx";
import { Timeline } from "./Timeline.tsx";
import { TracksMenu } from "./TracksMenu.tsx";
import type { Controls } from "./useControls.ts";
import type { VideoState } from "./useVideoState.ts";

export type PlayerMenu = "tracks" | "info" | undefined;

export interface BandProps {
  title: string;
  episode: string | undefined;
  back: { to: string; word: string };
  state: VideoState;
  controls: Controls;
  tracks: Tracks;
  facts: () => EngineFacts;
  asItIs: boolean;
  how: How | undefined;
  buffering: boolean;
  menu: PlayerMenu;
  onMenu: (menu: PlayerMenu) => void;
  onSubtitles: (id: string | undefined) => void;
  onAudio: (id: string) => void;
  // Where the keyboard goes when the offer to play the next episode closes.
  pause: Ref<HTMLButtonElement>;
}

// Now plus the time left, worked out again each minute and whenever the place moves, so a paused film's end moves on.
// It shows only once the film has told the player how long it runs.
function useEndsAt(duration: number, time: number): string | undefined {
  useMinuteClock();
  if (duration <= 0) return undefined;
  return endsAt(Date.now(), Math.max(0, duration - time) / 60);
}

function MenuButton({ word, menu, open, onMenu }: { word: string; menu: PlayerMenu; open: PlayerMenu; onMenu: (menu: PlayerMenu) => void }) {
  return (
    <button
      className="player-band__labeled"
      type="button"
      aria-expanded={open === menu}
      onClick={() => onMenu(open === menu ? undefined : menu)}
    >
      {word}
    </button>
  );
}

// The band, in the design's tab order: Back, the timeline, the transport, sound, the labeled buttons, then the window.
export function Band(props: BandProps) {
  const { state, controls, menu, onMenu } = props;
  const close = () => onMenu(undefined);
  const ends = useEndsAt(state.duration, state.time);
  return (
    <div className="player-band">
      <div className="player-band__top">
        <IconLink icon="back" label={props.back.word} to={props.back.to} />
        <div className="player-band__names">
          <h1 className="player-band__title" tabIndex={-1}>{props.title}</h1>
          {props.episode && <p className="player-band__episode">{props.episode}</p>}
        </div>
        {props.buffering && <p className="player-band__status" role="status">{words["state.buffering"]()}</p>}
      </div>
      <Timeline time={state.time} duration={state.duration} buffered={state.buffered} endsAt={ends} onSeek={controls.seek} />
      <div className="player-band__controls">
        <div className="player-band__transport">
          <IconButton icon={`skip-back-${controls.skipSeconds}`} label={words["action.skipBack"]({ count: controls.skipSeconds })} onPress={() => controls.skip(-1)} />
          <IconButton
            icon={state.paused ? "play" : "pause"}
            label={state.paused ? words["action.play"]() : words["action.pause"]()}
            onPress={controls.playPause}
            large
            ref={props.pause}
          />
          <IconButton icon={`skip-forward-${controls.skipSeconds}`} label={words["action.skipForward"]({ count: controls.skipSeconds })} onPress={() => controls.skip(1)} />
        </div>
        <div className="player-band__sound">
          <IconButton icon={state.muted ? "muted" : "volume"} label={state.muted ? words["action.unmute"]() : words["action.mute"]()} onPress={controls.toggleMute} />
          <input
            className="player-band__volume"
            type="range"
            min={0}
            max={1}
            step={0.1}
            value={state.muted ? 0 : state.volume}
            style={{ "--volume": `${(state.muted ? 0 : state.volume) * 100}%` } as CSSProperties}
            aria-label={words["player.volume"]()}
            data-own-arrows=""
            onChange={(event) => controls.setVolume(Number(event.target.value))}
          />
        </div>
        <div className="player-band__menus">
          <MenuButton word={words["action.subtitlesAndAudio"]()} menu="tracks" open={menu} onMenu={onMenu} />
          {menu === "tracks" && <TracksMenu tracks={props.tracks} onSubtitles={props.onSubtitles} onAudio={props.onAudio} onClose={close} />}
          <MenuButton word={words["action.howItPlays"]()} menu="info" open={menu} onMenu={onMenu} />
          {menu === "info" && (
            <HowItPlays
              title={props.title}
              episode={props.episode}
              state={state}
              facts={props.facts()}
              tracks={props.tracks}
              asItIs={props.asItIs}
              how={props.how}
              onClose={close}
            />
          )}
        </div>
        <div className="player-band__window">
          {controls.hasPictureInPicture && (
            <IconButton
              icon="picture-in-picture"
              label={words["action.pictureInPicture"]()}
              pressed={controls.pictureInPicture}
              onPress={controls.togglePictureInPicture}
            />
          )}
          <IconButton
            icon={controls.fullScreen ? "exit-full-screen" : "full-screen"}
            label={controls.fullScreen ? words["action.exitFullScreen"]() : words["action.fullScreen"]()}
            onPress={controls.toggleFullScreen}
          />
        </div>
      </div>
    </div>
  );
}
