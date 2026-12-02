import { useEffect, useRef, type ReactNode } from "react";

// A non-modal panel beside its button: it takes focus when it opens, Escape closes it,
// and focus returns to the button. Arrow keys inside it are its own.
export function Popover({ name, label, onClose, children, initialFocus }: {
  name: "tracks" | "info";
  label: string;
  onClose: () => void;
  children: ReactNode;
  initialFocus?: string;
}) {
  const panel = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const opener = document.activeElement;
    const target = initialFocus ? panel.current?.querySelector<HTMLElement>(initialFocus) : null;
    (target ?? panel.current)?.focus();
    return () => {
      if (opener instanceof HTMLElement) opener.focus();
    };
  }, [initialFocus]);

  return (
    <div
      ref={panel}
      className={`player-panel player-panel--${name}`}
      role="dialog"
      aria-label={label}
      tabIndex={-1}
      data-own-arrows=""
      onKeyDown={(event) => {
        if (event.key !== "Escape") return;
        event.stopPropagation();
        onClose();
      }}
    >
      {children}
    </div>
  );
}
