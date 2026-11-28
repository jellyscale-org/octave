import assert from "node:assert/strict";
import test from "node:test";

import { checkColorPairs, contrastRatio } from "./contrast.mjs";
import { findStale } from "./generate.mjs";
import { resolveFor } from "./token-source.mjs";

const base = { appearance: "dark", formFactor: "phone", contrast: "standard", motion: "full" };

test("resolves aliases and modifiers from the one source", () => {
  const dark = resolveFor(base);
  assert.equal(dark.get("ref.color.ink.900").hex, "#0e1335");
  assert.equal(dark.get("sys.color.ground").hex, "#0e1335");
  assert.deepEqual(dark.get("sys.type.body").fontFamily, ["Noto Sans", "sans-serif"]);

  const highContrast = resolveFor({ ...base, contrast: "more" });
  assert.equal(highContrast.get("sys.color.text.secondary").hex, highContrast.get("sys.color.text.primary").hex);

  const tv = resolveFor({ ...base, formFactor: "tv", appearance: "light" });
  assert.equal(tv.get("sys.color.ground").hex, "#0e1335");
});

test("contrast uses the WCAG ratio", () => {
  assert.equal(contrastRatio("#ffffff", "#000000"), 21);
});

test("a colour pair below its threshold is refused", () => {
  const pairs = {
    thresholds: { text: 4.5 },
    pairs: [{ kind: "text", foreground: "ink", background: "paper", where: "a test pair" }],
  };
  const tokens = new Map([
    ["ink", { hex: "#888888" }],
    ["paper", { hex: "#ffffff" }],
  ]);
  const failures = checkColorPairs(pairs, [{ label: "test", formFactor: "phone", tokens }]);
  assert.equal(failures.length, 1);
  assert.match(failures[0], /below 4.5:1/);
});

test("a hand edit makes the generated file stale", () => {
  const outputs = [{ path: "web/src/tokens.css", content: "from the generator" }];
  assert.deepEqual(findStale(outputs, () => "from the generator"), []);
  assert.deepEqual(findStale(outputs, () => "hand edited"), ["web/src/tokens.css"]);
});
