import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Page } from "@playwright/test";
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

async function expectFocusedInView(page: Page) {
  const focused = page.locator(":focus");
  await expect.poll(() => focused.evaluate((element) => {
    const box = element.getBoundingClientRect();
    const inside = box.left >= -1 && box.top >= -1 && box.right <= window.innerWidth + 1 && box.bottom <= window.innerHeight + 1;
    const hit = document.elementFromPoint(box.left + box.width / 2, box.top + box.height / 2);
    return inside && hit !== null && (element.contains(hit) || hit.contains(element));
  })).toBe(true);
}

// Phone width, a laptop with the browser's text at 200%, and a wide window.
for (const { text, ...size } of [
  { width: 320, height: 640, text: "100%" },
  { width: 1280, height: 800, text: "200%" },
  { width: 1920, height: 1080, text: "100%" },
]) {
  test(`at ${size.width} wide with ${text} text the keyboard alone changes every setting`, async ({ page }) => {
    await page.setViewportSize(size);
    await page.goto(`${appAddress}#/settings/keyboard`);
    await screenReady(page, "Settings");
    await page.evaluate((value) => document.documentElement.style.setProperty("font-size", value), text);
    await page.getByRole("heading", { level: 1, name: "Settings" }).focus();

    await page.keyboard.press("Tab");
    await expect(page.getByRole("link", { name: "Keyboard", exact: true })).toBeFocused();
    await expectFocusedInView(page);
    await page.keyboard.press("Tab");
    await page.keyboard.press("Tab");
    await expect(page.getByRole("link", { name: "Account", exact: true })).toBeFocused();
    await page.keyboard.press("Tab");
    const singleKeys = page.getByRole("switch", { name: "Single-key shortcuts" });
    await expect(singleKeys).toBeFocused();
    await expectFocusedInView(page);
    await page.keyboard.press("Space");
    await expect(singleKeys).not.toBeChecked();
    await expect(singleKeys).toHaveText(/Off/);
    await page.keyboard.press("Enter");
    await expect(singleKeys).toBeChecked();

    await page.keyboard.press("Tab");
    await expectFocusedInView(page);
    await page.keyboard.press("Enter");
    await expect(page.getByRole("definition").filter({ hasText: "Search films and shows" })).toBeVisible();

    await page.getByRole("link", { name: "Playback", exact: true }).focus();
    await page.keyboard.press("Enter");
    await expect(page.getByRole("heading", { level: 1, name: "Settings" })).toBeFocused();
    await page.keyboard.press("Tab");
    await page.keyboard.press("Tab");
    await page.keyboard.press("Tab");
    await page.keyboard.press("Tab");
    const autoplay = page.getByRole("switch", { name: "Play the next episode by itself" });
    await expect(autoplay).toBeFocused();
    await expectFocusedInView(page);
    await page.keyboard.press("Space");
    await expect(autoplay).not.toBeChecked();
    await page.keyboard.press("Tab");
    const skipStep = page.getByLabel("Skip back and forward by");
    await expect(skipStep).toBeFocused();
    await expectFocusedInView(page);
    await page.keyboard.press("ArrowDown");
    await expect(skipStep).toHaveValue("30");

    // Who's watching?: going straight asks first, with Cancel focused and in view.
    await page.getByRole("link", { name: "Account", exact: true }).focus();
    await page.keyboard.press("Enter");
    await expect(page.getByRole("heading", { level: 1, name: "Settings" })).toBeFocused();
    for (let step = 0; step < 4; step += 1) await page.keyboard.press("Tab");
    const goStraight = page.getByRole("radio", { name: /^Go straight to .*Robin.*’s library$/ });
    await expect(goStraight).toBeFocused();
    await expect(goStraight).toBeChecked();
    await expectFocusedInView(page);
    await page.keyboard.press("ArrowUp");
    await expect(page.getByRole("heading", { level: 1, name: "Who’s watching?" })).toBeFocused();
    await page.keyboard.press("Tab");
    await page.keyboard.press("Enter");
    // The same person returns to the page they were on.
    await screenReady(page, "Settings");
    const ask = page.getByRole("radio", { name: "Ask each time" });
    await ask.focus();
    await page.keyboard.press("ArrowDown");
    const cancel = page.getByRole("dialog").getByRole("button", { name: "Cancel" });
    await expect(cancel).toBeFocused();
    await expectFocusedInView(page);
    await page.keyboard.press("Tab");
    await expectFocusedInView(page);
    await page.keyboard.press("Escape");
    await expect(page.getByRole("dialog")).toHaveCount(0);
    await expect(ask).toBeChecked();

    const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
    expect(overflow).toBeLessThanOrEqual(0);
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
