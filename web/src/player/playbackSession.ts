import type { Action, CannotPlay, DeviceStatement, PlayRequest, Playback, PlaybackReport } from "../contract/models.ts";
import type { CatalogResult } from "../data/catalog.ts";
import type { ReportResult } from "../data/playbacks.ts";
import type { PlayerSource, PlayerStart } from "./engine.ts";

// One title played from the server: Play, reports while it plays and while paused, Play again after any end,
// and its end when the viewer leaves. The media link is secret: it goes only into the source the player plays.

export interface PlaybackServer {
  start(request: PlayRequest): Promise<CatalogResult<Playback>>;
  report(playbackId: string, report: PlaybackReport, keepalive?: boolean): Promise<ReportResult>;
  end(playbackId: string, keepalive?: boolean): Promise<void>;
  statement(cannotPlay: readonly CannotPlay[]): Promise<DeviceStatement>;
  // Whether the link still answers with its file, asked without any credential.
  linkAnswers(link: string): Promise<boolean>;
}

export type SessionState =
  | { status: "starting" }
  | { status: "playing"; source: PlayerSource }
  | { status: "refused"; reason: string; action: Action }
  | { status: "failed" };

export interface PlaybackTarget {
  titleId: string;
  versionId?: string;
  // Seconds into the film where this person was when Who's watching? came back: it waits there, paused.
  resumeAt?: number;
}

export type SessionVideo = Pick<HTMLVideoElement, "currentTime" | "paused" | "readyState" | "addEventListener" | "removeEventListener">;

export interface Session {
  open(): void;
  close(): void;
  attach(video: SessionVideo | null): () => void;
  retry(paused: boolean): void;
  videoFailed(code: number | undefined): Promise<void>;
}

// The binding gate: every 10 s playing and every 30 s paused. Playing follows the server when it asks for more often;
// paused stays well inside the server's silence.
const playingEveryMs = 10_000;
const pausedEveryMs = 30_000;
const shortestEveryMs = 1_000;
const tickMs = 1_000;
// Play again silently at most this many times before a playback is steady, then say why it ended.
const quickRestartLimit = 2;
// A playback is steady once the server takes a report this long after it started.
const steadyMs = 30_000;
const haveMetadata = 1;
const decodeError = 3;
const sourceNotSupported = 4;

export function reportEvery(paused: boolean, playback: Pick<Playback, "reportEveryMs" | "endsAfterSilenceMs">): number {
  const wanted = paused
    ? Math.min(pausedEveryMs, Math.floor(playback.endsAfterSilenceMs / 3))
    : Math.min(playingEveryMs, playback.reportEveryMs);
  return Math.max(shortestEveryMs, wanted);
}

// The link is a path on the address the app reached. One that resolves anywhere else, or outside the stream's
// folders, is never given to the player.
export function mediaLink(link: string, origin: string): string | undefined {
  let url: URL;
  try {
    url = new URL(link, origin);
  } catch {
    return undefined;
  }
  if (url.origin !== origin || !url.pathname.startsWith("/api/stream/")) return undefined;
  return url.href;
}

// <video> counts from zero, so the version's own clock is the file's start plus the element's time.
// Unverified for a file whose clock does not start at 0: jellyscale's players.md is to record how each player counts.
function startOf(playback: Playback, paused: boolean): PlayerStart {
  return { at: Math.max(0, (playback.startMs - playback.fileStartMs) / 1000), paused };
}

function sourceOf(playback: Playback, link: string, start: PlayerStart): PlayerSource {
  return { link, kind: "file", asItIs: playback.how.as === "as-it-is", subtitles: [], start };
}

export function createSession(
  target: PlaybackTarget,
  server: PlaybackServer,
  onState: (state: SessionState) => void,
  // Versions this browser failed on although it said it plays them; shared by every session.
  cannotPlay: CannotPlay[],
  origin: string,
): Session {
  let generation = 0;
  let current: Playback | undefined;
  let currentLink = "";
  let versionId = target.versionId;
  let video: SessionVideo | null = null;
  let positionMs: number | undefined;
  let ticker: ReturnType<typeof setInterval> | undefined;
  let lastReportAt = 0;
  let reporting = false;
  let playing = false;
  let startedAt = 0;
  let quickRestarts = 0;
  // After a refusal saying what the app holds is out of date, Try again lets the server choose the version.
  let outOfDate = false;

  const set = (state: SessionState) => {
    playing = state.status === "playing";
    outOfDate = state.status === "refused" && state.action === "reload";
    onState(state);
  };

  function position(): number | undefined {
    if (current && video && video.readyState >= haveMetadata) {
      positionMs = Math.round(current.fileStartMs + video.currentTime * 1000);
    }
    return positionMs;
  }

  function reportBody(paused: boolean): PlaybackReport {
    return { positionMs: Math.max(0, position() ?? 0), paused };
  }

  function stopReports() {
    clearInterval(ticker);
    ticker = undefined;
    current = undefined;
  }

  function refused(refusal: { reason: string; action: Action }) {
    if (refusal.action === "play-again" && quickRestarts < quickRestartLimit) {
      quickRestarts += 1;
      return restart(video?.paused ?? false);
    }
    // The same report may be taken later: the next tick sends it.
    if (refusal.action === "retry") return;
    stopReports();
    set({ status: "refused", reason: refusal.reason, action: refusal.action });
  }

  async function reportNow() {
    const playback = current;
    if (!playback || reporting) return;
    reporting = true;
    lastReportAt = Date.now();
    const result = await server.report(playback.id, reportBody(video?.paused ?? true));
    reporting = false;
    if (playback !== current) return;
    if (result.kind === "refused") return refused(result);
    if (result.kind === "live" && Date.now() - startedAt >= steadyMs) quickRestarts = 0;
  }

  // Checked every second against the state the player is in now, so no missed event stretches a gap.
  function tick() {
    if (!current) return;
    if (Date.now() - lastReportAt < reportEvery(video?.paused ?? true, current)) return;
    void reportNow();
  }

  function startReports() {
    clearInterval(ticker);
    lastReportAt = Date.now();
    ticker = setInterval(tick, tickMs);
  }

  async function begin(fromMs: number | undefined, paused: boolean) {
    generation += 1;
    const asked = generation;
    const device = await server.statement(cannotPlay);
    if (asked !== generation) return;
    const answer = await server.start({
      titleId: target.titleId,
      device,
      ...(versionId === undefined ? {} : { versionId }),
      ...(fromMs === undefined ? {} : { startMs: fromMs }),
    });
    if (asked !== generation) {
      if (answer.kind === "ok") void server.end(answer.value.id);
      return;
    }
    if (answer.kind === "refused") return set({ status: "refused", reason: answer.reason, action: answer.action });
    if (answer.kind === "failed") return set({ status: "failed" });
    const playback = answer.value;
    const link = mediaLink(playback.link, origin);
    // Only a whole file is stated, so any other delivery is one this player can't take.
    if (!link || playback.delivery !== "file") {
      void server.end(playback.id);
      return set({ status: "failed" });
    }
    current = playback;
    startedAt = Date.now();
    currentLink = link;
    versionId = playback.versionId;
    positionMs = playback.startMs;
    const resuming = fromMs === undefined && target.resumeAt !== undefined;
    const start = resuming ? { at: target.resumeAt ?? 0, paused: true } : startOf(playback, paused);
    set({ status: "playing", source: sourceOf(playback, link, start) });
    startReports();
  }

  // After any end, Play again from where the viewer was, saying nothing unless Play is refused.
  function restart(paused: boolean) {
    const from = position();
    const old = current;
    stopReports();
    if (old) void server.end(old.id);
    if (!playing) set({ status: "starting" });
    void begin(from, paused);
  }

  async function videoFailed(code: number | undefined) {
    const playback = current;
    if (!playback) return;
    clearInterval(ticker);
    const result = await server.report(playback.id, reportBody(true));
    if (playback !== current) return;
    if (result.kind === "refused" && result.action !== "retry") return refused(result);
    const decoder = code === decodeError || code === sourceNotSupported;
    // The playback lives and its file still answers, so this browser can't play what it said it plays.
    if (result.kind === "live" && decoder && (await server.linkAnswers(currentLink))) {
      if (playback !== current) return;
      cannotPlay.push({ versionId: playback.versionId, trackId: null });
      return restart(false);
    }
    if (playback !== current) return;
    stopReports();
    void server.end(playback.id);
    set({ status: "failed" });
  }

  function onChange() {
    void reportNow();
  }

  return {
    open: () => void begin(undefined, false),
    // Leaving may be the page going away, so the last report and the end are sent to outlive it.
    close: () => {
      generation += 1;
      const playback = current;
      const last = reportBody(true);
      stopReports();
      if (!playback) return;
      void server.report(playback.id, last, true);
      void server.end(playback.id, true);
    },
    attach: (element) => {
      video = element;
      if (!element) return () => undefined;
      const events = ["pause", "play", "seeked"];
      events.forEach((name) => element.addEventListener(name, onChange));
      return () => events.forEach((name) => element.removeEventListener(name, onChange));
    },
    // The viewer asked: start afresh, from the server's own choice of version if what the app held was out of date.
    retry: (paused) => {
      quickRestarts = 0;
      if (outOfDate) versionId = undefined;
      restart(paused);
    },
    videoFailed,
  };
}
