import { useEffect, useState } from "react";
import type { Action, EpisodeDetails } from "../contract/models.ts";
import { getTitle, type CatalogResult, type TitleDetails } from "./catalog.ts";
import { sampleDetails } from "./sampleDetails.ts";
import { listsFromServer } from "./serverLists.ts";

// One title's details for its page: from the signed-in server, or from the sample in a sample build.

export type TitleState =
  | { status: "loading" }
  | { status: "ok"; details: TitleDetails }
  | { status: "refused"; reason: string; action: Action }
  | { status: "failed" };

function stateOf(result: CatalogResult<TitleDetails>): TitleState {
  if (result.kind === "ok") return { status: "ok", details: result.value };
  if (result.kind === "refused") return { status: "refused", reason: result.reason, action: result.action };
  return { status: "failed" };
}

function sampleState(id: string, historyOf: string | null): TitleState {
  const details = sampleDetails(id, historyOf);
  if (!details) return { status: "refused", reason: "title-not-found", action: "reload" };
  return { status: "ok", details };
}

export async function loadTitle(id: string, historyOf: string | null): Promise<TitleState> {
  if (!listsFromServer) return sampleState(id, historyOf);
  return stateOf(await getTitle(id));
}

// `attempt` changes to ask again.
export function useTitle(id: string, historyOf: string | null, attempt: number): TitleState {
  const [state, setState] = useState<{ key: string; value: TitleState }>({ key: "", value: { status: "loading" } });
  const key = `${id} ${historyOf ?? ""} ${attempt}`;
  useEffect(() => {
    let current = true;
    void loadTitle(id, historyOf).then((value) => {
      if (current) setState({ key, value });
    });
    return () => {
      current = false;
    };
  }, [id, historyOf, key]);
  return state.key === key ? state.value : { status: "loading" };
}

// At most this many episodes are asked for at once.
const episodesAtOnce = 4;

// A season's list gives no running times or tracks, so each episode wanted is asked for once, and shows when known.
export function useEpisodeDetails(ids: readonly string[], historyOf: string | null): ReadonlyMap<string, EpisodeDetails> {
  const [known, setKnown] = useState<ReadonlyMap<string, EpisodeDetails>>(new Map());
  const [asked] = useState(() => new Set<string>());
  const wanted = ids.join("\n");

  useEffect(() => {
    let current = true;
    const queue = [...new Set(wanted.split("\n"))].filter((id) => id !== "" && !asked.has(id));
    queue.forEach((id) => asked.add(id));
    // An answer already asked for is kept even after the season changes; only what wasn't asked yet is dropped.
    async function work() {
      for (let id = current ? queue.shift() : undefined; id !== undefined; id = current ? queue.shift() : undefined) {
        const state = await loadTitle(id, historyOf);
        if (state.status !== "ok" || state.details.kind !== "episode") continue;
        const details = state.details;
        setKnown((before) => new Map(before).set(id, details));
      }
    }
    for (let worker = 0; worker < episodesAtOnce; worker += 1) void work();
    return () => {
      current = false;
      queue.forEach((id) => asked.delete(id));
    };
  }, [wanted, historyOf, asked]);

  return known;
}
