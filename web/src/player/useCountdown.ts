import { useEffect, useRef, useState } from "react";

// How long the next episode is offered before it starts by itself.
export const countdownSeconds = 10;
// The offer opens this long before the end: jellyscale marks no credits for the web yet, so the end stands in for them.
export const opensBeforeEndSeconds = 20;

// Counts down in whole seconds on the clock, not on the picture, so a pause doesn't stop it. Zero is said once.
export function useCountdown(open: boolean, onZero: () => void): number | undefined {
  const [left, setLeft] = useState<number | undefined>(undefined);
  const zero = useRef(onZero);

  useEffect(() => {
    zero.current = onZero;
  }, [onZero]);

  useEffect(() => {
    if (!open) {
      setLeft(undefined);
      return;
    }
    const deadline = Date.now() + countdownSeconds * 1000;
    let said = false;
    setLeft(countdownSeconds);
    const tick = () => {
      const seconds = Math.max(0, Math.ceil((deadline - Date.now()) / 1000));
      setLeft(seconds);
      if (seconds > 0 || said) return;
      said = true;
      zero.current();
    };
    const timer = window.setInterval(tick, 250);
    return () => window.clearInterval(timer);
  }, [open]);

  return left;
}
