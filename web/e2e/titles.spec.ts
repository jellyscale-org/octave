import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress } from "./servers.ts";
import { watchPolicy } from "./violations.ts";

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];

function titleAddress(id: string, season?: number) {
  return `${appAddress}#/title/${id}${season ? `/season/${season}` : ""}`;
}

async function openCardMenu(page: Page, name: string | RegExp) {
  const card = page.getByRole("link", { name, exact: true });
  await card.click({ button: "right" });
  await expect(page.getByRole("menu")).toBeVisible();
  return card;
}

test("a film opens with its heading, then the primary action, with the whole note and people", async ({ page }) => {
  const violations = await watchPolicy(page);
  const failures: string[] = [];
  page.on("pageerror", (error) => failures.push(error.message));
  await page.goto(appAddress);
  await page.getByRole("link", { name: "The Long Quiet", exact: true }).click();
  await expect(page.getByRole("heading", { level: 1, name: "The Long Quiet" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: /The Long Quiet, Resume/ })).toBeFocused();
  await expect(page.getByText("Two surveyors map a valley that is about to disappear under a new reservoir.")).toBeVisible();
  await expect(page.getByText("Original title: El largo silencio")).toBeVisible();
  await expect(page.getByRole("img", { name: "Ada Ferris, no photo" })).toBeVisible();
  await expect(page.getByRole("combobox", { name: "Subtitles" })).toHaveValue("English");
  expect(await violations()).toEqual([]);
  expect(failures).toEqual([]);
});

test("a film's actions mark, clear and remove from Continue watching", async ({ page }) => {
  await page.goto(titleAddress("the-long-quiet"));
  const mark = page.getByRole("button", { name: "Mark as watched" });
  await mark.click();
  await expect(page.getByRole("status")).toHaveText("Marked as watched.");
  await expect(page.getByRole("button", { name: "Mark as not watched" })).toBeVisible();

  const more = page.getByRole("button", { name: "More", exact: true });
  await more.click();
  await expect(page.getByRole("menuitem", { name: "Remove from Continue watching" })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(more).toBeFocused();

  await page.keyboard.press("Shift+F10");
  await expect(page.getByRole("menu")).toBeVisible();
  await page.getByRole("menuitem", { name: "Clear your place" }).focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("dialog", { name: /Clear your place in The Long Quiet/ })).toBeVisible();
  await expect(page.getByRole("button", { name: "Cancel" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("dialog").getByRole("button", { name: "Clear your place" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: "Cancel" })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(more).toBeFocused();
  await expect(page.getByRole("button", { name: /The Long Quiet, Resume/ })).toBeVisible();

  await more.click();
  await page.getByRole("menuitem", { name: "Clear your place" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Clear your place" }).click();
  await expect(page.getByRole("status")).toHaveText("Your place is cleared.");
  await expect(page.getByRole("button", { name: /The Long Quiet, Play/ })).toBeVisible();
  await expect(page.getByRole("progressbar")).toHaveCount(0);
});

test("a card's menu opens without choosing, keeps its order and closes on Tab", async ({ page }) => {
  const violations = await watchPolicy(page);
  await page.goto(appAddress);
  const card = await openCardMenu(page, /^Northbound/);
  const items = page.getByRole("menuitem");
  await expect(items).toHaveText(["Mark as watched", "Details", "Open in new tab", "Play"]);
  await expect(items.first()).toBeFocused();
  await expect(page).toHaveURL(appAddress);

  await page.keyboard.press("ArrowUp");
  await expect(items.last()).toBeFocused();
  await page.keyboard.press("Home");
  await expect(items.first()).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("menu")).toHaveCount(0);
  await expect(card).toBeFocused();
  expect(await violations()).toEqual([]);
});

test("Open in new tab goes to the title's page without leaving this one", async ({ page }) => {
  await page.goto(appAddress);
  await openCardMenu(page, /^Northbound/);
  const link = page.getByRole("menuitem", { name: "Open in new tab" });
  await expect(link).toHaveAttribute("target", "_blank");
  await expect(link).toHaveAttribute("href", /#\/title\/northbound$/);
  await link.click();
  await expect(page).toHaveURL(appAddress);
});

test("a click outside a menu closes it without pressing what is underneath", async ({ page }) => {
  await page.goto(appAddress);
  const card = await openCardMenu(page, /^Northbound/);
  await page.getByRole("heading", { level: 1, name: "Home" }).click();
  await expect(page.getByRole("menu")).toHaveCount(0);
  await expect(page).toHaveURL(appAddress);
  await card.click();
  await expect(page.getByRole("heading", { level: 1, name: "Northbound" })).toBeFocused();
});

test("releasing a touch hold chooses nothing, but a key still opens the title", async ({ page }) => {
  await page.goto(appAddress);
  const card = page.getByRole("link", { name: /^Northbound/ });
  await card.dispatchEvent("pointerdown", { pointerType: "touch", clientX: 120, clientY: 120, bubbles: true });
  await page.waitForTimeout(600);
  await expect(page.getByRole("menu")).toBeVisible();
  await card.dispatchEvent("pointerup", { pointerType: "touch", clientX: 120, clientY: 120, bubbles: true });
  await card.dispatchEvent("click", { detail: 1, bubbles: true });
  await expect(page).toHaveURL(appAddress);
  await expect(page.getByRole("menu")).toBeVisible();
  await page.keyboard.press("Escape");
  await expect(page.getByRole("menu")).toHaveCount(0);
  await card.focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("heading", { level: 1, name: "Northbound" })).toBeFocused();
});

test("removing a card from Continue watching moves focus to the card that replaces it", async ({ page }) => {
  await page.goto(appAddress);
  const card = page.getByRole("link", { name: "The Long Quiet", exact: true });
  await card.click({ button: "right" });
  await page.getByRole("menuitem", { name: "Remove from Continue watching" }).click();
  await expect(page.getByRole("status")).toHaveText("Removed from Continue watching. Your place is kept.");
  await expect(card).toHaveCount(0);
  await expect(page.locator(":focus")).toHaveAccessibleName(/Signal Fires/);
});

test("a show puts its action before the episodes and names its season and place", async ({ page }) => {
  const violations = await watchPolicy(page);
  await page.goto(appAddress);
  await page.getByRole("link", { name: "Saltmarsh Radio", exact: true }).click();
  await expect(page.getByRole("heading", { level: 1, name: "Saltmarsh Radio" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: /Saltmarsh Radio, Resume S2 E4/ })).toBeFocused();
  await expect(page.getByRole("tab", { name: "Season 2" })).toHaveAttribute("aria-selected", "true");
  await expect(page.locator("li.episode").filter({ hasText: "Storm Signal" })).toHaveClass(/episode--current/);

  const more = page.getByRole("button", { name: "More, Storm Signal" });
  await more.focus();
  await page.keyboard.press("Shift+F10");
  await expect(page.getByRole("menuitem", { name: "Remove from Continue watching" })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(more).toBeFocused();
  expect(await violations()).toEqual([]);
});

test("each season has its own address, and more than five use a Season menu", async ({ page }) => {
  await page.goto(titleAddress("saltmarsh-radio"));
  await page.getByRole("tab", { name: "Season 3" }).click();
  await expect(page).toHaveURL(/#\/title\/saltmarsh-radio\/season\/3$/);
  await expect(page.getByRole("link", { name: /1.*After the Storm/ })).toBeVisible();
  await page.reload();
  await expect(page.getByRole("tab", { name: "Season 3" })).toHaveAttribute("aria-selected", "true");

  await page.goto(titleAddress("the-cartographer"));
  const seasonButton = page.getByRole("button", { name: "Season 1" });
  await seasonButton.click();
  await expect(page.getByRole("menu", { name: "Seasons" }).getByRole("menuitem")).toHaveCount(6);
  await expect(page.getByRole("menuitem", { name: "Season 1", exact: true })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(seasonButton).toBeFocused();
  await seasonButton.click();
  await page.getByRole("menuitem", { name: "Season 4" }).click();
  await expect(page).toHaveURL(/#\/title\/the-cartographer\/season\/4$/);
  await expect(page.getByRole("link", { name: /1.*Episode 1/ })).toBeVisible();
});

test("a season with no episodes says so, and a film that is gone says why", async ({ page }) => {
  await page.goto(titleAddress("empty-show"));
  await expect(page.getByText("No episodes in this season yet")).toBeVisible();
  await expect(page.getByText("Episodes appear here as soon as they’re added to the collection.")).toBeVisible();
  await page.goto(`${appAddress}#/title/not-a-title`);
  await expect(page.getByRole("heading", { level: 1, name: "This isn’t available any more." })).toBeVisible();
});

for (const address of [titleAddress("the-long-quiet"), titleAddress("saltmarsh-radio")]) {
  for (const colorScheme of ["light", "dark"] as const) {
    test(`${new URL(address).hash} has no serious accessibility finding in ${colorScheme}`, async ({ page }) => {
      await page.emulateMedia({ colorScheme });
      await page.goto(address);
      await screenReady(page);
      const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
      expect(results.violations.filter(({ impact }) => impact === "serious" || impact === "critical")).toEqual([]);
    });
  }

  for (const width of [320, 640]) {
    test(`${new URL(address).hash} never scrolls sideways at ${width} px`, async ({ page }) => {
      await page.setViewportSize({ width, height: 640 });
      await page.goto(address);
      await screenReady(page);
      const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
      expect(overflow).toBeLessThanOrEqual(0);
    });
  }
}
