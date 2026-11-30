import Hls, { FetchLoader, type MediaPlaylist } from "hls.js";
import type { Engine, EngineListener } from "./engine.ts";
import { trackLabel } from "./labels.ts";
import { isInScope, type MediaScope } from "./linkGuard.ts";
import { SubtitleCues } from "./subtitleCues.ts";

const forDeaf = "public.accessibility.describes-music-and-sound";
const describesVideo = "public.accessibility.describes-video";

function label(playlist: MediaPlaylist): string {
  const characteristics = playlist.characteristics ?? "";
  return trackLabel({
    language: playlist.lang,
    forced: playlist.forced,
    forDeaf: characteristics.includes(forDeaf),
    audioDescription: characteristics.includes(describesVideo),
  });
}

function asTracks(playlists: readonly MediaPlaylist[]) {
  return playlists.map((playlist, index) => ({ id: String(index), label: label(playlist) }));
}

// A converted stream through hls.js: every request is checked against the link, sent with fetch,
// never redirected and never cached. No worker, so the policy needs no worker-src.
export function startStream(
  video: HTMLVideoElement,
  scope: MediaScope,
  startAt: number,
  listener: EngineListener,
): Engine {
  let refused = false;
  let destroyed = false;
  const hls = new Hls({
    debug: false,
    enableWorker: false,
    startPosition: startAt > 0 ? startAt : -1,
    // hls.js's own <track> loads "data:,WEBVTT", which the policy refuses; cues go to tracks made here instead.
    renderTextTracksNatively: false,
    loader: FetchLoader,
    fetchSetup: (context, init: RequestInit) => {
      if (!isInScope(scope, context.url)) {
        refused = true;
        return Promise.reject(new Error("refused"));
      }
      return new Request(context.url, { ...init, redirect: "error", cache: "no-store", referrerPolicy: "no-referrer" });
    },
  });

  const cues = new SubtitleCues(video);

  const report = () => {
    const subtitleId = hls.subtitleTrack >= 0 ? String(hls.subtitleTrack) : undefined;
    listener.tracks({
      audio: asTracks(hls.audioTracks),
      audioId: hls.audioTrack >= 0 ? String(hls.audioTrack) : undefined,
      subtitles: asTracks(hls.subtitleTracks),
      subtitleId,
    });
  };

  const stop = () => {
    if (destroyed) return;
    destroyed = true;
    hls.destroy();
  };

  // A refusal is final: nothing outside the link is asked for again.
  hls.on(Hls.Events.ERROR, (_event, data) => {
    if (!refused && !data.fatal) return;
    stop();
    listener.failed();
  });
  hls.on(Hls.Events.CUES_PARSED, (_event, data) => {
    if (data.type !== "subtitles" || !data.subtitleTrack) return;
    const index = hls.subtitleTracks.indexOf(data.subtitleTrack);
    cues.add(index >= 0 ? index : hls.subtitleTrack, data.subtitleTrack, data.cues);
  });
  hls.on(Hls.Events.MANIFEST_PARSED, report);
  hls.on(Hls.Events.AUDIO_TRACK_SWITCHED, report);
  hls.on(Hls.Events.SUBTITLE_TRACK_SWITCH, report);

  hls.attachMedia(video);
  hls.loadSource(scope.link);

  return {
    chooseAudio: (id) => {
      hls.audioTrack = Number(id);
      report();
    },
    chooseSubtitles: (id) => {
      hls.subtitleTrack = id === undefined ? -1 : Number(id);
      cues.show(hls.subtitleTrack);
      report();
    },
    facts: () => ({
      frameRate: hls.levels[hls.currentLevel]?.frameRate || undefined,
      bitsPerSecond: Number.isFinite(hls.bandwidthEstimate) ? hls.bandwidthEstimate : undefined,
    }),
    destroy: () => {
      stop();
      cues.clear();
    },
  };
}
