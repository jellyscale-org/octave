import { useLayoutEffect, useRef, useState } from "react";

// Whether an element fits the window whole below the header, with room to spare, as text size and window change.
export function useFitsWindow<Element extends HTMLElement>(spare: number) {
  const ref = useRef<Element>(null);
  const [fits, setFits] = useState(false);

  useLayoutEffect(() => {
    const element = ref.current;
    if (!element) return;
    const check = () => {
      const header = Number.parseFloat(getComputedStyle(document.documentElement).getPropertyValue("--header-block-size")) || 0;
      setFits(element.getBoundingClientRect().height + header + spare <= window.innerHeight);
    };
    const observer = new ResizeObserver(check);
    observer.observe(element);
    window.addEventListener("resize", check);
    return () => {
      observer.disconnect();
      window.removeEventListener("resize", check);
    };
  }, [spare]);

  return { ref, fits };
}
