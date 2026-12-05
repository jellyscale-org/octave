import { useEffect, useState } from "react";
import { posterOutcome } from "../data/posters.ts";

// What a picture's slot shows: the picture, the plain tone while it waits to be asked for again, or no picture.
export type PictureSource =
  | { status: "showing"; address: string; attempt: number }
  | { status: "waiting" }
  | { status: "none" };

interface Loading {
  given: string | undefined;
  address: string | undefined;
  attempt: number;
  // Asking the server why the picture didn't load, then resting before trying it again.
  phase: "loading" | "asking" | "resting";
}

// Each try waits twice as long as the last, up to half a minute; after the last the slot keeps its plain tone.
const firstWait = 1_000;
const longestWait = 30_000;
const tries = 8;

function start(given: string | undefined): Loading {
  return { given, address: given, attempt: 0, phase: "loading" };
}

function waitBefore(attempt: number): number {
  return Math.min(firstWait * 2 ** attempt, longestWait);
}

// A picture that fails to load asks the server why: too busy is tried again later, and a link gone stale is
// replaced by the title's current one. Only a server's pictures fail; the sample's are part of the app.
export function usePictureSource(titleId: string, given: string | undefined): { source: PictureSource; onError: () => void } {
  const [loading, setLoading] = useState(() => start(given));
  // A new link from the server starts over.
  const current = loading.given === given ? loading : start(given);
  if (current !== loading) setLoading(current);

  const { address, attempt, phase } = current;
  useEffect(() => {
    if (phase !== "resting" || attempt >= tries) return undefined;
    const timer = window.setTimeout(() => {
      setLoading((before) => ({ ...before, attempt: before.attempt + 1, phase: "loading" }));
    }, waitBefore(attempt));
    return () => window.clearTimeout(timer);
  }, [phase, attempt]);

  const onError = () => {
    if (address === undefined) return;
    setLoading((before) => ({ ...before, phase: "asking" }));
    void posterOutcome(titleId, address).then((outcome) => {
      setLoading((before) => {
        // The slot has moved on to another link since.
        if (before.address !== address) return before;
        if (outcome.kind === "moved") return { ...before, address: outcome.address, phase: "loading" };
        if (outcome.kind === "none") return { ...before, address: undefined, phase: "loading" };
        return { ...before, phase: "resting" };
      });
    });
  };

  if (address === undefined) return { source: { status: "none" }, onError };
  if (phase !== "loading") return { source: { status: "waiting" }, onError };
  return { source: { status: "showing", address, attempt }, onError };
}
