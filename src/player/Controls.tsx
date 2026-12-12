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

export interface ControlsProps {
  title: string;
  episode: string | undefined;
  back: { to: string; word: string; name?: string };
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
  // Measured, so the picture's subtitles and the transport keep clear of the panel.
  panel: Ref<HTMLDivElement>;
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

// The web player's controls: one panel at the foot, bare icons elsewhere, all shown and hidden together.
export function PlayerControls(props: ControlsProps) {
  const { state, controls, menu, onMenu } = props;
  const close = () => onMenu(undefined);
  const ends = useEndsAt(state.duration, state.time);
  const menuButton = (name: PlayerMenu, icon: string, label: string) => (
    <IconButton
      icon={icon}
      label={label}
      menu
      expanded={menu === name}
      onPress={() => onMenu(menu === name ? undefined : name)}
    />
  );

  return (
    <>
      <div className="player-top">
        <div className="player-top__group">
          <IconLink icon="back" label={props.back.name ?? props.back.word} caption={words["action.back"]()} to={props.back.to} />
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
        <div className="player-top__group player-top__sound">
          <input
            className="player-volume"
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
          <IconButton
            icon={state.muted ? "muted" : "volume"}
            label={state.muted ? words["action.unmute"]() : words["action.mute"]()}
            onPress={controls.toggleMute}
          />
        </div>
      </div>
      <div className="player-transport">
        <IconButton
          icon={`skip-back-${controls.skipSeconds}`}
          label={words["action.skipBack"]({ count: controls.skipSeconds })}
          size="skip"
          onPress={() => controls.skip(-1)}
        />
        <IconButton
          icon={state.paused ? "play" : "pause"}
          label={state.paused ? words["action.play"]() : words["action.pause"]()}
          size="large"
          onPress={controls.playPause}
          ref={props.pause}
        />
        <IconButton
          icon={`skip-forward-${controls.skipSeconds}`}
          label={words["action.skipForward"]({ count: controls.skipSeconds })}
          size="skip"
          onPress={() => controls.skip(1)}
        />
      </div>
      <div className="player-panel" ref={props.panel}>
        <div className="player-panel__head">
          <div className="player-panel__names">
            <h1 className="player-panel__title" tabIndex={-1}>{props.title}</h1>
            {props.episode && <p className="player-panel__episode">{props.episode}</p>}
            {props.buffering ? (
              <p className="player-panel__ends" role="status">{words["state.buffering"]()}</p>
            ) : (
              ends && <p className="player-panel__ends">{words["player.endsAt"]({ time: ends })}</p>
            )}
          </div>
          <div className="player-panel__menus">
            {menuButton("tracks", "subtitles-and-audio", words["action.subtitlesAndAudio"]())}
            {menu === "tracks" && <TracksMenu tracks={props.tracks} onSubtitles={props.onSubtitles} onAudio={props.onAudio} onClose={close} />}
            {menuButton("info", "info", words["action.howItPlays"]())}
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
        </div>
        <div className="player-panel__time">
          <Timeline time={state.time} duration={state.duration} buffered={state.buffered} onSeek={controls.seek} />
        </div>
      </div>
    </>
  );
}
