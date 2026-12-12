import { useEffect, useId, useRef, type ReactNode } from "react";
import { words } from "../words.ts";
import { Icon } from "./Icons.tsx";

interface SheetProps {
  title: string;
  // "full" fills a narrow window; "bottom" rises from the foot of it.
  place: "full" | "bottom";
  onClose: () => void;
  children: (close: () => void) => ReactNode;
}

// A modal sheet: the browser keeps focus inside it, Escape or Close closes it, and focus returns to what opened it.
// Focus starts on the choice in use, where the sheet marks one, rather than on Close.
export function Sheet({ title, place, onClose, children }: SheetProps) {
  const dialog = useRef<HTMLDialogElement>(null);
  const heading = useId();

  useEffect(() => {
    dialog.current?.showModal();
    dialog.current?.querySelector<HTMLElement>("[data-autofocus]")?.focus();
  }, []);

  const close = () => dialog.current?.close();

  return (
    <dialog
      ref={dialog}
      className={`sheet-dialog sheet-dialog--${place}`}
      aria-labelledby={heading}
      onClose={onClose}
      onClick={(event) => {
        // A tap on the shade around the sheet closes it.
        if (event.target === event.currentTarget) close();
      }}
    >
      <div className="sheet-dialog__body">
        <span className="sheet-dialog__handle" aria-hidden="true" />
        <div className="sheet-dialog__head">
          <h2 className="sheet__title" id={heading}>{title}</h2>
          <button className="icon-button sheet-dialog__close" type="button" aria-label={words["action.close"]()} onClick={close}>
            <Icon name="close" />
          </button>
        </div>
        {children(close)}
      </div>
    </dialog>
  );
}
