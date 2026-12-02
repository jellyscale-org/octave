import { useEffect, useRef, type KeyboardEvent } from "react";
import { letters } from "../data/browse.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { ChoiceMenu, type Choice } from "./ChoiceMenu.tsx";
import { Icon } from "./Icons.tsx";
import { isPlainSingleKey } from "./singleKey.ts";

interface LetterIndexProps {
  // The index down the edge, or a menu where the window is too short for it.
  mode: "index" | "menu";
  available: readonly string[];
  // The current letter, shown only while the list is in title order.
  current: string | undefined;
  onChoose: (letter: string, focusCard: boolean) => void;
}

export const letterLabel = (letter: string) => `${words["action.jumpToLetter"]()} ${letter}`;

export function LetterIndex({ mode, available, current, onChoose }: LetterIndexProps) {
  const viewer = useViewer();
  const list = useRef<HTMLElement>(null);

  // Where the letters don't all fit, the index scrolls itself to the current one, never the page.
  useEffect(() => {
    const index = list.current;
    const letter = index?.querySelector<HTMLElement>("[aria-current]");
    if (!index || !letter) return;
    const top = letter.offsetTop;
    const bottom = top + letter.offsetHeight;
    if (top < index.scrollTop) index.scrollTop = top;
    if (bottom > index.scrollTop + index.clientHeight) index.scrollTop = bottom - index.clientHeight;
  }, [current]);

  function step(pressed: string, focusCard: boolean) {
    const letter = pressed.toUpperCase();
    if (available.includes(letter)) onChoose(letter, focusCard);
  }

  function onKeyDown(event: KeyboardEvent<HTMLElement>) {
    if (viewer.singleKeys && isPlainSingleKey(event.nativeEvent, event.key) && /^[a-z0-9#]$/i.test(event.key)) {
      event.preventDefault();
      step(event.key, false);
      return;
    }
    if (event.key === "ArrowDown" || event.key === "ArrowUp") {
      event.preventDefault();
      const direction = event.key === "ArrowDown" ? 1 : -1;
      const index = current === undefined ? -1 : available.indexOf(current);
      const start = index < 0 && direction < 0 ? 0 : index;
      const next = available[(start + direction + available.length) % available.length];
      if (next) step(next, false);
      return;
    }
    if ((event.key === "Enter" || event.key === " ") && current !== undefined) {
      event.preventDefault();
      step(current, true);
    }
  }

  if (mode === "menu") {
    const choices: Choice[] = letters.map((letter) => ({
      id: letter,
      label: letterLabel(letter),
      selected: letter === current,
      disabled: !available.includes(letter),
    }));
    return (
      <div data-control="jump">
        <ChoiceMenu
          name={words["action.jumpToLetter"]()}
          className="button button--secondary"
          button={<><span>{words["action.jumpToLetter"]()}</span><Icon name="down" /></>}
          choices={choices}
          onPick={(letter) => step(letter, true)}
        />
      </div>
    );
  }

  return (
    <nav
      className="letter-index"
      ref={list}
      data-control="jump"
      aria-label={words["action.jumpToLetter"]()}
      tabIndex={0}
      onKeyDown={onKeyDown}
    >
      <ol className="letter-index__list">
        {letters.map((letter) => (
          <li key={letter} aria-hidden={!available.includes(letter)}>
            <button
              className="letter-index__letter"
              type="button"
              tabIndex={-1}
              aria-label={letterLabel(letter)}
              aria-current={letter === current ? "true" : undefined}
              disabled={!available.includes(letter)}
              onClick={() => step(letter, true)}
            >
              {letter}
            </button>
          </li>
        ))}
      </ol>
    </nav>
  );
}
