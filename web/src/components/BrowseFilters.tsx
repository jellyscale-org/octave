import { useEffect, useRef, type KeyboardEvent } from "react";
import type { FilterOption } from "../data/browse.ts";
import { filterCount } from "../data/browse.ts";
import { words } from "../words.ts";

interface OptionProps {
  option: FilterOption;
  titles: readonly import("../data/display.ts").DisplayTitle[];
  checked: boolean;
  onToggle: (id: string) => void;
}

function FilterRow({ option, titles, checked, onToggle }: OptionProps) {
  return (
    <label className="filter-row">
      <input type="checkbox" checked={checked} onChange={() => onToggle(option.id)} />
      <span className="filter-row__name">{option.label}</span>
      <span className="filter-row__count">{words["filter.titleCount"]({ count: filterCount(option, titles) })}</span>
    </label>
  );
}

interface ListProps {
  options: readonly FilterOption[];
  titles: readonly import("../data/display.ts").DisplayTitle[];
  selected: readonly string[];
  onToggle: (id: string) => void;
}

function FilterList({ options, titles, selected, onToggle }: ListProps) {
  return (
    <>
      {options.map((option) => (
        <FilterRow
          key={option.id}
          option={option}
          titles={titles}
          checked={selected.includes(option.id)}
          onToggle={onToggle}
        />
      ))}
      <p className="filter-list__note">{words["filter.moreGenresAndPeople"]()}</p>
    </>
  );
}

interface BarProps {
  options: readonly FilterOption[];
  selected: readonly string[];
  onToggle: (id: string) => void;
  onClear: () => void;
  onOpenSheet: () => void;
  sheetOpen: boolean;
}

export function FilterBar({ options, selected, onToggle, onClear, onOpenSheet, sheetOpen }: BarProps) {
  const tags = options.filter((option) => selected.includes(option.id));
  return (
    <div className="browse__bar">
      {tags.map((option) => (
        <button
          className="filter-tag"
          type="button"
          key={option.id}
          aria-label={words["filter.remove"]({ filter: option.label })}
          onClick={() => onToggle(option.id)}
        >
          {option.label}
        </button>
      ))}
      <button className="button button--quiet" type="button" disabled={tags.length === 0} onClick={onClear}>
        {words["action.clearAll"]()}
      </button>
      <button
        className="button button--quiet browse__filters-button"
        type="button"
        aria-haspopup="dialog"
        aria-expanded={sheetOpen}
        onClick={onOpenSheet}
      >
        {words["action.filters"]()}
      </button>
    </div>
  );
}

interface SidebarProps extends Omit<ListProps, "titles"> {
  allTitles: readonly import("../data/display.ts").DisplayTitle[];
}

export function FilterSidebar({ options, allTitles, selected, onToggle }: SidebarProps) {
  return (
    <aside className="browse__sidebar" aria-labelledby="browse-filters-heading">
      <h2 className="browse__sidebar-title" id="browse-filters-heading">{words["heading.filters"]()}</h2>
      <div className="filter-list">
        <FilterList options={options} titles={allTitles} selected={selected} onToggle={onToggle} />
      </div>
    </aside>
  );
}

interface SheetProps extends Omit<ListProps, "titles"> {
  allTitles: readonly import("../data/display.ts").DisplayTitle[];
  count: number;
  onClose: () => void;
}

export function FilterSheet({ options, allTitles, selected, count, onToggle, onClose }: SheetProps) {
  const sheet = useRef<HTMLDivElement>(null);
  const opener = useRef<HTMLElement | null>(null);

  useEffect(() => {
    opener.current = document.activeElement instanceof HTMLElement ? document.activeElement : null;
    sheet.current?.querySelector<HTMLElement>("input, button")?.focus();
    return () => opener.current?.focus({ preventScroll: true });
  }, []);

  function onKeyDown(event: KeyboardEvent<HTMLDivElement>) {
    if (event.key === "Escape") {
      event.preventDefault();
      onClose();
      return;
    }
    if (event.key !== "Tab") return;
    const controls = Array.from(sheet.current?.querySelectorAll<HTMLElement>("button, input") ?? []);
    const index = controls.indexOf(document.activeElement as HTMLElement);
    event.preventDefault();
    const step = event.shiftKey ? -1 : 1;
    controls[(index + step + controls.length) % controls.length]?.focus();
  }

  return (
    <div className="browse-sheet-scrim">
      <div className="browse-sheet" role="dialog" aria-modal="true" aria-labelledby="browse-sheet-heading" ref={sheet} onKeyDown={onKeyDown}>
        <div className="browse-sheet__head">
          <h2 className="browse__sidebar-title" id="browse-sheet-heading">{words["heading.filters"]()}</h2>
          <button className="button button--quiet" type="button" onClick={onClose}>{words["action.cancel"]()}</button>
        </div>
        <div className="browse-sheet__list filter-list">
          <FilterList options={options} titles={allTitles} selected={selected} onToggle={onToggle} />
        </div>
        <div className="browse-sheet__actions">
          <button className="button button--primary" type="button" onClick={onClose}>
            {words["action.showCount"]({ count })}
          </button>
        </div>
      </div>
    </div>
  );
}
