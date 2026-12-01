import type { Ref } from "react";
import type { DisplayTitle } from "../data/display.ts";

// Past this many characters a title would run past three lines in its column, so it is set smaller, in the display weight.
const longTitle = 48;

interface TitleNameProps {
  title: DisplayTitle;
  headingRef: Ref<HTMLHeadingElement>;
}

// The page's heading: the whole title, never cut, and focused when the page opens.
export function TitleName({ title, headingRef }: TitleNameProps) {
  const size = Array.from(title.name).length > longTitle ? " title-page__name--long" : "";
  return <h1 className={`title-page__name${size}`} tabIndex={-1} ref={headingRef}>{title.name}</h1>;
}
