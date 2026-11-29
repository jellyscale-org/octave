import type { FilterOption } from "../data/browse.ts";
import { words } from "../words.ts";

interface BarProps {
  options: readonly FilterOption[];
  selected: readonly string[];
  onToggle: (id: string) => void;
  onClear: () => void;
}

export function FilterBar({ options, selected, onToggle, onClear }: BarProps) {
  return (
    <div className="browse__bar" role="group" aria-label={words["heading.filters"]()}>
      {options.map((option) => (
        <button
          className="button button--quiet"
          type="button"
          key={option.id}
          aria-label={option.label}
          aria-pressed={selected.includes(option.id)}
          onClick={() => onToggle(option.id)}
        >
          {option.label}
        </button>
      ))}
      <button className="button button--quiet" type="button" disabled={selected.length === 0} onClick={onClear}>
        {words["action.clearAll"]()}
      </button>
    </div>
  );
}
