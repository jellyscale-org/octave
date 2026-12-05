import assert from "node:assert/strict";
import { mock, test } from "node:test";
import type { CannotPlay, PlayRequest, Playback, PlaybackReport } from "../contract/models.ts";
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

interface FakeOptions {
  // The answer to each report, by its count from 0.
  reportAnswer?: (count: number) => ReportResult;
  linkAnswers?: boolean;
  // Holds Play's answer until the test lets it go.
  holdPlay?: Promise<void>;
}

function fakeServer(options: FakeOptions = {}) {
  const started: PlayRequest[] = [];
  const reports: { at: number; report: PlaybackReport }[] = [];
  const ended: { id: string; keepalive: boolean }[] = [];
  const server: PlaybackServer = {
    start: async (request) => {
      started.push(request);
      await options.holdPlay;
      return { kind: "ok", value: playback(`p${started.length}`, request.startMs ?? 0) };
    },
    report: async (_id, report) => {
      reports.push({ at: Date.now(), report });
      return options.reportAnswer?.(reports.length - 1) ?? { kind: "live" };
    },
    end: async (id, keepalive = false) => {
      ended.push({ id, keepalive });
    },
    statement: async (cannotPlay) => ({ delivery: ["file"], cannotPlay: [...cannotPlay] }),
    linkAnswers: async () => options.linkAnswers ?? true,
  };
  return { server, started, reports, ended };
}

const playAgain: ReportResult = { kind: "refused", reason: "playback-ended", action: "play-again" };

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
    const { server, started } = fakeServer({ reportAnswer: (count) => (count === 0 ? playAgain : { kind: "live" }) });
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

function withTimers(body: () => Promise<void>) {
  return async () => {
    mock.timers.enable({ apis: ["setInterval", "Date"] });
    try {
      await body();
    } finally {
      mock.timers.reset();
    }
  };
}

test("a playback the server keeps ending before it is steady plays again twice, then says why", withTimers(async () => {
  const { server, started } = fakeServer({ reportAnswer: () => playAgain });
  const states: SessionState[] = [];
  const session = createSession({ titleId: "film" }, server, (state) => states.push(state), [], origin);
  session.attach(new FakeVideo());
  session.open();
  await settle();
  await passSeconds(60);

  assert.equal(started.length, 3);
  assert.deepEqual(states.at(-1), { status: "refused", reason: "playback-ended", action: "play-again" });

  // Try again is the viewer's own: it starts afresh.
  session.retry(false);
  await settle();
  assert.equal(started.length, 4);
  session.close();
}));

test("Try again after a refusal saying the app is out of date lets the server choose the version", withTimers(async () => {
  const { server, started } = fakeServer({ reportAnswer: () => ({ kind: "refused", reason: "film-gone", action: "reload" }) });
  const states: SessionState[] = [];
  const session = createSession({ titleId: "film", versionId: "chosen" }, server, (state) => states.push(state), [], origin);
  session.attach(new FakeVideo());
  session.open();
  await settle();
  await passSeconds(10);
  assert.deepEqual(states.at(-1), { status: "refused", reason: "film-gone", action: "reload" });

  session.retry(false);
  await settle();
  assert.equal(started[0]?.versionId, "chosen");
  assert.equal(started[1]?.versionId, undefined);
  session.close();
}));

test("leaving while Play is asked ends the playback its answer brings, and plays nothing", withTimers(async () => {
  let answer = () => undefined as void;
  const { server, ended } = fakeServer({ holdPlay: new Promise((resolve) => (answer = resolve)) });
  const states: SessionState[] = [];
  const session = createSession({ titleId: "film" }, server, (state) => states.push(state), [], origin);
  session.open();
  await settle();
  session.close();
  answer();
  await settle();

  assert.deepEqual(ended.map((end) => end.id), ["p1"]);
  assert.deepEqual(states, []);
}));

test("leaving ends the playback with a last report, both sent to outlive the page", withTimers(async () => {
  const { server, reports, ended } = fakeServer();
  const video = new FakeVideo();
  const session = createSession({ titleId: "film" }, server, () => undefined, [], origin);
  session.attach(video);
  session.open();
  await settle();
  video.currentTime = 12;
  session.close();
  await settle();
  assert.deepEqual(reports.map((sent) => sent.report), [{ positionMs: 12_000, paused: true }]);
  assert.deepEqual(ended, [{ id: "p1", keepalive: true }]);
}));

test("a network error says the player failed and names nothing; a decode error names the version and plays again", withTimers(async () => {
  const cannotPlay: CannotPlay[] = [];
  const network = fakeServer();
  const networkStates: SessionState[] = [];
  const first = createSession({ titleId: "film" }, network.server, (state) => networkStates.push(state), cannotPlay, origin);
  first.attach(new FakeVideo());
  first.open();
  await settle();
  await first.videoFailed(2);
  assert.equal(networkStates.at(-1)?.status, "failed");
  assert.deepEqual(cannotPlay, []);
  assert.equal(network.started.length, 1);

  const decode = fakeServer();
  const second = createSession({ titleId: "film" }, decode.server, () => undefined, cannotPlay, origin);
  second.attach(new FakeVideo());
  second.open();
  await settle();
  await second.videoFailed(3);
  await settle();
  assert.deepEqual(cannotPlay, [{ versionId: "version", trackId: null }]);
  assert.deepEqual(decode.started[1]?.device.cannotPlay, [{ versionId: "version", trackId: null }]);
  second.close();
}));

test("a decode error whose link no longer answers is not blamed on the film", withTimers(async () => {
  const cannotPlay: CannotPlay[] = [];
  const { server, started } = fakeServer({ linkAnswers: false });
  const states: SessionState[] = [];
  const session = createSession({ titleId: "film" }, server, (state) => states.push(state), cannotPlay, origin);
  session.attach(new FakeVideo());
  session.open();
  await settle();
  await session.videoFailed(4);
  assert.equal(states.at(-1)?.status, "failed");
  assert.deepEqual(cannotPlay, []);
  assert.equal(started.length, 1);
}));
