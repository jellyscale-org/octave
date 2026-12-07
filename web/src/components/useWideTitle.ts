import { useCallback, useLayoutEffect, useRef, useState, type RefCallback } from "react";

interface StageForm {
  wide: boolean;
  compact: boolean;
}

// The first guess, before the probes are drawn: the window's size against each breakpoint, and its shape. Measured as
// the layout viewport the probes' media queries use, so a classic scrollbar's width can't draw the wrong form first.
function guessForm(): StageForm {
  const root = getComputedStyle(document.documentElement);
  const wideMost = Number.parseFloat(root.getPropertyValue("--ref-breakpoint-width-title-stacked-max"));
  const compactLeast = Number.parseFloat(root.getPropertyValue("--ref-breakpoint-width-lead-stacked-max"));
  const width = document.documentElement.clientWidth;
  const height = document.documentElement.clientHeight;
  const wide = width > wideMost && width >= height;
  const compact = !wide && width > compactLeast && width <= wideMost && width >= height;
  return { wide, compact };
}

// Whether a film's or show's page draws its wide or compact stage. The window's size in CSS pixels decides, so zoom
// counts and a stage stays a stage at 200% text: the stylesheet hides each probe when its stage does not apply. A
// control the flip removes gets focus back by its focus key, or the heading when it has none; focus the viewer still
// has, or has blurred or moved meanwhile, is left alone.
export function useWideTitle(): { wide: boolean; compact: boolean; probe: RefCallback<HTMLElement>; compactProbe: RefCallback<HTMLElement> } {
  const [form, setForm] = useState(guessForm);
  const focused = useRef<HTMLElement | undefined>(undefined);

  const watch = useCallback((element: HTMLElement | null, field: keyof StageForm) => {
    if (!element) return;
    const observer = new ResizeObserver(() => {
      const next = element.getClientRects().length > 0;
      const before = element.dataset[field];
      element.dataset[field] = String(next);
      if (before !== undefined && before !== String(next)) {
        const active = document.activeElement;
        focused.current = active instanceof HTMLElement && active.closest("main") ? active : undefined;
      }
      setForm((current) => (current[field] === next ? current : { ...current, [field]: next }));
    });
    observer.observe(element);
    return () => observer.disconnect();
  }, []);

  const probe = useCallback<RefCallback<HTMLElement>>((element) => watch(element, "wide"), [watch]);
  const compactProbe = useCallback<RefCallback<HTMLElement>>((element) => watch(element, "compact"), [watch]);

  useLayoutEffect(() => {
    const was = focused.current;
    focused.current = undefined;
    if (!was) return;
    // Only a control the other layout removed comes back; the one the viewer still has, blurred or moved away from, stays as it is.
    if (was.isConnected || document.activeElement !== document.body) return;
    const key = was.closest<HTMLElement>("[data-focus-key]")?.dataset["focusKey"];
    const target = key ? document.querySelector<HTMLElement>(`[data-focus-key="${CSS.escape(key)}"]`) : null;
    (target ?? document.querySelector<HTMLElement>("main h1"))?.focus({ preventScroll: true });
  }, [form.wide, form.compact]);

  return { wide: form.wide, compact: form.compact, probe, compactProbe };
}
