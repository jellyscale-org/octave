import { channels } from "./contrast.mjs";
import { resolveFor } from "./token-source.mjs";

const header = "/* Generated from shared/tokens/ by shared/tools/generate.mjs. Do not edit. */\n";

function kebab(value) {
  return value.replace(/([a-z0-9])([A-Z])/g, "$1-$2").toLowerCase();
}

function cssName(path) {
  return `--${path.split(".").map(kebab).join("-")}`;
}

function isColor(value) {
  return value && typeof value === "object" && typeof value.hex === "string";
}

function isDimension(value) {
  return value && typeof value === "object" && typeof value.value === "number" && typeof value.unit === "string";
}

function fontName(name) {
  const generic = ["serif", "sans-serif", "monospace", "cursive", "fantasy"];
  if (generic.includes(name) || !name.includes(" ")) return name;
  return `"${name}"`;
}

// The metric-matched local face is used while a bundled face swaps in, on the web only.
const fallbackFaces = {
  "Noto Sans": "Noto Sans Fallback",
  "Noto Serif": "Noto Serif Fallback",
  "Noto Serif Display": "Noto Serif Display Fallback",
};

function fontStack(names) {
  const [first, ...rest] = names;
  return fallbackFaces[first] ? [first, fallbackFaces[first], ...rest] : names;
}

function cssColor(value) {
  if ((value.alpha ?? 1) >= 1) return value.hex.toLowerCase();
  const [red, green, blue] = channels(value.hex);
  return `rgba(${red}, ${green}, ${blue}, ${value.alpha})`;
}

function emitValue(name, value, lines) {
  if (isColor(value)) {
    lines.push([name, cssColor(value)]);
    return;
  }
  if (isDimension(value)) {
    const suffix = value.unit === "px" || value.unit === "ms" ? value.unit : "";
    lines.push([name, `${value.value}${suffix}`]);
    return;
  }
  if (Array.isArray(value)) {
    const isBezier = value.every((item) => typeof item === "number");
    lines.push([name, isBezier ? `cubic-bezier(${value.join(", ")})` : fontStack(value).map(fontName).join(", ")]);
    return;
  }
  if (value && typeof value === "object") {
    for (const [key, child] of Object.entries(value)) {
      emitValue(`${name}-${kebab(key)}`, child, lines);
    }
    return;
  }
  lines.push([name, String(value)]);
}

function declarations(tokens) {
  const lines = [];
  const sorted = [...tokens].sort(([first], [second]) => first.localeCompare(second));
  for (const [path, value] of sorted) {
    emitValue(cssName(path), value, lines);
  }
  return lines.map(([name, value]) => `  ${name}: ${value};`).join("\n");
}

function config(appearance, contrast, motion) {
  return { appearance, formFactor: "desktop", contrast, motion };
}

function motionOnly(tokens) {
  return new Map([...tokens].filter(([path]) => path.startsWith("sys.motion.")));
}

export function renderCss() {
  const dark = resolveFor(config("dark", "standard", "full"));
  const light = resolveFor(config("light", "standard", "full"));
  const darkMore = resolveFor(config("dark", "more", "full"));
  const lightMore = resolveFor(config("light", "more", "full"));
  const reduced = resolveFor(config("dark", "standard", "reduced"));
  const parts = [
    header,
    `:root {\n${declarations(dark)}\n}\n`,
    `@media (prefers-color-scheme: light) {\n:root {\n${declarations(light)}\n}\n}\n`,
    `@media (prefers-contrast: more) {\n:root {\n${declarations(darkMore)}\n}\n}\n`,
    `@media (prefers-color-scheme: light) and (prefers-contrast: more) {\n:root {\n${declarations(lightMore)}\n}\n}\n`,
    `@media (prefers-reduced-motion: reduce) {\n:root {\n${declarations(motionOnly(reduced))}\n}\n}\n`,
  ];
  return `${parts.join("\n")}`;
}
