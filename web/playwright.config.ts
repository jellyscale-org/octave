import { defineConfig, devices } from "@playwright/test";
import { appAddress, fakeServerAddress, goesStraightToRobin, prefixedAddress, probeAddress, releaseAddress } from "./e2e/servers.ts";

// The scripts build first; these only serve what was built, under the policy.
const servers = [
  { command: "pnpm preview --bypass-lock --port 4173", url: appAddress },
  { command: "pnpm preview --bypass-lock --port 4174 --base /some/prefix/", url: prefixedAddress },
  { command: "pnpm preview --bypass-lock --port 4176 --outDir dist-release", url: releaseAddress },
  { command: "pnpm preview --bypass-lock --config e2e/probe/vite.config.ts --port 4175", url: probeAddress },
  { command: "node e2e/fake/server.ts 4177", url: fakeServerAddress },
];

export default defineConfig({
  testDir: "e2e",
  forbidOnly: Boolean(process.env.CI),
  // The app is going dark only, so its screens are checked as a viewer in a dark room sees them.
  use: { colorScheme: "dark", storageState: goesStraightToRobin },
  webServer: servers.map((server) => ({ ...server, reuseExistingServer: false })),
  projects: [
    { name: "chrome", use: { ...devices["Desktop Chrome"], channel: "chrome" } },
    { name: "firefox", use: { ...devices["Desktop Firefox"] } },
  ],
});
