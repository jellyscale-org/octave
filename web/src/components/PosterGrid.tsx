import { useImperativeHandle, useLayoutEffect, useRef, useState, type FocusEvent, type KeyboardEvent, type Ref } from "react";
import { flushSync } from "react-dom";
import { Link } from "react-router";
import type { BrowseKind } from "../data/browse.ts";
import { letterOf, minutesToGo } from "../data/browse.ts";
import type { DisplayTitle } from "../data/display.ts";
import { durationWord, placeKey, placeWatched, posterMeta, timeLeft } from "../data/display.ts";
import { onContinue } from "../data/home.ts";
import { useViewer, type ViewerValue } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { PlaceLine } from "./PlaceLine.tsx";
import { Picture, pictureName } from "./Picture.tsx";
import { TitleMenu } from "./TitleMenu.tsx";
import { savedFocusKey } from "./focus.ts";
import { endsAt } from "./useClock.ts";
import { useKeepPlace } from "./keepPlace.ts";
import { useRowWindow } from "./rowWindow.ts";

export interface PosterGridHandle {
  // Whether that letter's first title is in the list yet.
  jump: (letter: string, focusCard: boolean) => boolean;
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
  // The time now while Finish by is set: each caption then says when its title ends.
  endsFrom?: number;
  // Told the first title on screen and the last one mounted, so a list loaded in pages can load ahead.
  onRange?: (visible: number, last: number, anchor: number) => void;
}

export function PosterGrid({ ref, titles, kind, emptyMessage, emptyBody, onActiveLetter, endsFrom, onRange }: PosterGridProps) {
  const grid = useRef<HTMLDivElement>(null);
  const [chosen, setActive] = useState(() => {
    const key = savedFocusKey();
    return Math.max(0, titles.findIndex((title) => `${kind}/${title.id}` === key));
  });
  const active = Math.max(0, Math.min(chosen, titles.length - 1));
  const restoreFocus = useRef(false);
  const previousColumns = useRef(0);

  // Capture focus before the windowing listener changes the rows for a new width. One resize can change the columns
  // more than once, as the layout around the grid follows, so focus is kept until the viewer next acts.
  useLayoutEffect(() => {
    const rememberFocus = () => {
      restoreFocus.current = Boolean(grid.current?.contains(document.activeElement));
    };
    const forget = () => {
      restoreFocus.current = false;
    };
    window.addEventListener("resize", rememberFocus);
    document.addEventListener("keydown", forget, { capture: true });
    document.addEventListener("pointerdown", forget, { capture: true });
    return () => {
      window.removeEventListener("resize", rememberFocus);
      document.removeEventListener("keydown", forget, { capture: true });
      document.removeEventListener("pointerdown", forget, { capture: true });
    };
  }, []);

  const { columns, segments, rowCount, pitch, lastMounted } = useRowWindow(grid, titles.length, active);
  const lastIndex = Math.min(titles.length - 1, (lastMounted + 1) * columns - 1);
  useKeepPlace({ grid, titles, columns, pitch, active, setActive, lastMounted: lastIndex, onRange });

  useLayoutEffect(() => {
    if (previousColumns.current === columns) return;
    previousColumns.current = columns;
    if (!restoreFocus.current) return;
    const focused = document.activeElement;
    const movedAway = focused !== null && focused !== document.body && !grid.current?.contains(focused);
    if (movedAway) {
      restoreFocus.current = false;
      return;
    }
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
      if (index < 0) return false;
      const card = mount(index);
      card?.scrollIntoView({ block: focusCard ? "center" : "start", inline: "nearest" });
      if (focusCard) card?.focus({ preventScroll: true });
      return true;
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
        <p className="browse__empty-title">{emptyMessage}</p>
        {emptyBody && <p className="browse__empty-body">{emptyBody}</p>}
      </div>
    );
  }

  return (
    <div
      className={endsFrom === undefined ? "browse__grid" : "browse__grid browse__grid--ends"}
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
                  endsFrom={endsFrom}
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
  endsFrom: number | undefined;
  onFocus: (event: FocusEvent<HTMLAnchorElement>, index: number) => void;
  onKeyDown: (event: KeyboardEvent<HTMLAnchorElement>, index: number) => void;
}

interface Caption {
  meta: string;
  // When the title ends, beside the time left on the place line.
  placeEnds?: string;
}

// The year or seasons; while Finish by is set, the running time and when it ends, which the place line says for a started title.
function caption(title: DisplayTitle, viewer: ViewerValue, started: boolean, endsFrom: number | undefined): Caption {
  if (endsFrom === undefined) return { meta: posterMeta(title) };
  const ends = endsAt(endsFrom, minutesToGo(title, viewer));
  if (started && title.place) return { meta: durationWord(title.place.durationMinutes), placeEnds: ends };
  return { meta: words["format.endsAt"]({ length: durationWord(minutesToGo(title, viewer)), time: ends }) };
}

function cardName(title: DisplayTitle, started: boolean, { meta, placeEnds }: Caption): string {
  const parts = meta ? [title.name, meta] : [title.name];
  if (started && title.place) {
    const left = timeLeft(title.place);
    parts.push(placeEnds ? words["format.endsAt"]({ length: left, time: placeEnds }) : left);
  }
  return pictureName(title, "poster", parts.join(", "));
}

function PosterCell({ title, kind, index, tabStop, endsFrom, onFocus, onKeyDown }: PosterCellProps) {
  const viewer = useViewer();
  const started = viewer.hasPlace(placeKey(title), Boolean(title.place));
  const lines = caption(title, viewer, started, endsFrom);
  // shortcut: a title known only from the server's list has no page or menu yet, so its card stays in the grid's
  // keyboard path but opens nothing; give it its link and menu once the app reads a title's own details.
  if (title.listOnly) {
    return (
      <a
        className="poster-card"
        role="link"
        aria-disabled="true"
        aria-label={cardName(title, started, lines)}
        tabIndex={tabStop ? 0 : -1}
        data-index={index}
        data-focus-key={`${kind}/${title.id}`}
        data-title-focus=""
        onFocus={(event) => onFocus(event, index)}
        onKeyDown={(event) => onKeyDown(event, index)}
      >
        <Picture title={title} shape="poster" />
        <span className="poster-card__caption">
          <span className="poster-card__title" title={title.name}>{title.name}</span>{" "}
          <span className="poster-card__meta">{lines.meta}</span>
        </span>
      </a>
    );
  }
  return (
    <TitleMenu
      target={{
        title,
        key: placeKey(title),
        watched: placeWatched(title),
        hasPlace: started,
        onContinue: onContinue(title.id, viewer.historyOf),
        showDetails: true,
      }}
    >
      <Link
        className="poster-card"
        to={`/title/${title.id}`}
        aria-label={cardName(title, started, lines)}
        tabIndex={tabStop ? 0 : -1}
        data-index={index}
        data-focus-key={`${kind}/${title.id}`}
        data-title-focus=""
        onFocus={(event) => onFocus(event, index)}
        onKeyDown={(event) => onKeyDown(event, index)}
      >
        <Picture title={title} shape="poster" />
        <span className="poster-card__caption">
          <span className="poster-card__title" title={title.name}>{title.name}</span>{" "}
          <span className="poster-card__meta">{lines.meta}</span>{" "}
          {/* The card's name already says the time left. */}
          {title.place && started && (
            <span className="poster-card__place" aria-hidden="true">
              <PlaceLine title={title} place={title.place} endsAt={lines.placeEnds} />
            </span>
          )}
        </span>
      </Link>
    </TitleMenu>
  );
}
