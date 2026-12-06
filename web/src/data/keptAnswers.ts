// Answers already shown, so Back and a return draw them at once while they are asked for again. They tell what the
// person browsed, so they live in this page's memory only, which belongs to one server, and all go whenever who is
// watching may have changed or a sign-in starts or ends. Each kind holds a fixed number at most, the least recently
// used going first.

const clears = new Set<() => void>();
// Changes at each clear, so an answer asked for before it is never kept after it.
let era = 0;

export interface KeptAnswers<Value> {
  kept(key: string): Value | undefined;
  // Kept only if nothing was cleared since `askedIn`.
  keep(key: string, value: Value, askedIn: number): void;
  forget(key: string): void;
}

export function answersEra(): number {
  return era;
}

export function keptAnswers<Value>(atMost: number): KeptAnswers<Value> {
  const held = new Map<string, Value>();
  clears.add(() => held.clear());
  return {
    kept(key) {
      const value = held.get(key);
      if (value === undefined) return undefined;
      held.delete(key);
      held.set(key, value);
      return value;
    },
    keep(key, value, askedIn) {
      if (askedIn !== era) return;
      held.delete(key);
      held.set(key, value);
      for (const oldest of held.keys()) {
        if (held.size <= atMost) break;
        held.delete(oldest);
      }
    },
    forget(key) {
      held.delete(key);
    },
  };
}

export function clearKeptAnswers(): void {
  era += 1;
  clears.forEach((clear) => clear());
}
