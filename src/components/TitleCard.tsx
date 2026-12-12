import { useLayoutEffect, useRef, useState, type ReactNode, type Ref } from "react";
import type { DisplayTitle, Person } from "../data/display.ts";
import { words } from "../words.ts";
import { ChoiceMenu } from "./ChoiceMenu.tsx";
import { Icon } from "./Icons.tsx";
import type { ChoiceRowProps } from "./TrackChoices.tsx";
import { Stage } from "./Stage.tsx";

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
export function CardDescription({ text }: { text: string }) {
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

// "With" and the first three of the cast.
function Cast({ people }: { people: readonly Person[] }) {
  const stars = people.filter((person) => person.credit === "star").slice(0, mostStars).map((person) => person.name);
  if (stars.length === 0) return null;
  return <p className="title-card__cast">{words["credits.with"]({ names: nameList.format(stars) })}</p>;
}

interface TitleCardProps {
  name: string;
  headingRef: Ref<HTMLHeadingElement>;
  // Its pictures fill the stage.
  title: DisplayTitle;
  label?: string;
  facts: string;
  description?: string;
  people?: readonly Person[];
  // Play, or the words that take its place.
  actions: ReactNode;
  // Audio, Subtitles and Version, on their own line beneath.
  choices?: ReactNode;
  // Something still to come could change the words' height: they are drawn, and focusable, but not yet shown.
  settling?: boolean;
}

// A film's or show's page on its stage: the facts, the title, its description and cast, then Play and the choices.
export function TitleCard({ name, headingRef, title, label, facts, description, people, actions, choices, settling = false }: TitleCardProps) {
  return (
    <Stage title={title} settling={settling}>
      <div className="title-card__intro">
        {facts && <p className="title-card__facts">{facts}</p>}
        <h1 className="title-card__name" tabIndex={-1} ref={headingRef}>{name}</h1>
        {label && <p className="title-card__label">{label}</p>}
        {description && <p className="title-card__description">{description}</p>}
        {people && <Cast people={people} />}
      </div>
      <div className="title-card__actions">{actions}</div>
      {choices}
    </Stage>
  );
}
