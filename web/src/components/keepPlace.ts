import { useLayoutEffect, useRef, type RefObject } from "react";
import type { DisplayTitle } from "../data/display.ts";

interface Place {
  // The title the viewer is looking at: the grid's tab stop while it is on screen, otherwise the top row's first.
  anchorId: string;
  anchorIndex: number;
  activeId: string | undefined;
  activeIndex: number;
  focused: boolean;
  // Only a list that grew in place moved its titles; a new list, sorted or filtered, starts afresh.
  list: readonly DisplayTitle[];
  length: number;
}

interface KeepPlace {
  grid: RefObject<HTMLElement | null>;
  titles: readonly DisplayTitle[];
  columns: number;
  pitch: number;
  active: number;
  setActive: (index: number) => void;
  lastMounted: number;
  // Told the first title on screen, the last one mounted and the one the viewer is looking at.
  onRange: ((visible: number, last: number, anchor: number) => void) | undefined;
}

function onScreen(element: Element | null | undefined): boolean {
  if (!element) return false;
  const box = element.getBoundingClientRect();
  return box.bottom > 0 && box.top < window.innerHeight;
}

function indexOf(titles: readonly DisplayTitle[], id: string, was: number): number {
  if (titles[was]?.id === id) return was;
  return titles.findIndex((title) => title.id === id);
}

// Titles loaded in above the viewer, where a list loaded from a letter meets the titles before it, move nothing
// on screen: the page scrolls by the rows added, and the tab stop and focus stay on their title.
export function useKeepPlace({ grid, titles, columns, pitch, active, setActive, lastMounted, onRange }: KeepPlace) {
  const kept = useRef<Place | undefined>(undefined);
  const refocus = useRef(false);

  useLayoutEffect(() => {
    const element = grid.current;
    if (!element || titles.length === 0) return;
    const before = kept.current;
    let activeIndex = active;
    let activeId = titles[active]?.id;
    if (before && before.list === titles && titles.length > before.length) {
      const anchorIndex = indexOf(titles, before.anchorId, before.anchorIndex);
      const rows = Math.floor(anchorIndex / columns) - Math.floor(before.anchorIndex / columns);
      if (anchorIndex >= 0 && rows !== 0) window.scrollBy({ top: rows * pitch, behavior: "instant" });
      const moved = before.activeId === undefined ? -1 : indexOf(titles, before.activeId, before.activeIndex);
      if (moved >= 0 && moved !== before.activeIndex) {
        activeIndex = moved;
        activeId = before.activeId;
        refocus.current = before.focused;
        setActive(moved);
      }
    }
    const tabStop = element.querySelector(`[data-index="${activeIndex}"]`);
    const top = Math.max(0, Math.floor(-element.getBoundingClientRect().top / Math.max(1, pitch))) * columns;
    const anchorIndex = onScreen(tabStop) ? activeIndex : Math.min(top, titles.length - 1);
    onRange?.(Math.min(top, titles.length - 1), lastMounted, anchorIndex);
    kept.current = {
      anchorId: titles[anchorIndex]?.id ?? "",
      anchorIndex,
      activeId,
      activeIndex,
      focused: element.contains(document.activeElement) || refocus.current,
      list: titles,
      length: titles.length,
    };
  });

  // Focus follows its title to the card drawn for it in the new place.
  useLayoutEffect(() => {
    if (!refocus.current) return;
    refocus.current = false;
    grid.current?.querySelector<HTMLElement>(`[data-index="${active}"]`)?.focus({ preventScroll: true });
  }, [active, grid]);
}
