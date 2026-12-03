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
  if (address.pathname.startsWith("/api")) return refuse(response, "not-offered");
  if (request.method !== "GET") return refuse(response, "unknown-address");
  serveFile(response, address.pathname);
}

createServer((request, response) => {
  handle(request, response).catch(() => refuse(response, "failed"));
}).listen(port, "127.0.0.1");
