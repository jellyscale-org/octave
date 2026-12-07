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

// A browser that decodes H.264 and AAC in a file, and through Media Source Extensions only what `overMediaSource` allows.
function deliveriesFor(mediaSource: boolean, overMediaSource: (configuration: MediaDecodingConfiguration) => boolean) {
  const plays = (type: string | undefined) => Boolean(type?.includes("avc1.640034") || type?.includes("mp4a.40.2"));
  const report = {
    canPlayType: () => "maybe",
    decodes: (configuration: MediaDecodingConfiguration) => {
      const type = configuration.video?.contentType ?? configuration.audio?.contentType;
      if (!plays(type)) return Promise.resolve(false);
      return Promise.resolve(configuration.type === "file" || overMediaSource(configuration));
    },
    displayShowsHdr: false,
    mediaSource,
  };
  return readStatement(report).then((statement) => statement.delivery);
}

test("a browser whose Media Source Extensions decode all it plays as a file also takes converted streams", async () => {
  assert.deepEqual(await deliveriesFor(true, () => true), ["file", "hls"]);
});

test("a browser without Media Source Extensions takes only whole files", async () => {
  assert.deepEqual(await deliveriesFor(false, () => true), ["file"]);
});

test("a browser whose Media Source Extensions decode less than a file takes only whole files", async () => {
  const noSurround = (configuration: MediaDecodingConfiguration) => configuration.audio === undefined || configuration.audio.channels === "2";
  assert.deepEqual(await deliveriesFor(true, noSurround), ["file"]);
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
