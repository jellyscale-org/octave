// Every history entry carries the choice of who's watching it was made under, and nothing else of anyone's,
// so Back and Forward can tell a page from an earlier choice.
export interface Entry {
  key?: string;
  who?: string;
}

let currentChoice = () => "";
let arrivalPending = false;

export function entry(): Entry | null {
  return window.history.state;
}

// An address typed into the page: an entry neither the router nor Octave wrote.
export function isTyped(state: Entry | null): boolean {
  return state?.key === undefined && state?.who === undefined;
}

// A typed address is stamped once the viewer is back in the page, or as the window loses focus to the
// address bar; never as it arrives, when a write would cancel a navigation already under way.
export function settleArrival(): void {
  if (!arrivalPending) return;
  arrivalPending = false;
  if (isTyped(entry())) window.history.replaceState(entry(), "");
}

// The page stays, and now belongs to the choice just made.
export function restamp(): void {
  window.history.replaceState(entry(), "");
}

export function stampEntries(choice: () => string): void {
  currentChoice = choice;
  for (const method of ["pushState", "replaceState"] as const) {
    const write = window.history[method].bind(window.history);
    window.history[method] = (state: unknown, unused: string, url?: string | URL | null) => {
      const fields = typeof state === "object" && state !== null ? state : {};
      write({ ...fields, who: currentChoice() }, unused, url);
    };
  }
  window.addEventListener("popstate", () => {
    arrivalPending = isTyped(entry());
  });
  for (const type of ["pointerdown", "keydown", "pagehide"]) window.addEventListener(type, settleArrival, true);
  // The window's own blur only: an element losing focus as a page changes is no sign the viewer left.
  window.addEventListener("blur", settleArrival);
}
