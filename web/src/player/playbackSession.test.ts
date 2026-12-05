import assert from "node:assert/strict";
import { mock, test } from "node:test";
import type { PlayRequest, Playback, PlaybackReport } from "../contract/models.ts";
import type { ReportResult } from "../data/playbacks.ts";
import { createSession, mediaLink, type PlaybackServer, type SessionState } from "./playbackSession.ts";

const origin = "https://films.example";

function playback(id: string, startMs: number): Playback {
  return {
    id, titleId: "film", versionId: "version", chosen: null, delivery: "file",
    link: `/api/stream/v1/playbacks/${id.padEnd(43, "x")}/film.mp4`, mimeType: "video/mp4",
    lengthMs: 5_712_000, fileStartMs: 0, startMs,
    how: { as: "as-it-is", picture: { sent: "as-it-is", codec: "h264", width: 1920, height: 1080, hdr: "sdr", shown: "sdr" }, sound: { sent: "as-it-is" }, container: { sent: "as-it-is" }, why: [] },
    audio: [], subtitles: [], reportEveryMs: 10_000, endsAfterSilenceMs: 120_000,
  };
}

class FakeVideo extends EventTarget {
  currentTime = 0;
  paused = false;
  readyState = 4;
}

function fakeServer(reportAnswers: ReportResult[] = []) {
  const started: PlayRequest[] = [];
  const reports: { at: number; report: PlaybackReport }[] = [];
  const server: PlaybackServer = {
    start: async (request) => {
      started.push(request);
      return { kind: "ok", value: playback(`p${started.length}`, request.startMs ?? 0) };
    },
    report: async (_id, report) => {
      reports.push({ at: Date.now(), report });
      return reportAnswers.shift() ?? { kind: "live" };
    },
    end: async () => undefined,
    statement: async (cannotPlay) => ({ delivery: ["file"], cannotPlay }),
    linkAnswers: async () => true,
  };
  return { server, started, reports };
}

// Lets the session's awaited answers arrive.
async function settle() {
  for (let turn = 0; turn < 10; turn += 1) await Promise.resolve();
}

async function passSeconds(count: number) {
  for (let second = 0; second < count; second += 1) {
    mock.timers.tick(1_000);
    await settle();
  }
}

test("a playback is reported every 10 s while playing and every 30 s while paused", async () => {
  mock.timers.enable({ apis: ["setInterval", "Date"] });
  try {
    const { server, reports } = fakeServer();
    const video = new FakeVideo();
    const session = createSession({ titleId: "film" }, server, () => undefined, [], origin);
    session.attach(video);
    session.open();
    await settle();

    await passSeconds(30);
    assert.deepEqual(reports.map((sent) => sent.at), [10_000, 20_000, 30_000]);

    video.paused = true;
    await passSeconds(90);
    assert.deepEqual(reports.slice(3).map((sent) => sent.at), [60_000, 90_000, 120_000]);
    assert.ok(reports.slice(3).every((sent) => sent.report.paused === true));
    session.close();
  } finally {
    mock.timers.reset();
  }
});

test("after the server ends a playback it plays again from where the viewer was, with the same version", async () => {
  mock.timers.enable({ apis: ["setInterval", "Date"] });
  try {
    const { server, started } = fakeServer([{ kind: "refused", reason: "playback-ended", action: "play-again" }]);
    const states: SessionState[] = [];
    const video = new FakeVideo();
    const session = createSession({ titleId: "film" }, server, (state) => states.push(state), [], origin);
    session.attach(video);
    session.open();
    await settle();
    video.currentTime = 42.5;
    await passSeconds(10);

    assert.equal(started.length, 2);
    assert.equal(started[0]?.startMs, undefined);
    assert.equal(started[1]?.startMs, 42_500);
    assert.equal(started[1]?.versionId, "version");
    // Nothing is said: the viewer sees only the film carry on from the new link.
    assert.deepEqual(states.map((state) => state.status), ["playing", "playing"]);
    session.close();
  } finally {
    mock.timers.reset();
  }
});

test("a media link is played only at the server's own address, inside its stream folders", () => {
  assert.equal(mediaLink("/api/stream/v1/playbacks/abc/film.mp4", origin), `${origin}/api/stream/v1/playbacks/abc/film.mp4`);
  assert.equal(mediaLink("https://elsewhere.example/api/stream/v1/playbacks/abc/film.mp4", origin), undefined);
  assert.equal(mediaLink("//elsewhere.example/api/stream/v1/playbacks/abc/film.mp4", origin), undefined);
  assert.equal(mediaLink("/api/v1/me", origin), undefined);
});
