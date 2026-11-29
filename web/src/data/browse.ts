import type { DisplayTitle, PlainWordKey } from "./display.ts";
import { placeKey } from "./display.ts";
import { allSampleTitles, browseTitles } from "./sample.ts";
import type { ViewerValue } from "./viewer.tsx";
import { words } from "../words.ts";

export type BrowseKind = "films" | "shows";
export type SortId = "titleAsc" | "titleDesc" | "newest" | "oldest";

export interface BrowseState {
  sort: SortId;
  filters: readonly string[];
  sheet: boolean;
}

export interface FilterOption {
  id: string;
  label: string;
  matches: (title: DisplayTitle) => boolean;
}

export const letters = ["#", ..."ABCDEFGHIJKLMNOPQRSTUVWXYZ".split("")] as const;

const sortKeys: Record<SortId, PlainWordKey> = {
  titleAsc: "sort.titleAscending",
  titleDesc: "sort.titleDescending",
  newest: "sort.newestAdded",
  oldest: "sort.oldestAdded",
};

const remembered: Record<BrowseKind, SortId> = { films: "titleAsc", shows: "titleAsc" };
const collator = new Intl.Collator();

export function sortWord(sort: SortId): string {
  return words[sortKeys[sort]]();
}

export function lastSort(kind: BrowseKind): SortId {
  return remembered[kind];
}

export function rememberSort(kind: BrowseKind, sort: SortId): void {
  remembered[kind] = sort;
}

// Leading articles are ignored, as the server's own title sort does.
export function sortName(title: DisplayTitle): string {
  return title.name.replace(/^(the|a|an)\s+/i, "");
}

export function letterOf(title: DisplayTitle): string {
  const first = sortName(title).charAt(0).toUpperCase();
  return first >= "A" && first <= "Z" ? first : "#";
}

export function library(kind: BrowseKind): readonly DisplayTitle[] {
  const unique = new Map<string, DisplayTitle>();
  const titles = [...allSampleTitles, ...browseTitles];
  titles.forEach((title, index) => {
    if (title.kind !== (kind === "films" ? "film" : "show")) return;
    if (!unique.has(title.id)) unique.set(title.id, { ...title, added: title.added ?? titles.length - index });
  });
  return [...unique.values()];
}

export function filterOptions(titles: readonly DisplayTitle[], viewer: ViewerValue): FilterOption[] {
  const options: FilterOption[] = [
    {
      id: "not-watched",
      label: words["filter.notWatched"](),
      matches: (title) => !viewer.isWatched(placeKey(title), title.watched),
    },
    {
      id: "in-progress",
      label: words["filter.inProgress"](),
      matches: (title) => Boolean(title.place) && viewer.hasPlace(placeKey(title), true),
    },
  ];
  const languages = (field: "audio" | "subtitles") =>
    [...new Set(titles.map((title) => title[field]).filter((value): value is string => Boolean(value)))].sort((first, second) =>
      collator.compare(first, second),
    );
  for (const language of languages("audio")) {
    options.push({
      id: `audio:${language}`,
      label: words["filter.audioIn"]({ language }),
      matches: (title) => title.audio === language,
    });
  }
  for (const language of languages("subtitles")) {
    options.push({
      id: `subtitles:${language}`,
      label: words["filter.subtitlesIn"]({ language }),
      matches: (title) => title.subtitles === language,
    });
  }
  return options;
}

export function filterCount(option: FilterOption, titles: readonly DisplayTitle[]): number {
  return titles.filter(option.matches).length;
}

export function applyState(
  titles: readonly DisplayTitle[],
  options: readonly FilterOption[],
  state: BrowseState,
): DisplayTitle[] {
  const active = options.filter((option) => state.filters.includes(option.id));
  const found = active.length === 0 ? [...titles] : titles.filter((title) => active.every((option) => option.matches(title)));
  const direction = state.sort === "titleDesc" || state.sort === "oldest" ? -1 : 1;
  return found.sort((first, second) => {
    if (state.sort === "titleAsc" || state.sort === "titleDesc") {
      return direction * collator.compare(sortName(first), sortName(second));
    }
    const added = (first.added ?? 0) - (second.added ?? 0);
    return direction * (added || collator.compare(first.name, second.name));
  });
}

export function readState(search: string, kind: BrowseKind): BrowseState {
  const params = new URLSearchParams(search);
  const sort = params.get("sort");
  const known: SortId[] = ["titleAsc", "titleDesc", "newest", "oldest"];
  return {
    sort: known.find((item) => item === sort) ?? remembered[kind],
    filters: params.getAll("filter").filter((value) => /^(not-watched|in-progress|audio:|subtitles:)/.test(value)),
    sheet: params.get("sheet") === "filters",
  };
}

export function stateSearch(state: BrowseState): string {
  const params = new URLSearchParams();
  if (state.sort !== "titleAsc") params.set("sort", state.sort);
  for (const filter of state.filters) params.append("filter", filter);
  if (state.sheet) params.set("sheet", "filters");
  const written = params.toString();
  return written ? `?${written}` : "";
}
