import { decodeFilmList, decodeLetterList, decodeShowList, nextAction } from "../contract/answers.ts";
import type { Action, Film, FilmList, LetterListLetter, Show, ShowList } from "../contract/models.ts";
import { callServer, type Answer } from "../signIn/client.ts";

// The films and shows the signed-in viewer may see, and where their letters begin.

export type CatalogSort = "name" | "year" | "added";
export type CatalogOrder = "asc" | "desc";

export interface CatalogRequest {
  sort?: CatalogSort;
  order?: CatalogOrder;
  // The server's own cursor: the page starts at it, inclusive.
  from?: string;
  // How many entries a page holds at most.
  limit?: number;
}

export type CatalogResult<T> =
  | { kind: "ok"; value: T }
  | { kind: "refused"; reason: string; action: Action }
  // The server answered as something else, or not at all.
  | { kind: "failed" };

// The contract asks for one of each name, exactly as it names it.
function listQuery(request: CatalogRequest): Record<string, string> {
  const query: Record<string, string> = {};
  if (request.sort !== undefined) query.sort = request.sort;
  if (request.order !== undefined) query.order = request.order;
  if (request.from !== undefined) query.from = request.from;
  // A page holds 1 to 200 entries; any other number is an invalid request, so the server's own default stands.
  if (request.limit !== undefined && Number.isInteger(request.limit) && request.limit >= 1 && request.limit <= 200) {
    query.limit = String(request.limit);
  }
  return query;
}

// An answer the contract does not describe is not a crash: it is a failure to show anything.
function decoded<T>(answer: Answer, decode: (body: unknown) => T): CatalogResult<T> {
  if (answer.kind === "ok") {
    try {
      return { kind: "ok", value: decode(answer.body) };
    } catch {
      return { kind: "failed" };
    }
  }
  if (answer.kind === "refused") {
    return { kind: "refused", reason: answer.refusal.reason, action: nextAction(answer.refusal) };
  }
  return { kind: "failed" };
}

export async function filmPage(request: CatalogRequest = {}): Promise<CatalogResult<FilmList>> {
  return decoded(await callServer("listFilms", { query: listQuery(request) }), decodeFilmList);
}

export async function showPage(request: CatalogRequest = {}): Promise<CatalogResult<ShowList>> {
  return decoded(await callServer("listShows", { query: listQuery(request) }), decodeShowList);
}

// Every film, page by page: the server's cursor goes back as from until the list ends.
export async function allFilms(request: CatalogRequest = {}): Promise<CatalogResult<readonly Film[]>> {
  const films: Film[] = [];
  const asked = new Set<string>();
  let from = request.from;
  for (;;) {
    if (from !== undefined) asked.add(from);
    const page = await filmPage({ ...request, from });
    if (page.kind !== "ok") return page;
    films.push(...page.value.films);
    const next = page.value.next;
    // A cursor already asked for would go round the same pages for ever.
    if (next === null || asked.has(next)) return { kind: "ok", value: films };
    from = next;
  }
}

export async function allShows(request: CatalogRequest = {}): Promise<CatalogResult<readonly Show[]>> {
  const shows: Show[] = [];
  const asked = new Set<string>();
  let from = request.from;
  for (;;) {
    if (from !== undefined) asked.add(from);
    const page = await showPage({ ...request, from });
    if (page.kind !== "ok") return page;
    shows.push(...page.value.shows);
    const next = page.value.next;
    if (next === null || asked.has(next)) return { kind: "ok", value: shows };
    from = next;
  }
}

// Where each first letter begins, for a jump into the list in name order.
export async function filmLetters(order: CatalogOrder = "asc"): Promise<CatalogResult<readonly LetterListLetter[]>> {
  const letters = decoded(await callServer("listFilmLetters", { query: { order } }), decodeLetterList);
  if (letters.kind !== "ok") return letters;
  return { kind: "ok", value: letters.value.letters };
}

export async function showLetters(order: CatalogOrder = "asc"): Promise<CatalogResult<readonly LetterListLetter[]>> {
  const letters = decoded(await callServer("listShowLetters", { query: { order } }), decodeLetterList);
  if (letters.kind !== "ok") return letters;
  return { kind: "ok", value: letters.value.letters };
}
