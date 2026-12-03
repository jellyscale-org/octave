// The one module that keeps the page key: half of a web sign-in, useless without the HttpOnly cookie,
// and handled as a token. It lives only in this origin's own storage, and nothing here logs, shows or
// puts it in an address. Everything else about a sign-in reaches storage only through this module.

const signInName = "octave.web.sign-in";
const markName = "octave.web.sign-in.mark";
const pendingName = "octave.web.sign-in.pending";
const noticeName = "octave.web.sign-in.notice";

const minute = 60_000;
// The server's pending sign-in lasts ten minutes; a mark or a pending sign-in older than that is over.
const pendingLife = 10 * minute;
// The time of the last accepted request is written at most this often.
const acceptedEvery = 5 * minute;

// 32 random bytes in unpadded base64url; a state the same way.
const pageKeyPattern = /^[A-Za-z0-9_-]{43}$/;
const statePattern = /^[A-Za-z0-9._~-]{43,128}$/;

export interface StoredSignIn {
  key: string;
  signedInAt: number;
  lastAcceptedAt: number;
}

export interface PendingSignIn {
  key: string;
  state: string;
  challenge: string;
  // The page asked for: a route inside the app, kept here because the return address can't carry a fragment.
  route: string;
  markId: string;
  startedAt: number;
}

// What a page loaded after a sign-in ended says, read once.
export type Notice = "signed-out" | "ended";
const notices: readonly Notice[] = ["signed-out", "ended"];

function record(value: unknown): Record<string, unknown> | null {
  if (typeof value !== "object" || value === null || Array.isArray(value)) return null;
  return value as Record<string, unknown>;
}

function parse(text: string | null): Record<string, unknown> | null {
  if (text === null) return null;
  try {
    return record(JSON.parse(text));
  } catch {
    return null;
  }
}

function time(value: unknown): number | null {
  return typeof value === "number" && Number.isFinite(value) ? value : null;
}

function base64url(bytes: Uint8Array): string {
  return btoa(String.fromCharCode(...bytes)).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}

function randomText(): string {
  return base64url(crypto.getRandomValues(new Uint8Array(32)));
}

// A route Octave itself made: one leading slash, and nothing that could leave the app.
export function isRoute(value: unknown): value is string {
  return typeof value === "string" && value.startsWith("/") && !value.startsWith("//") && !value.includes("\\") && value.length <= 1024;
}

function readLocal(name: string): string | null {
  try {
    return localStorage.getItem(name);
  } catch {
    return null;
  }
}

function removeLocal(name: string): void {
  try {
    localStorage.removeItem(name);
  } catch {
    // Storage that can't be written holds nothing to remove.
  }
}

function removeSession(name: string): void {
  try {
    sessionStorage.removeItem(name);
  } catch {
    // As above.
  }
}

export function readSignIn(): StoredSignIn | null {
  const stored = parse(readLocal(signInName));
  if (!stored) return null;
  const key = stored["key"];
  const signedInAt = time(stored["signedInAt"]);
  const lastAcceptedAt = time(stored["lastAcceptedAt"]);
  if (typeof key !== "string" || !pageKeyPattern.test(key) || signedInAt === null || lastAcceptedAt === null) return null;
  return { key, signedInAt, lastAcceptedAt };
}

// Read afresh for every request, so a key another tab wrote is the one sent.
export function readKey(): string | null {
  return readSignIn()?.key ?? null;
}

function writeSignIn(signIn: StoredSignIn): boolean {
  try {
    localStorage.setItem(signInName, JSON.stringify(signIn));
    return true;
  } catch {
    return false;
  }
}

// False when the browser won't keep it: then nothing is signed in here.
export function keepSignIn(key: string, signedInAt: number): boolean {
  if (!pageKeyPattern.test(key)) return false;
  return writeSignIn({ key, signedInAt, lastAcceptedAt: Date.now() });
}

// The server accepted a request that carried this key: note when, every few minutes at most.
export function noteAccepted(key: string): void {
  const stored = readSignIn();
  if (!stored || stored.key !== key) return;
  const now = Date.now();
  if (now - stored.lastAcceptedAt < acceptedEvery) return;
  writeSignIn({ ...stored, lastAcceptedAt: now });
}

// The key, both times and any sign-in under way in this tab.
export function forgetSignIn(): void {
  removeOwnMark();
  removeLocal(signInName);
  removeSession(pendingName);
}

// Hashing needs a secure context; without it no sign-in can start.
export function canHash(): boolean {
  return globalThis.crypto?.subtle !== undefined;
}

function readSession(name: string): string | null {
  try {
    return sessionStorage.getItem(name);
  } catch {
    return null;
  }
}

function readPending(): PendingSignIn | null {
  const pending = parse(readSession(pendingName));
  if (!pending) return null;
  const { key, state, challenge, route, markId } = pending;
  const startedAt = time(pending["startedAt"]);
  if (typeof key !== "string" || !pageKeyPattern.test(key)) return null;
  if (typeof state !== "string" || !statePattern.test(state)) return null;
  if (typeof challenge !== "string" || typeof markId !== "string" || !isRoute(route) || startedAt === null) return null;
  if (Date.now() - startedAt > pendingLife) return null;
  return { key, state, challenge, route, markId, startedAt };
}

async function challengeOf(key: string): Promise<string> {
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(key));
  return base64url(new Uint8Array(digest));
}

// A new key and state for each sign-in, kept in this tab until it finishes, and the two-tab mark.
// Null when the browser won't store them: then no sign-in starts.
export async function beginPending(route: string): Promise<PendingSignIn | null> {
  if (!isRoute(route)) return null;
  const key = randomText();
  const pending: PendingSignIn = {
    key,
    state: randomText(),
    challenge: await challengeOf(key),
    route,
    markId: randomText(),
    startedAt: Date.now(),
  };
  try {
    sessionStorage.setItem(pendingName, JSON.stringify(pending));
    localStorage.setItem(markName, JSON.stringify({ id: pending.markId, at: pending.startedAt }));
    return pending;
  } catch {
    removeSession(pendingName);
    return null;
  }
}

// This tab's pending sign-in, taken once and only by its own state; anything else leaves it as it was.
export function takePending(state: string): PendingSignIn | null {
  const pending = readPending();
  if (!pending || pending.state !== state) return null;
  removeSession(pendingName);
  removeOwnMark(pending.markId);
  return pending;
}

function readMark(): { id: string; at: number } | null {
  const mark = parse(readLocal(markName));
  const at = time(mark?.["at"]);
  const id = mark?.["id"];
  if (typeof id !== "string" || at === null) return null;
  return { id, at };
}

function removeOwnMark(markId = readPending()?.markId): void {
  const mark = readMark();
  if (mark && mark.id === markId) removeLocal(markName);
}

// This tab's sign-in didn't go ahead: other tabs needn't wait for it.
export function clearOwnMark(): void {
  removeOwnMark();
}

// Another tab started a sign-in under ten minutes ago and hasn't finished.
export function otherTabSigningIn(): boolean {
  const mark = readMark();
  if (!mark || Date.now() - mark.at > pendingLife) return false;
  return mark.id !== readPending()?.markId;
}

export function leaveNotice(notice: Notice): void {
  try {
    sessionStorage.setItem(noticeName, notice);
  } catch {
    // Without storage the next page simply says nothing.
  }
}

export function takeNotice(): Notice | null {
  const text = readSession(noticeName);
  removeSession(noticeName);
  return notices.find((notice) => notice === text) ?? null;
}

// Another tab signed in, signed out or started signing in.
export function subscribeSignIn(onChange: () => void): () => void {
  function update(event: StorageEvent) {
    if (event.key !== signInName && event.key !== markName && event.key !== null) return;
    onChange();
  }
  window.addEventListener("storage", update);
  return () => window.removeEventListener("storage", update);
}
