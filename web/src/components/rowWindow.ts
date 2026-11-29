import { useLayoutEffect, useState, type RefObject } from "react";

// Cards kept mounted before and after what is on screen.
const spareCards = 40;

export type Segment = { kind: "row"; row: number } | { kind: "gap"; row: number; height: number };

interface Measure {
  columns: number;
  rowHeight: number;
  gap: number;
  first: number;
  last: number;
}

const unmeasured: Measure = { columns: 1, rowHeight: 0, gap: 0, first: 0, last: 0 };

function measure(grid: HTMLElement): Measure {
  const focusedRow = grid.querySelector<HTMLElement>("[role='row']:focus-within");
  const row = grid.querySelector<HTMLElement>("[role='row']:not(:focus-within)") ?? focusedRow;
  if (!row) return unmeasured;
  const columns = Math.max(1, getComputedStyle(row).gridTemplateColumns.split(" ").filter(Boolean).length);
  const focusedCaption = row.querySelector<HTMLElement>(".card:focus-visible > .card__caption");
  const focusMargin = focusedCaption ? Number.parseFloat(getComputedStyle(focusedCaption).marginBlockStart) : 0;
  const rowHeight = row.getBoundingClientRect().height - focusMargin;
  const gap = Number.parseFloat(getComputedStyle(grid).rowGap) || 0;
  const pitch = Math.max(1, rowHeight + gap);
  const top = grid.getBoundingClientRect().top;
  const spare = Math.ceil(spareCards / columns);
  const first = Math.max(0, Math.floor(-top / pitch) - spare);
  const last = Math.max(0, Math.ceil((window.innerHeight - top) / pitch) + spare);
  return { columns, rowHeight, gap, first, last };
}

function same(one: Measure, other: Measure): boolean {
  return Object.entries(one).every(([name, value]) => other[name as keyof Measure] === value);
}

// Mounts only the rows near the window, plus the row holding the grid's one Tab stop,
// so focus is never unmounted. Gaps of the same height stand in for the rest.
export function useRowWindow(grid: RefObject<HTMLElement | null>, count: number, active: number) {
  const [view, setView] = useState(unmeasured);

  useLayoutEffect(() => {
    const element = grid.current;
    if (!element) return;
    const update = () => {
      const next = measure(element);
      setView((current) => (same(current, next) ? current : next));
    };
    update();
    const observer = new ResizeObserver(update);
    observer.observe(element);
    window.addEventListener("scroll", update, { passive: true });
    window.addEventListener("resize", update);
    return () => {
      observer.disconnect();
      window.removeEventListener("scroll", update);
      window.removeEventListener("resize", update);
    };
  });

  const { columns, rowHeight, gap } = view;
  const rowCount = Math.ceil(count / columns);
  const lastRow = Math.max(0, rowCount - 1);
  const wanted = new Set<number>();
  for (let row = Math.min(view.first, lastRow); row <= Math.min(view.last, lastRow); row += 1) wanted.add(row);
  wanted.add(Math.floor(active / columns));

  const segments: Segment[] = [];
  let next = 0;
  const fill = (until: number) => {
    if (until > next) segments.push({ kind: "gap", row: next, height: (until - next) * (rowHeight + gap) - gap });
  };
  for (const row of [...wanted].sort((one, other) => one - other)) {
    fill(row);
    segments.push({ kind: "row", row });
    next = row + 1;
  }
  fill(rowCount);

  return { columns, rowCount, segments };
}
