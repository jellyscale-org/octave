import { useLayoutEffect, useRef } from "react";
import { useLocation, useNavigationType } from "react-router";

interface SavedView {
  focusKey: string | undefined;
  scrollY: number;
  rowOffsets: Map<string, number>;
}

// One view per history entry, in memory only: Octave persists nothing from page scripts.
const savedViews = new Map<string, SavedView>();

// The browser would scroll the page it is leaving before React swaps it, so Octave restores instead.
window.history.scrollRestoration = "manual";

function scrollingRows() {
  return Array.from(document.querySelectorAll<HTMLElement>("[data-scroll-key]"));
}

function captureView(): SavedView {
  const focused = document.activeElement;
  return {
    focusKey: focused instanceof HTMLElement ? focused.dataset.focusKey : undefined,
    scrollY: window.scrollY,
    rowOffsets: new Map(scrollingRows().map((row) => [row.dataset.scrollKey ?? "", row.scrollLeft])),
  };
}

function restoreView(view: SavedView) {
  for (const row of scrollingRows()) {
    row.scrollTo({ left: view.rowOffsets.get(row.dataset.scrollKey ?? "") ?? 0, behavior: "instant" });
  }
  window.scrollTo({ top: view.scrollY, behavior: "instant" });
  if (!view.focusKey) return;
  document.querySelector<HTMLElement>(`[data-focus-key="${CSS.escape(view.focusKey)}"]`)?.focus({ preventScroll: true });
}

// A new page opens at its top on its heading; Back and Forward put the viewer where they were.
// A first load has nothing saved, so focus stays nowhere and the first Tab reaches the skip links.
export function useFocusOnNavigate() {
  const heading = useRef<HTMLHeadingElement>(null);
  const navigationType = useNavigationType();
  const { key } = useLocation();

  // A layout effect, because its cleanup still sees the old page's focus and scroll.
  useLayoutEffect(() => {
    if (navigationType === "PUSH") {
      window.scrollTo({ top: 0, behavior: "instant" });
      heading.current?.focus({ preventScroll: true });
    }
    const saved = savedViews.get(key);
    if (navigationType === "POP" && saved) restoreView(saved);
    return () => {
      savedViews.set(key, captureView());
    };
  }, [key, navigationType]);

  return heading;
}

export function moveFocusVertically(current: HTMLElement, direction: -1 | 1) {
  const row = current.closest<HTMLElement>("[data-title-row]");
  if (!row) return;
  const rows = Array.from(document.querySelectorAll<HTMLElement>("[data-title-row]"));
  const target = rows[rows.indexOf(row) + direction];
  if (!target) return;

  const candidates = Array.from(target.querySelectorAll<HTMLElement>("[data-title-focus]"));
  if (candidates.length === 0) return;
  const box = current.getBoundingClientRect();
  const center = box.left + box.width / 2;
  let nearest = candidates[0];
  let shortest = Number.POSITIVE_INFINITY;
  for (const candidate of candidates) {
    const candidateBox = candidate.getBoundingClientRect();
    const distance = Math.abs(candidateBox.left + candidateBox.width / 2 - center);
    if (distance < shortest) {
      nearest = candidate;
      shortest = distance;
    }
  }
  nearest?.focus();
  nearest?.scrollIntoView({ inline: "nearest", block: "nearest" });
}
