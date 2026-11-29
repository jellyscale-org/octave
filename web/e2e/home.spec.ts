import AxeBuilder from "@axe-core/playwright";
import { expect, test } from "@playwright/test";
import { appAddress } from "./servers.ts";
import { watchPolicy } from "./violations.ts";

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];

test("a keyboard-only journey reaches Resume, then a title's page", async ({ page }) => {
  const violations = await watchPolicy(page);
  await page.goto(appAddress, { waitUntil: "networkidle" });

  await page.keyboard.press("Tab");
  const skip = page.getByRole("link", { name: "Skip to content" });
  await expect(skip).toBeFocused();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("main")).toBeFocused();

  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: "Resume Saltmarsh Radio" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("link", { name: "Details" })).toBeFocused();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("heading", { level: 1, name: "Saltmarsh Radio" })).toBeVisible();
  expect(await violations()).toEqual([]);
});

test("a Continue watching picture resumes and its title opens the page", async ({ page }) => {
  await page.goto(appAddress);
  await page.getByRole("link", { name: "Resume Saltmarsh Radio S2 E4, 38 min left" }).click();
  await expect(page).toHaveURL(/#\/watch\/saltmarsh-radio$/);
  await expect(page.getByRole("heading", { name: "Playback" })).toBeVisible();

  await page.goBack();
  await page.getByRole("link", { name: "Saltmarsh Radio", exact: true }).click();
  await expect(page.getByRole("heading", { level: 1, name: "Saltmarsh Radio" })).toBeVisible();
});

test("a poster opens its title's page", async ({ page }) => {
  await page.goto(appAddress);
  await page.getByRole("link", { name: /^Northbound / }).click();
  await expect(page.getByRole("heading", { level: 1, name: "Northbound" })).toBeVisible();
});

test("arrow keys move within a row and Down reaches the next row", async ({ page }) => {
  await page.goto(appAddress);
  const continueWatching = page.getByRole("region", { name: "Continue watching" });
  await continueWatching.getByRole("link", { name: /^Resume Saltmarsh Radio/ }).focus();

  await page.keyboard.press("ArrowRight");
  await expect(page.locator(":focus")).toHaveAttribute("aria-label", /The Long Quiet/);
  await page.keyboard.press("End");
  await expect(page.locator(":focus")).toHaveAttribute("aria-label", /Glasshouse/);
  await page.keyboard.press("ArrowLeft");
  await expect(page.locator(":focus")).toHaveAttribute("aria-label", /Signal Fires/);

  await page.keyboard.press("ArrowDown");
  const recentlyAdded = page.getByRole("region", { name: "Recently added" });
  await expect(recentlyAdded.locator(":focus")).toBeVisible();
  expect(await recentlyAdded.locator(":focus").count()).toBe(1);
});

for (const width of [320, 640]) {
  test(`the page never scrolls sideways at ${width} px, but its rows do`, async ({ page }) => {
    await page.setViewportSize({ width, height: 720 });
    await page.goto(appAddress);
    const pageOverflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
    expect(pageOverflow).toBeLessThanOrEqual(0);

    const track = page.getByRole("region", { name: "Continue watching" }).locator("ul");
    expect(await track.evaluate((element) => element.scrollWidth > element.clientWidth)).toBe(true);
  });
}

test("with reduced motion a row jumps instead of sliding", async ({ browser }) => {
  const context = await browser.newContext({ reducedMotion: "reduce" });
  const page = await context.newPage();
  await page.goto(appAddress);
  const track = page.getByRole("region", { name: "Continue watching" }).locator("ul");
  expect(await track.evaluate((element) => getComputedStyle(element).scrollBehavior)).toBe("auto");
  await context.close();
});

for (const colorScheme of ["light", "dark"] as const) {
  test(`Home has no serious accessibility finding in ${colorScheme}`, async ({ page }) => {
    await page.emulateMedia({ colorScheme });
    await page.goto(appAddress);
    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
    const serious = results.violations.filter(({ impact }) => impact === "serious" || impact === "critical");
    expect(serious).toEqual([]);
  });
}
