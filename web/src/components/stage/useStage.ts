import { useLayoutEffect, useRef } from "react";
import { brightestUnder, readingScale, type BrightMap, type Box, type Placement } from "./brightMap.ts";
import { leastStrength } from "./contrast.ts";
import { marksIn, toneBounds, type Mark } from "./marks.ts";
import { strength } from "./strength.ts";

export type StageForm = "wide" | "poster" | "plain";

// The scrim keeps this when it can't do better: it holds over a white picture.
const safe = 0.94;
// Never lighter, so every title keeps the stage's look.
const stageLeast = 0.4;
// The longest the picture may take to be read before the scrim stays safe.
const readLimit = 2000;

function placement(image: HTMLImageElement): Placement {
  const rect = image.getBoundingClientRect();
  const [across = 0.5, down = 0.5] = [...getComputedStyle(image).objectPosition.matchAll(/(-?[\d.]+)%/g)].map((match) => Number(match[1]) / 100);
  return { width: rect.width, height: rect.height, naturalWidth: image.naturalWidth, naturalHeight: image.naturalHeight, across, down };
}

function shifted(box: Mark["box"], left: number, top: number): Box {
  return { left: box.left - left, top: box.top - top, right: box.right - left, bottom: box.bottom - top };
}

function screenPixels() {
  return { width: window.screen.width * window.devicePixelRatio, height: window.screen.height * window.devicePixelRatio };
}

function readingFor(image: HTMLImageElement): number {
  const screen = screenPixels();
  return readingScale(image.naturalWidth, image.naturalHeight, screen.width, screen.height);
}

function withLimit(reading: Promise<BrightMap | undefined>): Promise<BrightMap | undefined> {
  const limit = new Promise<undefined>((resolve) => window.setTimeout(() => resolve(undefined), readLimit));
  return Promise.race([reading, limit]);
}

async function readMap(image: HTMLImageElement): Promise<BrightMap | undefined> {
  try {
    await image.decode();
    // Loaded only once the picture has decoded, never with a first load.
    const { default: readPicture } = await import("./readPicture.ts");
    const screen = screenPixels();
    return await withLimit(readPicture(image, screen.width, screen.height));
  } catch {
    return undefined;
  }
}

// The stage: sizes the scrim's soft corner to the words and, over a wide picture, sets its strength to the least the
// pixels under the words allow.
export function useStage(form: StageForm) {
  const stage = useRef<HTMLDivElement>(null);
  const body = useRef<HTMLDivElement>(null);
  const scrim = useRef<HTMLDivElement>(null);
  const picture = useRef<HTMLImageElement>(null);

  useLayoutEffect(() => {
    const [outer, inner, shade] = [stage.current, body.current, scrim.current];
    if (!outer || !inner || !shade) return;
    const tones = toneBounds();
    const moreContrast = window.matchMedia("(prefers-contrast: more)");
    const scrimStrength = strength(safe, (value, eased) => {
      shade.toggleAttribute("data-ease", eased);
      shade.style.opacity = String(value);
    });
    let map: BrightMap | undefined;
    let live = true;

    const sizeCorner = () => {
      const box = outer.getBoundingClientRect();
      const words = inner.getBoundingClientRect();
      const across = getComputedStyle(outer).direction === "rtl" ? box.right - words.left : words.right - box.left;
      shade.style.setProperty("--words-across", `${across}px`);
      shade.style.setProperty("--words-tall", `${box.bottom - words.top}px`);
    };

    const evaluate = (afterResize: boolean) => {
      const image = picture.current;
      if (!map || !image || moreContrast.matches) return;
      if (readingFor(image) > map.scale + 0.001) {
        // Moved to a denser screen: read the picture again, safe until it is.
        map = undefined;
        scrimStrength.set(safe, false);
        void read(image);
        return;
      }
      const current = map;
      const place = placement(image);
      const art = image.getBoundingClientRect();
      const needs = marksIn(inner).map((mark) => ({ ...mark, under: brightestUnder(current, place, shifted(mark.box, art.left, art.top), tones.backdrop) }));
      scrimStrength.set(leastStrength(needs, tones.scrim, stageLeast, safe), afterResize);
    };

    async function read(image: HTMLImageElement) {
      const found = await readMap(image);
      if (!live || !found) return;
      map = found;
      evaluate(false);
    }

    const observer = new ResizeObserver(() => {
      sizeCorner();
      evaluate(true);
    });
    observer.observe(outer);
    observer.observe(inner);
    if (form === "wide" && picture.current) void read(picture.current);

    return () => {
      live = false;
      observer.disconnect();
      scrimStrength.stop();
    };
  }, [form]);

  return { stage, body, scrim, picture };
}
