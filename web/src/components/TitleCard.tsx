import { useLayoutEffect, useRef, useState, type ReactNode, type Ref } from "react";
import type { DisplayTitle, Person } from "../data/display.ts";
import { words } from "../words.ts";
import { ChoiceMenu } from "./ChoiceMenu.tsx";
import { Icon } from "./Icons.tsx";
import { Picture } from "./Picture.tsx";
import type { ChoiceRowProps } from "./PlayGroup.tsx";

const nameList = new Intl.ListFormat("en", { type: "unit", style: "short" });
const mostStars = 3;

// A quiet choice on the card: what it chooses in secondary text, the value in use, a chevron. With nothing else to
// choose it is only words.
export function CardChoice({ label, value, choices, onPick }: ChoiceRowProps) {
  const name = <span className="card-choice__label">{label}</span>;
  if (choices.length < 2) return <span className="card-choice card-choice--fixed">{name} {value}</span>;
  return (
    <ChoiceMenu
      name={label}
      className="card-choice"
      closesOnTab
      button={<>{name}{" "}<span>{value}</span><Icon name="down" /></>}
      choices={choices}
      onPick={onPick}
    />
  );
}

// Two lines, then More at the end of the second; More opens the rest in place and becomes Less.
function CardDescription({ text }: { text: string }) {
  const note = useRef<HTMLParagraphElement>(null);
  const [open, setOpen] = useState(false);
  const [cut, setCut] = useState(false);

  useLayoutEffect(() => {
    const element = note.current;
    if (!element || open) return;
    const check = () => setCut(element.scrollHeight > element.clientHeight + 1);
    check();
    const observer = new ResizeObserver(check);
    observer.observe(element);
    return () => observer.disconnect();
  }, [open, text]);

  return (
    <div className="card-description" data-open={open || undefined}>
      <p className="card-description__text" id="card-description" ref={note}>{text}</p>
      {(cut || open) && (
        <button
          className="card-description__toggle"
          type="button"
          aria-expanded={open}
          aria-controls="card-description"
          onClick={() => setOpen(!open)}
        >
          {open ? words["action.lessText"]() : words["action.moreText"]()}
        </button>
      )}
    </div>
  );
}

// "Starring" and the first three names, then "Director".
function Credits({ people }: { people: readonly Person[] }) {
  const stars = people.filter((person) => person.credit === "star").slice(0, mostStars).map((person) => person.name);
  const directors = people.filter((person) => person.credit === "director").map((person) => person.name);
  if (stars.length === 0 && directors.length === 0) return null;
  return (
    <div className="title-card__credits">
      {stars.length > 0 && <p><span>{words["credits.starring"]()}</span> {nameList.format(stars)}</p>}
      {directors.length > 0 && <p><span>{words["credits.director"]()}</span> {nameList.format(directors)}</p>}
    </div>
  );
}

interface TitleCardProps {
  name: string;
  headingRef: Ref<HTMLHeadingElement>;
  // Its pictures: a wide one behind the words, else the poster whole beside them, else its type card.
  title: DisplayTitle;
  label?: string;
  facts: string;
  description?: string;
  actions: ReactNode;
  // Mark as watched and More, kept together on one line.
  rounds?: ReactNode;
  note?: string;
  people?: readonly Person[];
  // Something still to come could change the words' height: they are drawn, and focusable, but not yet shown.
  settling?: boolean;
}

// Whether the round buttons have wrapped to start a line of the action row: then they show their words, so the
// line starts with Mark as watched itself, not the space it keeps for its words.
function useRoundsWrapped() {
  const row = useRef<HTMLDivElement>(null);
  const [wrapped, setWrapped] = useState(false);

  useLayoutEffect(() => {
    const element = row.current;
    const rounds = element?.querySelector(".card-rounds");
    if (!element || !rounds) return;
    const check = () => setWrapped(Math.abs(rounds.getBoundingClientRect().left - element.getBoundingClientRect().left) < 1);
    const observer = new ResizeObserver(check);
    observer.observe(element);
    return () => observer.disconnect();
  }, []);

  return { row, wrapped };
}

// Sizes the scrim to the words it lies under, from the stage's bottom leading corner to their far corner, with room
// for a focus ring. It follows the words as paint only; until it runs, the stylesheet's default covers the leading half.
function useScrimSize() {
  const stage = useRef<HTMLDivElement>(null);
  const body = useRef<HTMLDivElement>(null);
  const scrim = useRef<HTMLDivElement>(null);

  useLayoutEffect(() => {
    const [outer, inner, paint] = [stage.current, body.current, scrim.current];
    if (!outer || !inner || !paint) return;
    const room = 24;
    const size = () => {
      const box = outer.getBoundingClientRect();
      const words = inner.getBoundingClientRect();
      const across = getComputedStyle(outer).direction === "rtl" ? box.right - words.left : words.right - box.left;
      paint.style.setProperty("--pool-w", `${across + room}px`);
      paint.style.setProperty("--pool-h", `${box.bottom - words.top + room}px`);
    };
    const observer = new ResizeObserver(size);
    observer.observe(outer);
    observer.observe(inner);
    return () => observer.disconnect();
  }, []);

  return { stage, body, scrim };
}

function cardForm(title: DisplayTitle): "wide" | "poster" | "plain" {
  if (title.art?.wide) return "wide";
  if (title.art?.poster) return "poster";
  return "plain";
}

// A film's or show's page on the wide stage, edge to edge under the top bar: its wide picture behind the words, else
// the poster whole against the trailing edge, else its type card; the words at the foot on the leading side.
export function TitleCard({ name, headingRef, title, label, facts, description, actions, rounds, note, people, settling = false }: TitleCardProps) {
  const { row, wrapped } = useRoundsWrapped();
  const { stage, body, scrim } = useScrimSize();
  const form = cardForm(title);
  const wide = title.art?.wide;
  return (
    <div className={`title-card title-card--${form}`} ref={stage}>
      {form === "poster" ? (
        // The place, not the poster, sets the layout, so the poster arriving moves nothing.
        <div className="title-card__poster" aria-hidden="true"><Picture title={title} shape="poster" priority /></div>
      ) : (
        <div className="title-card__art" aria-hidden="true">
          {wide && <img className="title-card__picture" src={wide} alt="" width={1280} height={720} decoding="async" fetchPriority="high" />}
          {form === "plain" && <Picture title={title} shape="wide" initialOnly />}
        </div>
      )}
      <div className="title-card__scrim" ref={scrim} aria-hidden="true" />
      <div className="title-card__body" ref={body} data-settling={settling || undefined}>
        <div className="title-card__intro">
          <h1 className="title-card__name" tabIndex={-1} ref={headingRef}>{name}</h1>
          {label && <p className="title-card__label">{label}</p>}
          {facts && <p className="title-card__facts">{facts}</p>}
          {description && <CardDescription text={description} />}
        </div>
        <div className="title-card__actions" ref={row} data-wrapped={wrapped || undefined}>
          {actions}
          {rounds && <div className="card-rounds">{rounds}</div>}
        </div>
        {note && <p className="title-card__note">{note}</p>}
        {people && <Credits people={people} />}
      </div>
    </div>
  );
}
