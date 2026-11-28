import { defineConfig } from "@playwright/test";
import { appAddress } from "../e2e/servers.ts";

export default defineConfig({
  testDir: ".",
  // One at a time: parallel runs would steal each other's CPU.
  workers: 1,
  reporter: "list",
  use: { channel: "chrome" },
  webServer: {
    command: "pnpm preview --bypass-lock --port 4173",
    cwd: "..",
    url: appAddress,
    reuseExistingServer: false,
  },
});
