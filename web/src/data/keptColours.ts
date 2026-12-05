import type { HueBin } from "./ambientHue.ts";

// Each poster's colour, kept so it is worked out once: by the signed-in server's origin and the poster's link
// together, since two servers can give the same link. The links show which titles were browsed here, so they are
// cleared whenever who is watching may have changed, in every tab, and never hold more than a fixed number.
export const keptAtMost = 2_000;

const storageKey = "octave.web.colours";
// A link is a path on its server; anything longer isn't one Octave made.
const longestKey = 4_096;

export interface StorageArea {
  getItem(key: string): string | null;
  setItem(key: string, value: string): void;
  removeItem(key: string): void;
}

export interface ColourStore {
  kept(server: string, link: string): HueBin | undefined;
  keep(server: string, link: string, bin: HueBin): void;
  clear(): void;
}

function keyOf(server: string, link: string): string {
  return `${server} ${link}`;
}

function isBin(value: unknown): value is HueBin {
  return value === "neutral" || (Number.isInteger(value) && typeof value === "number" && value >= 0 && value < 24);
}

// Stored entries, oldest first. Anything not a key and a bin is dropped.
function parse(text: string | null): Array<[string, HueBin]> {
  if (text === null) return [];
  try {
    const parsed: unknown = JSON.parse(text);
    if (!Array.isArray(parsed)) return [];
    const entries = parsed.filter((entry): entry is [string, HueBin] =>
      Array.isArray(entry) && typeof entry[0] === "string" && entry[0].length <= longestKey && isBin(entry[1]));
    return entries.slice(-keptAtMost);
  } catch {
    return [];
  }
}

function read(storage: StorageArea | null): string | null {
  try {
    return storage?.getItem(storageKey) ?? null;
  } catch {
    return null;
  }
}

function attempt(write: () => void): void {
  try {
    write();
  } catch {
    // Storage that can't be written keeps colours for this page only.
  }
}

// One page's store over the origin's own storage, least recently used first out.
export function colourStore(storage: StorageArea | null, schedule: (write: () => void) => void): ColourStore {
  let held: Map<string, HueBin> | null = null;
  let writing = false;

  function entries(): Map<string, HueBin> {
    held ??= new Map(parse(read(storage)));
    return held;
  }

  // Many posters load together: one write after them all.
  function save() {
    if (writing || !storage) return;
    writing = true;
    schedule(() => {
      writing = false;
      const current = held;
      if (!current || current.size === 0) return;
      attempt(() => storage.setItem(storageKey, JSON.stringify([...current])));
    });
  }

  return {
    kept(server, link) {
      const key = keyOf(server, link);
      const current = entries();
      const bin = current.get(key);
      if (bin === undefined) return undefined;
      // Most recently used goes last.
      current.delete(key);
      current.set(key, bin);
      return bin;
    },
    keep(server, link, bin) {
      const key = keyOf(server, link);
      if (key.length > longestKey) return;
      const current = entries();
      current.delete(key);
      current.set(key, bin);
      for (const oldest of current.keys()) {
        if (current.size <= keptAtMost) break;
        current.delete(oldest);
      }
      save();
    },
    clear() {
      held = new Map();
      attempt(() => storage?.removeItem(storageKey));
    },
  };
}

function originStorage(): StorageArea | null {
  try {
    return localStorage;
  } catch {
    return null;
  }
}

const store = colourStore(originStorage(), queueMicrotask);

export function keptColour(server: string, link: string): HueBin | undefined {
  return store.kept(server, link);
}

export function keepColour(server: string, link: string, bin: HueBin): void {
  store.keep(server, link, bin);
}

// In this page and its storage; other tabs hear the storage go and forget theirs.
export function clearKeptColours(): void {
  store.clear();
}

// Another tab cleared them: forget this tab's, and clear again in case this tab wrote its old ones before it heard.
if (typeof window !== "undefined") {
  window.addEventListener("storage", (event) => {
    if (event.key !== storageKey && event.key !== null) return;
    if (event.newValue !== null && event.key !== null) return;
    store.clear();
  });
}
