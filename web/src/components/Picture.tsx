import type { CSSProperties } from "react";
import { cardLetter, type DisplayTitle } from "../data/display.ts";
import { words } from "../words.ts";

interface PictureProps {
  title: DisplayTitle;
  shape: "wide" | "poster";
  // The lead's picture is the first screen's largest: fetch it at once and first.
  priority?: boolean;
  // On a title's own page the heading already names it, so a type card shows only the initial.
  initialOnly?: boolean;
}

// The sizes the sample pictures are stored at; a real server's pictures will carry their own.
const storedSize = { wide: { width: 1280, height: 720 }, poster: { width: 600, height: 900 } };

// The same title always gets the same hue, so a row of type cards never looks broken.
function titleHue(name: string): number {
  let hash = 0;
  for (const character of name) hash = (hash * 31 + (character.codePointAt(0) ?? 0)) % 360;
  return hash;
}

function Image({ source, shape, priority }: { source: string; shape: "wide" | "poster"; priority: boolean }) {
  return (
    <img
      className="picture__image"
      src={source}
      alt=""
      {...storedSize[shape]}
      decoding="async"
      loading={priority ? "eager" : "lazy"}
      fetchPriority={priority ? "high" : "auto"}
    />
  );
}

// Whether the slot shows a picture rather than a type card.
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

// Artwork in its slot: the picture whole, a poster whole in a 16:9 slot, or a type card.
export function Picture({ title, shape, priority = false, initialOnly = false }: PictureProps) {
  const art = title.art ?? {};
  const source = shape === "wide" ? art.wide : art.poster;
  if (source) {
    return <span className={`picture picture--${shape}`}><Image source={source} shape={shape} priority={priority} /></span>;
  }
  if (shape === "wide" && art.poster) {
    return <span className="picture picture--wide picture--poster-in-wide"><Image source={art.poster} shape="poster" priority={priority} /></span>;
  }
  const hue = { "--type-card-hue": titleHue(title.name) } as CSSProperties;
  // The words are drawn, not text: the card's caption and its name already say them.
  return (
    <span className={`picture picture--${shape} type-card`} style={hue} aria-hidden="true">
      <span className="type-card__initial" data-words={cardLetter(title.name)} />
      {!initialOnly && <span className="type-card__title" data-words={title.name} />}
    </span>
  );
}
