import { useEffect, useState } from "react";
import type { Action, Film, LetterListLetter, Show } from "../contract/models.ts";
import { filmLetters, filmPage, showLetters, showPage, type CatalogRequest, type CatalogResult } from "./catalog.ts";
import type { BrowseKind, SortId } from "./browse.ts";
import type { DisplayTitle } from "./display.ts";

// Vite replaces this at build time: sample builds keep their invented library, every other build asks the server.
export const listsFromServer = !(import.meta.env.DEV || import.meta.env.VITE_SAMPLE_DATA === "true");

export type ServerList =
  | { status: "loading" }
  // The titles in the server's own order so far; `complete` once the last page is in.
  | { status: "ready"; titles: readonly DisplayTitle[]; complete: boolean; letters: readonly string[] | undefined }
  | { status: "refused"; reason: string; action: Action }
  | { status: "failed" };

type Problem = Extract<ServerList, { status: "refused" | "failed" }>;

const serverOrder: Record<SortId, CatalogRequest> = {
  titleAsc: { sort: "name", order: "asc" },
  titleDesc: { sort: "name", order: "desc" },
  newest: { sort: "added", order: "desc" },
  oldest: { sort: "added", order: "asc" },
};

// The most the contract allows, so a long list takes as few requests as it can.
const pageSize = 200;

// The list tells only a name, a year and whether a picture exists; everything else waits for the title's own page.
function displayed(entry: Film | Show, kind: DisplayTitle["kind"]): DisplayTitle {
  return { id: entry.id, name: entry.name, kind, year: entry.year ?? 0, minutes: 0, seed: 0, listOnly: true };
}

// The index has no place for other scripts; they file under # there, as the app files them.
function indexLetter(letter: LetterListLetter): string {
  return /^[A-Z#]$/.test(letter.letter) ? letter.letter : "#";
}

function problem<T>(result: CatalogResult<T>): Problem {
  if (result.kind === "refused") return { status: "refused", reason: result.reason, action: result.action };
  return { status: "failed" };
}

async function page(kind: BrowseKind, request: CatalogRequest): Promise<CatalogResult<{ titles: DisplayTitle[]; next: string | null }>> {
  if (kind === "films") {
    const films = await filmPage(request);
    if (films.kind !== "ok") return films;
    return { kind: "ok", value: { titles: films.value.films.map((film) => displayed(film, "film")), next: films.value.next } };
  }
  const shows = await showPage(request);
  if (shows.kind !== "ok") return shows;
  return { kind: "ok", value: { titles: shows.value.shows.map((show) => displayed(show, "show")), next: shows.value.next } };
}

// Where each letter begins is only known for the whole list; without it the index reads the titles loaded.
async function letters(kind: BrowseKind): Promise<readonly string[] | undefined> {
  const answer = kind === "films" ? await filmLetters() : await showLetters();
  if (answer.kind !== "ok") return undefined;
  return [...new Set(answer.value.map(indexLetter))];
}

// Every page in turn, each shown as it arrives, so pages are in long before the viewer scrolls to them.
export async function loadList(kind: BrowseKind, sort: SortId, report: (list: ServerList) => void, stopped: () => boolean) {
  const lettersLater = letters(kind);
  const titles: DisplayTitle[] = [];
  const asked = new Set<string>();
  let known: readonly string[] | undefined;
  let from: string | undefined;
  for (;;) {
    const answer = await page(kind, { ...serverOrder[sort], from, limit: pageSize });
    if (stopped()) return;
    if (answer.kind !== "ok") return report(problem(answer));
    titles.push(...answer.value.titles);
    known ??= await lettersLater;
    if (stopped()) return;
    const next = answer.value.next;
    // A cursor already asked for would go round the same pages for ever.
    const complete = next === null || asked.has(next);
    report({ status: "ready", titles: [...titles], complete, letters: known });
    if (complete) return;
    asked.add(next);
    from = next;
  }
}

// The server's list for one kind and order; `attempt` changes to ask again after a failure.
export function useServerList(kind: BrowseKind, sort: SortId, attempt: number): ServerList {
  const asking = `${kind} ${sort} ${attempt}`;
  const [answer, setAnswer] = useState<{ asked: string; list: ServerList } | undefined>(undefined);
  useEffect(() => {
    if (!listsFromServer) return;
    let stopped = false;
    void loadList(kind, sort, (list) => setAnswer({ asked: asking, list }), () => stopped);
    return () => {
      stopped = true;
    };
  }, [kind, sort, asking]);
  // A list for another order or an earlier try is never drawn as this one, not even for the render before it is asked.
  if (answer?.asked !== asking) return { status: "loading" };
  return answer.list;
}
