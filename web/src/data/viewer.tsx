import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { loadPreferences, savePreferences, subscribePreferences, type Preferences } from "./preferences.ts";
import { words } from "../words.ts";

export interface ViewerValue {
  isWatched: (key: string, initial?: boolean) => boolean;
  hasPlace: (key: string, initial?: boolean) => boolean;
  isOnContinue: (key: string, initial: boolean) => boolean;
  mark: (key: string, watched: boolean) => void;
  remove: (key: string) => void;
  clear: (key: string) => void;
  notify: (message: string) => void;
  recentSearches: readonly string[];
  rememberSearch: (query: string) => void;
  preferences: Readonly<Preferences>;
  preferenceError: string | null;
  setPreference: <Key extends keyof Preferences>(key: Key, value: Preferences[Key]) => boolean;
  // For what the page already carries: used at once, kept on this device where storage allows, with no error when it can't be.
  rememberPreference: <Key extends keyof Preferences>(key: Key, value: Preferences[Key]) => void;
  singleKeys: boolean;
}

const ViewerContext = createContext<ViewerValue | null>(null);

// Only the fixed viewing preferences survive a reload; sample viewing and searches stay in memory.
export function ViewerProvider({ children }: { children: ReactNode }) {
  const [preferences, setPreferences] = useState<Preferences>(loadPreferences);
  const [preferenceError, setPreferenceError] = useState<string | null>(null);
  const [watched, setWatched] = useState<Record<string, boolean>>({});
  const [removed, setRemoved] = useState<Record<string, boolean>>({});
  const [cleared, setCleared] = useState<Record<string, boolean>>({});
  const [recentSearches, setRecentSearches] = useState<readonly string[]>([]);
  const [toast, setToast] = useState<string | null>(null);

  useEffect(() => {
    if (!toast) return;
    const timer = window.setTimeout(() => setToast(null), 4000);
    return () => window.clearTimeout(timer);
  }, [toast]);

  useEffect(() => subscribePreferences((latest) => {
    setPreferences(latest);
    setPreferenceError(null);
  }), []);

  const value = useMemo<ViewerValue>(() => ({
    isWatched: (key, initial) => watched[key] ?? initial ?? false,
    hasPlace: (key, initial) => cleared[key] ? false : initial ?? false,
    isOnContinue: (key, initial) => removed[key] ? false : initial,
    mark: (key, next) => {
      setWatched((current) => ({ ...current, [key]: next }));
      setToast(next ? words["toast.markedWatched"]() : words["toast.markedNotWatched"]());
    },
    remove: (key) => {
      setRemoved((current) => ({ ...current, [key]: true }));
      setToast(words["toast.removedFromContinue"]());
    },
    clear: (key) => {
      setCleared((current) => ({ ...current, [key]: true }));
      setToast(words["toast.clearedPlace"]());
    },
    notify: setToast,
    recentSearches,
    rememberSearch: (query) => {
      setRecentSearches((current) => [query, ...current.filter((item) => item !== query)].slice(0, 5));
    },
    preferences,
    preferenceError,
    setPreference: (key, value) => {
      const next = { ...loadPreferences(), [key]: value };
      if (!savePreferences(next)) {
        setPreferenceError(`${words["reason.octave.octave-failed.title"]()} ${words["reason.octave.octave-failed.body"]()}`);
        return false;
      }
      setPreferences(next);
      setPreferenceError(null);
      return true;
    },
    rememberPreference: (key, value) => {
      const next = { ...loadPreferences(), [key]: value };
      savePreferences(next);
      setPreferences((current) => ({ ...current, [key]: value }));
    },
    singleKeys: preferences.singleKeys,
  }), [preferences, preferenceError, watched, removed, cleared, recentSearches]);

  return (
    <ViewerContext.Provider value={value}>
      {children}
      {toast && <p className="toast" role="status">{toast}</p>}
    </ViewerContext.Provider>
  );
}

export function useViewer(): ViewerValue {
  const viewer = useContext(ViewerContext);
  if (!viewer) throw new Error("ViewerProvider is missing");
  return viewer;
}
