import { useSyncExternalStore } from "react";
import { decodeIdentity, decodeMe, decodeWebDevice } from "../contract/answers.ts";
import { clearKeptAnswers } from "../data/keptAnswers.ts";
import { clearKeptColours } from "../data/keptColours.ts";
import { forgetGoingStraight, loadPreferences, savePreferences } from "../data/preferences.ts";
import { arrival } from "./arrival.ts";
import { callServer, leaveForSignIn, onSignInEnded, type Answer } from "./client.ts";
import { deviceName } from "./deviceName.ts";
import { returnAddress } from "./returnAddress.ts";
import {
  beginPending,
  canHash,
  clearOwnMark,
  forgetSignIn,
  forgetTvCode,
  forgetTvOutcome,
  isRoute,
  keepSignIn,
  leaveNotice,
  otherTabSigningIn,
  readKey,
  subscribeSignIn,
  takeNotice,
  type Notice,
  type PendingSignIn,
} from "./pageKey.ts";

// Whether this browser is signed in, and what the sign-in screen says. A sample build signs in its invented
// people without a server; every other build signs in only through the server's web sign-in.

const useSample = import.meta.env.DEV || import.meta.env.VITE_SAMPLE_DATA === "true";

export type SessionStatus =
  | "sample"
  // Asking the server whether the key this browser holds still works; nothing of anyone's shows meanwhile.
  | "checking"
  | "signed-out"
  // Leaving for the sign-in page.
  | "leaving"
  // Back from it, finishing.
  | "finishing"
  | "signed-in"
  // Signed in here, but the server didn't answer as it should.
  | "unreachable";

export type SessionNotice =
  | { kind: "signed-out" }
  | { kind: "ended" }
  | { kind: "refused"; reason: string; action: string }
  | { kind: "failed" }
  | { kind: "no-answer" }
  | { kind: "foreign" }
  | { kind: "storage-blocked" };

export interface SessionState {
  readonly status: SessionStatus;
  readonly notice: SessionNotice | null;
  // Another tab of this browser is signing in.
  readonly otherTab: boolean;
  // "Is this your own device?", only in the page load right after a sign-in completes.
  readonly askDevice: boolean;
}

function noticeOf(notice: Notice | null): SessionNotice | null {
  if (notice === null) return null;
  return notice === "signed-out" ? { kind: "signed-out" } : { kind: "ended" };
}

function problemOf(answer: Answer): SessionNotice {
  if (answer.kind === "no-answer") return { kind: "no-answer" };
  if (answer.kind === "refused") return { kind: "refused", reason: answer.refusal.reason, action: answer.refusal.action };
  return { kind: "foreign" };
}

function startingState(): SessionState {
  const quiet = { otherTab: false, askDevice: false };
  if (useSample) return { status: "sample", notice: null, ...quiet };
  const notice = noticeOf(takeNotice());
  const otherTab = otherTabSigningIn();
  if (arrival.kind === "code") return { status: "finishing", notice: null, ...quiet };
  if (arrival.kind === "refused") return { status: "signed-out", notice: { kind: "refused", reason: arrival.reason, action: arrival.action }, ...quiet, otherTab };
  if (arrival.kind === "failed") return { status: "signed-out", notice: { kind: "failed" }, ...quiet, otherTab };
  if (readKey() !== null) return { status: "checking", notice: null, ...quiet };
  return { status: "signed-out", notice, ...quiet, otherTab };
}

let state = startingState();
// Something of the person may be held in this page's memory: only a new page clears it.
let held = false;
const listeners = new Set<() => void>();

function set(patch: Partial<SessionState>) {
  state = { ...state, ...patch };
  if (state.status === "signed-in") held = true;
  listeners.forEach((listener) => listener());
}

export function subscribeSession(listener: () => void): () => void {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

export function sessionState(): SessionState {
  return state;
}

export function useSession(): SessionState {
  return useSyncExternalStore(subscribeSession, sessionState);
}

// Back, reload and other tabs show nothing of the person who left: the page is replaced, and says why.
function replaceWholePage(notice: Notice) {
  leaveNotice(notice);
  window.history.replaceState(null, "", `${window.location.pathname}${window.location.search}#/`);
  window.location.reload();
}

// The key, both times and the device's answer go; nothing else of the person is stored. A TV's code that waited
// while the sign-in ran out, never shown to anyone in this page, stays so signing in again comes back to it;
// how an approval ended always goes. (A code shown before a reload is dropped when read: see pageKey.)
function end(notice: Notice) {
  forgetSignIn();
  if (notice === "signed-out" || held) forgetTvCode();
  else forgetTvOutcome();
  forgetGoingStraight();
  clearKeptColours();
  clearKeptAnswers();
  if (held) {
    replaceWholePage(notice);
    return;
  }
  set({ status: "signed-out", notice: noticeOf(notice), askDevice: false, otherTab: otherTabSigningIn() });
}

function fail(notice: SessionNotice) {
  set({ status: "signed-out", notice, otherTab: otherTabSigningIn() });
}

// Whether the browser keeps the answer to "Is this your own device?"; if not, it isn't asked.
function canKeepAnswer(): boolean {
  return savePreferences(loadPreferences());
}

async function verify() {
  const answer = await callServer("me");
  if (state.status !== "checking") return;
  if (answer.kind === "refused" && answer.refusal.reason === "not-signed-in") {
    end("ended");
    return;
  }
  if (answer.kind !== "ok") {
    set({ status: "unreachable", notice: problemOf(answer) });
    return;
  }
  try {
    decodeMe(answer.body);
  } catch {
    set({ status: "unreachable", notice: { kind: "foreign" } });
    return;
  }
  set({ status: "signed-in", notice: null, otherTab: false, askDevice: state.askDevice || askedAfterApproval() });
}

// A sign-in started to approve a TV asks whose device this is after the approval's outcome, which comes back
// from proving who the person is in a new page load. Only the page load's first check asks.
let askAfterApproval = arrival.kind === "proof" || arrival.kind === "proof-refused" ? arrival.trip.askDevice : false;

function askedAfterApproval(): boolean {
  const asked = askAfterApproval && canKeepAnswer();
  askAfterApproval = false;
  return asked;
}

function signedInAtOf(body: unknown): number | null {
  try {
    const time = Date.parse(decodeWebDevice(body).device.signedInAt);
    return Number.isFinite(time) ? time : Date.now();
  } catch {
    return null;
  }
}

async function finish(code: string, pending: PendingSignIn) {
  const name = deviceName(navigator.userAgent, navigator.maxTouchPoints);
  const body = name ? { code, pageKey: pending.key, name } : { code, pageKey: pending.key };
  const answer = await callServer("finishWebSignIn", { key: pending.key, body });
  if (answer.kind !== "ok") {
    fail(problemOf(answer));
    return;
  }
  const signedInAt = signedInAtOf(answer.body);
  if (signedInAt === null || !keepSignIn(pending.key, signedInAt)) {
    // Signed in at the server, but not here: end it there too, so nothing lingers.
    void callServer("signOut", { key: pending.key });
    fail(signedInAt === null ? { kind: "foreign" } : { kind: "storage-blocked" });
    return;
  }
  // A new sign-in, perhaps to another server, never inherits an earlier person's answer or what they browsed.
  forgetGoingStraight();
  clearKeptColours();
  clearKeptAnswers();
  set({ status: "signed-in", notice: null, otherTab: false, askDevice: canKeepAnswer() });
}

function identityProblem(answer: Answer): SessionNotice | null {
  if (answer.kind !== "ok") return problemOf(answer);
  try {
    const version = decodeIdentity(answer.body).versions.find((served) => served.version === "v1");
    const offers = version !== undefined && ["webSignIn", "finishWebSignIn"].every((name) => version.operations.includes(name));
    return offers ? null : { kind: "refused", reason: "not-offered", action: "ask-operator" };
  } catch {
    return { kind: "foreign" };
  }
}

// The page to come back to: a route inside the app, which the return address can't carry.
function currentRoute(): string {
  const route = window.location.hash.slice(1);
  return isRoute(route) ? route : "/";
}

// Only a press starts this. It checks the server is there and can sign in a browser before leaving.
export async function startSignIn(): Promise<void> {
  if (state.status !== "signed-out") return;
  set({ status: "leaving", notice: null });
  if (!canHash()) {
    fail({ kind: "failed" });
    return;
  }
  const problem = identityProblem(await callServer("identity"));
  if (problem) {
    fail(problem);
    return;
  }
  const pending = await beginPending(currentRoute());
  if (!pending) {
    fail({ kind: "storage-blocked" });
    return;
  }
  if (!leaveForSignIn(pending.challenge, pending.state, returnAddress(window.location.pathname, window.location.search))) fail({ kind: "failed" });
}

// The person's own proof said they are no longer let in, or their account is off: Sign in asks who they are
// again, as a new sign-in that comes back to the TV's approval. Leaving replaces the page; if it can't leave,
// the sign-in ends here as any other does.
export async function signInAfresh(): Promise<void> {
  if (state.status !== "signed-in") return;
  set({ status: "leaving", notice: null });
  await callServer("signOut");
  forgetSignIn();
  forgetGoingStraight();
  clearKeptColours();
  clearKeptAnswers();
  const pending = canHash() ? await beginPending(currentRoute()) : null;
  if (pending && leaveForSignIn(pending.challenge, pending.state, returnAddress(window.location.pathname, window.location.search))) return;
  end("signed-out");
}

// Signs out at the server, then forgets everything here whatever it answered.
export async function signOut(): Promise<void> {
  if (state.status !== "signed-in") return;
  await callServer("signOut");
  end("signed-out");
}

export function answerDeviceQuestion(): void {
  set({ askDevice: false });
}

export function tryAgain(): void {
  if (state.status !== "unreachable") return;
  set({ status: "checking", notice: null });
  void verify();
}

// Before the browser keeps the page in its back-forward cache: nothing of the person stays drawn.
export function hideForCache(): void {
  if (state.status === "signed-in" || state.status === "unreachable") set({ status: "checking" });
}

// Restored from the back-forward cache: the server says whether this browser is still signed in before anything shows.
export function checkAfterRestore(): void {
  if (state.status === "leaving") {
    clearOwnMark();
    set({ status: "signed-out", notice: null, otherTab: otherTabSigningIn() });
    return;
  }
  if (!held && state.status !== "checking") return;
  if (readKey() === null) {
    end("signed-out");
    return;
  }
  set({ status: "checking", notice: null });
  void verify();
}

// Another tab signed in, signed out, or started or finished signing in.
function otherTabChanged() {
  const otherTab = otherTabSigningIn();
  if (otherTab !== state.otherTab) set({ otherTab });
  const key = readKey();
  if (key === null && held) {
    end("signed-out");
    return;
  }
  if (key === null || state.status !== "signed-out") return;
  set({ status: "checking", notice: null, otherTab: false });
  void verify();
}

if (!useSample) {
  onSignInEnded(() => end("ended"));
  subscribeSignIn(otherTabChanged);
  if (arrival.kind === "code") void finish(arrival.code, arrival.pending);
  else if (state.status === "checking") void verify();
}
