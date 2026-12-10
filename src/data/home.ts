import type { DisplayTitle, HomeRow } from "./display.ts";
import { allSampleTitles, browseTitles, crowdTitles, sampleCapabilities, sampleHistoryOwner, sampleRows } from "./sample.ts";

// Vite replaces this at build time, so a release build drops the sample module entirely.
const useSample = import.meta.env.DEV || import.meta.env.VITE_SAMPLE_DATA === "true";

export interface ServerCapabilities {
  placeActions: boolean;
  keepPlaceWhenMarking: boolean;
  markWholeShow: boolean;
}

const noCapabilities: ServerCapabilities = {
  placeActions: false,
  keepPlaceWhenMarking: false,
  markWholeShow: false,
};

export const serverCan: ServerCapabilities = useSample ? sampleCapabilities : noCapabilities;

// Every seam takes whose history may show: nobody's while the question shows or while watching with others.
// The sample invents one person's history.
function showsHistory(historyOf: string | null): boolean {
  return useSample && historyOf === sampleHistoryOwner;
}

// A title as if nobody had watched any of it: no place, no watched mark, on the title or any episode.
function withoutHistory(title: DisplayTitle): DisplayTitle {
  const seasons = title.seasons?.map((season) => ({
    ...season,
    episodes: season.episodes.map((episode) => ({ ...episode, place: undefined, watched: undefined })),
  }));
  return { ...title, place: undefined, watched: undefined, seasons };
}

// The same stripped object each time, so pages that hold a title keep holding the same one.
const strippedTitles = new WeakMap<DisplayTitle, DisplayTitle>();

function stripped(title: DisplayTitle): DisplayTitle {
  const known = strippedTitles.get(title);
  if (known) return known;
  const made = withoutHistory(title);
  strippedTitles.set(title, made);
  return made;
}

let rowsWithoutHistory: readonly HomeRow[] | undefined;

export function homeRows(historyOf: string | null): readonly HomeRow[] {
  if (!useSample) return [];
  if (showsHistory(historyOf)) return sampleRows;
  rowsWithoutHistory ??= sampleRows
    .filter((row) => row.id !== "continue-watching")
    .map((row) => ({ ...row, titles: row.titles.map(stripped) }));
  return rowsWithoutHistory;
}

let fullLibrary: readonly DisplayTitle[] | undefined;
let libraryWithoutHistory: readonly DisplayTitle[] | undefined;

export function sampleLibrary(historyOf: string | null): readonly DisplayTitle[] {
  if (!useSample) return [];
  fullLibrary ??= [...allSampleTitles, ...browseTitles, ...crowdTitles()];
  if (showsHistory(historyOf)) return fullLibrary;
  libraryWithoutHistory ??= fullLibrary.map(stripped);
  return libraryWithoutHistory;
}

export function findTitle(id: string | undefined, historyOf: string | null): DisplayTitle | undefined {
  return sampleLibrary(historyOf).find((title) => title.id === id);
}

export function onContinue(id: string, historyOf: string | null): boolean {
  // Checked here, not only in showsHistory, so the bundler drops the sample rows from a release build.
  if (!useSample) return false;
  if (!showsHistory(historyOf)) return false;
  return sampleRows[0]?.titles.some((title) => title.id === id) ?? false;
}
