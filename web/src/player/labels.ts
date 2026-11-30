import { words } from "../words.ts";

const names = new Intl.DisplayNames(undefined, { type: "language", fallback: "none" });

export function languageName(code: string | undefined): string {
  if (!code) return words["info.unknown"]();
  try {
    return names.of(code) ?? words["info.unknown"]();
  } catch {
    return words["info.unknown"]();
  }
}

export interface TrackMarks {
  readonly language?: string;
  readonly forced?: boolean;
  readonly forDeaf?: boolean;
  readonly audioDescription?: boolean;
}

export function trackLabel(marks: TrackMarks): string {
  const language = languageName(marks.language);
  if (marks.forced) return words["tracks.forced"]({ language });
  if (marks.forDeaf) return words["tracks.forDeaf"]({ language });
  if (marks.audioDescription) return words["tracks.audioDescription"]({ language });
  return language;
}
