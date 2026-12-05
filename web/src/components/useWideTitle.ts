import { useCallback, useLayoutEffect, useRef, useState, type RefCallback } from "react";

// The first guess, before the probe is drawn: the page's width against the breakpoint at the page's text size.
function guessWide(): boolean {
  const root = getComputedStyle(document.documentElement);
  const breakpoint = Number.parseFloat(root.getPropertyValue("--ref-breakpoint-width-title-stacked-max")) / 16;
  const width = document.getElementById("content")?.clientWidth ?? window.innerWidth;
  return width > breakpoint * Number.parseFloat(root.fontSize);
}

// Whether a film's or show's page draws its card. The page's stylesheet decides, with the same container query as the
// narrow layout (in rem, so a zoomed or larger-text window takes the narrow layout sooner): it hides the probe at or
// under the breakpoint. A control that had focus keeps it when the other layout draws it, else the heading takes it.
export function useWideTitle(): { wide: boolean; probe: RefCallback<HTMLElement> } {
  const [wide, setWide] = useState(guessWide);
  const focused = useRef<string | undefined>(undefined);

  const probe = useCallback((element: HTMLElement | null) => {
    if (!element) return;
    const observer = new ResizeObserver(() => {
      const next = element.getClientRects().length > 0;
      const before = element.dataset["wide"];
      element.dataset["wide"] = String(next);
      if (before !== undefined && before !== String(next)) {
        const active = document.activeElement instanceof HTMLElement ? document.activeElement : null;
        focused.current = active?.closest("main") ? (active.closest<HTMLElement>("[data-focus-key]")?.dataset["focusKey"] ?? "") : undefined;
      }
      setWide(next);
    });
    observer.observe(element);
    return () => observer.disconnect();
  }, []);

  useLayoutEffect(() => {
    const key = focused.current;
    focused.current = undefined;
    if (key === undefined) return;
    const target = key ? document.querySelector<HTMLElement>(`[data-focus-key="${CSS.escape(key)}"]`) : null;
    (target ?? document.querySelector<HTMLElement>("main h1"))?.focus({ preventScroll: true });
  }, [wide]);

  return { wide, probe };
}
