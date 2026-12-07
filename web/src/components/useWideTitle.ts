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
  const focused = useRef<HTMLElement | undefined>(undefined);

  const probe = useCallback((element: HTMLElement | null) => {
    if (!element) return;
    const observer = new ResizeObserver(() => {
      const next = element.getClientRects().length > 0;
      const before = element.dataset["wide"];
      element.dataset["wide"] = String(next);
      if (before !== undefined && before !== String(next)) {
        const active = document.activeElement;
        focused.current = active instanceof HTMLElement && active.closest("main") ? active : undefined;
      }
      setWide(next);
    });
    observer.observe(element);
    return () => observer.disconnect();
  }, []);

  useLayoutEffect(() => {
    const was = focused.current;
    focused.current = undefined;
    if (!was) return;
    // The viewer may have moved on since the flip began; only a control the other layout took away comes back.
    const active = document.activeElement;
    if (active !== was && active !== document.body) return;
    const key = was.closest<HTMLElement>("[data-focus-key]")?.dataset["focusKey"];
    const target = key ? document.querySelector<HTMLElement>(`[data-focus-key="${CSS.escape(key)}"]`) : null;
    (target ?? document.querySelector<HTMLElement>("main h1"))?.focus({ preventScroll: true });
  }, [wide]);

  return { wide, probe };
}
