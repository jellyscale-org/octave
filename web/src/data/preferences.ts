export const sortIds = ["titleAsc", "titleDesc", "newest", "oldest"] as const;
export type SortId = (typeof sortIds)[number];
export type SkipStep = 5 | 10 | 30;

export interface Preferences {
  singleKeys: boolean;
  autoplay: boolean;
  skipStep: SkipStep;
  filmsSort: SortId;
  showsSort: SortId;
}

export const defaultPreferences: Readonly<Preferences> = {
  singleKeys: true,
  autoplay: true,
  skipStep: 10,
  filmsSort: "titleAsc",
  showsSort: "titleAsc",
};

const storageKey = "octave.web.preferences";
const skipSteps: readonly unknown[] = [5, 10, 30];

function booleanOr(value: unknown, fallback: boolean): boolean {
  return typeof value === "boolean" ? value : fallback;
}

function sortOr(value: unknown, fallback: SortId): SortId {
  return sortIds.find((sort) => sort === value) ?? fallback;
}

// This is the only module that may touch storage. It accepts no free-form keys or values.
export function loadPreferences(): Preferences {
  try {
    const parsed: unknown = JSON.parse(localStorage.getItem(storageKey) ?? "null");
    if (typeof parsed !== "object" || parsed === null || Array.isArray(parsed)) return { ...defaultPreferences };
    const stored = parsed as Record<string, unknown>;
    return {
      singleKeys: booleanOr(stored["singleKeys"], defaultPreferences.singleKeys),
      autoplay: booleanOr(stored["autoplay"], defaultPreferences.autoplay),
      skipStep: skipSteps.includes(stored["skipStep"]) ? stored["skipStep"] as SkipStep : defaultPreferences.skipStep,
      filmsSort: sortOr(stored["filmsSort"], defaultPreferences.filmsSort),
      showsSort: sortOr(stored["showsSort"], defaultPreferences.showsSort),
    };
  } catch {
    return { ...defaultPreferences };
  }
}

function isValid(preferences: Readonly<Preferences>): boolean {
  return typeof preferences.singleKeys === "boolean"
    && typeof preferences.autoplay === "boolean"
    && skipSteps.includes(preferences.skipStep)
    && sortIds.includes(preferences.filmsSort)
    && sortIds.includes(preferences.showsSort);
}

// Refuses, without writing, any value outside the fixed set, so a cast cannot store free text.
export function savePreferences(preferences: Readonly<Preferences>): boolean {
  if (!isValid(preferences)) return false;
  const fixed: Preferences = {
    singleKeys: preferences.singleKeys,
    autoplay: preferences.autoplay,
    skipStep: preferences.skipStep,
    filmsSort: preferences.filmsSort,
    showsSort: preferences.showsSort,
  };
  try {
    localStorage.setItem(storageKey, JSON.stringify(fixed));
    return true;
  } catch {
    return false;
  }
}

export function subscribePreferences(onChange: (preferences: Preferences) => void): () => void {
  function update(event: StorageEvent) {
    if (event.key !== storageKey && event.key !== null) return;
    if (event.storageArea !== localStorage) return;
    onChange(loadPreferences());
  }
  window.addEventListener("storage", update);
  return () => window.removeEventListener("storage", update);
}
