import { useEffect, useLayoutEffect, useState } from "react";
import { nameBin, type HueBin } from "../data/ambientHue.ts";
import type { DisplayTitle } from "../data/display.ts";
import { keptColour } from "../data/keptColours.ts";
import { currentPoster } from "../data/posters.ts";
import { awaitColour } from "./pictureColour.ts";

const roles = ["ground", "raised", "control", "wash"] as const;

// The picture a title's colour comes from: its poster, or with none its wide picture.
function colourPicture(title: DisplayTitle): string | undefined {
  return currentPoster(title.art?.poster) ?? title.art?.wide;
}

// A title with no picture at all takes its colour from its name, known at once.
function knownColour(title: DisplayTitle): HueBin | undefined {
  const link = colourPicture(title);
  if (link === undefined) return nameBin(title.name);
  return keptColour(window.location.origin, link);
}

// The screen around a title takes its colour once: as it opens when the colour is known, else when its picture has
// loaded, and never again while it is open. Screens with no title stay neutral.
export function useTitleColour(title: DisplayTitle): void {
  const [opened] = useState(() => knownColour(title));
  const [arrived, setArrived] = useState<HueBin>();
  const link = colourPicture(title);
  // The page draws the poster itself; a wide picture in its place leaves the poster to be loaded for its colour.
  const drawsPoster = !title.art?.wide;

  useEffect(() => {
    if (opened !== undefined || link === undefined) return undefined;
    let done = false;
    const stop = awaitColour(link, (bin) => {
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
    for (const role of roles) root.style.setProperty(`--colour-${role}`, `var(--ref-color-ambient-${bin}-${role})`);
    root.dataset.titleColour = String(bin);
    // Only a colour that arrives after the screen opened crossfades in.
    if (opened === undefined) root.dataset.colourArrived = "";
    return () => {
      for (const role of roles) root.style.removeProperty(`--colour-${role}`);
      delete root.dataset.titleColour;
      delete root.dataset.colourArrived;
    };
  }, [bin, opened]);
}
