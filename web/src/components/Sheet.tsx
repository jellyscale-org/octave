import { useEffect, useId, useRef, type ReactNode } from "react";

interface SheetProps {
  title: string;
  // "full" fills a narrow window; "bottom" rises from the foot of it.
  place: "full" | "bottom";
  onClose: () => void;
  children: (close: () => void) => ReactNode;
}

// A modal sheet: the browser keeps focus inside it, Escape closes it, and focus returns to what opened it.
export function Sheet({ title, place, onClose, children }: SheetProps) {
  const dialog = useRef<HTMLDialogElement>(null);
  const heading = useId();

  useEffect(() => {
    dialog.current?.showModal();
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
        <h2 className="sheet__title" id={heading}>{title}</h2>
        {children(close)}
      </div>
    </dialog>
  );
}
