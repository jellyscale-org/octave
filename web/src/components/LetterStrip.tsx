import { useLayoutEffect, useRef, useState, type PointerEvent } from "react";
import { letters } from "../data/browse.ts";
import { words } from "../words.ts";
import { letterLabel } from "./LetterIndex.tsx";
import { Sheet } from "./Sheet.tsx";

interface StripProps {
  available: readonly string[];
  current: string | undefined;
  onChoose: (letter: string, focusCard: boolean) => void;
}

function letterAt(strip: HTMLElement, clientY: number): string {
  const box = strip.getBoundingClientRect();
  const position = Math.floor(((clientY - box.top) / box.height) * letters.length);
  return letters[Math.max(0, Math.min(letters.length - 1, position))] ?? letters[0];
}

// A narrow window's letters down the edge: one drag target, its letters drawn small. Screen readers and the keyboard
// use Jump to a letter's grid instead, so the strip is hidden from them.
export function LetterStrip({ available, current, onChoose }: StripProps) {
  const [shown, setShown] = useState<string | undefined>(undefined);
  const last = useRef<string | undefined>(undefined);
  const strip = useRef<HTMLDivElement>(null);

  // It stays where the grid starts at the top of the page, so it never moves under a dragging finger.
  useLayoutEffect(() => {
    const element = strip.current;
    const grid = element?.parentElement?.parentElement;
    if (!element || !grid) return;
    const measure = () => element.style.setProperty("--strip-start", `${grid.getBoundingClientRect().top + window.scrollY}px`);
    const observer = new ResizeObserver(measure);
    observer.observe(document.body);
    return () => observer.disconnect();
  }, []);

  function follow(event: PointerEvent<HTMLDivElement>) {
    const letter = letterAt(event.currentTarget, event.clientY);
    setShown(letter);
    if (letter === last.current || !available.includes(letter)) return;
    last.current = letter;
    onChoose(letter, false);
  }

  function end() {
    last.current = undefined;
    setShown(undefined);
  }

  return (
    <div className="browse__strip-room">
      <div
        className="letter-strip"
        ref={strip}
        aria-hidden="true"
        onPointerDown={(event) => {
          event.preventDefault();
          event.currentTarget.setPointerCapture(event.pointerId);
          follow(event);
        }}
        onPointerMove={(event) => {
          if (event.currentTarget.hasPointerCapture(event.pointerId)) follow(event);
        }}
        onPointerUp={end}
        onPointerCancel={end}
      >
        {letters.map((letter) => {
          let className = "letter-strip__letter";
          if (!available.includes(letter)) className += " letter-strip__letter--none";
          if (letter === current) className += " letter-strip__letter--current";
          return <span className={className} key={letter}>{letter}</span>;
        })}
        {shown && <span className="letter-strip__bubble">{shown}</span>}
      </div>
    </div>
  );
}

// Jump to a letter in a narrow window: a grid of letters, each a large target, the way to any letter with one tap.
export function LetterSheetButton({ available, onChoose }: Omit<StripProps, "current">) {
  const [open, setOpen] = useState(false);
  return (
    <>
      <button className="chip" type="button" data-control="jump" aria-haspopup="dialog" onClick={() => setOpen(true)}>
        <span>{words["action.jumpToLetter"]()}</span>
      </button>
      {open && (
        <Sheet title={words["action.jumpToLetter"]()} place="bottom" onClose={() => setOpen(false)}>
          {(close) => (
            <>
              <ul className="letter-grid">
                {letters.map((letter) => (
                  <li key={letter}>
                    <button
                      className="letter-grid__letter"
                      type="button"
                      aria-label={letterLabel(letter)}
                      disabled={!available.includes(letter)}
                      onClick={() => {
                        close();
                        onChoose(letter, true);
                      }}
                    >
                      {letter}
                    </button>
                  </li>
                ))}
              </ul>
              <div className="sheet__actions">
                <button className="button button--secondary" type="button" onClick={close}>{words["action.cancel"]()}</button>
              </div>
            </>
          )}
        </Sheet>
      )}
    </>
  );
}
