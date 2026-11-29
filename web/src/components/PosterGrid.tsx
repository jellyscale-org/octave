import { useEffect, useRef, useState, type FocusEvent, type KeyboardEvent } from "react";
import { Link } from "react-router";
import type { BrowseKind } from "../data/browse.ts";
import { letterOf } from "../data/browse.ts";
import type { DisplayTitle } from "../data/display.ts";
import { cardName, placeKey, placeWatched, titleMeta } from "../data/display.ts";
import { onContinue } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Artwork } from "./Artwork.tsx";
import { TitleMenu } from "./TitleMenu.tsx";

interface PosterGridProps {
  titles: readonly DisplayTitle[];
  kind: BrowseKind;
  onActiveLetter: (letter: string) => void;
}

export function PosterGrid({ titles, kind, onActiveLetter }: PosterGridProps) {
  const grid = useRef<HTMLUListElement>(null);
  const [active, setActive] = useState(0);
  const viewer = useViewer();

  useEffect(() => {
    if (active < titles.length) return;
    setActive(Math.max(0, titles.length - 1));
  }, [active, titles.length]);

  function columnCount(): number {
    const template = grid.current ? getComputedStyle(grid.current).gridTemplateColumns : "";
    return Math.max(1, template.split(" ").filter(Boolean).length);
  }

  function focusAt(index: number) {
    if (titles.length === 0) return;
    const next = Math.max(0, Math.min(index, titles.length - 1));
    setActive(next);
    const card = grid.current?.querySelectorAll<HTMLElement>(".browse__card")[next];
    card?.focus();
    card?.scrollIntoView({ block: "nearest", inline: "nearest" });
  }

  function onKeyDown(event: KeyboardEvent<HTMLAnchorElement>, index: number) {
    const step = columnCount();
    const moves: Record<string, number> = {
      ArrowRight: index + 1,
      ArrowLeft: index - 1,
      ArrowDown: index + step,
      ArrowUp: index - step,
      Home: 0,
      End: titles.length - 1,
    };
    const next = moves[event.key];
    if (next === undefined) return;
    event.preventDefault();
    focusAt(next);
  }

  function onFocus(event: FocusEvent<HTMLAnchorElement>, index: number) {
    setActive(index);
    if (!event.currentTarget.matches(":focus-visible")) return;
    event.currentTarget.scrollIntoView({ block: "nearest", inline: "nearest" });
  }

  if (titles.length === 0) {
    return <p className="browse__empty">{words["empty.filtered"]({ kind: kind === "shows" ? "show" : "film" })}</p>;
  }

  return (
    <ul
      className="browse__grid"
      ref={grid}
      id="browse-grid"
      tabIndex={-1}
      aria-label={words[kind === "films" ? "heading.films" : "heading.shows"]()}
      onFocus={(event) => {
        const item = event.target instanceof Element ? event.target.closest<HTMLElement>(".browse__item") : null;
        if (item?.dataset.letter) onActiveLetter(item.dataset.letter);
      }}
    >
      {titles.map((title, index) => {
        const hasPlace = viewer.hasPlace(placeKey(title), Boolean(title.place));
        return (
          <li className="browse__item" key={title.id} data-letter={letterOf(title)}>
            <TitleMenu
              target={{
                title,
                key: placeKey(title),
                watched: placeWatched(title),
                hasPlace,
                onContinue: onContinue(title.id),
                showDetails: true,
              }}
            >
              <Link
                className="card browse__card"
                to={`/title/${title.id}`}
                aria-label={cardName(title, hasPlace)}
                tabIndex={active === index ? 0 : -1}
                data-focus-key={`${kind}/${title.id}`}
                data-title-focus=""
                onFocus={(event) => onFocus(event, index)}
                onKeyDown={(event) => onKeyDown(event, index)}
              >
                <Artwork seed={title.seed} shape="poster" />
                <span className="card__caption">
                  <span className="card__title">{title.name}</span>{" "}
                  <span className="card__meta">{titleMeta(title, hasPlace)}</span>
                </span>
              </Link>
            </TitleMenu>
          </li>
        );
      })}
    </ul>
  );
}
