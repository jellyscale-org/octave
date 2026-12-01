import { Link } from "react-router";
import { words } from "../words.ts";
import type { EngineFacts, Tracks } from "./engine.ts";
import { HowItPlays } from "./HowItPlays.tsx";
import { IconButton } from "./IconButton.tsx";
import { Timeline } from "./Timeline.tsx";
import { TracksMenu } from "./TracksMenu.tsx";
import type { Controls } from "./useControls.ts";
import type { VideoState } from "./useVideoState.ts";

export type PlayerMenu = "tracks" | "info" | undefined;

export interface BandProps {
  title: string;
  back: { to: string; word: string };
  state: VideoState;
  controls: Controls;
  tracks: Tracks;
  facts: () => EngineFacts;
  asItIs: boolean;
  buffering: boolean;
  menu: PlayerMenu;
  onMenu: (menu: PlayerMenu) => void;
  onSubtitles: (id: string | undefined) => void;
  onAudio: (id: string) => void;
}

function MenuButton({ word, menu, open, onMenu }: { word: string; menu: PlayerMenu; open: PlayerMenu; onMenu: (menu: PlayerMenu) => void }) {
  return (
    <button
      className="button button--quiet player-band__labelled"
      type="button"
      aria-expanded={open === menu}
      onClick={() => onMenu(open === menu ? undefined : menu)}
    >
      {word}
    </button>
  );
}

// The band, in the design's tab order: Back, the timeline, the transport, sound, the labelled buttons, then the window.
export function Band(props: BandProps) {
  const { state, controls, menu, onMenu } = props;
  const close = () => onMenu(undefined);
  return (
    <div className="player-band">
      <div className="player-band__top">
        <Link className="button button--quiet" to={props.back.to}>{props.back.word}</Link>
        <h1 className="player-band__title" tabIndex={-1}>{props.title}</h1>
        {props.buffering && <p className="player-band__status" role="status">{words["state.buffering"]()}</p>}
      </div>
      <Timeline time={state.time} duration={state.duration} buffered={state.buffered} onSeek={controls.seek} />
      <div className="player-band__controls">
        <IconButton icon={`skip-back-${controls.skipSeconds}`} label={words["action.skipBack"]({ count: controls.skipSeconds })} onPress={() => controls.skip(-1)} />
        <IconButton icon={state.paused ? "play" : "pause"} label={state.paused ? words["action.play"]() : words["action.pause"]()} onPress={controls.playPause} />
        <IconButton icon={`skip-forward-${controls.skipSeconds}`} label={words["action.skipForward"]({ count: controls.skipSeconds })} onPress={() => controls.skip(1)} />
        <IconButton icon={state.muted ? "muted" : "volume"} label={state.muted ? words["action.unmute"]() : words["action.mute"]()} onPress={controls.toggleMute} />
        <input
          className="player-band__volume"
          type="range"
          min={0}
          max={1}
          step={0.1}
          value={state.muted ? 0 : state.volume}
          aria-label={words["player.volume"]()}
          data-own-arrows=""
          onChange={(event) => controls.setVolume(Number(event.target.value))}
        />
        <div className="player-band__menus">
          <MenuButton word={words["action.subtitlesAndAudio"]()} menu="tracks" open={menu} onMenu={onMenu} />
          {menu === "tracks" && <TracksMenu tracks={props.tracks} onSubtitles={props.onSubtitles} onAudio={props.onAudio} onClose={close} />}
          <MenuButton word={words["action.howItPlays"]()} menu="info" open={menu} onMenu={onMenu} />
          {menu === "info" && <HowItPlays state={state} facts={props.facts()} tracks={props.tracks} asItIs={props.asItIs} onClose={close} />}
        </div>
        {controls.hasPictureInPicture && (
          <IconButton icon="picture-in-picture" label={words["action.pictureInPicture"]()} pressed={controls.pictureInPicture} onPress={controls.togglePictureInPicture} />
        )}
        <IconButton
          icon={controls.fullScreen ? "exit-full-screen" : "full-screen"}
          label={controls.fullScreen ? words["action.exitFullScreen"]() : words["action.fullScreen"]()}
          onPress={controls.toggleFullScreen}
        />
      </div>
    </div>
  );
}
