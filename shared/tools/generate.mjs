import { mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

import { checkColorPairs } from "./contrast.mjs";
import { renderBrand } from "./emit-brand.mjs";
import { renderBreakpoints } from "./emit-breakpoints.mjs";
import { renderContractModels } from "./emit-contract.mjs";
import { renderCss } from "./emit-css.mjs";
import { renderFonts } from "./emit-fonts.mjs";
import { renderKotlin } from "./emit-kotlin.mjs";
import { renderAndroidStrings } from "./emit-words-android.mjs";
import { renderWebWords } from "./emit-words-web.mjs";
import { readPairs, resolveFor, root } from "./token-source.mjs";
import { wordEntries } from "./word-source.mjs";

const contrastConfigs = [
  { label: "phone dark standard", formFactor: "phone", appearance: "dark", contrast: "standard" },
  { label: "phone dark more", formFactor: "phone", appearance: "dark", contrast: "more" },
  { label: "phone light standard", formFactor: "phone", appearance: "light", contrast: "standard" },
  { label: "phone light more", formFactor: "phone", appearance: "light", contrast: "more" },
  { label: "tablet dark standard", formFactor: "tablet", appearance: "dark", contrast: "standard" },
  { label: "tablet dark more", formFactor: "tablet", appearance: "dark", contrast: "more" },
  { label: "tablet light standard", formFactor: "tablet", appearance: "light", contrast: "standard" },
  { label: "tablet light more", formFactor: "tablet", appearance: "light", contrast: "more" },
  { label: "tv dark standard", formFactor: "tv", appearance: "dark", contrast: "standard" },
  { label: "tv dark more", formFactor: "tv", appearance: "dark", contrast: "more" },
  { label: "desktop dark standard", formFactor: "desktop", appearance: "dark", contrast: "standard" },
  { label: "desktop dark more", formFactor: "desktop", appearance: "dark", contrast: "more" },
  { label: "desktop light standard", formFactor: "desktop", appearance: "light", contrast: "standard" },
  { label: "desktop light more", formFactor: "desktop", appearance: "light", contrast: "more" },
];

export function buildOutputs() {
  const words = wordEntries();
  return [
    { path: "web/src/tokens.css", content: renderCss() },
    renderBreakpoints(),
    { path: "web/src/fonts.css", content: renderFonts() },
    ...renderKotlin(),
    { path: "web/src/words.ts", content: renderWebWords(words) },
    { path: "android/design/src/main/res/values/strings.xml", content: renderAndroidStrings(words) },
    ...renderBrand(),
    ...renderContractModels(),
  ];
}

export function findStale(outputs, read) {
  return outputs.filter(({ path, content }) => read(join(root, path)) !== content).map(({ path }) => path);
}

export function findContrastFailures(pairs = readPairs()) {
  const configs = contrastConfigs.map((config) => ({
    label: config.label,
    formFactor: config.formFactor,
    tokens: resolveFor({ ...config, motion: "full" }),
  }));
  return checkColorPairs(pairs, configs);
}

function checkPairs() {
  const failures = findContrastFailures();
  if (failures.length === 0) return true;
  for (const failure of failures) console.error(`contrast: ${failure}`);
  return false;
}

function main() {
  if (!checkPairs()) process.exit(1);
  const outputs = buildOutputs();
  if (process.argv.includes("--check")) {
    const stale = findStale(outputs, (path) => readFileSync(path, "utf8"));
    if (stale.length === 0) {
      console.log(`generate --check: ${outputs.length} generated files are current`);
      return;
    }
    for (const path of stale) console.error(`stale generated file: ${path}`);
    process.exit(1);
  }
  for (const { path, content } of outputs) {
    const absolute = join(root, path);
    mkdirSync(dirname(absolute), { recursive: true });
    writeFileSync(absolute, content);
    console.log(`generated ${path}`);
  }
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  main();
}
