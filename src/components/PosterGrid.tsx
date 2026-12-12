import { useEffect, useImperativeHandle, useLayoutEffect, useMemo, useRef, useState, type FocusEvent, type KeyboardEvent, type Ref } from "react";
import { flushSync } from "react-dom";
import { Link } from "react-router";
import type { BrowseKind } from "../data/browse.ts";
import { letterOf, minutesToGo } from "../data/browse.ts";
import type { DisplayTitle } from "../data/display.ts";
import { durationWord } from "../data/display.ts";
import { useViewer, type ViewerValue } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { CardLabelLine, CardMeta } from "./CardMeta.tsx";
import { Picture, pictureName } from "./Picture.tsx";
import { savedFocusKey } from "./focus.ts";
import { endsAt } from "./useClock.ts";
import { rowShapes, useRowWindow, type RowShape } from "./rowWindow.ts";
import { TitleColor } from "./useTitleColor.ts";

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
  // Told the last title mounted, so a list loaded in pages can load ahead.
  onRange?: (last: number) => void;
  // The page takes the color of the title with the grid's tab stop: the one focused last, or the first.
  takesColor?: boolean;
}

function rowClass({ twoLines, place }: RowShape): string {
  let name = "browse__row";
  if (twoLines) name += " browse__row--two-lines";
  if (place) name += " browse__row--place";
  return name;
}

// While Finish by is set, the meta line may take two lines; Films keeps a third for a film's label.
function gridClass(kind: PosterKind, endsFrom: number | undefined): string {
  if (endsFrom === undefined) return "browse__grid";
  if (kind === "shows") return "browse__grid browse__grid--ends";
  return "browse__grid browse__grid--ends browse__grid--labels";
}

export function PosterGrid({ ref, titles, kind, emptyMessage, emptyBody, onActiveLetter, endsFrom, onRange, takesColor = false }: PosterGridProps) {
  const grid = useRef<HTMLDivElement>(null);
  const ruler = useRef<HTMLDivElement>(null);
  // The server's list grows in place, so its length says when the cards are new as well as the list itself. The first
  // release draws no place line on a card.
  const cards = useMemo(() => titles.map((title) => ({ name: title.name, place: false })), [titles, titles.length]);
  const [chosen, setActive] = useState(() => {
    const key = savedFocusKey();
    return Math.max(0, titles.findIndex((title) => `${kind}/${title.id}` === key));
  });
  const active = Math.max(0, Math.min(chosen, titles.length - 1));
  const restoreFocus = useRef(false);
  // Whether the grid held focus before this render's DOM changes: read then, since a change can unmount the card.
  const gridHadFocus = useRef(false);
  gridHadFocus.current = Boolean(grid.current?.contains(document.activeElement));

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

  const { columns, segments, rowCount, lastMounted, layoutVersion } = useRowWindow(grid, ruler, cards, active);
  const lastIndex = Math.min(titles.length - 1, (lastMounted + 1) * columns - 1);
  useEffect(() => {
    onRange?.(lastIndex);
  }, [onRange, lastIndex]);

  // A new width or a new text size changes the rows' places; the card the viewer was on is drawn again where it now
  // sits and brought back into view. One resize can change the layout more than once, as the page around the grid
  // follows, so focus is kept until the viewer next acts.
  const laidOut = useRef({ columns: 0, version: 0 });
  useLayoutEffect(() => {
    const changed = laidOut.current.columns !== columns || laidOut.current.version !== layoutVersion;
    laidOut.current = { columns, version: layoutVersion };
    if (!changed) return;
    if (!restoreFocus.current && !gridHadFocus.current) return;
    const focused = document.activeElement;
    const movedAway = focused !== null && focused !== document.body && !grid.current?.contains(focused);
    if (movedAway) {
      restoreFocus.current = false;
      return;
    }
    const card = grid.current?.querySelector<HTMLElement>(`[data-index="${active}"]`);
    card?.focus({ preventScroll: true });
    card?.scrollIntoView({ block: "nearest", inline: "nearest" });
  }, [active, columns, layoutVersion]);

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

  const colorTitle = titles[active];
  return (
    <div
      className={gridClass(kind, endsFrom)}
      ref={grid}
      id="browse-grid"
      role="grid"
      tabIndex={-1}
      aria-label={words[gridWords[kind]]()}
      aria-rowcount={rowCount}
      aria-colcount={columns}
    >
      {takesColor && colorTitle && <TitleColor key={colorTitle.id} title={colorTitle} />}
      <RowRuler ref={ruler} />
      {segments.map((segment) => {
        if (segment.kind === "gap") {
          return <div key={`gap-${segment.row}`} role="presentation" style={{ blockSize: segment.height }} />;
        }
        const first = segment.row * columns;
        return (
          <div className={rowClass(segment.shape)} role="row" aria-rowindex={segment.row + 1} key={segment.row}>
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

// One row of each shape, each with one empty card, laid out by the grid's own styles and never seen: their heights
// stand in for the rows out of sight, and their title gives a title's room and font. It carries no card's own class,
// so what reads the grid's cards never counts it.
function RowRuler({ ref }: { ref: Ref<HTMLDivElement> }) {
  return (
    <div className="browse__ruler" ref={ref} aria-hidden="true" role="presentation">
      {rowShapes.map((shape) => (
        <div className={rowClass(shape)} key={rowClass(shape)}>
          <div className="browse__item">
            <span className="browse__ruler-card">
              <span className="browse__ruler-picture" />
              <span className="poster-card__caption">
                <span className="poster-card__title" data-ruler-title="" />
              </span>
            </span>
          </div>
        </div>
      ))}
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

// Every poster is captioned with its year; while Finish by is set, with its time left and when it ends.
function caption(title: DisplayTitle, viewer: ViewerValue, endsFrom: number | undefined): string {
  if (endsFrom === undefined) return title.year ? String(title.year) : "";
  const left = minutesToGo(title, viewer);
  return words["format.endsAt"]({ length: durationWord(left), time: endsAt(endsFrom, left) });
}

function cardName(title: DisplayTitle, meta: string): string {
  const parts = meta ? [title.name, meta] : [title.name];
  if (title.label) parts.push(title.label);
  return pictureName(title, "poster", parts.join(", "));
}

// A poster opens its title's page; the first release offers no Resume and no watched controls on it.
function PosterCell({ title, kind, index, tabStop, endsFrom, onFocus, onKeyDown }: PosterCellProps) {
  const viewer = useViewer();
  const meta = caption(title, viewer, endsFrom);
  const besideMeta = endsFrom === undefined ? title.label : undefined;
  const underMeta = endsFrom === undefined ? undefined : title.label;
  return (
    <Link
      className="poster-card"
      to={`/title/${title.id}`}
      data-ask-ahead={title.id}
      aria-label={cardName(title, meta)}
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
        <CardMeta className="poster-card__meta" facts={meta} label={besideMeta} />
        {underMeta && <CardLabelLine label={underMeta} />}
      </span>
    </Link>
  );
}
