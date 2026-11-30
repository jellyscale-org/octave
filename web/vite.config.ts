import { cpSync, existsSync } from "node:fs";
import { fileURLToPath } from "node:url";
import react from "@vitejs/plugin-react";
import { defineConfig, type Plugin } from "vite";
import { breakpointConditions } from "./breakpoints.ts";
import { contentSecurityPolicy } from "./security-policy.ts";

// A sample build serves the generated test films from its own folder; a release build has none.
function testFilms(): Plugin {
  const films = fileURLToPath(new URL("./e2e/films/out/", import.meta.url));
  return {
    name: "octave-test-films",
    apply: "build",
    writeBundle(options) {
      if (process.env.VITE_SAMPLE_DATA !== "true" || !existsSync(films) || !options.dir) return;
      cpSync(films, `${options.dir}/films`, { recursive: true });
    },
  };
}

export default defineConfig({
  // Relative asset addresses: one build serves "/" or a prefix.
  base: "./",
  plugins: [react(), breakpointConditions(), testFilms()],
  build: {
    // The sample module is invented data: a release build must not carry it.
    rollupOptions: { treeshake: { moduleSideEffects: (id) => !id.endsWith("/src/data/sample.ts") } },
    // The policy allows no data: addresses.
    assetsInlineLimit: 0,
    // The polyfill calls fetch, and both promised browsers preload modules natively.
    modulePreload: { polyfill: false },
  },
  // Preview only: the dev server needs inline scripts and styles for hot reload.
  preview: {
    host: "127.0.0.1",
    strictPort: true,
    headers: { "Content-Security-Policy": contentSecurityPolicy },
  },
});
