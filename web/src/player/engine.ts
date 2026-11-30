import { startFile } from "./fileEngine.ts";
import { mediaScope } from "./linkGuard.ts";

export interface SubtitleLink {
  readonly link: string;
  readonly language: string;
}

// What to play. Every link is secret: never logged, stored, shown or put in an address.
export interface PlayerSource {
  readonly link: string;
  readonly kind: "file" | "stream";
  readonly asItIs: boolean;
  readonly subtitles: readonly SubtitleLink[];
}

export interface PlayerTrack {
  readonly id: string;
  readonly label: string;
}

export interface Tracks {
  readonly audio: readonly PlayerTrack[];
  readonly audioId?: string;
  readonly subtitles: readonly PlayerTrack[];
  readonly subtitleId?: string;
}

export interface EngineFacts {
  readonly frameRate?: number;
  readonly bitsPerSecond?: number;
}

export interface EngineListener {
  tracks(tracks: Tracks): void;
  failed(): void;
}

export interface Engine {
  chooseAudio(id: string): void;
  chooseSubtitles(id: string | undefined): void;
  facts(): EngineFacts;
  destroy(): void;
}

export const noTracks: Tracks = { audio: [], subtitles: [] };

const idle: Engine = {
  chooseAudio: () => undefined,
  chooseSubtitles: () => undefined,
  facts: () => ({}),
  destroy: () => undefined,
};

function hasMediaSource(): boolean {
  return "MediaSource" in window || "ManagedMediaSource" in window;
}

// hls.js is fetched only for a stream, and only where the browser has Media Source Extensions;
// without them the browser's own HLS plays it, bounded by the policy's media-src alone.
export async function startEngine(
  video: HTMLVideoElement,
  source: PlayerSource,
  startAt: number,
  listener: EngineListener,
): Promise<Engine> {
  const scope = mediaScope(source.link);
  if (!scope) {
    listener.failed();
    return idle;
  }
  if (source.kind === "stream" && hasMediaSource()) {
    const { startStream } = await import("./streamEngine.ts");
    return startStream(video, scope, startAt, listener);
  }
  return startFile(video, source, scope, startAt, listener);
}
