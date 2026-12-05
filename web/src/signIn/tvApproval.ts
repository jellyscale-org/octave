import { decodeTvApproval } from "../contract/answers.ts";
import { arrival, type Arrival } from "./arrival.ts";
import { callServer, leaveForSignIn } from "./client.ts";
import { beginProof, forgetTvCode, forgetTvOutcome, keepTvCode, keepTvOutcome, markTvCodeShown, readTvCode, readTvOutcome } from "./pageKey.ts";
import { returnAddress } from "./returnAddress.ts";

// Approving a TV from this browser: look its code up, then prove who the person is at the sign-in page for that
// one code, and come back to approve it with that proof. The code and the proof never reach a log, a screen
// other than the approval page, or the address bar; the proof is sent once, to the server's own origin.

const useSample = import.meta.env.DEV || import.meta.env.VITE_SAMPLE_DATA === "true";

// What the TV said it is: untrusted text, shown only as plain text.
export interface TvDevice {
  code: string;
  app: string;
  name: string | null;
}

export type Found =
  | { kind: "found"; device: TvDevice }
  | { kind: "code-ended" }
  | { kind: "refused"; reason: string; action: string }
  | { kind: "no-answer" };

// The approval's outcomes, as the design names them.
const outcomes = ["done", "declined", "not-approved", "not-let-in", "account-off", "provider-down", "code-ran-out"] as const;
export type Outcome = (typeof outcomes)[number];

export interface Approved {
  outcome: Outcome;
  device: TvDevice;
}

export { forgetTvCode, forgetTvOutcome, keepTvCode, readTvCode };

// Kept for this tab, so a reload shows the outcome again and sends nothing.
export function keepOutcome({ outcome, device }: Approved): void {
  keepTvOutcome({ outcome, ...device });
}

export function keptOutcome(): Approved | null {
  const kept = readTvOutcome();
  const outcome = outcomes.find((known) => known === kept?.outcome);
  if (!kept || !outcome) return null;
  return { outcome, device: { code: kept.code, app: kept.app, name: kept.name } };
}

const sampleDevice = { app: "android-tv", name: "Living room TV" };

export async function findApproval(code: string): Promise<Found> {
  if (useSample) return { kind: "found", device: { code, ...sampleDevice } };
  markTvCodeShown();
  const answer = await callServer("findTvApproval", { code });
  if (answer.kind === "no-answer" || answer.kind === "foreign") return { kind: "no-answer" };
  if (answer.kind === "refused") {
    if (answer.refusal.reason === "code-ended") return { kind: "code-ended" };
    return { kind: "refused", reason: answer.refusal.reason, action: answer.refusal.action };
  }
  try {
    const { app, name } = decodeTvApproval(answer.body);
    // The code to match is the one this page asked about, whatever else came back.
    return { kind: "found", device: { code, app, name } };
  } catch {
    return { kind: "no-answer" };
  }
}

// Leaves for the sign-in page to prove who the person is for this code. A sample build has no server: its
// approval is done at once. "failed" when the trip can't start; then nothing was approved.
export async function startProof(device: TvDevice, askDevice: boolean): Promise<"leaving" | "done" | "failed"> {
  if (useSample) return "done";
  const trip = await beginProof(device.code, device, askDevice);
  if (!trip) return "failed";
  // Back to this page's own folder: the trip carries the route, so the return address needs no code.
  const returnTo = returnAddress(window.location.pathname, "");
  return leaveForSignIn(trip.challenge, trip.state, returnTo, device.code) ? "leaving" : "failed";
}

// The person's own proof, refused at the sign-in page: who isn't let in, whose account is off, and a sign-in
// service that isn't answering each say so; anything else approved nothing.
function refusedProof(reason: string): Outcome {
  if (reason === "no-access") return "not-let-in";
  if (reason === "account-off") return "account-off";
  if (reason === "provider-unavailable") return "provider-down";
  return "not-approved";
}

async function approveWith(code: string, proof: string): Promise<Outcome> {
  const answer = await callServer("approveTvSignIn", { code, body: { proof } });
  if (answer.kind === "ok") return "done";
  if (answer.kind === "refused" && answer.refusal.reason === "code-ended") return "code-ran-out";
  return "not-approved";
}

type ProofArrival = Extract<Arrival, { kind: "proof" | "proof-refused" }>;

function proofArrival(): ProofArrival | null {
  return arrival.kind === "proof" || arrival.kind === "proof-refused" ? arrival : null;
}

let finishing: Promise<Approved> | null = null;
let finished = false;

// Back from proving who the person is, with the outcome not yet known.
export function backFromProof(): boolean {
  return proofArrival() !== null && !finished;
}

async function finish(back: ProofArrival): Promise<Approved> {
  const { trip } = back;
  const device = { code: trip.code, app: trip.app, name: trip.name };
  const outcome = back.kind === "proof" ? await approveWith(trip.code, back.proof) : refusedProof(back.reason);
  const approved = { outcome, device };
  keepOutcome(approved);
  finished = true;
  return approved;
}

// The proof this page came back with, sent once however often it is asked for.
export function finishProof(): Promise<Approved> | null {
  const back = proofArrival();
  if (!back) return null;
  finishing ??= finish(back);
  return finishing;
}
