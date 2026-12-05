import type { CSSProperties } from "react";
import { nameBin } from "../data/ambientHue.ts";
import { cardLetter, type DisplayTitle } from "../data/display.ts";
import { words } from "../words.ts";
import { notePosterColour } from "./pictureColour.ts";
import { usePictureSource } from "./usePictureSource.ts";

interface PictureProps {
  title: DisplayTitle;
  shape: "wide" | "poster";
  // The lead's picture is the first screen's largest: fetch it at once and first.
  priority?: boolean;
  // On a title's own page the heading already names it, so a type card shows only the initial.
  initialOnly?: boolean;
}

// The sizes pictures are drawn at; a picture of another size is shown whole inside them, so nothing shifts as it loads.
const storedSize = { wide: { width: 1280, height: 720 }, poster: { width: 600, height: 900 } };

// Whether the slot shows a picture rather than a type card.
// shortcut: a server's link that turns out to have no picture still names the card as pictured; track it per title if viewers meet it.
export function hasPicture(title: DisplayTitle, shape: "wide" | "poster"): boolean {
  const art = title.art ?? {};
  if (shape === "poster") return Boolean(art.poster);
  return Boolean(art.wide ?? art.poster);
}

// A card whose slot shows a type card says so after its name.
export function pictureName(title: DisplayTitle, shape: "wide" | "poster", name: string): string {
  if (hasPicture(title, shape)) return name;
  return words["a11y.typeCard"]({ title: name });
}

function TypeCard({ title, shape, initialOnly }: { title: DisplayTitle; shape: "wide" | "poster"; initialOnly: boolean }) {
  // The centre of the title's colour bin, so its type card and its page agree.
  const hue = { "--type-card-hue": nameBin(title.name) * 15 + 7.5 } as CSSProperties;
  // The words are drawn, not text: the card's caption and its name already say them.
  return (
    <span className={`picture picture--${shape} type-card`} style={hue} aria-hidden="true">
      <span className="type-card__initial" data-words={cardLetter(title.name)} />
      {!initialOnly && <span className="type-card__title" data-words={title.name} />}
    </span>
  );
}

// Artwork in its slot: the picture whole, a poster whole in a 16:9 slot, or a type card.
export function Picture({ title, shape, priority = false, initialOnly = false }: PictureProps) {
  const art = title.art ?? {};
  const wideSource = shape === "wide" ? art.wide : undefined;
  const given = wideSource ?? art.poster;
  // A poster in a 16:9 slot keeps its own shape, centred on the placeholder tone.
  const drawn = wideSource === undefined ? "poster" : shape;
  const { source, onError } = usePictureSource(title.id, given);

  if (source.status === "none") return <TypeCard title={title} shape={shape} initialOnly={initialOnly} />;
  const slot = `picture picture--${shape}${shape === "wide" && drawn === "poster" ? " picture--poster-in-wide" : ""}`;
  if (source.status === "waiting") return <span className={slot} />;
  return (
    <span className={slot}>
      <img
        key={`${source.address} ${source.attempt}`}
        className="picture__image"
        src={source.address}
        alt=""
        {...storedSize[drawn]}
        decoding="async"
        loading={priority ? "eager" : "lazy"}
        fetchPriority={priority ? "high" : "auto"}
        onError={onError}
        onLoad={(event) => {
          // shortcut: only posters give a colour, as jellyscale serves no wide pictures; decode a wide one for a title without a poster once it does.
          if (drawn === "poster") notePosterColour(source.address, event.currentTarget);
        }}
      />
    </span>
  );
}
