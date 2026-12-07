import { useEffect, useLayoutEffect, useState } from "react";
import { nameBin, type HueBin } from "../data/ambientHue.ts";
import type { DisplayTitle } from "../data/display.ts";
import { keptColor } from "../data/keptColors.ts";
import { currentPoster } from "../data/posters.ts";
import { awaitColor } from "./pictureColor.ts";

const roles = ["ground", "raised", "control", "wash"] as const;

// The picture a title's color comes from: its poster, or with none its wide picture.
function colorPicture(title: DisplayTitle): string | undefined {
  return currentPoster(title.art?.poster) ?? title.art?.wide;
}

// A title with no picture at all takes its color from its name, known at once.
function knownColor(title: DisplayTitle): HueBin | undefined {
  const link = colorPicture(title);
  if (link === undefined) return nameBin(title.name);
  return keptColor(window.location.origin, link);
}

// The screen around a title takes its color once: as it opens when the color is known, else when its picture has
// loaded, and never again while it is open. Screens with no title stay neutral.
export function useTitleColor(title: DisplayTitle): void {
  const [opened] = useState(() => knownColor(title));
  const [arrived, setArrived] = useState<HueBin>();
  const link = colorPicture(title);
  // The page draws the poster itself; a wide picture in its place leaves the poster to be loaded for its color.
  const drawsPoster = !title.art?.wide;

  useEffect(() => {
    if (opened !== undefined || link === undefined) return undefined;
    let done = false;
    const stop = awaitColor(link, (bin) => {
      if (done) return;
      done = true;
      setArrived(bin);
    }, !drawsPoster);
    return stop;
  }, [opened, link, drawsPoster]);

  const bin = opened ?? arrived;
  useLayoutEffect(() => {
    if (bin === undefined || bin === "neutral") return undefined;
    const root = document.documentElement;
    for (const role of roles) root.style.setProperty(`--color-${role}`, `var(--ref-color-ambient-${bin}-${role})`);
    root.dataset.titleColor = String(bin);
    // Only a color that arrives after the screen opened crossfades in.
    if (opened === undefined) root.dataset.colorArrived = "";
    return () => {
      for (const role of roles) root.style.removeProperty(`--color-${role}`);
      delete root.dataset.titleColor;
      delete root.dataset.colorArrived;
    };
  }, [bin, opened]);
}

// Gives the screen its title's color. Key it by the title, so another title opens as another screen's subject.
export function TitleColor({ title }: { title: DisplayTitle }): null {
  useTitleColor(title);
  return null;
}
