import { useEffect, useLayoutEffect, useRef, useState } from "react";

// Narrow takes the phone's one line of controls; compact keeps the wide line with a Jump to a letter menu; wide has the index.
export type BrowseLayout = "narrow" | "compact" | "wide";

function queries() {
  const tokens = getComputedStyle(document.documentElement);
  const token = (name: string) => tokens.getPropertyValue(`--ref-breakpoint-${name}`).trim();
  return {
    narrow: `(max-width: ${token("width-content-narrow-max")})`,
    wide: `(min-width: ${token("width-browse-vertical-min")}) and (min-height: ${token("height-short")})`,
  };
}

function layoutNow(): BrowseLayout {
  const { narrow, wide } = queries();
  if (window.matchMedia(narrow).matches) return "narrow";
  if (window.matchMedia(wide).matches) return "wide";
  return "compact";
}

// Focuses the visible control with this key, or the first button inside it.
export function focusControl(key: string) {
  const found = Array.from(document.querySelectorAll<HTMLElement>(`[data-control="${CSS.escape(key)}"]`));
  const visible = found.find((element) => element.getClientRects().length > 0);
  if (!visible) return;
  const target = visible.matches("button, [tabindex]") ? visible : visible.querySelector<HTMLElement>("button");
  target?.focus({ preventScroll: true });
}

// The layout follows the window; a control that had focus keeps it when the layout redraws it elsewhere.
export function useBrowseLayout(): BrowseLayout {
  const [layout, setLayout] = useState(layoutNow);
  const focused = useRef<string | undefined>(undefined);

  useEffect(() => {
    const lists = Object.values(queries()).map((query) => window.matchMedia(query));
    function update() {
      const active = document.activeElement instanceof HTMLElement ? document.activeElement : null;
      focused.current = active?.closest<HTMLElement>("[data-control]")?.dataset["control"];
      setLayout(layoutNow());
    }
    for (const list of lists) list.addEventListener("change", update);
    return () => {
      for (const list of lists) list.removeEventListener("change", update);
    };
  }, []);

  useLayoutEffect(() => {
    const key = focused.current;
    focused.current = undefined;
    if (key) focusControl(key);
  }, [layout]);

  return layout;
}
