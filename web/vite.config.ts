import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";
import { breakpointConditions } from "./breakpoints.ts";
import { contentSecurityPolicy } from "./security-policy.ts";

export default defineConfig({
  // Relative asset addresses: one build serves "/" or a prefix.
  base: "./",
  plugins: [react(), breakpointConditions()],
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
