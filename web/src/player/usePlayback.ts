import { useEffect, useState } from "react";
import type { CannotPlay } from "../contract/models.ts";
import { endPlayback, reportPlayback, startPlayback } from "../data/playbacks.ts";
import { deviceStatement } from "./deviceStatement.ts";
import { mediaScope } from "./linkGuard.ts";
import { linkAnswers } from "./mediaFetch.ts";
import { createSession, type PlaybackServer, type PlaybackTarget, type SessionState } from "./playbackSession.ts";

// shortcut: kept for the open app only, so a reload asks the server for a failed version once more; keep it per
// device once a stored list is approved.
const failedHere: CannotPlay[] = [];

const server: PlaybackServer = {
  start: startPlayback,
  report: reportPlayback,
  end: endPlayback,
  statement: deviceStatement,
  linkAnswers: async (link) => {
    const scope = mediaScope(link);
    return scope ? linkAnswers(scope) : false;
  },
};

export interface PlaybackHandle {
  state: SessionState;
  retry: () => void;
  // Takes every media error, so the session decides what the viewer sees.
  takeError: (code: number | undefined) => boolean;
}

// Plays one title from the server for as long as the component is there, and ends its playback when it goes.
// Leaving the page ends it too; coming back to the page from the browser's history plays again, paused.
export function usePlayback(target: PlaybackTarget, video: HTMLVideoElement | null): PlaybackHandle {
  const [state, setState] = useState<SessionState>({ status: "starting" });
  const [session] = useState(() => createSession(target, server, setState, failedHere, window.location.origin));

  useEffect(() => {
    session.open();
    return () => session.close();
  }, [session]);

  useEffect(() => session.attach(video), [session, video]);

  useEffect(() => {
    const hide = () => session.close(true);
    const show = (event: PageTransitionEvent) => {
      if (event.persisted) session.retry(true);
    };
    window.addEventListener("pagehide", hide);
    window.addEventListener("pageshow", show);
    return () => {
      window.removeEventListener("pagehide", hide);
      window.removeEventListener("pageshow", show);
    };
  }, [session]);

  return {
    state,
    retry: () => session.retry(false),
    takeError: (code) => {
      void session.videoFailed(code);
      return true;
    },
  };
}
