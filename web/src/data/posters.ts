import { askPoster, posterAddress } from "../signIn/client.ts";
import { getTitle } from "./catalog.ts";
import type { TitleArt } from "./display.ts";

// What to do after a server's poster didn't load: try it again later, use the title's new link, or show none.
export type PosterOutcome =
  | { kind: "retry" }
  | { kind: "moved"; address: string }
  | { kind: "none" };

// A null poster, or a link off this origin, is no poster.
export function posterArt(poster: string | null): TitleArt | undefined {
  const address = poster === null ? undefined : posterAddress(poster);
  return address === undefined ? undefined : { poster: address };
}

// An old link answers picture-not-found: the title's details give the current one.
async function reloadedPoster(titleId: string, stale: string): Promise<PosterOutcome> {
  const title = await getTitle(titleId);
  if (title.kind === "refused" && title.action === "retry") return { kind: "retry" };
  if (title.kind !== "ok") return { kind: "none" };
  if (title.value.kind !== "film" && title.value.kind !== "show") return { kind: "none" };
  const fresh = posterArt(title.value.poster)?.poster;
  if (fresh === undefined || fresh === stale) return { kind: "none" };
  return { kind: "moved", address: fresh };
}

export async function posterOutcome(titleId: string, address: string): Promise<PosterOutcome> {
  const answer = await askPoster(address);
  // The server answers now, or the connection dropped: the picture may load next time.
  if (answer.kind === "ok" || answer.kind === "no-answer") return { kind: "retry" };
  if (answer.kind === "foreign") return { kind: "none" };
  if (answer.refusal.reason === "picture-not-found") return reloadedPoster(titleId, address);
  // too-busy, unavailable and failed are retried, never taken as no poster.
  if (answer.refusal.action === "retry") return { kind: "retry" };
  return { kind: "none" };
}
