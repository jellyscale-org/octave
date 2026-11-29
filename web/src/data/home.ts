import type { DisplayTitle, HomeRow } from "./display.ts";
import { allSampleTitles, sampleRows } from "./sample.ts";

// Vite replaces this at build time, so a release build drops the sample module entirely.
const useSample = import.meta.env.DEV || import.meta.env.VITE_SAMPLE_DATA === "true";

export function homeRows(): readonly HomeRow[] {
  return useSample ? sampleRows : [];
}

export function findTitle(id: string | undefined): DisplayTitle | undefined {
  if (!useSample || !id) return undefined;
  return allSampleTitles.find((title) => title.id === id);
}
