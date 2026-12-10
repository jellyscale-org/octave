import type { Ref } from "react";

// Past this many characters a title would run past three lines in its column, so it is set smaller, in the display weight.
const longTitle = 48;

export function isLongTitle(name: string): boolean {
  return Array.from(name).length > longTitle;
}

interface TitleNameProps {
  name: string;
  headingRef: Ref<HTMLHeadingElement>;
}

// The page's heading: the whole title, never cut, and focused when the page opens.
export function TitleName({ name, headingRef }: TitleNameProps) {
  const size = isLongTitle(name) ? " title-page__name--long" : "";
  return <h1 className={`title-page__name${size}`} tabIndex={-1} ref={headingRef}>{name}</h1>;
}
