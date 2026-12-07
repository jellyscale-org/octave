import { useEffect, useRef, useState } from "react";
import { useViewer } from "../data/viewer.tsx";
import { beforeAsk, forgetPlayerStart, notePlayerTime } from "../data/who.ts";
import { Band, type PlayerMenu } from "./Band.tsx";
import { CantPlay } from "./CantPlay.tsx";
import type { PlayerSource } from "./engine.ts";
import { filmTime } from "./filmClock.ts";
import { actionFor, type PlayerAction } from "./keys.ts";
import { ShortcutList } from "./ShortcutList.tsx";
import { useBand } from "./useBand.ts";
import { useControls, type Controls } from "./useControls.ts";
import { useEngine, type EngineHandle, type ErrorTaker } from "./useEngine.ts";
import { useVideoState } from "./useVideoState.ts";
import { useWatchdog } from "./useWatchdog.ts";

export interface PlayerProps {
  title: string;
  episode: string | undefined;
  kind: string;
  back: { to: string; word: string };
  source: PlayerSource;
  // Told of the <video> once it is there, for a caller that reports on it.
  onVideo?: (video: HTMLVideoElement | null) => void;
  // Takes a media error first; see useEngine.
  takeError?: ErrorTaker;
  // Try again, when the caller starts the source again itself.
  onRetry?: () => void;
}

function toggleSubtitles(engine: EngineHandle, lastChosen: string | undefined) {
  if (engine.tracks.subtitleId !== undefined) return engine.chooseSubtitles(undefined);
  engine.chooseSubtitles(lastChosen ?? engine.tracks.subtitles[0]?.id);
}

function perform(action: PlayerAction, controls: Controls) {
  const actions: Partial<Record<PlayerAction, () => void>> = {
    playPause: controls.playPause,
    back: () => controls.skip(-1),
    forward: () => controls.skip(1),
    volumeUp: () => controls.stepVolume(1),
    volumeDown: () => controls.stepVolume(-1),
    mute: controls.toggleMute,
    fullScreen: controls.toggleFullScreen,
  };
  actions[action]?.();
}

// A browser's own duration can be wrong for a file whose clock starts after 0, so the server's length is taken first.
// Without it, a stream runs from where it starts in the film to the film's end.
function filmLength(browserSeconds: number, source: PlayerSource): number {
  if (source.lengthMs !== undefined && source.lengthMs > 0) return source.lengthMs / 1000;
  if (browserSeconds <= 0) return 0;
  return browserSeconds + (source.streamStart ?? 0);
}

// Subtitles and the menus keep clear of the band, whose height changes as it wraps.
function useBandSize(band: HTMLElement | null, container: HTMLElement | null) {
  useEffect(() => {
    if (!band || !container) return;
    const observer = new ResizeObserver(() => container.style.setProperty("--band-block-size", `${band.offsetHeight}px`));
    observer.observe(band);
    return () => observer.disconnect();
  }, [band, container]);
}

export function Player({ title, episode, kind, back, source, onVideo, takeError, onRetry }: PlayerProps) {
  const [video, setVideo] = useState<HTMLVideoElement | null>(null);
  const [container, setContainer] = useState<HTMLDivElement | null>(null);
  const [bandBox, setBandBox] = useState<HTMLDivElement | null>(null);
  const [menu, setMenu] = useState<PlayerMenu>(undefined);
  const [shortcuts, setShortcuts] = useState(false);
  const [bandHeld, setBandHeld] = useState(false);
  const lastSubtitle = useRef<string | undefined>(undefined);
  // On touch a tap shows or hides the band; with a mouse a click plays or pauses.
  const pointer = useRef("mouse");
  const { singleKeys, skipStep } = useViewer().preferences;

  const shown = useVideoState(video);
  const state = { ...shown, duration: filmLength(shown.duration, source) };
  const controls = useControls(video, container, skipStep, state.duration);
  const engine = useEngine(video, source, takeError);
  const buffering = useWatchdog(engine.failed ? null : video, engine.fail);
  const band = useBand(state.paused || menu !== undefined || bandHeld);
  useBandSize(bandBox, container);

  const chooseSubtitles = (id: string | undefined) => {
    if (id !== undefined) lastSubtitle.current = id;
    engine.chooseSubtitles(id);
  };

  useEffect(() => onVideo?.(video), [video, onVideo]);

  // The question is coming back: pause first, as any pause does, and keep the place for this person.
  useEffect(() => {
    if (!video) return;
    const stopAsking = beforeAsk(() => {
      video.pause();
      notePlayerTime(filmTime(video));
    });
    video.addEventListener("play", forgetPlayerStart);
    return () => {
      stopAsking();
      video.removeEventListener("play", forgetPlayerStart);
    };
  }, [video]);

  useEffect(() => {
    const onKey = (event: KeyboardEvent) => {
      if (shortcuts || engine.failed) return;
      const action = actionFor(event, singleKeys);
      if (!action) return;
      event.preventDefault();
      band.show();
      if (action === "hideBand") return band.hide();
      if (action === "shortcuts") return setShortcuts(true);
      if (action === "subtitles") return toggleSubtitles(engine, lastSubtitle.current);
      perform(action, controls);
    };
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, [shortcuts, singleKeys, engine, band, controls]);

  return (
    <div
      ref={setContainer}
      className="player"
      data-band={band.shown ? "shown" : "hidden"}
      onPointerMove={(event) => {
        if (event.pointerType !== "touch") band.show();
      }}
    >
      <video
        ref={setVideo}
        className="player__picture"
        hidden={engine.failed}
        playsInline
        disableRemotePlayback
        controlsList="nodownload noremoteplayback"
        onContextMenu={(event) => event.preventDefault()}
        onPointerDown={(event) => {
          pointer.current = event.pointerType;
        }}
        onClick={() => {
          if (pointer.current !== "touch") return controls.playPause();
          if (band.shown) band.hide();
          else band.show();
        }}
        onDoubleClick={() => {
          if (pointer.current !== "touch") controls.toggleFullScreen();
        }}
      />
      {engine.failed && <CantPlay kind={kind} back={back} onRetry={onRetry ?? engine.retry} />}
      {!engine.failed && (
        <div
          ref={setBandBox}
          className="player__band"
          onPointerEnter={() => setBandHeld(true)}
          onPointerLeave={() => setBandHeld(false)}
          onFocus={(event) => setBandHeld(event.target.matches(":focus-visible"))}
          onBlur={() => setBandHeld(false)}
        >
          <Band
            title={title}
            episode={episode}
            back={back}
            state={state}
            controls={controls}
            tracks={engine.tracks}
            facts={engine.facts}
            asItIs={source.asItIs}
            how={source.how}
            buffering={buffering}
            menu={menu}
            onMenu={setMenu}
            onSubtitles={chooseSubtitles}
            onAudio={engine.chooseAudio}
          />
        </div>
      )}
      {shortcuts && <ShortcutList singleKeysOn={singleKeys} skipSeconds={skipStep} onClose={() => setShortcuts(false)} />}
    </div>
  );
}
