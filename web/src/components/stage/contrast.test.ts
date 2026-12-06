import assert from "node:assert/strict";
import { test } from "node:test";
import { brightestUnder, emptyMap, foldStrip, type Placement } from "./brightMap.ts";
import { leastStrength, luminance, over, type Need, type Rgb } from "./contrast.ts";

const ground: Rgb = [16, 16, 16];
const white: Rgb = [255, 255, 255];
const secondary: Rgb = [170, 165, 157];
const ring: Rgb = [242, 154, 192];

function contrast(first: Rgb, second: Rgb): number {
  const [light, dark] = [luminance(first), luminance(second)].sort((one, other) => other - one);
  return ((light ?? 0) + 0.05) / ((dark ?? 0) + 0.05);
}

// One picture's map: `paint` gives each pixel's colour.
function mapOf(width: number, height: number, paint: (column: number, row: number) => Rgb) {
  const map = emptyMap(width, height, 1);
  const pixels = new Uint8ClampedArray(width * height * 4);
  for (let row = 0; row < height; row += 1) {
    for (let column = 0; column < width; column += 1) pixels.set([...paint(column, row), 255], (row * width + column) * 4);
  }
  foldStrip(map, pixels, width, 0);
  return map;
}

test("over white the scrim is the least strength that keeps every word 4.5:1 and every ring 3:1, with 5% to spare", () => {
  const needs: Need[] = [{ under: white, colour: secondary, ratio: 4.5 }, { under: white, colour: ring, ratio: 3 }];
  const strength = leastStrength(needs, ground, 0.4, 0.94);
  assert.ok(contrast(secondary, over(ground, white, strength)) >= 4.5 * 1.05);
  assert.ok(contrast(ring, over(ground, white, strength)) >= 3 * 1.05);
  assert.ok(contrast(secondary, over(ground, white, strength - 0.01)) < 4.5 * 1.05);
});

test("over black the scrim rests at its floor, and what no strength can hold keeps the safe ceiling", () => {
  assert.equal(leastStrength([{ under: [0, 0, 0], colour: secondary, ratio: 4.5 }], ground, 0.4, 0.94), 0.4);
  assert.equal(leastStrength([{ under: white, colour: [60, 60, 60], ratio: 4.5 }], ground, 0.4, 0.94), 0.94);
});

test("a button's words are checked on its own see-through fill over what the scrim leaves", () => {
  const bare = leastStrength([{ under: white, colour: [236, 232, 225], ratio: 4.5 }], ground, 0, 0.94);
  const filled = leastStrength([{ under: white, colour: [236, 232, 225], ratio: 4.5, fill: { colour: [36, 36, 36], share: 0.86 } }], ground, 0, 0.94);
  assert.ok(filled < bare);
});

test("the map keeps a lone bright pixel, and a box near it sees it, while a box far from it does not", () => {
  const map = mapOf(64, 64, (column, row) => (column === 13 && row === 9 ? white : [0, 0, 0]));
  const place: Placement = { width: 64, height: 64, naturalWidth: 64, naturalHeight: 64, across: 0.5, down: 0.5 };
  assert.deepEqual(brightestUnder(map, place, { left: 12, top: 4, right: 15, bottom: 7 }, [0, 0, 0]), white);
  assert.deepEqual(brightestUnder(map, place, { left: 40, top: 30, right: 50, bottom: 36 }, [0, 0, 0]), [0, 0, 0]);
});

test("at the stage's foot the picture is faded onto the ground, as the stage draws it", () => {
  const map = mapOf(64, 64, () => white);
  const place: Placement = { width: 64, height: 64, naturalWidth: 64, naturalHeight: 64, across: 0.5, down: 0.5 };
  const atFoot = brightestUnder(map, place, { left: 0, top: 62, right: 10, bottom: 64 }, ground);
  const nearTop = brightestUnder(map, place, { left: 0, top: 0, right: 10, bottom: 4 }, ground);
  assert.deepEqual(nearTop, white);
  assert.ok(luminance(atFoot) < luminance(nearTop));
});
