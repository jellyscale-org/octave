import assert from "node:assert/strict";
import { test } from "node:test";
import { posterArt, posterOutcome } from "./posters.ts";

const origin = "https://octave.example";
const stale = `${origin}/api/stream/v1/pictures/one/old`;
const current = "/api/stream/v1/pictures/one/new";

interface Asked {
  address: string;
  credentials: RequestCredentials | undefined;
}

const asked: Asked[] = [];
let replies: Array<{ status: number; body: unknown }> = [];

Object.assign(globalThis, { window: { location: { origin } } });
Object.assign(globalThis, {
  fetch: (input: RequestInfo | URL, init?: RequestInit): Promise<Response> => {
    asked.push({ address: String(input), credentials: init?.credentials });
    const reply = replies.shift();
    if (!reply) return Promise.resolve(new Response("{}", { status: 500 }));
    return Promise.resolve(new Response(JSON.stringify(reply.body), { status: reply.status }));
  },
});

function answers(...given: Array<{ status: number; body: unknown }>): void {
  asked.length = 0;
  replies = given;
}

function refusal(reason: string, action: string) {
  return { service: "jellyscale", reason, action };
}

test("a poster's path is used as given against this origin, and a link anywhere else is no poster", () => {
  assert.deepEqual(posterArt(current), { poster: `${origin}${current}` });
  assert.equal(posterArt(null), undefined);
  assert.equal(posterArt("https://elsewhere.example/poster.webp"), undefined);
  assert.equal(posterArt("//elsewhere.example/poster.webp"), undefined);
  assert.equal(posterArt("data:image/png;base64,AAAA"), undefined);
});

test("a server too busy to send a poster is asked again later, never taken as no poster", async () => {
  answers({ status: 429, body: refusal("too-busy", "retry") });
  assert.deepEqual(await posterOutcome("one", stale), { kind: "retry" });
  assert.deepEqual(asked, [{ address: stale, credentials: "omit" }]);

  answers({ status: 503, body: refusal("unavailable", "retry") });
  assert.deepEqual(await posterOutcome("one", stale), { kind: "retry" });
});

test("a poster link gone stale is replaced by the one the title's details give now", async () => {
  answers(
    { status: 404, body: refusal("picture-not-found", "reload") },
    { status: 200, body: { kind: "film", id: "one", name: "One", label: null, poster: current, ready: true, year: 2001, versions: [] } },
  );
  assert.deepEqual(await posterOutcome("one", stale), { kind: "moved", address: `${origin}${current}` });
  assert.equal(asked[1]?.address, `${origin}/api/v1/titles/one`);
});

test("a title whose details give no poster, or the same stale link, shows none", async () => {
  answers(
    { status: 404, body: refusal("picture-not-found", "reload") },
    { status: 200, body: { kind: "film", id: "one", name: "One", label: null, poster: null, ready: true, year: 2001, versions: [] } },
  );
  assert.deepEqual(await posterOutcome("one", stale), { kind: "none" });

  answers(
    { status: 404, body: refusal("picture-not-found", "reload") },
    { status: 200, body: { kind: "film", id: "one", name: "One", label: null, poster: "/api/stream/v1/pictures/one/old", ready: true, year: 2001, versions: [] } },
  );
  assert.deepEqual(await posterOutcome("one", stale), { kind: "none" });
});

test("a server that doesn't offer posters, or answers as something else, shows none", async () => {
  answers({ status: 404, body: refusal("not-offered", "ask-operator") });
  assert.deepEqual(await posterOutcome("one", stale), { kind: "none" });

  answers({ status: 404, body: "<html>" });
  assert.deepEqual(await posterOutcome("one", stale), { kind: "none" });
});
