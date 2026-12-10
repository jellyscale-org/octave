import { useEffect, useRef, useState } from "react";

// How far the page must move before the line goes or comes back, so a trembling finger doesn't flicker it.
const threshold = 4;

// A narrow window's line of controls scrolls away with the page and comes back as soon as the viewer scrolls up.
// It goes again when focus moves below it, so it never covers the focused item.
export function useReturningLine(active: boolean) {
  // An empty element just before the line marks where the line sits when it isn't stuck.
  const marker = useRef<HTMLDivElement>(null);
  const line = useRef<HTMLDivElement>(null);
  const [stuck, setStuck] = useState(false);
  const [tucked, setTucked] = useState(false);

  useEffect(() => {
    const element = line.current;
    const place = marker.current;
    if (!active || !element || !place) return;
    const page = element.parentElement;
    let lastTop = window.scrollY;

    const isStuck = () => place.getBoundingClientRect().top < Number.parseFloat(getComputedStyle(element).top) - 1;

    function onScroll() {
      const top = window.scrollY;
      const nowStuck = isStuck();
      setStuck(nowStuck);
      if (!nowStuck) {
        setTucked(false);
        lastTop = top;
        return;
      }
      if (Math.abs(top - lastTop) <= threshold) return;
      setTucked(top > lastTop);
      lastTop = top;
    }

    function onFocus(event: FocusEvent) {
      if (!(event.target instanceof Node)) return;
      if (element?.contains(event.target)) setTucked(false);
      else if (isStuck()) setTucked(true);
    }

    // The letters down the edge start below the line, wherever it is.
    const sizes = new ResizeObserver(() => page?.style.setProperty("--browse-line-size", `${element.offsetHeight}px`));
    sizes.observe(element);
    window.addEventListener("scroll", onScroll, { passive: true });
    document.addEventListener("focusin", onFocus);
    return () => {
      sizes.disconnect();
      page?.style.removeProperty("--browse-line-size");
      window.removeEventListener("scroll", onScroll);
      document.removeEventListener("focusin", onFocus);
    };
  }, [active]);

  return { marker, line, stuck, tucked };
}
