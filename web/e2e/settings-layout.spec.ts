import AxeBuilder from "@axe-core/playwright";
import { expect, test } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress } from "./servers.ts";
import { watchPolicy } from "./violations.ts";

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];

for (const colorScheme of ["light", "dark"] as const) {
  for (const group of ["keyboard", "playback"]) {
    test(`${group} Settings have no serious accessibility finding in ${colorScheme}`, async ({ page }) => {
      await page.emulateMedia({ colorScheme });
      const violations = await watchPolicy(page);
      await page.goto(`${appAddress}#/settings/${group}`, { waitUntil: "networkidle" });
      await screenReady(page, "Settings");
      const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
      const serious = results.violations.filter(({ impact }) => impact === "serious" || impact === "critical");
      expect(serious).toEqual([]);
      expect(await violations()).toEqual([]);
    });
  }
}

test("group links wrap above the settings in a narrow window with nothing cut", async ({ page }) => {
  await page.setViewportSize({ width: 320, height: 640 });
  await page.goto(`${appAddress}#/settings/keyboard`);
  const groups = await page.locator(".settings-groups").boundingBox();
  const panel = await page.locator(".settings-panel").boundingBox();
  if (!groups || !panel) throw new Error("Settings did not render");
  expect(groups.y + groups.height).toBeLessThanOrEqual(panel.y);
  await expect(page.getByRole("switch", { name: "Single-key shortcuts" })).toBeVisible();
  await page.getByText("Every shortcut", { exact: true }).click();
  const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
  expect(overflow).toBeLessThanOrEqual(0);
});
