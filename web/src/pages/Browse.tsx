import { useMemo, useRef, useState } from "react";
import { useLocation, useNavigate } from "react-router";
import { ChoiceMenu } from "../components/ChoiceMenu.tsx";
import { FilterBar } from "../components/BrowseFilters.tsx";
import { LetterIndex } from "../components/LetterIndex.tsx";
import { PosterGrid, type PosterGridHandle } from "../components/PosterGrid.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import {
  applyState,
  filterOptions,
  letterOf,
  library,
  letters,
  readState,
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
  const grid = useRef<PosterGridHandle>(null);

  const allTitles = useMemo(() => library(kind), [kind]);
  const options = useMemo(() => filterOptions(allTitles, viewer), [allTitles, viewer]);
  const { state, filters } = useMemo(() => {
    const parsed = readState(location.search, viewer.preferences[`${kind}Sort`]);
    return {
      state: parsed,
      filters: parsed.filters.filter((id) => options.some((option) => option.id === id)),
    };
  }, [location.search, kind, options, viewer.preferences]);
  const shown = useMemo(() => applyState(allTitles, options, { ...state, filters }), [allTitles, options, state, filters]);
  const byTitle = state.sort === "titleAsc" || state.sort === "titleDesc";
  const available = useMemo(() => {
    const present = new Set(shown.map(letterOf));
    return letters.filter((letter) => present.has(letter));
  }, [shown]);

  function write(next: Partial<BrowseState>) {
    navigate({ pathname: `/${kind}`, search: stateSearch({ ...state, ...next }) }, { replace: true });
    window.scrollTo({ top: 0, behavior: "instant" });
  }

  function toggleFilter(id: string) {
    write({ filters: filters.includes(id) ? filters.filter((item) => item !== id) : [...filters, id] });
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
          {words["filter.ofTotal"]({ shown: shown.length, total: count(allTitles.length) })}
        </p>
        <div className="browse__tools">
          <ChoiceMenu
            name={words["action.sortBy"]()}
            button={words["action.sortBy"]()}
            choices={sorts.map((sort) => ({ id: sort, label: sortWord(sort), selected: sort === state.sort }))}
            onPick={(sort) => {
              const nextSort = sort as SortId;
              if (!viewer.setPreference(`${kind}Sort`, nextSort)) return;
              write({ sort: nextSort });
            }}
          />
          {byTitle && <div className="browse__jump">{letterIndex}</div>}
        </div>
      </div>
      {viewer.preferenceError && <p className="browse__message" role="alert">{viewer.preferenceError}</p>}
      <FilterBar
        options={options}
        selected={filters}
        onToggle={toggleFilter}
        onClear={() => write({ filters: [] })}
      />
      <div className="browse__body">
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
    </>
  );
}
