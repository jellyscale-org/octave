import { execFileSync } from "node:child_process";
import { readFileSync } from "node:fs";
import { join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

import { readJson, root } from "./token-source.mjs";

// Spacing properties, physical and logical, with the scroll forms. A custom property's own name never matches: its dashes come first.
const spacingProperty = /(?:^|[;{}\s])((?:scroll-)?(?:margin|padding)(?:-[a-z]+)*|(?:row-|column-)?gap|inset(?:-[a-z]+)*)\s*:\s*([^;{}]+)/g;
const literal = /(-?\d*\.?\d+)([a-z%]*)/g;
const pixelsPerRem = 16;

function blankComments(css) {
  return css.replace(/\/\*[\s\S]*?\*\//g, (comment) => comment.replace(/[^\n]/g, " "));
}

// The system's own spacing steps, as the desktop form factor sets them: the first block of tokens.css that names them.
export function readSteps(tokensCss) {
  const steps = [...tokensCss.matchAll(/--sys-space-(xs|s|m|l|xl|2xl):\s*(\d+)px/g)].map((match) => ({ name: match[1], pixels: Number(match[2]) }));
  return steps.filter((step, index) => steps.findIndex((other) => other.name === step.name) === index);
}

export function nearestStep(pixels, steps) {
  const size = Math.abs(pixels);
  return steps.reduce((best, step) => (Math.abs(step.pixels - size) < Math.abs(best.pixels - size) ? step : best));
}

// A length is room: only 0, a unitless multiplier, a line's own height (lh), the middle (50%) and the far side (100%) of the box a thing hangs from are not.
function isAllowedLiteral(amount, unit) {
  if (Number(amount) === 0 || unit === "") return true;
  if (unit === "lh") return true;
  return unit === "%" && (Number(amount) === 50 || Number(amount) === 100);
}

function offendingLiterals(value) {
  const withoutNames = value.replace(/var\(\s*--[\w-]+/g, "(");
  return [...withoutNames.matchAll(literal)].filter((match) => !isAllowedLiteral(match[1], match[2]));
}

function describeOffender([text, amount, unit], steps) {
  const pixels = unit === "px" ? Number(amount) : unit === "rem" ? Number(amount) * pixelsPerRem : undefined;
  if (pixels === undefined) return `'${text}' is not a spacing step`;
  const step = nearestStep(pixels, steps);
  const sign = pixels < 0 ? "-" : "";
  return `'${text}' is not a spacing step; the nearest is ${sign}${step.name} (${sign}${step.pixels}px)`;
}

function isExcepted(path, property, value, exceptions) {
  return exceptions.some(
    (exception) =>
      path.startsWith(exception.path) &&
      (exception.property === undefined || exception.property === property) &&
      (exception.value === undefined || exception.value === value),
  );
}

export function findFailures(files, steps, exceptions = []) {
  return files.flatMap(({ path, text }) => {
    const css = blankComments(text);
    return [...css.matchAll(spacingProperty)].flatMap((match) => {
      const property = match[1];
      const value = match[2].replace(/\s+/g, " ").trim();
      const offenders = offendingLiterals(value);
      if (offenders.length === 0 || isExcepted(path, property, value, exceptions)) return [];
      const line = css.slice(0, match.index + match[0].indexOf(property)).split("\n").length;
      return [`${path}:${line}: ${property}: ${value}; ${describeOffender(offenders[0], steps)}`];
    });
  });
}

// An exception that names a value no longer in its file is dead weight: fail so the list stays true.
export function findStaleExceptions(files, exceptions) {
  return exceptions
    .filter((exception) => exception.value !== undefined)
    .filter((exception) => {
      const file = files.find(({ path }) => path === exception.path);
      return !file || !file.text.replace(/\s+/g, " ").includes(exception.value);
    })
    .map((exception) => `shared/tools/spacing.json: '${exception.value}' no longer appears in ${exception.path}; remove its exception`);
}

function webStyleFiles() {
  return execFileSync("git", ["ls-files", "-z", "--", "web/*.css"], { cwd: root, encoding: "utf8" })
    .split("\0")
    .filter(Boolean)
    .map((path) => ({ path, text: readFileSync(join(root, path), "utf8") }));
}

function main() {
  const { exceptions } = readJson("shared/tools/spacing.json");
  const steps = readSteps(readFileSync(join(root, "web/src/tokens.css"), "utf8"));
  const files = webStyleFiles();
  const failures = [...findFailures(files, steps, exceptions), ...findStaleExceptions(files, exceptions)];
  if (failures.length === 0) return;
  for (const failure of failures) console.error(failure);
  console.error("Use a sys.space step (foundations §4), or add an exception with its reason to shared/tools/spacing.json.");
  process.exit(1);
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  main();
}
