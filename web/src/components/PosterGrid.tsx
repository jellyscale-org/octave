import { useImperativeHandle, useLayoutEffect, useRef, useState, type FocusEvent, type KeyboardEvent, type Ref } from "react";
import { flushSync } from "react-dom";
import { Link } from "react-router";
import type { BrowseKind } from "../data/browse.ts";
import { letterOf } from "../data/browse.ts";
import type { DisplayTitle } from "../data/display.ts";
import { browseName, placeKey, placeWatched, posterMeta } from "../data/display.ts";
import { onContinue } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Artwork } from "./Artwork.tsx";
import { PlaceLine } from "./PlaceLine.tsx";
import { TitleMenu } from "./TitleMenu.tsx";
import { savedFocusKey } from "./focus.ts";
import { useRowWindow } from "./rowWindow.ts";

export interface PosterGridHandle {
  jump: (letter: string, focusCard: boolean) => void;
}

type PosterKind = BrowseKind | "search";

const gridWords = {
  films: "heading.films",
  shows: "heading.shows",
  search: "nav.search",
} as const;

interface PosterGridProps {
  ref: Ref<PosterGridHandle>;
  titles: readonly DisplayTitle[];
  kind: PosterKind;
  emptyMessage: string;
  emptyBody?: string;
  onActiveLetter?: (letter: string) => void;
}

export function PosterGrid({ ref, titles, kind, emptyMessage, emptyBody, onActiveLetter }: PosterGridProps) {
  const grid = useRef<HTMLDivElement>(null);
  const [chosen, setActive] = useState(() => {
    const key = savedFocusKey();
    return Math.max(0, titles.findIndex((title) => `${kind}/${title.id}` === key));
  });
  const active = Math.max(0, Math.min(chosen, titles.length - 1));
  const restoreFocus = useRef(false);
  const previousColumns = useRef(0);

  // Capture focus before the windowing listener changes the rows for a new width.
  useLayoutEffect(() => {
    const rememberFocus = () => {
      restoreFocus.current = Boolean(grid.current?.contains(document.activeElement));
    };
    window.addEventListener("resize", rememberFocus);
    return () => window.removeEventListener("resize", rememberFocus);
  }, []);

  const { columns, segments, rowCount } = useRowWindow(grid, titles.length, active);

  useLayoutEffect(() => {
    if (previousColumns.current === columns) return;
    previousColumns.current = columns;
    if (!restoreFocus.current) return;
    restoreFocus.current = false;
    const card = grid.current?.querySelector<HTMLElement>(`[data-index="${active}"]`);
    card?.focus({ preventScroll: true });
    card?.scrollIntoView({ block: "nearest", inline: "nearest" });
  }, [active, columns]);

  // The card is mounted first, since it may be far outside the rows on screen.
  function mount(index: number): HTMLElement | null | undefined {
    flushSync(() => setActive(index));
    return grid.current?.querySelector<HTMLElement>(`[data-index="${index}"]`);
  }

  function focusAt(index: number) {
    const card = mount(Math.max(0, Math.min(index, titles.length - 1)));
    card?.focus({ preventScroll: true });
    card?.scrollIntoView({ block: "nearest", inline: "nearest" });
  }

  useImperativeHandle(ref, () => ({
    jump(letter, focusCard) {
      const index = titles.findIndex((title) => letterOf(title) === letter);
      if (index < 0) return;
      const card = mount(index);
      card?.scrollIntoView({ block: focusCard ? "center" : "start", inline: "nearest" });
      if (focusCard) card?.focus({ preventScroll: true });
    },
  }));

  function onKeyDown(event: KeyboardEvent<HTMLAnchorElement>, index: number) {
    const moves: Record<string, number> = {
      ArrowRight: index + 1,
      ArrowLeft: index - 1,
      ArrowDown: index + columns,
      ArrowUp: index - columns,
      Home: 0,
      End: titles.length - 1,
    };
    const next = moves[event.key];
    if (next === undefined) return;
    event.preventDefault();
    focusAt(next);
  }

  function onFocus(event: FocusEvent<HTMLAnchorElement>, index: number) {
    setActive(index);
    const title = titles[index];
    if (title) onActiveLetter?.(letterOf(title));
    if (!event.currentTarget.matches(":focus-visible")) return;
    event.currentTarget.scrollIntoView({ block: "nearest", inline: "nearest" });
  }

  if (titles.length === 0) {
    return (
      <div className="browse__empty" id="browse-grid" tabIndex={-1}>
        <p className="search__empty-message">{emptyMessage}</p>
        {emptyBody && <p className="search__empty-body">{emptyBody}</p>}
      </div>
    );
  }

  return (
    <div
      className="browse__grid"
      ref={grid}
      id="browse-grid"
      role="grid"
      tabIndex={-1}
      aria-label={words[gridWords[kind]]()}
      aria-rowcount={rowCount}
      aria-colcount={columns}
    >
      {segments.map((segment) => {
        if (segment.kind === "gap") {
          return <div key={`gap-${segment.row}`} role="presentation" style={{ blockSize: segment.height }} />;
        }
        const first = segment.row * columns;
        return (
          <div className="browse__row" role="row" aria-rowindex={segment.row + 1} key={segment.row}>
            {titles.slice(first, first + columns).map((title, column) => (
              <div className="browse__item" role="gridcell" aria-colindex={column + 1} key={title.id}>
                <PosterCell
                  title={title}
                  kind={kind}
                  index={first + column}
                  tabStop={active === first + column}
                  onFocus={onFocus}
                  onKeyDown={onKeyDown}
                />
              </div>
            ))}
          </div>
        );
      })}
    </div>
  );
}

interface PosterCellProps {
  title: DisplayTitle;
  kind: PosterKind;
  index: number;
  tabStop: boolean;
  onFocus: (event: FocusEvent<HTMLAnchorElement>, index: number) => void;
  onKeyDown: (event: KeyboardEvent<HTMLAnchorElement>, index: number) => void;
}

function PosterCell({ title, kind, index, tabStop, onFocus, onKeyDown }: PosterCellProps) {
  const viewer = useViewer();
  const hasPlace = viewer.hasPlace(placeKey(title), Boolean(title.place));
  return (
    <TitleMenu
      target={{
        title,
        key: placeKey(title),
        watched: placeWatched(title),
        hasPlace,
        onContinue: onContinue(title.id),
        showDetails: true,
      }}
    >
      <Link
        className="card browse__card"
        to={`/title/${title.id}`}
        aria-label={browseName(title, hasPlace)}
        tabIndex={tabStop ? 0 : -1}
        data-index={index}
        data-focus-key={`${kind}/${title.id}`}
        data-title-focus=""
        onFocus={(event) => onFocus(event, index)}
        onKeyDown={(event) => onKeyDown(event, index)}
      >
        <Artwork seed={title.seed} shape="poster" />
        <span className="card__caption">
          <span className="card__title">{title.name}</span>{" "}
          <span className="card__meta">{posterMeta(title)}</span>{" "}
          {/* The card's name already says the time left. */}
          <span aria-hidden="true">
            {title.place && hasPlace && <PlaceLine title={title} place={title.place} />}
          </span>
        </span>
      </Link>
    </TitleMenu>
  );
}
