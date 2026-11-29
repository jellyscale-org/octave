import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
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
  // The Settings toggle is not built yet; letter keys are on until it is.
  singleKeys: boolean;
}

const ViewerContext = createContext<ViewerValue | null>(null);

// Nothing is stored: sample data is an invented view, and page scripts keep no state of their own.
export function ViewerProvider({ children }: { children: ReactNode }) {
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
    singleKeys: true,
  }), [watched, removed, cleared, recentSearches]);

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
