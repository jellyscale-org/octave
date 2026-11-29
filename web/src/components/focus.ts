import { useEffect, useRef } from "react";
import { useNavigationType } from "react-router";

export function useFocusOnNavigate() {
  const heading = useRef<HTMLHeadingElement>(null);
  const navigationType = useNavigationType();
  const mounted = useRef(false);

  useEffect(() => {
    // A first load opens with focus nowhere, so the first Tab reaches the skip links.
    if (!mounted.current) {
      mounted.current = true;
      return;
    }
    if (navigationType === "PUSH") heading.current?.focus();
  }, [navigationType]);

  return heading;
}

export function moveFocusVertically(current: HTMLElement, direction: -1 | 1) {
  const row = current.closest<HTMLElement>("[data-title-row]");
  if (!row) return;
  const rows = Array.from(document.querySelectorAll<HTMLElement>("[data-title-row]"));
  const target = rows[rows.indexOf(row) + direction];
  if (!target) return;

  const candidates = Array.from(target.querySelectorAll<HTMLElement>("[data-title-focus]"));
  if (candidates.length === 0) return;
  const box = current.getBoundingClientRect();
  const center = box.left + box.width / 2;
  let nearest = candidates[0];
  let shortest = Number.POSITIVE_INFINITY;
  for (const candidate of candidates) {
    const candidateBox = candidate.getBoundingClientRect();
    const distance = Math.abs(candidateBox.left + candidateBox.width / 2 - center);
    if (distance < shortest) {
      nearest = candidate;
      shortest = distance;
    }
  }
  nearest?.focus();
  nearest?.scrollIntoView({ inline: "nearest", block: "nearest" });
}
