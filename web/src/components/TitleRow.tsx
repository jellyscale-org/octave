import { useEffect, useRef, useState, type KeyboardEvent } from "react";
import { Link } from "react-router";
import type { DisplayTitle, HomeRow } from "../data/display.ts";
import { cardName, titleMeta } from "../data/display.ts";
import { words } from "../words.ts";
import { Artwork } from "./Artwork.tsx";
import { Icon } from "./Icons.tsx";
import { PlaceLine } from "./PlaceLine.tsx";
import { moveFocusVertically } from "./focus.ts";

export function TitleRow({ row }: { row: HomeRow }) {
  const track = useRef<HTMLUListElement>(null);
  const cards = useRef<(HTMLAnchorElement | null)[]>([]);
  const [active, setActive] = useState(0);
  const [atEnds, setAtEnds] = useState({ back: true, forward: false });
  const heading = words[row.heading]();

  function updateEnds() {
    const element = track.current;
    if (!element) return;
    setAtEnds({
      back: element.scrollLeft <= 1,
      forward: element.scrollLeft + element.clientWidth >= element.scrollWidth - 1,
    });
  }

  useEffect(() => {
    updateEnds();
    window.addEventListener("resize", updateEnds);
    return () => window.removeEventListener("resize", updateEnds);
  }, [row.titles.length]);

  function page(direction: -1 | 1) {
    const element = track.current;
    const first = cards.current[0];
    if (!element || !first) return;
    const gap = Number.parseFloat(getComputedStyle(element).columnGap) || 0;
    const step = first.getBoundingClientRect().width + gap;
    const visible = Math.max(1, Math.floor((element.clientWidth + gap) / step));
    element.scrollBy({ left: direction * visible * step });
  }

  function focusCard(index: number) {
    const count = row.titles.length;
    if (count === 0) return;
    const next = Math.max(0, Math.min(index, count - 1));
    setActive(next);
    const card = cards.current[next];
    card?.focus();
    card?.scrollIntoView({ inline: "nearest", block: "nearest" });
  }

  function onKeyDown(event: KeyboardEvent<HTMLAnchorElement>, index: number) {
    const keys: Record<string, () => void> = {
      ArrowRight: () => focusCard(index + 1),
      ArrowLeft: () => focusCard(index - 1),
      Home: () => focusCard(0),
      End: () => focusCard(row.titles.length - 1),
      ArrowDown: () => moveFocusVertically(event.currentTarget, 1),
      ArrowUp: () => moveFocusVertically(event.currentTarget, -1),
    };
    const action = keys[event.key];
    if (!action) return;
    event.preventDefault();
    action();
  }

  function bindCard(index: number, primary = true): CardBinding {
    return {
      ref: primary ? (element: HTMLAnchorElement | null) => { cards.current[index] = element; } : () => {},
      tabIndex: active === index ? 0 : -1,
      "data-title-focus": "",
      onFocus: () => setActive(index),
      onKeyDown: (event: KeyboardEvent<HTMLAnchorElement>) => onKeyDown(event, index),
    };
  }

  const arrows = [
    { direction: -1 as const, name: words["action.scrollBack"]({ row: heading }), icon: "back" as const, disabled: atEnds.back },
    { direction: 1 as const, name: words["action.scrollForward"]({ row: heading }), icon: "next" as const, disabled: atEnds.forward },
  ];

  return (
    <section className={`row row--${row.layout}`} data-title-row aria-labelledby={`row-${row.id}`}>
      <div className="row__head">
        <h2 className="row__heading" id={`row-${row.id}`}>{heading}</h2>
        <span className="row__count">{words["filter.titleCount"]({ count: row.titles.length })}</span>
        <Link className="button button--quiet row__see-all" to="/films">{words["action.seeAll"]()}</Link>
        <div className="row__arrows">
          {arrows.map((arrow) => (
            <button
              className="icon-button"
              type="button"
              key={arrow.icon}
              aria-label={arrow.name}
              title={arrow.name}
              disabled={arrow.disabled}
              onClick={() => page(arrow.direction)}
            >
              <Icon name={arrow.icon} />
            </button>
          ))}
        </div>
      </div>
      <ul className="row__track" ref={track} onScroll={updateEnds}>
        {row.titles.map((title, index) => (
          <li className="row__item" data-title-card key={title.id}>
            {row.layout === "wide"
              ? <WideCard title={title} bind={bindCard(index)} titleBind={bindCard(index, false)} />
              : <PosterCard title={title} bind={bindCard(index)} />}
          </li>
        ))}
      </ul>
    </section>
  );
}

interface CardBinding {
  ref: (element: HTMLAnchorElement | null) => void;
  tabIndex: number;
  "data-title-focus": string;
  onFocus: () => void;
  onKeyDown: (event: KeyboardEvent<HTMLAnchorElement>) => void;
}

function PosterCard({ title, bind }: { title: DisplayTitle; bind: CardBinding }) {
  return (
    <Link className="card" to={`/title/${title.id}`} aria-label={cardName(title)} {...bind}>
      <Artwork seed={title.seed} shape="poster" />
      <span className="card__caption">
        <span className="card__title">{title.name}</span>{" "}
        <span className="card__meta">{titleMeta(title)}</span>
      </span>
    </Link>
  );
}

function WideCard({ title, bind, titleBind }: { title: DisplayTitle; bind: CardBinding; titleBind: CardBinding }) {
  const resume = `${words["action.resume"]()} ${cardName(title)}`;
  return (
    <div className="card card--wide">
      <Link className="card__picture" to={`/watch/${title.id}`} aria-label={resume} {...bind}>
        <Artwork seed={title.seed} shape="wide" />
      </Link>
      <div className="card__caption">
        <Link className="card__title card__title--link" to={`/title/${title.id}`} {...titleBind}>{title.name}</Link>
        <span className="card__meta">{titleMeta(title)}</span>
        {title.place && <PlaceLine title={title} place={title.place} />}
      </div>
    </div>
  );
}
