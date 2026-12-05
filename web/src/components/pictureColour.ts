import { ambientBin, decodeHeight, decodeWidth, type HueBin } from "../data/ambientHue.ts";
import { keepColour, keptColour } from "../data/keptColours.ts";

// One small canvas for every decode; 24 by 36 pixels is about 3.4 KB.
let canvas: HTMLCanvasElement | null = null;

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

// Once a poster has loaded anywhere, its colour is worked out and kept, so a title's page usually knows it on opening.
export function notePosterColour(link: string, image: HTMLImageElement): void {
  const server = window.location.origin;
  if (keptColour(server, link) !== undefined) return;
  const bin = smallDecode(image);
  if (bin !== undefined) keepColour(server, link, bin);
}
