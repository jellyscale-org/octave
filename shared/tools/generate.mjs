import { mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

import { checkColorPairs } from "./contrast.mjs";
import { renderBrand } from "./emit-brand.mjs";
import { renderContractModels } from "./emit-contract.mjs";
import { renderCss } from "./emit-css.mjs";
import { renderFonts } from "./emit-fonts.mjs";
import { renderKotlin } from "./emit-kotlin.mjs";
import { renderAndroidStrings } from "./emit-words-android.mjs";
import { renderWebWords } from "./emit-words-web.mjs";
import { readPairs, resolveFor, root } from "./token-source.mjs";
import { wordEntries } from "./word-source.mjs";

const contrastConfigs = [
  { label: "phone dark", formFactor: "phone", appearance: "dark" },
  { label: "phone light", formFactor: "phone", appearance: "light" },
  { label: "tablet dark", formFactor: "tablet", appearance: "dark" },
  { label: "tablet light", formFactor: "tablet", appearance: "light" },
  { label: "tv dark", formFactor: "tv", appearance: "dark" },
  { label: "desktop dark", formFactor: "desktop", appearance: "dark" },
  { label: "desktop light", formFactor: "desktop", appearance: "light" },
];

export function buildOutputs() {
  const words = wordEntries();
  return [
    { path: "web/src/tokens.css", content: renderCss() },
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

function checkPairs() {
  const configs = contrastConfigs.map((config) => ({
    label: config.label,
    formFactor: config.formFactor,
    tokens: resolveFor({ ...config, contrast: "standard", motion: "full" }),
  }));
  const failures = checkColorPairs(readPairs(), configs);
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
