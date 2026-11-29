import type { DisplayTitle, HomeRow } from "./display.ts";
import { allSampleTitles, browseTitles, crowdTitles, sampleCapabilities, sampleRows } from "./sample.ts";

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

export function homeRows(): readonly HomeRow[] {
  return useSample ? sampleRows : [];
}

export function sampleLibrary(): readonly DisplayTitle[] {
  return useSample ? [...allSampleTitles, ...browseTitles, ...crowdTitles()] : [];
}

export function findTitle(id: string | undefined): DisplayTitle | undefined {
  return sampleLibrary().find((title) => title.id === id);
}

export function onContinue(id: string): boolean {
  if (!useSample) return false;
  return sampleRows[0]?.titles.some((title) => title.id === id) ?? false;
}
