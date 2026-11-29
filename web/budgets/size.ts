// First load of the signed-out page and Home: at most 200 kB of compressed scripts and styles.
import { readdirSync, readFileSync } from "node:fs";
import { join } from "node:path";
import { fileURLToPath } from "node:url";
import { gzipSync } from "node:zlib";

const limit = 200_000;
const built = fileURLToPath(new URL("../dist/", import.meta.url));

// shortcut: counts every built script and style; once player code is a lazy chunk, follow Vite's manifest to leave it out.
const files = readdirSync(built, { recursive: true, encoding: "utf8" }).filter((file) => /\.(js|css)$/.test(file));
if (files.length === 0) throw new Error("No built scripts or styles; build first");

const total = files.reduce((sum, file) => sum + gzipSync(readFileSync(join(built, file))).byteLength, 0);
console.log(`First load: ${(total / 1000).toFixed(1)} kB gzip of ${limit / 1000} kB (${files.join(", ")})`);

// Fonts are outside this limit; their size is shown so it stays in view. The browser fetches only the subsets a page uses.
const fonts = readdirSync(built, { recursive: true, encoding: "utf8" }).filter((file) => file.endsWith(".woff2"));
const fontBytes = fonts.reduce((sum, file) => sum + readFileSync(join(built, file)).byteLength, 0);
console.log(`Fonts, all subsets: ${(fontBytes / 1000).toFixed(1)} kB (not counted in the limit)`);
if (total > limit) process.exit(1);
