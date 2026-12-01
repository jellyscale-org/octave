import { useEffect, useMemo, useRef, useState } from "react";
import { useLocation, useNavigate } from "react-router";
import { ChoiceMenu } from "../components/ChoiceMenu.tsx";
import { FilterBar } from "../components/BrowseFilters.tsx";
import { Icon } from "../components/Icons.tsx";
import { LetterIndex } from "../components/LetterIndex.tsx";
import { PosterGrid, type PosterGridHandle } from "../components/PosterGrid.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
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
  readState,
  sortWord,
  stateSearch,
  type BrowseKind,
  type BrowseState,
  type FilterId,
} from "../data/browse.ts";
import { sortIds } from "../data/preferences.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";

const minute = 60_000;

export function Browse({ kind }: { kind: BrowseKind }) {
  const heading = useFocusOnNavigate();
  const viewer = useViewer();
  const location = useLocation();
  const navigate = useNavigate();
  const now = useMinuteClock();
  const [currentLetter, setCurrentLetter] = useState<string>(letters[0]);
  const grid = useRef<PosterGridHandle>(null);

  const allTitles = useMemo(() => library(kind), [kind]);
  const options = useMemo(() => filterOptions(allTitles, viewer, kind), [allTitles, viewer, kind]);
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
  const filtered = state.filters.length > 0 || finishBy !== undefined;
  const available = useMemo(() => {
    const present = new Set(shown.map(letterOf));
    return letters.filter((letter) => present.has(letter));
  }, [shown]);

  function write(next: Partial<BrowseState>) {
    navigate({ pathname: `/${kind}`, search: stateSearch({ ...state, ...next }) }, { replace: true });
    window.scrollTo({ top: 0, behavior: "instant" });
  }

  // A chosen time that has passed returns to any time, in the address and on this device too.
  const finishPassed = state.finishBy !== undefined && finishBy === undefined;
  useEffect(() => {
    if (!finishPassed) return;
    if (viewer.preferences[`${kind}FinishBy`] !== null) viewer.setPreference(`${kind}FinishBy`, null);
    navigate({ pathname: `/${kind}`, search: stateSearch({ ...state, finishBy: undefined }) }, { replace: true });
  }, [finishPassed, kind, navigate, state, viewer]);

  // Kept on this device as the sort is: a choice that can't be kept isn't made, and the error says why.
  function keep(filters: readonly FilterId[], finish: number | undefined): boolean {
    const instant = finish === undefined ? null : finishInstant(finish, now);
    return viewer.setPreference(`${kind}Filters`, filters) && viewer.setPreference(`${kind}FinishBy`, instant);
  }

  function toggleFilter(id: FilterId) {
    const filters = state.filters.includes(id) ? state.filters.filter((item) => item !== id) : [...state.filters, id];
    if (!keep(filters, finishBy)) return;
    write({ filters });
  }

  function pickFinish(time: number | undefined) {
    if (!keep(state.filters, time)) return;
    write({ finishBy: time });
  }

  function clearAll() {
    if (!keep([], undefined)) return;
    write({ filters: [], finishBy: undefined });
  }

  const count = (value: number) => words[kind === "films" ? "format.filmCount" : "format.showCount"]({ count: value });
  const countWords = filtered
    ? words["filter.ofTotal"]({ shown: shown.length.toLocaleString(), total: count(allTitles.length) })
    : count(allTitles.length);
  let emptyMessage = words["empty.filtered"]({ kind: kind === "shows" ? "show" : "film" });
  let emptyBody: string | undefined;
  if (allTitles.length === 0) {
    emptyMessage = words[kind === "films" ? "empty.filmsTitle" : "empty.showsTitle"]();
    emptyBody = words[kind === "films" ? "empty.filmsBody" : "empty.showsBody"]();
  }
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
    <div className="browse">
      <div className="browse__head">
        <h1 className="browse__heading" tabIndex={-1} ref={heading}>{words[kind === "films" ? "heading.films" : "heading.shows"]()}</h1>
        <p className="browse__count" aria-live="polite">{countWords}</p>
        <div className="browse__tools">
          {byTitle && shown.length > 0 && <div className="browse__jump">{letterIndex}</div>}
          <ChoiceMenu
            name={words["action.sortBy"]()}
            className="button button--secondary browse__sort"
            button={<><span>{words["action.sortBy"]()}</span><Icon name="down" /></>}
            choices={sortIds.map((sort) => ({ id: sort, label: sortWord(sort), selected: sort === state.sort }))}
            onPick={(sort) => {
              const nextSort = sortIds.find((id) => id === sort);
              if (!nextSort || !viewer.setPreference(`${kind}Sort`, nextSort)) return;
              write({ sort: nextSort });
            }}
          />
        </div>
      </div>
      {viewer.preferenceError && <p className="browse__message" role="alert">{viewer.preferenceError}</p>}
      {allTitles.length > 0 && (
        <FilterBar
          options={options}
          selected={state.filters}
          onToggle={toggleFilter}
          finish={offersFinish ? { chosen: finishBy, now, onPick: pickFinish } : undefined}
          onClear={clearAll}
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
          {shown.length === 0 && allTitles.length > 0 && (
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
        {byTitle && shown.length > 0 && <div className="browse__letters">{letterIndex}</div>}
      </div>
    </div>
  );
}
