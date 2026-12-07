import { useEffect, useId, useRef, type ReactNode } from "react";
import { words } from "../words.ts";

// Tab moves from the choices to Done and Shift+Tab back; leaving past either end closes the panel.
function tabTarget(panel: HTMLElement | null, done: HTMLElement | null, backwards: boolean, initialFocus: string | undefined): HTMLElement | null {
  const onDone = document.activeElement === done;
  if (!backwards) return onDone ? null : done;
  if (!onDone) return null;
  const choice = initialFocus ? panel?.querySelector<HTMLElement>(initialFocus) : null;
  return choice ?? panel;
}

// A panel beside its button, or a sheet from the foot in a narrow or short window. It takes focus when it opens;
// Done, Escape, Tab past its end or a click anywhere outside closes it, and focus returns to the button. The click outside
// lands on a catcher over the picture, so it never also plays or pauses. Arrow keys inside it are its own.
export function Popover({ name, label, onClose, children, initialFocus }: {
  name: "tracks" | "info";
  label: string;
  onClose: () => void;
  children: ReactNode;
  initialFocus?: string;
}) {
  const panel = useRef<HTMLDivElement>(null);
  const done = useRef<HTMLButtonElement>(null);
  const heading = useId();

  useEffect(() => {
    const opener = document.activeElement;
    const target = initialFocus ? panel.current?.querySelector<HTMLElement>(initialFocus) : null;
    (target ?? panel.current)?.focus();
    return () => {
      if (opener instanceof HTMLElement) opener.focus();
    };
  }, [initialFocus]);

  return (
    <>
      <div className="player-scrim" aria-hidden="true" onClick={onClose} />
      <div
        ref={panel}
        className={`player-panel player-panel--${name}`}
        role="dialog"
        aria-labelledby={heading}
        tabIndex={-1}
        data-own-arrows=""
        onKeyDown={(event) => {
          if (event.key !== "Escape" && event.key !== "Tab") return;
          event.preventDefault();
          event.stopPropagation();
          const next = event.key === "Tab" ? tabTarget(panel.current, done.current, event.shiftKey, initialFocus) : null;
          if (next) next.focus();
          else onClose();
        }}
      >
        <div className="player-panel__bar">
          <h2 className="player-panel__heading" id={heading}>{label}</h2>
          <button ref={done} className="button button--quiet player-panel__done" type="button" onClick={onClose}>
            {words["action.close"]()}
          </button>
        </div>
        {children}
      </div>
    </>
  );
}
