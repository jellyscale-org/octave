import { useLayoutEffect, useRef } from "react";
import { useStagePresent } from "./Stage.tsx";
import { words } from "../words.ts";
import { fitCards } from "./rowFit.ts";
import { usePatience } from "./usePatience.ts";
import { useWideTitle } from "./useWideTitle.ts";

const placeholderCount = 8;

// What a waiting row's head will hold, drawn unseen so the row keeps the height it will have.
export interface RowHead {
  heading: string;
  note: string;
  seeAll: boolean;
}

// The lead's picture in the placeholder tone, after a moment: the stage's form for the window, wide, compact or
// stacked. Nothing is drawn below it until Continue watching answers, so whatever the lead turns out to be, nothing
// already seen moves.
export function LeadPlaceholder() {
  useStagePresent();
  const shown = usePatience();
  const { wide, compact, probe, compactProbe } = useWideTitle();
  const picture = <span className="picture picture--wide" />;
  const stacked = !wide && !compact;
  return (
    <div className={stacked ? "lead lead--stacked lead--waiting" : "lead lead--waiting"} aria-hidden="true" data-placeholders={shown ? "" : undefined}>
      <span className="title-layout-probe" ref={probe} />
      <span className="title-layout-probe title-layout-probe--compact" ref={compactProbe} />
      {stacked
        ? <div className="stacked stacked--plain"><div className="stacked__place">{picture}</div></div>
        : <div className={`title-card${compact ? " title-card--compact" : ""}`}><div className="title-card__art">{picture}</div></div>}
    </div>
  );
}

// A row of poster placeholders, which never shimmer. It takes the row's whole room from the start, its head and
// captions unseen, so the rows below stay where they are when its titles arrive; it is drawn after a moment.
export function RowPlaceholder({ head }: { head?: RowHead }) {
  const shown = usePatience();
  const track = useRef<HTMLUListElement>(null);

  // The cards take the size the row's own cards will have.
  useLayoutEffect(() => {
    const element = track.current;
    if (!element) return;
    const fit = () => fitCards(element);
    fit();
    const observer = new ResizeObserver(fit);
    observer.observe(element, { box: "border-box" });
    return () => observer.disconnect();
  }, []);

  return (
    <div className="shelf shelf--poster shelf--waiting" aria-hidden="true" data-placeholders={shown ? "" : undefined}>
      {head && (
        <div className="shelf__head">
          <span className="shelf__heading">{head.heading}</span>
          <span className="shelf__note">{head.note}</span>
          <span className="shelf__tools">
            {head.seeAll && <span className="shelf__see-all">{words["action.seeAll"]()}</span>}
            <span className="shelf__arrow" />
            <span className="shelf__arrow" />
          </span>
        </div>
      )}
      <ul className="shelf__track" ref={track}>
        {Array.from({ length: placeholderCount }, (_, index) => (
          <li className="shelf__item" key={index}>
            <span className="poster-card">
              <span className="picture picture--poster" />
              <span className="poster-card__title">{" "}</span>
              <span className="poster-card__meta">{" "}</span>
            </span>
          </li>
        ))}
      </ul>
    </div>
  );
}
