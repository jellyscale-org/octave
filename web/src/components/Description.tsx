import { useLayoutEffect, useRef, useState } from "react";
import { words } from "../words.ts";

// A film's description stops at four lines in a wide window; More opens it in place and becomes Less. More shows
// only when the words are cut.
export function Description({ text }: { text: string }) {
  const note = useRef<HTMLParagraphElement>(null);
  const [open, setOpen] = useState(false);
  const [cut, setCut] = useState(false);

  useLayoutEffect(() => {
    const element = note.current;
    if (!element || open) return;
    const check = () => setCut(element.scrollHeight > element.clientHeight + 1);
    check();
    const observer = new ResizeObserver(check);
    observer.observe(element);
    return () => observer.disconnect();
  }, [open, text]);

  return (
    <div className="description">
      <p className={open ? "title-page__note" : "title-page__note title-page__note--short"} id="film-description" ref={note}>
        {text}
      </p>
      {(cut || open) && (
        <button
          className="button button--quiet description__toggle"
          type="button"
          aria-expanded={open}
          aria-controls="film-description"
          onClick={() => setOpen(!open)}
        >
          {open ? words["action.lessText"]() : words["action.moreText"]()}
        </button>
      )}
    </div>
  );
}
