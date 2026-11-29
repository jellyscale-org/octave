import { readFileSync, readdirSync } from "node:fs";
import { join } from "node:path";

import { root } from "./token-source.mjs";

const header = "<!-- Generated from shared/brand/ by shared/tools/generate.mjs. Do not edit. -->\n";
const brand = join(root, "shared/brand");

function attributes(text) {
  const result = {};
  for (const match of text.matchAll(/([a-z-]+)="([^"]*)"/g)) result[match[1]] = match[2];
  return result;
}

function readSvg(path) {
  const content = readFileSync(path, "utf8");
  const viewBox = /viewBox="([^"]+)"/.exec(content)?.[1];
  if (!viewBox) throw new Error(`${path} has no viewBox`);
  const [minX, minY, width, height] = viewBox.split(/\s+/).map(Number);
  const paths = [...content.matchAll(/<path\s+([^>]+)\/>/g)].map((match) => attributes(match[1]));
  if (paths.length === 0) throw new Error(`${path} has no paths`);
  return { minX, minY, width, height, paths, content };
}

function vectorPath(path) {
  const parts = [`android:pathData="${path.d}"`];
  if (path.fill && path.fill !== "none") parts.push('android:fillColor="#FFFFFFFF"');
  if (path.stroke && path.stroke !== "none") {
    parts.push('android:strokeColor="#FFFFFFFF"');
    if (path["stroke-width"]) parts.push(`android:strokeWidth="${path["stroke-width"]}"`);
    if (path["stroke-linecap"]) parts.push(`android:strokeLineCap="${path["stroke-linecap"]}"`);
    if (path["stroke-linejoin"]) parts.push(`android:strokeLineJoin="${path["stroke-linejoin"]}"`);
  }
  return `    <path ${parts.join(" ")} />`;
}

function drawable(svg, size) {
  const width = Math.round((svg.width / Math.max(svg.width, svg.height)) * size * 100) / 100;
  const height = Math.round((svg.height / Math.max(svg.width, svg.height)) * size * 100) / 100;
  const group = svg.minX === 0 && svg.minY === 0
    ? svg.paths.map(vectorPath).join("\n")
    : `  <group android:translateX="${-svg.minX}" android:translateY="${-svg.minY}">\n${svg.paths.map(vectorPath).join("\n")}\n  </group>`;
  return `<?xml version="1.0" encoding="utf-8"?>
${header}<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="${width}dp"
    android:height="${height}dp"
    android:viewportWidth="${svg.width}"
    android:viewportHeight="${svg.height}">
${group}
</vector>
`;
}

export function renderBrand() {
  const outputs = [];
  const icons = readdirSync(join(brand, "icons")).filter((name) => name.endsWith(".svg")).sort();
  for (const filename of icons) {
    const name = filename.replace(/\.svg$/, "");
    const resource = name.replaceAll("-", "_");
    const svg = readSvg(join(brand, "icons", filename));
    outputs.push({ path: `android/design/src/main/res/drawable/ic_${resource}.xml`, content: drawable(svg, 24) });
    outputs.push({ path: `web/public/icons/${filename}`, content: svg.content });
  }
  const wordmark = readSvg(join(brand, "wordmark.svg"));
  outputs.push({ path: "android/design/src/main/res/drawable/wordmark.xml", content: drawable(wordmark, 320) });
  outputs.push({ path: "web/public/wordmark.svg", content: wordmark.content });
  return outputs;
}
