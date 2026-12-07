import assert from "node:assert/strict";
import { test } from "node:test";
import { decodePlayback } from "../contract/answers.ts";
import { readStatement } from "./deviceStatement.ts";

// A browser that answers canPlayType from the given table, and "" for any type not in it.
function containersFor(answers: Record<string, string>) {
  const report = {
    canPlayType: (type: string) => answers[type] ?? "",
    decodes: () => Promise.resolve(false),
    displayShowsHdr: false,
    mediaSource: false,
  };
  return readStatement(report).then((statement) => statement.file?.containers);
}

// A browser that decodes the given types in a file, and through Media Source Extensions only what `overMediaSource` allows.
const h264AndAac = ['video/mp4; codecs="avc1.640034"', 'audio/mp4; codecs="mp4a.40.2"'];

function deliveriesFor(mediaSource: boolean, overMediaSource: (configuration: MediaDecodingConfiguration) => boolean, types = h264AndAac) {
  const report = {
    canPlayType: () => "maybe",
    decodes: (configuration: MediaDecodingConfiguration) => {
      if (configuration.type === "file") {
        const type = configuration.video?.contentType ?? configuration.audio?.contentType ?? "";
        return Promise.resolve(types.includes(type));
      }
      return Promise.resolve(overMediaSource(configuration));
    },
    displayShowsHdr: false,
    mediaSource,
  };
  return readStatement(report).then((statement) => statement.delivery);
}

// Media Source Extensions that decode H.264 and AAC, as Chrome's decode no MP3 in MP4 and none decode Vorbis in it.
const mediaSourceTypes = h264AndAac;
const fromMediaSource = (configuration: MediaDecodingConfiguration) =>
  mediaSourceTypes.includes(configuration.video?.contentType ?? configuration.audio?.contentType ?? "");

test("a browser whose Media Source Extensions decode all it plays as a file also takes converted streams", async () => {
  assert.deepEqual(await deliveriesFor(true, fromMediaSource), ["file", "hls"]);
});

test("a browser without Media Source Extensions takes only whole files", async () => {
  assert.deepEqual(await deliveriesFor(false, fromMediaSource), ["file"]);
});

test("a browser whose Media Source Extensions decode less than a file takes only whole files", async () => {
  const stereoOnly = (configuration: MediaDecodingConfiguration) => fromMediaSource(configuration) && (configuration.audio === undefined || configuration.audio.channels === "2");
  assert.deepEqual(await deliveriesFor(true, stereoOnly), ["file"]);
});

test("MP3 and Vorbis, which a browser plays as a file, don't keep it from taking converted streams", async () => {
  const filePlays = [...h264AndAac, "audio/mpeg", 'audio/webm; codecs="vorbis"'];
  assert.deepEqual(await deliveriesFor(true, fromMediaSource, filePlays), ["file", "hls"]);
});

test("a browser that plays WebM but not Matroska lists webm and not mkv", async () => {
  const containers = await containersFor({ "video/mp4": "maybe", "video/webm": "maybe", "video/x-matroska": "" });

  assert.deepEqual(containers, ["mp4", "webm"]);
});

test("a browser that plays QuickTime lists mov, whether it says maybe or probably", async () => {
  assert.deepEqual(await containersFor({ "video/quicktime": "maybe" }), ["mov"]);
  assert.deepEqual(await containersFor({ "video/quicktime": "probably" }), ["mov"]);
});

test("a browser that plays every container lists each one", async () => {
  const containers = await containersFor({ "video/mp4": "probably", "video/quicktime": "maybe", "video/x-matroska": "maybe", "video/webm": "probably" });

  assert.deepEqual(containers, ["mp4", "mov", "mkv", "webm"]);
});

test("a browser that can play none of the containers lists none", async () => {
  assert.deepEqual(await containersFor({}), []);
});

test("a playback of a kind the app has never heard of is read without failing", () => {
  const playback = decodePlayback({
    id: "playback", titleId: "film", versionId: "version", chosen: null, delivery: "file",
    link: "/api/stream/version/playbacks/secret/film.newkind", mimeType: "video/x-new-kind",
    lengthMs: 1_000, fileStartMs: 0, startMs: 0,
    how: { as: "as-it-is", picture: { sent: "as-it-is", codec: "vp9", width: 320, height: 180, hdr: "sdr", shown: "sdr" }, sound: { sent: "as-it-is" }, container: { sent: "as-it-is" }, why: [] },
    audio: [], subtitles: [], reportEveryMs: 10_000, endsAfterSilenceMs: 120_000,
  });

  assert.equal(playback.mimeType, "video/x-new-kind");
  assert.equal(playback.link, "/api/stream/version/playbacks/secret/film.newkind");
});
