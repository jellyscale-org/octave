import { useEffect, useLayoutEffect, useMemo, useRef, useState } from "react";
import { useLocation, useNavigate } from "react-router";
import { ClearAll, QuickFilters, SortMenu, type FinishBy } from "../components/BrowseFilters.tsx";
import { FilterSheet } from "../components/FilterSheet.tsx";
import { LetterIndex } from "../components/LetterIndex.tsx";
import { LetterStrip } from "../components/LetterStrip.tsx";
import { PosterGrid, type PosterGridHandle } from "../components/PosterGrid.tsx";
import { focusControl, useBrowseLayout } from "../components/browseLayout.ts";
import { useFocusOnNavigate } from "../components/focus.ts";
import { useReturningLine } from "../components/returningLine.ts";
import { useMinuteClock } from "../components/useClock.ts";
import {
  activeFinish,
  applyState,
  carriesRunningTimes,
  filterOptions,
  finishInstant,
  letterOf,
  library,
  letters,
  minutesOfDay,
  minutesToGo,
  namesUnknownFilter,
  readState,
  sortWord,
  stateSearch,
  type BrowseKind,
  type BrowseState,
  type FilterId,
  type SortId,
} from "../data/browse.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";

const minute = 60_000;

interface PendingJump {
  letter: string;
  focusCard: boolean;
}

// The order a letter switched away from, and the place in it, for Back to that order.
interface EarlierOrder {
  sort: SortId;
  scroll: number;
}

export function Browse({ kind }: { kind: BrowseKind }) {
  const heading = useFocusOnNavigate();
  const viewer = useViewer();
  const location = useLocation();
  const navigate = useNavigate();
  const now = useMinuteClock();
  const layout = useBrowseLayout();
  const narrow = layout === "narrow";
  const { marker, line, stuck, tucked } = useReturningLine(narrow);
  const [currentLetter, setCurrentLetter] = useState<string>(letters[0]);
  // The letter a switch to title order was made for, said under the count until the next change.
  const [switchedFor, setSwitchedFor] = useState<string | undefined>(undefined);
  const [earlier, setEarlier] = useState<EarlierOrder | undefined>(undefined);
  const [sheetOpen, setSheetOpen] = useState(false);
  // Only a window too short for the strip below the line of controls has it beside the line.
  const [stripBesideLine, setStripBesideLine] = useState(false);
  const pendingJump = useRef<PendingJump | undefined>(undefined);
  const pendingScroll = useRef<number | undefined>(undefined);
  const grid = useRef<PosterGridHandle>(null);

  const allTitles = useMemo(() => library(kind, viewer.historyOf), [kind, viewer.historyOf]);
  const options = useMemo(() => filterOptions(allTitles, viewer), [allTitles, viewer]);
  const offersFinish = useMemo(() => carriesRunningTimes(allTitles), [allTitles]);
  const state = useMemo(() => {
    const keptFinish = viewer.preferences[`${kind}FinishBy`];
    const parsed = readState(location.search, {
      sort: viewer.preferences[`${kind}Sort`],
      filters: viewer.preferences[`${kind}Filters`],
      finishBy: keptFinish === null ? undefined : minutesOfDay(keptFinish),
    });
    const filters = parsed.filters.filter((id) => options.some((option) => option.id === id));
    return { ...parsed, filters, finishBy: offersFinish ? parsed.finishBy : undefined };
  }, [location.search, kind, options, offersFinish, viewer.preferences]);
  const finishBy = activeFinish(state.finishBy, now);
  const shown = useMemo(() => {
    if (finishBy === undefined) return applyState(allTitles, options, state);
    const deadline = finishInstant(finishBy, now);
    return applyState(allTitles, options, state, (title) => now + minutesToGo(title, viewer) * minute <= deadline);
  }, [allTitles, options, state, finishBy, now, viewer]);
  const byTitle = state.sort === "titleAsc" || state.sort === "titleDesc";
  const filtersOn = state.filters.length + (finishBy === undefined ? 0 : 1);
  const available = useMemo(() => {
    const present = new Set(shown.map(letterOf));
    return letters.filter((letter) => present.has(letter));
  }, [shown]);

  function write(next: Partial<BrowseState>) {
    setSwitchedFor(undefined);
    setEarlier(undefined);
    navigate({ pathname: `/${kind}`, search: stateSearch({ ...state, ...next }) }, { replace: true });
    window.scrollTo({ top: 0, behavior: "instant" });
  }

  // A chosen time that has passed returns to any time, in the address and on this device too; a filter the app
  // no longer has leaves the address.
  const finishPassed = state.finishBy !== undefined && finishBy === undefined;
  const unknownFilter = namesUnknownFilter(location.search);
  useEffect(() => {
    if (!finishPassed && !unknownFilter) return;
    if (finishPassed && viewer.preferences[`${kind}FinishBy`] !== null) viewer.rememberPreference(`${kind}FinishBy`, null);
    navigate({ pathname: `/${kind}`, search: stateSearch({ ...state, finishBy }, { noFilters: true }) }, { replace: true });
  }, [finishPassed, unknownFilter, finishBy, kind, navigate, state, viewer]);

  // A letter chosen in another order waits for the list to be redrawn in title order; the jump mounts its card
  // synchronously, which React allows only once this commit is done.
  useLayoutEffect(() => {
    const pending = pendingJump.current;
    if (!pending || !byTitle) return;
    pendingJump.current = undefined;
    queueMicrotask(() => grid.current?.jump(pending.letter, pending.focusCard));
  }, [byTitle, shown]);

  // Back to the earlier order returns to the place in it, once the list is redrawn in that order.
  useLayoutEffect(() => {
    const scroll = pendingScroll.current;
    if (scroll === undefined) return;
    pendingScroll.current = undefined;
    window.scrollTo({ top: scroll, behavior: "instant" });
  }, [shown]);

  // The address and the page carry the filters; this device remembers them where its storage allows.
  function keep(filters: readonly FilterId[], finish: number | undefined) {
    viewer.rememberPreference(`${kind}Filters`, filters);
    viewer.rememberPreference(`${kind}FinishBy`, finish === undefined ? null : finishInstant(finish, now));
  }

  function toggleFilter(id: FilterId) {
    const filters = state.filters.includes(id) ? state.filters.filter((item) => item !== id) : [...state.filters, id];
    keep(filters, finishBy);
    write({ filters });
  }

  function pickFinish(time: number | undefined) {
    keep(state.filters, time);
    write({ finishBy: time });
  }

  function clearAll() {
    keep([], undefined);
    write({ filters: [], finishBy: undefined });
  }

  // A sort is kept on this device; where it can't be, the list stays as it is and the page says why.
  function pickSort(sort: SortId): boolean {
    if (!viewer.setPreference(`${kind}Sort`, sort)) return false;
    write({ sort });
    return true;
  }

  // In another order, a letter first switches to title order, kept like any sort, and says so.
  function chooseLetter(letter: string, focusCard: boolean) {
    setCurrentLetter(letter);
    if (byTitle) {
      if (switchedFor) setSwitchedFor(letter);
      grid.current?.jump(letter, focusCard);
      return;
    }
    const from = { sort: state.sort, scroll: window.scrollY };
    if (!pickSort("titleAsc")) return;
    setSwitchedFor(letter);
    setEarlier(from);
    pendingJump.current = { letter, focusCard };
  }

  function backToEarlier() {
    if (!earlier || !pickSort(earlier.sort)) return;
    pendingScroll.current = earlier.scroll;
    focusControl("sort");
  }

  const count = (value: number) => words[kind === "films" ? "format.filmCount" : "format.showCount"]({ count: value });
  const countWords = filtersOn > 0
    ? words["filter.ofTotal"]({ shown: shown.length.toLocaleString(), total: count(allTitles.length) })
    : count(allTitles.length);
  let emptyMessage = words["empty.filtered"]({ kind: kind === "shows" ? "show" : "film" });
  let emptyBody: string | undefined;
  if (allTitles.length === 0) {
    emptyMessage = words[kind === "films" ? "empty.filmsTitle" : "empty.showsTitle"]();
    emptyBody = words[kind === "films" ? "empty.filmsBody" : "empty.showsBody"]();
  }
  const hasTitles = allTitles.length > 0;
  const finish: FinishBy | undefined = offersFinish ? { chosen: finishBy, now, onPick: pickFinish } : undefined;
  const current = byTitle ? currentLetter : undefined;
  const sortMenu = (className: string) => <SortMenu sort={state.sort} onPick={pickSort} className={className} />;
  const status = switchedFor ? words["letters.switchedToTitle"]({ letter: switchedFor }) : "";

  let lineClass = "browse__line";
  if (stuck) lineClass += " browse__line--stuck";
  if (tucked) lineClass += " browse__line--tucked";
  let pageClass = "browse";
  if (narrow) pageClass += " browse--narrow";
  if (narrow && stripBesideLine) pageClass += " browse--strip-beside-line";

  return (
    <div className={pageClass}>
      <div className="browse__head">
        <h1 className="browse__heading" tabIndex={-1} ref={heading}>{words[kind === "films" ? "heading.films" : "heading.shows"]()}</h1>
        <p className="browse__count" aria-live="polite">{countWords}</p>
        {!narrow && hasTitles && (
          <div className="browse__tools">{sortMenu("button button--secondary browse__sort")}</div>
        )}
        <div className="browse__switched">
          <p className="browse__status" role="status">{status}</p>
          {switchedFor && earlier && (
            <button className="button button--quiet browse__back" type="button" onClick={backToEarlier}>
              {words["letters.backToOrder"]({ order: sortWord(earlier.sort) })}
            </button>
          )}
        </div>
      </div>
      {viewer.preferenceError && <p className="browse__message" role="alert">{viewer.preferenceError}</p>}
      {narrow && hasTitles && (
        <>
          <div ref={marker} />
          <div className={lineClass} ref={line}>
            {/* A control the keyboard reaches is brought whole into view, not left cut at the edge. A press is
                left alone: scrolling then would slide the page under the pointer, and the press would miss. */}
            <div
              className="browse__line-scroll"
              onFocus={(event) => {
                if (event.target.matches(":focus-visible")) event.target.scrollIntoView({ block: "nearest", inline: "nearest" });
              }}
            >
              <button className="chip" type="button" data-control="filters" aria-haspopup="dialog" onClick={() => setSheetOpen(true)}>
                <span>{filtersOn > 0 ? words["action.filtersCount"]({ count: filtersOn }) : words["action.filters"]()}</span>
              </button>
              {sortMenu("chip")}
              <QuickFilters options={options} selected={state.filters} onToggle={toggleFilter} finish={finish} />
            </div>
          </div>
        </>
      )}
      {!narrow && hasTitles && (
        <QuickFilters
          options={options}
          selected={state.filters}
          onToggle={toggleFilter}
          finish={finish}
          end={<ClearAll anyOn={filtersOn > 0} onClear={clearAll} className="button button--quiet quick-filters__clear" />}
        />
      )}
      {narrow && sheetOpen && (
        <FilterSheet
          options={options}
          selected={state.filters}
          onToggle={toggleFilter}
          finish={finish}
          sort={state.sort}
          onSort={pickSort}
          shownCount={shown.length}
          anyOn={filtersOn > 0}
          onClear={clearAll}
          onClose={() => setSheetOpen(false)}
        />
      )}
      <div className="browse__body">
        <div className="browse__content">
          <PosterGrid
            ref={grid}
            titles={shown}
            kind={kind}
            emptyMessage={emptyMessage}
            emptyBody={emptyBody}
            onActiveLetter={setCurrentLetter}
            endsFrom={finishBy === undefined ? undefined : now}
          />
          {shown.length === 0 && hasTitles && (
            <button
              className="button button--secondary browse__clear"
              type="button"
              onClick={() => {
                clearAll();
                document.querySelector<HTMLElement>(".quick-filters button")?.focus();
              }}
            >
              {words["action.clearAll"]()}
            </button>
          )}
        </div>
        {!narrow && hasTitles && (
          <div className="browse__letters">
            <LetterIndex available={available} current={current} onChoose={chooseLetter} />
          </div>
        )}
        {narrow && hasTitles && (
          <LetterStrip
            available={available}
            current={current}
            onPreview={byTitle ? (letter) => grid.current?.jump(letter, false) : undefined}
            onChoose={chooseLetter}
            onBesideLine={setStripBesideLine}
          />
        )}
      </div>
    </div>
  );
}
