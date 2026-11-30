import AxeBuilder from "@axe-core/playwright";
import { expect, test } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress } from "./servers.ts";
import { watchPolicy } from "./violations.ts";

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];

for (const group of ["keyboard", "playback"]) {
  test(`${group} Settings have no serious accessibility finding`, async ({ page }) => {
    const violations = await watchPolicy(page);
    await page.goto(`${appAddress}#/settings/${group}`, { waitUntil: "networkidle" });
    await screenReady(page, "Settings");
    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
    const serious = results.violations.filter(({ impact }) => impact === "serious" || impact === "critical");
    expect(serious).toEqual([]);
    expect(await violations()).toEqual([]);
  });
}

test("narrow Settings keep controls reachable without sideways scrolling", async ({ page }) => {
  await page.setViewportSize({ width: 320, height: 640 });
  await page.goto(`${appAddress}#/settings/keyboard`);
  await expect(page.getByRole("switch", { name: "Single-key shortcuts" })).toBeVisible();
  await page.getByText("Every shortcut", { exact: true }).click();
  const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
  expect(overflow).toBeLessThanOrEqual(0);
});
