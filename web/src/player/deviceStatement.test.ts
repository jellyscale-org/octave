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
  };
  return readStatement(report).then((statement) => statement.file?.containers);
}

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
