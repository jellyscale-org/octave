// A local stand-in for jellyscale's web sign-in, built from the pinned contract's operations, reasons and
// examples, serving the release build on the same origin as the server would. Tests steer it per browser
// with a `fake-outcome` cookie. It is a test tool only: no build ships it.
import { createHash, randomBytes, randomUUID } from "node:crypto";
import { readFileSync } from "node:fs";
import { createServer, type IncomingMessage, type ServerResponse } from "node:http";
import { extname, join, normalize, posix } from "node:path";
import { fileURLToPath } from "node:url";
import { contentSecurityPolicy } from "../../security-policy.ts";

interface Reason {
  action: string;
  status: number;
}

interface Contract {
  paths: Record<string, Record<string, { operationId: string }>>;
  "x-reasons": Record<string, Reason>;
}

const contract: Contract = JSON.parse(readFileSync(fileURLToPath(new URL("../../../shared/contract/contract.json", import.meta.url)), "utf8"));
const reasons = contract["x-reasons"];
const operationIds = Object.values(contract.paths).flatMap((methods) => Object.values(methods).map((operation) => operation.operationId));

const port = Number(process.argv[2] ?? 4177);
const origin = `http://127.0.0.1:${port}`;
const root = fileURLToPath(new URL("../../dist-release/", import.meta.url));

const pendingCookie = "jellyscale_web_sign_in";
const sessionCookie = "jellyscale";
const codeLife = 60_000;

interface Pending {
  challenge: string;
  state: string;
  returnTo: string;
  code: string | null;
  codeAt: number;
  used: boolean;
}

const pendings = new Map<string, Pending>();
const sessions = new Map<string, string>();

const types: Record<string, string> = {
  ".html": "text/html; charset=utf-8",
  ".js": "text/javascript",
  ".css": "text/css",
  ".svg": "image/svg+xml",
  ".woff2": "font/woff2",
  ".webp": "image/webp",
  ".json": "application/json",
  ".txt": "text/plain; charset=utf-8",
};

const noStore = { "Cache-Control": "no-store", Vary: "Authorization, Cookie, Jellyscale-Page-Key" };

function random(): string {
  return randomBytes(32).toString("base64url");
}

function cookies(request: IncomingMessage): Map<string, string> {
  const pairs = (request.headers.cookie ?? "").split(";").map((pair) => pair.trim().split("="));
  return new Map(pairs.filter((pair) => pair.length === 2).map(([name = "", value = ""]) => [name, value]));
}

function json(response: ServerResponse, status: number, body: unknown, headers: Record<string, string | string[]> = {}) {
  response.writeHead(status, { ...noStore, "Content-Type": "application/json", ...headers });
  response.end(JSON.stringify(body));
}

function refuse(response: ServerResponse, reason: string, headers: Record<string, string | string[]> = {}) {
  const known = reasons[reason] ?? { action: "retry", status: 500 };
  json(response, known.status, { service: "jellyscale", reason, action: known.action }, headers);
}

function redirect(response: ServerResponse, location: string, headers: Record<string, string | string[]> = {}) {
  response.writeHead(302, { ...noStore, "Referrer-Policy": "no-referrer", Location: location, ...headers });
  response.end();
}

function sameOrigin(request: IncomingMessage): boolean {
  const site = request.headers["sec-fetch-site"];
  const from = request.headers.origin;
  if (from !== undefined && from !== origin) return false;
  return site === "same-origin" || (site === undefined && from === origin);
}

function signedIn(request: IncomingMessage): string | null {
  const session = cookies(request).get(sessionCookie);
  const key = request.headers["jellyscale-page-key"];
  if (!session || typeof key !== "string" || sessions.get(session) !== key) return null;
  return session;
}

function challengeOf(key: string): string {
  return createHash("sha256").update(key).digest("base64url");
}

// A copy of jellyscale's validReturnAddress (internal/contract/web_checks.go at 2127b5f5): RFC 3986 unreserved or
// reserved bytes other than #, valid percent-escapes, one leading slash, no // or encoded slash in the path,
// at most 1,024 bytes, and never /api or under it.
const returnBytes = /^[A-Za-z0-9\-._~:/?[\]@!$&'()*+,;=%]*$/;

function decodedPath(path: string): string | null {
  try {
    return decodeURIComponent(path);
  } catch {
    return null;
  }
}

function allowedReturn(value: string): boolean {
  if (value.length === 0 || Buffer.byteLength(value) > 1024 || !value.startsWith("/")) return false;
  if (value[1] === "/" || value[1] === "\\") return false;
  if (!returnBytes.test(value) || /%(?![0-9A-Fa-f]{2})/.test(value)) return false;
  const [path = ""] = value.split("?");
  if (path.includes("//") || /%(2f|5c)/i.test(path)) return false;
  const decoded = decodedPath(path);
  if (decoded === null) return false;
  const cleaned = posix.normalize(decoded).replace(/(.)\/$/, "$1").toLowerCase();
  return cleaned !== "/api" && !cleaned.startsWith("/api/");
}

function issueCode(pending: Pending): string {
  pending.code = random();
  pending.codeAt = Date.now();
  return `${pending.returnTo}#state=${pending.state}&code=${pending.code}`;
}

function startWebSignIn(request: IncomingMessage, response: ServerResponse, query: URLSearchParams) {
  const challenge = query.get("challenge") ?? "";
  const state = query.get("state") ?? "";
  const returnTo = query.get("return") ?? "/";
  if (!sameOrigin(request)) return redirect(response, "/?reason=wrong-origin&action=ask-operator");
  if (!/^[A-Za-z0-9_-]{43}$/.test(challenge) || !/^[A-Za-z0-9._~-]{43,128}$/.test(state) || !allowedReturn(returnTo)) {
    return redirect(response, "/?reason=invalid-request&action=update-app");
  }
  const outcome = cookies(request).get("fake-outcome") ?? "code";
  // As the server answers a request it won't take: back to the start, with no state.
  if (outcome === "query-invalid-request") return redirect(response, "/?reason=invalid-request&action=update-app");
  if (outcome !== "code" && outcome !== "provider") {
    const action = reasons[outcome]?.action ?? "retry";
    return redirect(response, `${returnTo}#state=${state}&reason=${outcome}&action=${action}`);
  }
  const id = random();
  const pending: Pending = { challenge, state, returnTo, code: null, codeAt: 0, used: false };
  pendings.set(id, pending);
  const cookie = `${pendingCookie}=${id}; HttpOnly; SameSite=Lax; Path=/; Max-Age=600`;
  if (outcome === "provider") return redirect(response, `/fake/provider?pending=${id}`, { "Set-Cookie": cookie });
  redirect(response, issueCode(pending), { "Set-Cookie": cookie });
}

async function readBody(request: IncomingMessage): Promise<unknown> {
  const chunks: Buffer[] = [];
  for await (const chunk of request) chunks.push(chunk as Buffer);
  const text = Buffer.concat(chunks).toString("utf8");
  if (text.length > 4096) return null;
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

async function finishWebSignIn(request: IncomingMessage, response: ServerResponse) {
  if (!sameOrigin(request)) return refuse(response, "wrong-origin");
  const body = await readBody(request) as { code?: unknown; pageKey?: unknown; name?: unknown } | null;
  if (!body || typeof body.code !== "string" || typeof body.pageKey !== "string") return refuse(response, "invalid-request");
  const pending = pendings.get(cookies(request).get(pendingCookie) ?? "");
  const matches = pending && !pending.used && pending.code === body.code && Date.now() - pending.codeAt < codeLife;
  if (pending && pending.code === body.code) pending.used = true;
  if (!matches || challengeOf(body.pageKey) !== pending.challenge) return refuse(response, "sign-in-ended");
  const session = random();
  sessions.set(session, body.pageKey);
  const now = new Date().toISOString();
  const name = typeof body.name === "string" ? body.name : null;
  json(response, 201, { device: { app: "web", current: true, id: randomUUID(), lastUsedAt: now, name, signedInAt: now } }, {
    "Set-Cookie": [
      `${sessionCookie}=${session}; HttpOnly; SameSite=Strict; Path=/; Max-Age=2592000`,
      `${pendingCookie}=; HttpOnly; SameSite=Lax; Path=/; Max-Age=0`,
    ],
  });
}

function identity(request: IncomingMessage, response: ServerResponse) {
  const old = cookies(request).get("fake-identity") === "old";
  const operations = old ? operationIds.filter((name) => name !== "webSignIn" && name !== "finishWebSignIn") : operationIds;
  json(response, 200, { service: "jellyscale", release: "1.0.0", versions: [{ version: "v1", operations }] });
}

function provider(response: ServerResponse, query: URLSearchParams) {
  const id = query.get("pending") ?? "";
  response.writeHead(200, { ...noStore, "Content-Type": "text/html; charset=utf-8" });
  response.end(`<!doctype html><title>Sign-in service</title><h1>Sign-in service</h1><a href="/fake/provider/done?pending=${encodeURIComponent(id)}">Continue</a>`);
}

function providerDone(response: ServerResponse, query: URLSearchParams) {
  const pending = pendings.get(query.get("pending") ?? "");
  if (!pending) return refuse(response, "sign-in-ended");
  redirect(response, issueCode(pending));
}

// The lists: the contract's example titles among invented ones, enough for several pages of films. No film starts with X.
interface Listed {
  id: string;
  name: string;
  year: number | null;
}

const filmWords = ["Amber", "Birch", "Cinder", "Dune", "Ember", "Fjord", "Glass", "Harbour", "Iris", "Juniper", "Kestrel", "Lantern",
  "Meadow", "North", "Orchard", "Pine", "Rowan", "Salt", "Tide", "Umber", "Vale", "Willow", "Yarrow", "Zephyr"];

const catalog: Record<"films" | "shows", Listed[]> = {
  films: [
    { id: "5eb97db7-0e14-4f7e-a883-38f7173f875f", name: "The Quiet Coast", year: 1961 },
    { id: "film-rooms", name: "12 Rooms", year: 2004 },
    { id: "film-emile", name: "Émile", year: null },
    { id: "film-tokyo", name: "東京の夜", year: 1953 },
    // More titles under Y than a page holds.
    ...Array.from({ length: 120 }, (_, index) => ({ id: `film-yew-${index + 1}`, name: `Yew ${index + 1}`, year: null })),
    ...Array.from({ length: 230 }, (_, index) => ({
      id: `film-${index}`,
      name: `${filmWords[index % filmWords.length]} ${Math.floor(index / filmWords.length) + 1}`,
      year: 1950 + (index % 70),
    })),
  ],
  shows: [
    { id: "0d8c3a52-7b1e-4a4c-9c2f-6f1b2a9d4e11", name: "The Harbour", year: 2012 },
    { id: "show-atlas", name: "Atlas", year: 2019 },
    { id: "show-ferry", name: "Night Ferry", year: 2021 },
    { id: "show-ice", name: "Under the Ice", year: null },
  ],
};

// As the contract describes the name order: no capitals, accents or leading article; code point order.
function nameKey(name: string): string {
  return name.normalize("NFD").replace(/\p{M}/gu, "").toLowerCase().replace(/^(the|a|an)\s+/, "");
}

function letterOf(name: string): string {
  const first = nameKey(name).charAt(0);
  if (/[a-z]/.test(first)) return first.toUpperCase();
  if (/[\p{L}]/u.test(first)) return "other";
  return "#";
}

function compareText(first: string, second: string): number {
  if (first === second) return 0;
  return first < second ? -1 : 1;
}

function ordered(kind: "films" | "shows", sort: string, order: string): Listed[] {
  const titles = catalog[kind].map((title, added) => ({ title, added }));
  titles.sort((first, second) => {
    if (sort === "added") return first.added - second.added;
    return compareText(nameKey(first.title.name), nameKey(second.title.name)) || compareText(first.title.id, second.title.id);
  });
  if (order === "desc") titles.reverse();
  return titles.map(({ title }) => title);
}

function cursor(sort: string, order: string, id: string): string {
  return Buffer.from(JSON.stringify({ sort, order, id })).toString("base64url");
}

// A cursor for another sort or order, or one the server never gave, is an invalid request.
function cursorStart(titles: Listed[], sort: string, order: string, from: string | null): number {
  if (from === null) return 0;
  try {
    const read = JSON.parse(Buffer.from(from, "base64url").toString("utf8")) as { sort?: string; order?: string; id?: string };
    if (read.sort !== sort || read.order !== order) return -1;
    return titles.findIndex((title) => title.id === read.id);
  } catch {
    return -1;
  }
}

function listTitles(request: IncomingMessage, response: ServerResponse, kind: "films" | "shows", query: URLSearchParams) {
  if (!signedIn(request)) return refuse(response, "not-signed-in");
  const sort = query.get("sort") ?? "name";
  const order = query.get("order") ?? "asc";
  const limitText = query.get("limit") ?? "60";
  if (!["name", "year", "added"].includes(sort) || !["asc", "desc"].includes(order) || !/^[1-9]\d*$/.test(limitText)) {
    return refuse(response, "invalid-request");
  }
  const limit = Number(limitText);
  if (limit > 200) return refuse(response, "invalid-request");
  const titles = ordered(kind, sort, order);
  const start = cursorStart(titles, sort, order, query.get("from"));
  if (start < 0) return refuse(response, "invalid-request");
  const page = titles.slice(start, start + limit);
  const after = titles[start + limit];
  const entries = page.map((title) => (kind === "films" ? { ...title, label: null, poster: null } : { ...title, poster: null }));
  json(response, 200, { [kind]: entries, next: after ? cursor(sort, order, after.id) : null });
}

function listLetters(request: IncomingMessage, response: ServerResponse, kind: "films" | "shows", query: URLSearchParams) {
  if (!signedIn(request)) return refuse(response, "not-signed-in");
  const order = query.get("order") ?? "asc";
  if (!["asc", "desc"].includes(order)) return refuse(response, "invalid-request");
  const letters: { letter: string; from: string }[] = [];
  for (const title of ordered(kind, "name", order)) {
    const letter = letterOf(title.name);
    if (!letters.some((entry) => entry.letter === letter)) letters.push({ letter, from: cursor("name", order, title.id) });
  }
  json(response, 200, { letters });
}

// One title's details: the contract's own examples, and invented titles for what the examples don't show.
interface Shaped {
  [field: string]: unknown;
}

type TitleExamples = Record<"film" | "show" | "season" | "episode", { value: Shaped }>;
const titleExamples = (contract as unknown as {
  paths: Record<string, { get: { responses: Record<string, { content: Record<string, { examples: TitleExamples }> }> } }>;
}).paths["/api/{version}/titles/{titleId}"]?.get.responses["200"]?.content["application/json"]?.examples;
if (!titleExamples) throw new Error("the contract has no title examples");

function track(id: string, kind: "audio" | "subtitle", language: string | null, marks: Shaped = {}): Shaped {
  return {
    id, kind, codec: kind === "audio" ? "eac3" : "subrip", language, title: null, channels: kind === "audio" ? 6 : null,
    text: kind === "subtitle", image: false, beside: false, default: false, forced: false, hearingImpaired: false,
    audioDescription: false, commentary: false, ...marks,
  };
}

function ready(id: string, minutes: number, width: number, hdr: string, tracks: Shaped[]): Shaped {
  return { id, state: "ready", lengthMs: minutes * 60_000, picture: { codec: "hevc", width, height: Math.round(width * 9 / 16), hdr }, tracks, chapters: [] };
}

function notReady(id: string, state: string, reason?: string): Shaped {
  return { id, state, ...(reason ? { reason } : {}), lengthMs: null, picture: null, tracks: null, chapters: null };
}

const plainTracks = [track("plain-audio", "audio", "eng", { default: true })];

function film(id: string, name: string, year: number | null, versions: Shaped[], label: string | null = null): Shaped {
  return { kind: "film", id, name, label, poster: null, ready: versions.some((version) => version.state === "ready"), year, versions };
}

interface EpisodeDraft {
  id: string;
  number: number | null;
  lastNumber?: number;
  name?: string;
  ready?: boolean;
}

interface SeasonDraft {
  id: string;
  number: number;
  name?: string;
  specials?: boolean;
  episodes: EpisodeDraft[];
}

const titleDetails = new Map<string, Shaped>();

function addShow(id: string, name: string, year: number | null, seasons: SeasonDraft[]) {
  const listed = seasons.map((season) => ({
    id: season.id, number: season.number, name: season.name ?? null, specials: season.specials ?? false,
    episodes: season.episodes.map((episode) => ({
      id: episode.id, number: episode.number, lastNumber: episode.lastNumber ?? null, name: episode.name ?? null,
      ready: episode.ready ?? true, seasonName: season.name ?? null, seasonNumber: season.number,
      seasonSpecials: season.specials ?? false, showName: name,
    })),
  }));
  titleDetails.set(id, { kind: "show", id, name, poster: null, year, seasons: listed });
  for (const season of listed) {
    titleDetails.set(season.id, { kind: "season", ...season, showId: id, showName: name });
    for (const episode of season.episodes) {
      const length = 40 + (episode.number ?? 9);
      const versions = episode.ready ? [ready(`${episode.id}-version`, length, 1920, "sdr", plainTracks)] : [notReady(`${episode.id}-version`, "waiting")];
      titleDetails.set(episode.id, { kind: "episode", ...episode, seasonId: season.id, showId: id, versions });
    }
  }
}

for (const name of ["film", "show", "season", "episode"] as const) {
  const example = titleExamples[name].value;
  titleDetails.set(String(example.id), example);
}
titleDetails.set("film-rooms", film("film-rooms", "12 Rooms", 2004, [
  ready("rooms-4k", 112, 3840, "dolby-vision", [
    track("rooms-en", "audio", "eng", { default: true }),
    track("rooms-fr", "audio", "fre", { channels: 2 }),
    track("rooms-commentary", "audio", "eng", { channels: 2, commentary: true }),
    track("rooms-en-sub", "subtitle", "eng"),
    track("rooms-sdh", "subtitle", "eng", { hearingImpaired: true }),
    track("rooms-forced", "subtitle", "fre", { forced: true }),
  ]),
  ready("rooms-1080", 110, 1920, "sdr", [track("rooms-1080-en", "audio", "eng", { default: true })]),
  notReady("rooms-waiting", "waiting"),
  notReady("rooms-folder", "unsupported"),
], "Director’s cut"));
titleDetails.set("film-emile", film("film-emile", "Émile", null, [notReady("emile-limit", "failed", "limit")]));
for (const listed of catalog.films) {
  if (!titleDetails.has(listed.id)) titleDetails.set(listed.id, film(listed.id, listed.name, listed.year, [ready(`${listed.id}-version`, 95, 1920, "sdr", plainTracks)]));
}
addShow("0d8c3a52-7b1e-4a4c-9c2f-6f1b2a9d4e11", "The Harbour", 2012, [
  { id: "harbour-specials", number: 0, specials: true, episodes: [{ id: "harbour-special-1", number: 1, name: "Christmas at the Harbour" }] },
  {
    id: "3b0f6a7e-2d44-4a55-8c0a-1a5f0e9b7c21", number: 1, episodes: [
      { id: "harbour-pilot", number: null, name: "Pilot" },
      { id: "harbour-unnumbered", number: null },
      { id: "9a1c2e4f-6b7d-4c88-9d3e-2f4a6b8c0d12", number: 1 },
      { id: "harbour-1-2", number: 2, name: "Low Tide" },
      { id: "harbour-1-4", number: 4, lastNumber: 5, name: "The Long Night" },
      { id: "harbour-1-6", number: 6, lastNumber: 7 },
      { id: "harbour-1-8", number: 8, name: "Unfinished", ready: false },
    ],
  },
  { id: "harbour-2", number: 2, name: "The Last Winter", episodes: [{ id: "harbour-2-1", number: 1, name: "First Frost" }] },
]);
addShow("show-atlas", "Atlas", 2019, Array.from({ length: 6 }, (_, index) => ({
  id: `atlas-${index + 1}`, number: index + 1, episodes: [{ id: `atlas-${index + 1}-1`, number: 1 }],
})));
addShow("show-ferry", "Night Ferry", 2021, [{ id: "ferry-1", number: 1, episodes: [{ id: "ferry-1-1", number: 1, ready: false }, { id: "ferry-1-2", number: 2 }] }]);
addShow("show-ice", "Under the Ice", null, []);
// Names that try to reorder the page: a right-to-left name, direction overrides and a control character; and two
// seasons with the same number.
addShow("show-mirror", "Mirror", 2020, [
  { id: "mirror-1", number: 1, name: "\u202Eretniw\u0007", episodes: [{ id: "mirror-1-pilot", number: null, name: "\u05E4\u05D9\u05D9\u05DC\u05D5\u05D8\u202E 1", ready: false }] },
  { id: "mirror-1-again", number: 1, episodes: [{ id: "mirror-again-1", number: 1, name: "Again\u2066" }] },
]);
titleDetails.set("film-mirror", film("film-mirror", "Mirror", 2020, [
  ready("mirror-version", 90, 1920, "sdr", [
    track("mirror-a", "audio", "heb", { default: true, title: "\u202Bראשי\u202C" }),
    track("mirror-b", "audio", "heb", { title: "\u05E4\u05E8\u05E9\u05E0\u05D5\u05EA" }),
  ]),
], "\u202Eтuc s’rotcerid"));

function getTitle(request: IncomingMessage, response: ServerResponse, id: string) {
  if (!signedIn(request)) return refuse(response, "not-signed-in");
  const details = titleDetails.get(id.toLowerCase()) ?? titleDetails.get(id);
  if (!details) return refuse(response, "title-not-found");
  json(response, 200, details);
}

function serveFile(response: ServerResponse, pathname: string) {
  const relative = pathname === "/" ? "index.html" : normalize(decodeURIComponent(pathname)).replace(/^[/\\]+/, "");
  if (relative.startsWith("..")) return refuse(response, "unknown-address");
  try {
    const file = readFileSync(join(root, relative));
    response.writeHead(200, {
      "Content-Type": types[extname(relative)] ?? "application/octet-stream",
      "Content-Security-Policy": contentSecurityPolicy,
      "Referrer-Policy": "no-referrer",
    });
    response.end(file);
  } catch {
    refuse(response, "unknown-address");
  }
}

async function handle(request: IncomingMessage, response: ServerResponse) {
  const address = new URL(request.url ?? "/", origin);
  const route = `${request.method} ${address.pathname}`;
  const query = address.searchParams;
  switch (route) {
    case "GET /api":
      return identity(request, response);
    case "GET /api/v1/sign-in/web":
      return startWebSignIn(request, response, query);
    case "POST /api/v1/sign-in/web":
      return finishWebSignIn(request, response);
    case "GET /api/v1/me":
      return signedIn(request) ? json(response, 200, { isOperator: false }) : refuse(response, "not-signed-in");
    case "GET /api/v1/films":
      return listTitles(request, response, "films", query);
    case "GET /api/v1/shows":
      return listTitles(request, response, "shows", query);
    case "GET /api/v1/films/letters":
      return listLetters(request, response, "films", query);
    case "GET /api/v1/shows/letters":
      return listLetters(request, response, "shows", query);
    case "POST /api/v1/sign-out": {
      const session = signedIn(request);
      if (!session) return refuse(response, "not-signed-in");
      sessions.delete(session);
      response.writeHead(204, { ...noStore, "Set-Cookie": `${sessionCookie}=; HttpOnly; SameSite=Strict; Path=/; Max-Age=0` });
      return response.end();
    }
    // For tests: a browser already signed in, a sign-in ended at the server, and plain pages on this origin.
    case "POST /fake/session": {
      const session = random();
      const key = random();
      sessions.set(session, key);
      return json(response, 200, { session, key });
    }
    case "POST /fake/end":
      sessions.delete(query.get("session") ?? "");
      return json(response, 200, {});
    case "GET /fake/blank":
      response.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
      return response.end("<!doctype html><title>Elsewhere</title><h1>Elsewhere</h1>");
    case "GET /fake/provider":
      return provider(response, query);
    case "GET /fake/provider/done":
      return providerDone(response, query);
  }
  const titlePath = /^\/api\/v1\/titles\/([^/]+)$/.exec(address.pathname);
  if (request.method === "GET" && titlePath?.[1]) return getTitle(request, response, decodeURIComponent(titlePath[1]));
  if (address.pathname.startsWith("/api")) return refuse(response, "not-offered");
  if (request.method !== "GET") return refuse(response, "unknown-address");
  serveFile(response, address.pathname);
}

createServer((request, response) => {
  handle(request, response).catch(() => refuse(response, "failed"));
}).listen(port, "127.0.0.1");
