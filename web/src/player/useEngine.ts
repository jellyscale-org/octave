import { useCallback, useEffect, useRef, useState } from "react";
import { noTracks, startEngine, type Engine, type EngineFacts, type PlayerSource, type Tracks } from "./engine.ts";
import { guardNavigation, mediaScope } from "./linkGuard.ts";

export interface EngineHandle {
  readonly tracks: Tracks;
  readonly failed: boolean;
  fail(): void;
  retry(): void;
  chooseAudio(id: string): void;
  chooseSubtitles(id: string | undefined): void;
  facts(): EngineFacts;
}

// Starts the engine for the source, holds the navigation guard while it runs, and starts again on retry.
// Given a place to start at, it waits there, paused.
export function useEngine(video: HTMLVideoElement | null, source: PlayerSource, startAt?: number): EngineHandle {
  const [tracks, setTracks] = useState(noTracks);
  const [failed, setFailed] = useState(false);
  const [attempt, setAttempt] = useState(0);
  const engine = useRef<Engine | undefined>(undefined);
  const startup = useRef<AbortController | undefined>(undefined);
  const resumeAt = useRef(startAt ?? 0);
  const waitPaused = useRef(startAt !== undefined);

  useEffect(() => {
    if (!video) return;
    let cancelled = false;
    const controller = new AbortController();
    startup.current = controller;
    const scope = mediaScope(source.link);
    const unguard = scope ? guardNavigation(scope) : () => undefined;
    const listener = {
      tracks: (next: Tracks) => {
        if (!cancelled) setTracks(next);
      },
      failed: () => {
        if (cancelled) return;
        controller.abort();
        video.pause();
        setFailed(true);
      },
    };
    startEngine(video, source, resumeAt.current, listener, controller.signal).then(
      (started) => {
        if (cancelled || controller.signal.aborted) return started.destroy();
        engine.current = started;
        if (waitPaused.current) return;
        video.play().catch(() => undefined);
      },
      () => {
        listener.failed();
      },
    );
    return () => {
      cancelled = true;
      controller.abort();
      if (startup.current === controller) startup.current = undefined;
      engine.current?.destroy();
      engine.current = undefined;
      unguard();
    };
  }, [video, source, attempt]);

  const fail = useCallback(() => {
    startup.current?.abort();
    video?.pause();
    setFailed(true);
  }, [video]);

  const retry = useCallback(() => {
    resumeAt.current = video?.currentTime ?? 0;
    waitPaused.current = false;
    setTracks(noTracks);
    setFailed(false);
    setAttempt((count) => count + 1);
  }, [video]);

  return {
    tracks,
    failed,
    fail,
    retry,
    chooseAudio: (id) => engine.current?.chooseAudio(id),
    chooseSubtitles: (id) => engine.current?.chooseSubtitles(id),
    facts: () => engine.current?.facts() ?? {},
  };
}
