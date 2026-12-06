import { ambientBin, decodeHeight, decodeWidth, type HueBin } from "../data/ambientHue.ts";
import { keepColor, keptColor } from "../data/keptColors.ts";

// One small canvas for every decode; 24 by 36 pixels is about 3.4 KB.
let canvas: HTMLCanvasElement | null = null;

// Screens waiting for a picture's color, by its link.
const waiting = new Map<string, Set<(bin: HueBin) => void>>();

function smallDecode(image: HTMLImageElement): HueBin | undefined {
  canvas ??= Object.assign(document.createElement("canvas"), { width: decodeWidth, height: decodeHeight });
  const context = canvas.getContext("2d", { willReadFrequently: true });
  if (!context) return undefined;
  context.clearRect(0, 0, decodeWidth, decodeHeight);
  context.drawImage(image, 0, 0, decodeWidth, decodeHeight);
  try {
    return ambientBin(context.getImageData(0, 0, decodeWidth, decodeHeight).data);
  } catch {
    // A picture from another origin can't be read; its title stays neutral until one can.
    return undefined;
  }
}

// Once a poster has loaded anywhere, its color is worked out and kept, so a title's page usually knows it on opening.
export function notePosterColor(link: string, image: HTMLImageElement): void {
  const server = window.location.origin;
  if (keptColor(server, link) !== undefined) return;
  const bin = smallDecode(image);
  if (bin === undefined) return;
  keepColor(server, link, bin);
  waiting.get(link)?.forEach((arrive) => arrive(bin));
}

// Calls back once with the picture's color, when it is worked out. A screen that doesn't draw the picture itself
// asks for it to be loaded here; the browser's cache usually has it already.
export function awaitColor(link: string, arrive: (bin: HueBin) => void, load: boolean): () => void {
  const kept = keptColor(window.location.origin, link);
  if (kept !== undefined) {
    arrive(kept);
    return () => undefined;
  }
  const listeners = waiting.get(link) ?? new Set();
  listeners.add(arrive);
  waiting.set(link, listeners);
  if (load) {
    const image = new Image();
    image.decoding = "async";
    image.onload = () => notePosterColor(link, image);
    image.src = link;
  }
  return () => {
    listeners.delete(arrive);
    if (listeners.size === 0) waiting.delete(link);
  };
}
