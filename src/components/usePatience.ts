import { useEffect, useState } from "react";

// duration.patience: placeholders wait this long, so a quick answer never flashes them.
const patience = 500;

// False until the wait is over, then true.
export function usePatience(): boolean {
  const [over, setOver] = useState(false);

  useEffect(() => {
    const timer = window.setTimeout(() => setOver(true), patience);
    return () => window.clearTimeout(timer);
  }, []);

  return over;
}
