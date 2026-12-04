import { useEffect, useState, useSyncExternalStore } from "react";
import type { Action, Film, LetterListLetter, Show } from "../contract/models.ts";
import { filmLetters, filmPage, showLetters, showPage, type CatalogOrder, type CatalogRequest, type CatalogResult } from "./catalog.ts";
import { letterOf, type BrowseKind, type SortId } from "./browse.ts";
import type { DisplayTitle } from "./display.ts";

// Vite replaces this at build time: sample builds keep their invented library, every other build asks the server.
export const listsFromServer = !(import.meta.env.DEV || import.meta.env.VITE_SAMPLE_DATA === "true");

export type ListProblem =
  | { status: "refused"; reason: string; action: Action }
  | { status: "failed" };

export type ServerList =
  | { status: "loading" }
  // The titles loaded so far, in the server's order. The array grows in place; `version` says it changed.
  | {
    status: "ready";
    titles: readonly DisplayTitle[];
    version: number;
    complete: boolean;
    letters: readonly string[] | undefined;
    // A later page that failed: what is shown stays, with a way to ask again.
    pageProblem: ListProblem | undefined;
  }
  | ListProblem;

const serverOrder: Record<SortId, Required<Pick<CatalogRequest, "sort" | "order">>> = {
  titleAsc: { sort: "name", order: "asc" },
  titleDesc: { sort: "name", order: "desc" },
  newest: { sort: "added", order: "desc" },
  oldest: { sort: "added", order: "asc" },
};

const pageSize = 100;

// A stretch of the list loaded from one cursor: the start, or where a letter begins.
interface Run {
  letter: string | undefined;
  titles: DisplayTitle[];
  next: string | null;
  // The cursor of the page last asked for, to ask again after it failed.
  resume: string | undefined;
  asked: Set<string>;
  loading: boolean;
  problem: ListProblem | undefined;
}

// The list tells only a name, a year and whether a picture exists; everything else waits for the title's own page.
function displayed(entry: Film | Show, kind: DisplayTitle["kind"]): DisplayTitle {
  return { id: entry.id, name: entry.name, kind, year: entry.year ?? 0, minutes: 0, seed: 0, listOnly: true };
}

// The index has no place for other scripts; they file under # there, as the app files them.
function indexLetter(letter: string): string {
  return /^[A-Z#]$/.test(letter) ? letter : "#";
}

function problemOf<T>(result: CatalogResult<T>): ListProblem {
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

async function letterStarts(kind: BrowseKind, order: CatalogOrder): Promise<readonly LetterListLetter[] | undefined> {
  const answer = kind === "films" ? await filmLetters(order) : await showLetters(order);
  return answer.kind === "ok" ? answer.value : undefined;
}

// One list for one kind and order. Pages load only as the viewer nears a stretch's end; a letter not loaded yet
// starts its own stretch at the server's cursor for it, and the stretches join where they meet.
export class ListLoader {
  private readonly runs: Run[] = [];
  private readonly titles: DisplayTitle[] = [];
  // Which stretch holds each title loaded.
  private readonly owner = new Map<string, Run>();
  private starts: readonly LetterListLetter[] | undefined;
  private range = { visible: 0, last: 0, anchor: 0 };
  // With no letter positions, a letter is found by loading on until it appears.
  private seeking = false;
  private stopped = false;
  private version = 0;
  private problem: ListProblem | undefined;
  private firstPageIn = false;
  // A letter chosen before the first page and the letters' places are in.
  private wanted: string | undefined;
  private startsKnown: Promise<void> = Promise.resolve();
  snapshot: ServerList = { status: "loading" };
  private readonly listeners = new Set<() => void>();

  private readonly kind: BrowseKind;
  private readonly sort: SortId;
  readonly key: string;

  constructor(kind: BrowseKind, sort: SortId, key: string) {
    this.kind = kind;
    this.sort = sort;
    this.key = key;
  }

  subscribe = (listener: () => void) => {
    this.listeners.add(listener);
    return () => this.listeners.delete(listener);
  };

  read = () => this.snapshot;

  async start() {
    const order = serverOrder[this.sort];
    // Letter positions belong to name order; in another order they only say which letters have titles.
    const startsLater = letterStarts(this.kind, order.sort === "name" ? order.order : "asc");
    this.startsKnown = startsLater.then((starts) => {
      this.starts = starts;
    });
    const head: Run = { letter: undefined, titles: [], next: null, resume: undefined, asked: new Set(), loading: false, problem: undefined };
    this.runs.push(head);
    await this.load(head, undefined);
  }

  stop() {
    this.stopped = true;
  }

  // The viewer sees titles from `visible`, has cards mounted up to `last`, and is looking at `anchor`.
  reach = (visible: number, last: number, anchor: number) => {
    this.range = { visible, last, anchor };
    this.check();
  };

  retry = () => {
    for (const run of this.runs) {
      if (!run.problem) continue;
      run.problem = undefined;
      void this.load(run, run.resume);
    }
  };

  // Starts loading at the letter if no title of it is loaded yet.
  jump(letter: string) {
    if (this.stopped) return;
    if (!this.firstPageIn) {
      this.wanted = letter;
      return;
    }
    if (this.titles.some((title) => letterOf(title) === letter)) return;
    const named = serverOrder[this.sort].sort === "name";
    const start = this.starts?.find((entry) => indexLetter(entry.letter) === letter);
    if (!named || !start) {
      this.seeking = true;
      this.check();
      return;
    }
    this.startRun(start);
  }

  private startRun(start: LetterListLetter) {
    if (this.runs.some((run) => run.letter === start.letter)) return;
    const run: Run = { letter: start.letter, titles: [], next: null, resume: undefined, asked: new Set(), loading: false, problem: undefined };
    this.runs.splice(this.runIndexFor(start.letter), 0, run);
    void this.load(run, start.from);
  }

  private runIndexFor(letter: string): number {
    const order = this.starts?.map((entry) => entry.letter) ?? [];
    const position = order.indexOf(letter);
    const after = this.runs.findIndex((run) => run.letter !== undefined && order.indexOf(run.letter) > position);
    return after < 0 ? this.runs.length : after;
  }

  private offset(target: Run): number {
    let offset = 0;
    for (const run of this.runs) {
      if (run === target) return offset;
      offset += run.titles.length;
    }
    return offset;
  }

  // A stretch's end in view loads on: looking at it from above, the stretch goes on below; looking up at it from
  // the stretch after it, the letter before that one fills in above, since cursors only run forward.
  private check() {
    if (this.stopped) return;
    const { visible, last, anchor } = this.range;
    this.runs.forEach((run, index) => {
      if (run.next === null || run.loading || run.problem) return;
      const end = this.offset(run) + run.titles.length - 1;
      if (this.seeking && index === 0) return void this.load(run, run.next);
      if (end < visible || end > last) return;
      const following = this.runs[index + 1];
      const before = following && anchor > end ? this.letterBefore(following) : undefined;
      if (before && before.letter !== run.letter) return this.startRun(before);
      void this.load(run, run.next);
    });
  }

  private letterBefore(run: Run): LetterListLetter | undefined {
    const position = this.starts?.findIndex((entry) => entry.letter === run.letter) ?? -1;
    return position > 0 ? this.starts?.[position - 1] : undefined;
  }

  private async load(run: Run, from: string | undefined) {
    if (from !== undefined) run.asked.add(from);
    run.resume = from;
    run.loading = true;
    const answer = await page(this.kind, { ...serverOrder[this.sort], from, limit: pageSize });
    // The first page shows with its letters, so a letter chosen at once can use the server's position for it.
    await this.startsKnown;
    if (this.stopped) return;
    run.loading = false;
    if (answer.kind !== "ok") {
      run.problem = problemOf(answer);
      if (!this.firstPageIn) this.problem = run.problem;
      return this.publish();
    }
    this.firstPageIn = true;
    this.add(run, answer.value.titles, answer.value.next);
    this.publish();
    const wanted = this.wanted;
    this.wanted = undefined;
    if (wanted) this.jump(wanted);
    this.check();
  }

  // Titles an earlier stretch holds already lead into this one, which then carries on where that one stopped;
  // a title a later stretch holds ends this one, which has met it.
  private add(run: Run, incoming: readonly DisplayTitle[], next: string | null) {
    const place = this.runs.indexOf(run);
    const fresh: DisplayTitle[] = [];
    let joined = false;
    for (const title of incoming) {
      const holder = this.owner.get(title.id);
      if (holder === undefined) {
        fresh.push(title);
        continue;
      }
      if (this.runs.indexOf(holder) > place) {
        joined = true;
        break;
      }
      if (fresh.length === 0) holder.next = null;
    }
    this.titles.splice(this.offset(run) + run.titles.length, 0, ...fresh);
    run.titles.push(...fresh);
    for (const title of fresh) this.owner.set(title.id, run);
    const looped = next !== null && run.asked.has(next);
    run.next = joined || looped ? null : next;
    if (this.seeking && this.runs.every((each) => each.next === null)) this.seeking = false;
  }

  private publish() {
    this.version += 1;
    if (this.problem) {
      this.snapshot = this.problem;
    } else {
      const letters = this.starts ? [...new Set(this.starts.map((entry) => indexLetter(entry.letter)))] : undefined;
      this.snapshot = {
        status: "ready",
        titles: this.titles,
        version: this.version,
        complete: this.runs.every((run) => run.next === null && !run.problem),
        letters,
        pageProblem: this.runs.find((run) => run.problem)?.problem,
      };
    }
    this.listeners.forEach((listener) => listener());
  }
}

const idle = new ListLoader("films", "titleAsc", "");

// The server's list for one kind and order; `attempt` changes to ask again after the first page failed.
export function useServerList(kind: BrowseKind, sort: SortId, attempt: number): { list: ServerList; loader: ListLoader } {
  const key = `${kind} ${sort} ${attempt}`;
  const [loader, setLoader] = useState(idle);
  useEffect(() => {
    if (!listsFromServer) return;
    const fresh = new ListLoader(kind, sort, key);
    setLoader(fresh);
    void fresh.start();
    return () => fresh.stop();
  }, [kind, sort, key]);
  const list = useSyncExternalStore(loader.subscribe, loader.read);
  // A loader for another order or an earlier try is never drawn as this one, not even for the render before it starts.
  if (loader.key !== key) return { list: { status: "loading" }, loader };
  return { list, loader };
}
