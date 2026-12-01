import { useEffect, useLayoutEffect, useRef, useState, type FocusEvent, type KeyboardEvent } from "react";
import { letters } from "../data/browse.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { ChoiceMenu, type Choice } from "./ChoiceMenu.tsx";
import { Icon } from "./Icons.tsx";
import { isPlainSingleKey } from "./singleKey.ts";

interface LetterIndexProps {
  available: readonly string[];
  current: string;
  onJump: (letter: string, focusCard: boolean) => void;
}

function letterIndexQuery() {
  const tokens = getComputedStyle(document.documentElement);
  const width = tokens.getPropertyValue("--ref-breakpoint-width-browse-vertical-min").trim();
  const height = tokens.getPropertyValue("--ref-breakpoint-height-short").trim();
  return `(min-width: ${width}) and (min-height: ${height})`;
}

const label = (letter: string) => `${words["action.jumpToLetter"]()} ${letter}`;

export function LetterIndex({ available, current, onJump }: LetterIndexProps) {
  const viewer = useViewer();
  const [vertical, setVertical] = useState(() => window.matchMedia(letterIndexQuery()).matches);
  const list = useRef<HTMLElement>(null);
  const restoreFocus = useRef(false);

  useEffect(() => {
    const query = window.matchMedia(letterIndexQuery());
    const update = () => setVertical(query.matches);
    query.addEventListener("change", update);
    return () => query.removeEventListener("change", update);
  }, []);

  function onBlur(event: FocusEvent<HTMLElement>) {
    if (!event.relatedTarget && window.matchMedia(letterIndexQuery()).matches !== vertical) return;
    restoreFocus.current = false;
  }

  useLayoutEffect(() => {
    if (!restoreFocus.current) return;
    restoreFocus.current = false;
    const roots = Array.from(document.querySelectorAll<HTMLElement>("[data-letter-index]"));
    const visible = roots.find((root) => root.getClientRects().length > 0);
    const control = visible?.matches("nav") ? visible : visible?.querySelector<HTMLElement>("button");
    control?.focus({ preventScroll: true });
  }, [vertical]);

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
    if (available.includes(letter)) onJump(letter, focusCard);
  }

  function onKeyDown(event: KeyboardEvent<HTMLElement>) {
    const index = available.indexOf(current);
    if (viewer.singleKeys && isPlainSingleKey(event.nativeEvent, event.key) && /^[a-z0-9#]$/i.test(event.key)) {
      event.preventDefault();
      step(event.key, false);
      return;
    }
    if (event.key === "ArrowDown" || event.key === "ArrowUp") {
      event.preventDefault();
      const direction = event.key === "ArrowDown" ? 1 : -1;
      const next = available[(index + direction + available.length) % available.length];
      if (next) step(next, false);
      return;
    }
    if (event.key === "Enter" || event.key === " ") {
      event.preventDefault();
      step(current, true);
    }
  }

  if (!vertical) {
    const choices: Choice[] = letters.map((letter) => ({
      id: letter,
      label: label(letter),
      selected: letter === current,
      disabled: !available.includes(letter),
    }));
    return (
      <div
        ref={(element) => { list.current = element; }}
        data-letter-index=""
        onFocusCapture={() => { restoreFocus.current = true; }}
        onBlurCapture={onBlur}
      >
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
      data-letter-index=""
      aria-label={words["action.jumpToLetter"]()}
      tabIndex={0}
      onKeyDown={onKeyDown}
      onFocusCapture={() => { restoreFocus.current = true; }}
      onBlurCapture={onBlur}
    >
      <ol className="letter-index__list">
        {letters.map((letter) => (
          <li key={letter} aria-hidden={!available.includes(letter)}>
            <button
              className="letter-index__letter"
              type="button"
              tabIndex={-1}
              aria-label={label(letter)}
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
