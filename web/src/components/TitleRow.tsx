import { useEffect, useLayoutEffect, useRef, useState, type FocusEvent, type KeyboardEvent } from "react";
import { Link } from "react-router";
import type { DisplayTitle, HomeRow } from "../data/display.ts";
import { cardName, placeKey, placeWatched, titleMeta } from "../data/display.ts";
import { onContinue } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Artwork } from "./Artwork.tsx";
import { Icon } from "./Icons.tsx";
import { PlaceLine } from "./PlaceLine.tsx";
import { TitleMenu } from "./TitleMenu.tsx";
import { moveFocusVertically } from "./focus.ts";
import { fitCards, markCutCards } from "./rowFit.ts";

export function TitleRow({ row }: { row: HomeRow }) {
  const track = useRef<HTMLUListElement>(null);
  const section = useRef<HTMLElement>(null);
  const cards = useRef<(HTMLAnchorElement | null)[]>([]);
  const [active, setActive] = useState(0);
  const [atEnds, setAtEnds] = useState({ back: true, forward: false });
  const viewer = useViewer();
  const heading = words[row.heading]();
  const titles = row.id === "continue-watching"
    ? row.titles.filter((title) => viewer.isOnContinue(title.id, onContinue(title.id)))
    : row.titles;

  useEffect(() => {
    if (active >= titles.length) setActive(Math.max(0, titles.length - 1));
  }, [active, titles.length]);

  function updateEnds() {
    const element = track.current;
    if (!element) return;
    markCutCards(element);
    setAtEnds({
      back: element.scrollLeft <= 1,
      forward: element.scrollLeft + element.clientWidth >= element.scrollWidth - 1,
    });
  }

  // Before paint, and before Home restores a saved scroll position, which needs the final widths.
  useLayoutEffect(() => {
    const element = track.current;
    if (!element) return;
    const fit = () => {
      fitCards(element);
      updateEnds();
    };
    fit();
    const observer = new ResizeObserver(fit);
    // The border box: past the page's widest, only the padding grows with the window.
    observer.observe(element, { box: "border-box" });
    return () => observer.disconnect();
  }, [titles.length]);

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
    const count = titles.length;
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
      End: () => focusCard(titles.length - 1),
      ArrowDown: () => moveFocusVertically(event.currentTarget, 1),
      ArrowUp: () => moveFocusVertically(event.currentTarget, -1),
    };
    const action = keys[event.key];
    if (!action) return;
    event.preventDefault();
    action();
  }

  function onFocus(event: FocusEvent<HTMLAnchorElement>, index: number) {
    setActive(index);
    // Keyboard only: scrolling under a pressed pointer would lose its click.
    if (!event.currentTarget.matches(":focus-visible")) return;
    event.currentTarget.scrollIntoView({ inline: "nearest", block: "nearest" });
  }

  function bindCard(index: number, part: "picture" | "title" = "picture"): CardBinding {
    return {
      ref: part === "picture" ? (element: HTMLAnchorElement | null) => { cards.current[index] = element; } : () => {},
      tabIndex: active === index ? 0 : -1,
      "data-title-focus": "",
      // A title can be in several rows, so its address can't say which link had focus.
      "data-focus-key": `${row.id}/${titles[index]?.id}/${part}`,
      onFocus: (event: FocusEvent<HTMLAnchorElement>) => onFocus(event, index),
      onKeyDown: (event: KeyboardEvent<HTMLAnchorElement>) => onKeyDown(event, index),
    };
  }

  const arrows = [
    { direction: -1 as const, name: words["action.scrollBack"]({ row: heading }), icon: "back" as const, disabled: atEnds.back },
    { direction: 1 as const, name: words["action.scrollForward"]({ row: heading }), icon: "next" as const, disabled: atEnds.forward },
  ];

  function afterRemove(index: number) {
    const remaining = Array.from(track.current?.querySelectorAll<HTMLElement>("[data-title-focus][data-focus-key$='/picture']") ?? []);
    const next = remaining[Math.min(index, remaining.length - 1)];
    if (next) {
      next.focus();
      return;
    }
    const rows = Array.from(document.querySelectorAll<HTMLElement>("[data-title-row]"));
    const position = section.current ? rows.indexOf(section.current) : -1;
    rows[position + 1]?.querySelector<HTMLElement>("[data-title-focus]")?.focus();
  }

  return (
    <section className={`row row--${row.layout}`} data-title-row aria-labelledby={`row-${row.id}`} ref={section}>
      <div className="row__head">
        <h2 className="row__heading" id={`row-${row.id}`}>{heading}</h2>
        <span className="row__count">{words["filter.titleCount"]({ count: titles.length })}</span>
        <Link className="button button--quiet row__see-all" to="/films" data-focus-key={`${row.id}/see-all`}>{words["action.seeAll"]()}</Link>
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
      <ul className="row__track" ref={track} onScroll={updateEnds} data-scroll-key={row.id}>
        {titles.map((title, index) => (
          <li className="row__item" data-title-card key={title.id}>
            <TitleMenu
              target={{
                title,
                key: placeKey(title),
                watched: placeWatched(title),
                standsForEpisode: row.id === "continue-watching",
                onContinue: onContinue(title.id),
                hasPlace: Boolean(title.place),
                showDetails: true,
                afterRemove: () => afterRemove(index),
              }}
            >
              {row.layout === "wide"
                ? <WideCard title={title} bind={bindCard(index)} titleBind={bindCard(index, "title")} />
                : <PosterCard title={title} bind={bindCard(index)} />}
            </TitleMenu>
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
  "data-focus-key": string;
  onFocus: (event: FocusEvent<HTMLAnchorElement>) => void;
  onKeyDown: (event: KeyboardEvent<HTMLAnchorElement>) => void;
}

function PosterCard({ title, bind }: { title: DisplayTitle; bind: CardBinding }) {
  const viewer = useViewer();
  const hasPlace = viewer.hasPlace(placeKey(title), Boolean(title.place));
  return (
    <Link className="card" to={`/title/${title.id}`} aria-label={cardName(title, hasPlace)} {...bind}>
      <Artwork seed={title.seed} shape="poster" />
      <span className="card__caption">
        <span className="card__title">{title.name}</span>{" "}
        <span className="card__meta">{titleMeta(title, hasPlace)}</span>
      </span>
    </Link>
  );
}

function WideCard({ title, bind, titleBind }: { title: DisplayTitle; bind: CardBinding; titleBind: CardBinding }) {
  const viewer = useViewer();
  const hasPlace = viewer.hasPlace(placeKey(title), Boolean(title.place));
  const play = hasPlace ? words["action.resume"]() : words["action.play"]();
  const resume = `${play} ${cardName(title, hasPlace)}`;
  return (
    <div className="card card--wide">
      <Link className="card__picture" to={`/watch/${title.id}`} aria-label={resume} {...bind}>
        <Artwork seed={title.seed} shape="wide" />
      </Link>
      <div className="card__caption">
        <Link className="card__title card__title--link" to={`/title/${title.id}`} {...titleBind}>{title.name}</Link>
        <span className="card__meta">{titleMeta(title, hasPlace)}</span>
        {title.place && hasPlace && <PlaceLine title={title} place={title.place} />}
      </div>
    </div>
  );
}
