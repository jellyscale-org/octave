import { useEffect, useMemo, useRef, useState } from "react";
import { useLocation, useNavigate } from "react-router";
import { ChoiceMenu } from "../components/ChoiceMenu.tsx";
import { FilterBar, FilterSheet, FilterSidebar } from "../components/BrowseFilters.tsx";
import { LetterIndex } from "../components/LetterIndex.tsx";
import { PosterGrid, type PosterGridHandle } from "../components/PosterGrid.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import {
  applyState,
  filterOptions,
  library,
  letters,
  readState,
  rememberSort,
  sortWord,
  stateSearch,
  type BrowseKind,
  type BrowseState,
  type SortId,
} from "../data/browse.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";

const sorts: readonly SortId[] = ["titleAsc", "titleDesc", "newest", "oldest"];

export function Browse({ kind }: { kind: BrowseKind }) {
  const heading = useFocusOnNavigate();
  const viewer = useViewer();
  const location = useLocation();
  const navigate = useNavigate();
  const [currentLetter, setCurrentLetter] = useState<string>(letters[0]);
  const openedSheetHere = useRef(false);
  const grid = useRef<PosterGridHandle>(null);
  const filtersButton = useRef<HTMLButtonElement>(null);
  const sheetWasOpen = useRef(false);

  const allTitles = useMemo(() => library(kind), [kind]);
  const options = useMemo(() => filterOptions(allTitles, viewer), [allTitles, viewer]);
  const { state, filters } = useMemo(() => {
    const parsed = readState(location.search, kind);
    return {
      state: parsed,
      filters: parsed.filters.filter((id) => options.some((option) => option.id === id)),
    };
  }, [location.search, kind, options]);
  const shown = useMemo(() => applyState(allTitles, options, { ...state, filters }), [allTitles, options, state, filters]);
  const byTitle = state.sort === "titleAsc" || state.sort === "titleDesc";
  const available = useMemo(() => [...new Set(shown.map((title) => {
    const first = title.name.replace(/^(the|a|an)\s+/i, "").charAt(0).toUpperCase();
    return first >= "A" && first <= "Z" ? first : "#";
  }))], [shown]);

  useEffect(() => {
    if (sheetWasOpen.current && !state.sheet) filtersButton.current?.focus({ preventScroll: true });
    sheetWasOpen.current = state.sheet;
  }, [state.sheet]);

  function write(next: Partial<BrowseState>, replace = true) {
    const merged = { ...state, ...next };
    // Opening the sheet stays on this view, so the page must not move focus to its heading.
    const options = { replace, state: replace ? null : { sameView: true } };
    navigate({ pathname: `/${kind}`, search: stateSearch(merged) }, options);
    if (replace) window.scrollTo({ top: 0, behavior: "instant" });
  }

  function toggleFilter(id: string) {
    // Once a filter is ticked, the entry is the filtered list, not the sheet's own entry.
    if (state.sheet) openedSheetHere.current = false;
    write({ filters: filters.includes(id) ? filters.filter((item) => item !== id) : [...filters, id] });
  }

  function openSheet() {
    openedSheetHere.current = true;
    write({ sheet: true }, false);
  }

  function closeSheet() {
    if (openedSheetHere.current) {
      openedSheetHere.current = false;
      navigate(-1);
      return;
    }
    write({ sheet: false });
  }

  const count = (value: number) => words[kind === "films" ? "format.filmCount" : "format.showCount"]({ count: value });
  const headingWord = words[kind === "films" ? "heading.films" : "heading.shows"];
  let emptyMessage = words["empty.filtered"]({ kind: kind === "shows" ? "show" : "film" });
  if (allTitles.length === 0) emptyMessage = words[kind === "films" ? "empty.filmsTitle" : "empty.showsTitle"]();
  const letterIndex = (
    <LetterIndex
      available={available}
      current={currentLetter}
      onJump={(letter, focusCard) => {
        setCurrentLetter(letter);
        grid.current?.jump(letter, focusCard);
      }}
    />
  );

  return (
    <>
      <h1 className="page-title browse__heading" tabIndex={-1} ref={heading}>{headingWord()}</h1>
      <div className="browse__toolbar">
        <p className="browse__count" aria-live="polite">
          {words["filter.ofTotal"]({ shown: count(shown.length), total: count(allTitles.length) })}
        </p>
        <div className="browse__tools">
          <ChoiceMenu
            name={words["action.sortBy"]()}
            button={words["action.sortBy"]()}
            choices={sorts.map((sort) => ({ id: sort, label: sortWord(sort), selected: sort === state.sort }))}
            onPick={(sort) => {
              rememberSort(kind, sort as SortId);
              write({ sort: sort as SortId });
            }}
          />
          {byTitle && <div className="browse__jump">{letterIndex}</div>}
        </div>
      </div>
      <FilterBar
        options={options}
        selected={filters}
        onToggle={toggleFilter}
        onClear={() => write({ filters: [] })}
        onOpenSheet={openSheet}
        filtersButton={filtersButton}
        sheetOpen={state.sheet}
      />
      <div className="browse__body">
        <FilterSidebar options={options} allTitles={allTitles} selected={filters} onToggle={toggleFilter} />
        <div className="browse__content">
          <PosterGrid
            ref={grid}
            titles={shown}
            kind={kind}
            emptyMessage={emptyMessage}
            onActiveLetter={setCurrentLetter}
          />
          {shown.length === 0 && allTitles.length > 0 && (
            <button className="button button--quiet" type="button" onClick={() => write({ filters: [] })}>
              {words["action.clearAll"]()}
            </button>
          )}
        </div>
        {byTitle && <div className="browse__letters">{letterIndex}</div>}
      </div>
      {state.sheet && (
        <FilterSheet
          options={options}
          allTitles={allTitles}
          selected={filters}
          count={shown.length}
          onToggle={toggleFilter}
          onClose={closeSheet}
        />
      )}
    </>
  );
}
