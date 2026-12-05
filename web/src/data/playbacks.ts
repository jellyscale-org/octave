import { decodePlayback, nextAction } from "../contract/answers.ts";
import type { Action, PlayRequest, Playback, PlaybackReport } from "../contract/models.ts";
import { callServer } from "../signIn/client.ts";
import { decoded, type CatalogResult } from "./catalog.ts";

// Play, its reports and its end, through the one client. The answer's link is secret: nothing here keeps or logs it.

export type ReportResult =
  | { kind: "live" }
  | { kind: "refused"; reason: string; action: Action }
  // No answer, or one the contract does not describe: the next report tries again.
  | { kind: "failed" };

export async function startPlayback(request: PlayRequest): Promise<CatalogResult<Playback>> {
  return decoded(await callServer("startPlayback", { body: request }), decodePlayback);
}

export async function reportPlayback(playbackId: string, report: PlaybackReport, keepalive = false): Promise<ReportResult> {
  const answer = await callServer("reportPlayback", { playbackId, body: report, keepalive });
  if (answer.kind === "ok") return { kind: "live" };
  if (answer.kind === "refused") return { kind: "refused", reason: answer.refusal.reason, action: nextAction(answer.refusal) };
  return { kind: "failed" };
}

// The answer changes nothing the app does next, so it is not read.
export async function endPlayback(playbackId: string, keepalive = false): Promise<void> {
  await callServer("endPlayback", { playbackId, keepalive });
}
