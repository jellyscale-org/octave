import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";
import { contentSecurityPolicy } from "./security-policy.ts";

export default defineConfig({
  // Relative asset addresses: one build serves "/" or a prefix.
  base: "./",
  plugins: [react()],
  build: {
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
