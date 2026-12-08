import { words } from "../words.ts";

const names = new Intl.DisplayNames("en", { type: "language", fallback: "none" });

function named(code: string | undefined | null): string {
  if (!code || code.toLowerCase() === "und") return words["tracks.undetermined"]();
  try {
    return names.of(code) ?? words["tracks.undetermined"]();
  } catch {
    return words["tracks.undetermined"]();
  }
}

// The plain language in the app's language, without a region or a script the file gave.
export function languageName(code: string | undefined | null): string {
  return named(code?.split("-")[0]);
}

// A region or script names a track only where another track of the same language carries a different one.
export function languageNames(codes: readonly (string | undefined | null)[]): string[] {
  const bases = codes.map((code) => code?.split("-")[0]?.toLowerCase());
  const tags = new Map<string, Set<string>>();
  codes.forEach((code, index) => {
    const base = bases[index];
    if (!base || base === "und" || !code) return;
    const group = tags.get(base) ?? new Set<string>();
    group.add(code.toLowerCase());
    tags.set(base, group);
  });
  return codes.map((code, index) => {
    const base = bases[index];
    if (base && base !== "und" && (tags.get(base)?.size ?? 0) > 1) return named(code);
    return named(base);
  });
}

export interface TrackMarks {
  readonly language?: string;
  readonly forced?: boolean;
  readonly forDeaf?: boolean;
  readonly audioDescription?: boolean;
}

// One name per track, so the sheet and a browser's own caption menu agree.
export function trackLabels(marks: readonly TrackMarks[]): string[] {
  const languages = languageNames(marks.map((mark) => mark.language));
  const names = marks.map((mark, index) => {
    const language = languages[index] ?? words["tracks.undetermined"]();
    if (mark.forced) return words["tracks.forced"]({ language });
    if (mark.forDeaf) return words["tracks.forDeaf"]({ language });
    if (mark.audioDescription) return words["tracks.audioDescription"]({ language });
    return language;
  });
  const seen = new Map<string, number>();
  return names.map((name) => {
    const count = (seen.get(name) ?? 0) + 1;
    seen.set(name, count);
    return count === 1 ? name : words["tracks.numbered"]({ name, number: count });
  });
}
