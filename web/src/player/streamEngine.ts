import Hls, { FetchLoader, type MediaPlaylist } from "hls.js";
import type { Engine, EngineListener } from "./engine.ts";
import { forgetFilmStart, noteStreamStart } from "./filmClock.ts";
import { languageName, sortedChoices, trackLabels, type TrackMarks } from "./labels.ts";
import type { MediaScope } from "./linkGuard.ts";
import { mediaRequest } from "./mediaFetch.ts";
import { SubtitleCues } from "./subtitleCues.ts";

const forDeaf = "public.accessibility.describes-music-and-sound";
const describesVideo = "public.accessibility.describes-video";

function marksFor(playlist: MediaPlaylist): TrackMarks {
  const characteristics = playlist.characteristics ?? "";
  return {
    language: playlist.lang,
    forced: playlist.forced,
    forDeaf: characteristics.includes(forDeaf),
    audioDescription: characteristics.includes(describesVideo),
  };
}

function asTracks(playlists: readonly MediaPlaylist[]) {
  const labels = trackLabels(playlists.map(marksFor));
  return playlists.map((playlist, index) => ({ id: String(index), label: labels[index] ?? languageName(playlist.lang) }));
}

// Sorting changes only the order shown: the id stays the playlist hls.js must play.
function asSubtitleTracks(playlists: readonly MediaPlaylist[]) {
  return sortedChoices(playlists.map((playlist, index) => ({ id: String(index), marks: marksFor(playlist) })));
}

// The media element's code for a picture or sound it can't decode.
const decodeError = 3;

// hls.js's errors that mean the browser can't decode what the stream carries. Any other fatal error, a corrupt
// segment or a full buffer among them, is no reason to name the version.
const cannotDecode: ReadonlySet<string> = new Set([
  Hls.ErrorDetails.MANIFEST_INCOMPATIBLE_CODECS_ERROR,
  Hls.ErrorDetails.BUFFER_ADD_CODEC_ERROR,
  Hls.ErrorDetails.BUFFER_INCOMPATIBLE_CODECS_ERROR,
]);

// A segment still being made is answered unavailable, and its Retry-After is not read by hls.js: wait longer than
// hls.js would, backing off up to 8 s, over a minute in all, before the stream fails.
const segmentPolicy = {
  default: {
    ...Hls.DefaultConfig.fragLoadPolicy.default,
    maxTimeToFirstByteMs: 20_000,
    errorRetry: { maxNumRetry: 12, retryDelayMs: 1_000, maxRetryDelayMs: 8_000 },
  },
};

// A converted stream through hls.js: every request goes through the media client. No worker, so the policy needs no worker-src.
// streamStart is how far into the film the stream's position 0 is; startAt is in seconds into the film.
export function startStream(
  video: HTMLVideoElement,
  scope: MediaScope,
  startAt: number,
  listener: EngineListener,
  streamStart: number,
): Engine {
  let refused = false;
  let destroyed = false;
  const hls = new Hls({
    debug: false,
    enableWorker: false,
    startPosition: startAt > 0 ? Math.max(0, startAt - streamStart) : -1,
    // hls.js's own <track> loads "data:,WEBVTT", which the policy refuses; cues go to tracks made here instead.
    renderTextTracksNatively: false,
    fragLoadPolicy: segmentPolicy,
    loader: FetchLoader,
    fetchSetup: (context, init: RequestInit) => {
      const request = mediaRequest(scope, context.url, init);
      if (request) return request;
      refused = true;
      return Promise.reject(new Error("refused"));
    },
  });

  const cues = new SubtitleCues(video);

  const report = () => {
    const subtitleId = hls.subtitleTrack >= 0 ? String(hls.subtitleTrack) : undefined;
    listener.tracks({
      audio: asTracks(hls.audioTracks),
      audioId: hls.audioTrack >= 0 ? String(hls.audioTrack) : undefined,
      subtitles: asSubtitleTracks(hls.subtitleTracks),
      subtitleId,
    });
  };

  const stop = () => {
    if (destroyed) return;
    destroyed = true;
    hls.destroy();
  };

  // Told once; only the code is read, as an error's message can carry the link.
  const fail = (code?: number) => {
    if (destroyed) return;
    stop();
    listener.failed(code);
  };

  // A refusal is final: nothing outside the link is asked for again. Only a codec the browser can't decode carries
  // the decode code; every other failure carries none.
  hls.on(Hls.Events.ERROR, (_event, data) => {
    if (!refused && !data.fatal) return;
    if (refused || !cannotDecode.has(data.details)) return fail();
    fail(video.error?.code ?? decodeError);
  });
  // hls.js only notes the element's own error, so it is taken here.
  const onError = () => fail(video.error?.code);
  // The film's clock is known once the first picture is in, after hls.js has moved to where it starts.
  const onData = () => noteStreamStart(video, streamStart);
  video.addEventListener("error", onError);
  video.addEventListener("loadeddata", onData, { once: true });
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
      video.removeEventListener("error", onError);
      video.removeEventListener("loadeddata", onData);
      stop();
      forgetFilmStart(video);
      cues.clear();
    },
  };
}
