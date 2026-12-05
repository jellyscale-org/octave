import { useEffect, useState } from "react";
import { decodeContinueWatching } from "../contract/answers.ts";
import type { ContinueWatchingEntry, Episode } from "../contract/models.ts";
import { callServer } from "../signIn/client.ts";
import { decoded, type CatalogResult } from "./catalog.ts";
import type { DisplayTitle, Place } from "./display.ts";
import { displayed, problemOf, type ListProblem } from "./serverLists.ts";
import { episodeNumbers, episodeTitle, spansNumbers } from "./titleDetails.ts";
import { untrusted } from "./untrusted.ts";
import { words } from "../words.ts";

// Continue watching from the server: films, each show at its next or part-way episode, and part-way specials,
// newest first. Play with no start carries on from the server's place.

export type ContinueShelf =
  | { status: "loading" }
  | { status: "ready"; titles: readonly DisplayTitle[] }
  | ListProblem;

// An episode with one plain number in a numbered season reads "Season 2, episode 4"; any other by its own name.
function episodeWords(episode: Episode): { short: string; long: string } {
  const named = episodeTitle(episode);
  const numbers = episodeNumbers(episode);
  if (episode.seasonSpecials || numbers === undefined || spansNumbers(episode)) return { short: named, long: named };
  const values = { season: episode.seasonNumber, episode: numbers };
  const short = words["format.episodeShort"](values);
  const name = untrusted(episode.name);
  if (!name) return { short, long: words["format.seasonEpisode"](values) };
  return { short, long: words["format.episodeLong"]({ ...values, title: name }) };
}

// The progress is drawn only when the server knows the length, on the same clock as the place.
function placeOf(entry: ContinueWatchingEntry): Place | undefined {
  if (entry.lengthMs === null || entry.lengthMs <= 0 || entry.positionMs <= 0) return undefined;
  const leftMs = Math.max(0, entry.lengthMs - entry.positionMs);
  return { durationMinutes: Math.max(1, Math.round(entry.lengthMs / 60_000)), leftMinutes: Math.ceil(leftMs / 60_000) };
}

function entryTitle(entry: ContinueWatchingEntry): DisplayTitle | undefined {
  const started = entry.positionMs > 0;
  const place = placeOf(entry);
  if (entry.film) return { ...displayed(entry.film, "film"), place, resume: { playId: entry.film.id, started } };
  if (!entry.show || !entry.episode) return undefined;
  const episode = episodeWords(entry.episode);
  return { ...displayed(entry.show, "show"), place, resume: { playId: entry.episode.id, started, episode } };
}

// Every page, from the start: watching between pages can move a title, so one that comes again is shown once.
export async function continueWatching(): Promise<CatalogResult<DisplayTitle[]>> {
  const titles: DisplayTitle[] = [];
  const seen = new Set<string>();
  const asked = new Set<string>();
  let from: string | undefined;
  for (;;) {
    const query: Record<string, string> = from === undefined ? {} : { from };
    const page = decoded(await callServer("listContinueWatching", { query }), decodeContinueWatching);
    if (page.kind !== "ok") return page;
    for (const title of page.value.entries.map(entryTitle)) {
      if (!title?.resume || seen.has(title.resume.playId)) continue;
      seen.add(title.resume.playId);
      titles.push(title);
    }
    const next = page.value.next;
    // A cursor already asked for would go round the same pages for ever.
    if (next === null || asked.has(next)) return { kind: "ok", value: titles };
    asked.add(next);
    from = next;
  }
}

// Nothing is asked while no one's history may show. `attempt` changes to ask again.
export function useContinueWatching(historyOf: string | null, attempt: number): ContinueShelf {
  const key = `${historyOf ?? ""} ${attempt}`;
  const [answer, setAnswer] = useState<{ key: string; shelf: ContinueShelf }>();

  useEffect(() => {
    if (historyOf === null) return;
    let current = true;
    void continueWatching().then((result) => {
      if (!current) return;
      if (result.kind !== "ok") return setAnswer({ key, shelf: problemOf(result) });
      setAnswer({ key, shelf: { status: "ready", titles: result.value } });
    });
    return () => {
      current = false;
    };
  }, [historyOf, key]);

  if (historyOf === null) return { status: "ready", titles: [] };
  if (answer?.key !== key) return { status: "loading" };
  return answer.shelf;
}
