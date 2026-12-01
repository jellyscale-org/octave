import { useRef } from "react";
import type { FilterId, FilterOption } from "../data/browse.ts";
import { finishChoices, finishInstant } from "../data/browse.ts";
import { words } from "../words.ts";
import { ChoiceMenu } from "./ChoiceMenu.tsx";
import { Icon } from "./Icons.tsx";
import { clockTime } from "./useClock.ts";

export interface FinishBy {
  // Minutes since midnight, or nothing for any time.
  chosen: number | undefined;
  now: number;
  onPick: (finishBy: number | undefined) => void;
}

interface BarProps {
  options: readonly FilterOption[];
  selected: readonly FilterId[];
  onToggle: (id: FilterId) => void;
  // Only where the list carries running times.
  finish?: FinishBy;
  onClear: () => void;
}

const anyTime = "any";

function FinishByMenu({ chosen, now, onPick }: FinishBy) {
  const timeWord = (finishBy: number) => clockTime(new Date(finishInstant(finishBy, now)));
  const label = chosen === undefined ? words["filter.finishByAny"]() : words["filter.finishBy"]({ time: timeWord(chosen) });
  const choices = [
    { id: anyTime, label: words["filter.finishByAny"](), selected: chosen === undefined },
    ...finishChoices(now).map((finishBy) => ({ id: String(finishBy), label: timeWord(finishBy), selected: finishBy === chosen })),
  ];
  // A chosen time stays offered even once the next ones have moved on.
  if (chosen !== undefined && !choices.some((choice) => choice.selected)) {
    choices.splice(1, 0, { id: String(chosen), label: timeWord(chosen), selected: true });
  }
  return (
    <ChoiceMenu
      name={label}
      className={chosen === undefined ? "chip" : "chip chip--selected"}
      button={(
        <>
          {chosen !== undefined && <Icon name="check" />}
          <span>{label}</span>
          <Icon name="down" />
        </>
      )}
      choices={choices}
      onPick={(id) => onPick(id === anyTime ? undefined : Number(id))}
    />
  );
}

// The quick filters: each applies at once, they combine, and Clear all shows everything again.
export function FilterBar({ options, selected, onToggle, finish, onClear }: BarProps) {
  const group = useRef<HTMLDivElement>(null);
  const anyOn = selected.length > 0 || finish?.chosen !== undefined;
  if (options.length === 0 && !finish) return null;

  // Clear all leaves with what it cleared, so focus moves to the first filter.
  function clear() {
    onClear();
    group.current?.querySelector<HTMLElement>("button")?.focus();
  }

  return (
    <div className="quick-filters" role="group" aria-label={words["heading.filters"]()} ref={group}>
      {options.map((option) => {
        const pressed = selected.includes(option.id);
        return (
          <button className="chip" type="button" key={option.id} aria-pressed={pressed} onClick={() => onToggle(option.id)}>
            {pressed && <Icon name="check" />}
            <span>{option.label}</span>
          </button>
        );
      })}
      {finish && <FinishByMenu {...finish} />}
      {anyOn && (
        <button className="button button--quiet quick-filters__clear" type="button" onClick={clear}>
          {words["action.clearAll"]()}
        </button>
      )}
    </div>
  );
}
