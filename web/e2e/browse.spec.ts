import { expect, test } from "@playwright/test";
import { appAddress } from "./servers.ts";

const films = `${appAddress}#/films`;
const shows = `${appAddress}#/shows`;

test("five keys from page load reach the first film", async ({ page }) => {
  await page.goto(films);
  await page.keyboard.press("Tab");
  await expect(page.getByRole("link", { name: "Skip to content" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("link", { name: "Skip to films" })).toBeFocused();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("grid", { name: "Films" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.locator(":focus")).toHaveAccessibleName(/^7 Days South/);
  await page.keyboard.press("Enter");
  await expect(page.getByRole("heading", { level: 1, name: "7 Days South" })).toBeVisible();
});

test("Films opens on a count, a poster grid and no buttons on the posters", async ({ page }) => {
  await page.goto(films);
  await expect(page.getByText(/^\d+ films of \d+ films$/)).toBeVisible();
  const grid = page.getByRole("grid", { name: "Films" });
  await expect(grid.getByRole("link")).toHaveCount(40);
  expect(await grid.locator("button").count()).toBe(0);
  await expect(grid.getByRole("gridcell")).toHaveCount(40);
  await expect(page.getByRole("link", { name: "Ash and Amber, 2024", exact: true })).toBeVisible();
  await expect(page.getByRole("link", { name: /^7 Days South/ })).toBeVisible();
});

test("a tick filters at once, its tag removes it, and Clear all restores the whole list", async ({ page }) => {
  await page.goto(films);
  const sidebar = page.getByRole("complementary", { name: "Filters" });
  const unwatched = sidebar.getByRole("checkbox", { name: /Not watched yet/ });
  await expect(unwatched).not.toBeChecked();
  await unwatched.click();
  await expect(unwatched).toBeChecked();
  const tag = page.getByRole("button", { name: "Not watched yet, remove" });
  await expect(tag).toBeVisible();
  await expect(page).toHaveURL(/filter=not-watched/);
  const counted = await page.getByText(/^\d+ films of 40 films$/).textContent();
  expect(counted).not.toMatch(/^40 films/);
  await tag.click();
  await expect(tag).toHaveCount(0);
  await expect(page.getByText(/^40 films of 40 films$/)).toBeVisible();
  await unwatched.click();
  await expect(unwatched).toBeChecked();
  await page.getByRole("button", { name: "Clear all" }).first().click();
  await expect(unwatched).not.toBeChecked();
});

test("several filters combine and an empty result offers a way back", async ({ page }) => {
  await page.goto(films);
  const sidebar = page.getByRole("complementary", { name: "Filters" });
  await sidebar.getByRole("checkbox", { name: /Audio in Spanish 5.1/ }).click();
  await sidebar.getByRole("checkbox", { name: /Subtitles in French/ }).click();
  await expect(page).toHaveURL(/filter=audio.*Spanish.*filter=subtitles.*French/);
  await expect(page.getByText("No films match these filters")).toBeVisible();
  await page.getByRole("button", { name: "Clear all" }).last().click();
  await expect(page.getByText(/^40 films of 40 films$/)).toBeVisible();
});

test("sorting has its own address, one Back leaves the list, and each kind keeps its sort", async ({ page }) => {
  await page.goto(appAddress);
  await page.getByRole("link", { name: "Films", exact: true }).click();
  await expect(page.getByRole("heading", { level: 1, name: "Films" })).toBeFocused();
  await page.getByRole("button", { name: "Sort" }).click();
  await expect(page.getByRole("menuitemradio", { name: "Title, A to Z" })).toHaveAttribute("aria-checked", "true");
  await page.getByRole("menuitemradio", { name: "Newest added" }).click();
  await expect(page).toHaveURL(/sort=newest/);
  await expect(page.getByRole("grid", { name: "Films" }).getByRole("link").first()).toHaveAccessibleName(/^Zero Hour/);
  await page.goBack();
  await expect(page.getByRole("heading", { level: 1, name: "Home" })).toBeVisible();
  await page.goForward();
  await expect(page).toHaveURL(/sort=newest/);
  await page.getByRole("link", { name: "Shows", exact: true }).click();
  await expect(page).toHaveURL(/#\/shows$/);
  await page.getByRole("button", { name: "Sort" }).click();
  await expect(page.getByRole("menuitemradio", { name: "Title, A to Z" })).toHaveAttribute("aria-checked", "true");
  await page.keyboard.press("Escape");
  await page.getByRole("link", { name: "Films", exact: true }).click();
  await expect(page.getByRole("button", { name: "Sort" })).toBeVisible();
  await page.getByRole("button", { name: "Sort" }).click();
  await expect(page.getByRole("menuitemradio", { name: "Newest added" })).toHaveAttribute("aria-checked", "true");
  await page.keyboard.press("Escape");
  await page.goBack();
  await expect(page.getByRole("heading", { level: 1, name: "Shows" })).toBeVisible();
  await page.goBack();
  await expect(page.getByRole("heading", { level: 1, name: "Films" })).toBeVisible();
});

test("the letter index jumps to a letter and follows the keyboard", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(films);
  const index = page.getByRole("navigation", { name: "Jump to a letter" });
  await expect(index).toBeVisible();
  await index.focus();
  await expect(page.getByRole("button", { name: "Jump to a letter #" })).toHaveAttribute("aria-current", "true");
  await page.keyboard.press("m");
  await expect(page.getByRole("button", { name: "Jump to a letter M" })).toHaveAttribute("aria-current", "true");
  await expect(index).toBeFocused();
  await index.press("Enter");
  await expect(page.locator(":focus")).toHaveAccessibleName(/^Marrow and Stone/);
  await page.getByRole("button", { name: "Sort" }).click();
  await page.getByRole("menuitemradio", { name: "Newest added" }).click();
  await expect(index).toHaveCount(0);
});

test("a narrow window keeps filtering one step away, and Back closes the sheet", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 740 });
  await page.goto(films);
  const button = page.getByRole("button", { name: "Filters" });
  await button.click();
  const sheet = page.getByRole("dialog", { name: "Filters" });
  await expect(sheet).toBeVisible();
  await expect(sheet.getByRole("button", { name: "Show 40 titles" })).toBeVisible();
  await sheet.getByRole("checkbox", { name: /Not watched yet/ }).click();
  await expect(sheet).toBeVisible();
  await expect(sheet.getByRole("button", { name: /^Show \d+ titles$/ })).toBeVisible();
  await expect(page).toHaveURL(/filter=not-watched.*sheet=filters/);
  await sheet.getByRole("button", { name: /^Show \d+ titles$/ }).click();
  await expect(sheet).toHaveCount(0);
  await expect(page).toHaveURL(/filter=not-watched/);
  await button.click();
  await expect(sheet).toBeVisible();
  await page.goBack();
  await expect(sheet).toHaveCount(0);
  await expect(button).toHaveAttribute("aria-expanded", "false");
});

test("a poster opens its page and Back restores the place and the focused card", async ({ page }) => {
  await page.setViewportSize({ width: 800, height: 500 });
  await page.goto(films);
  const grid = page.getByRole("grid", { name: "Films" });
  const card = page.getByRole("link", { name: /^The Paper Orchard/ });
  await card.evaluate((element) => element.scrollIntoView({ block: "center", behavior: "instant" }));
  const before = await page.evaluate(() => Math.round(window.scrollY));
  expect(before).toBeGreaterThan(0);
  await card.focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("heading", { level: 1, name: "The Paper Orchard" })).toBeFocused();
  await page.goBack();
  await expect(card).toBeFocused();
  await expect.poll(() => page.evaluate(() => Math.round(window.scrollY))).toBe(before);
  await expect(grid).toBeVisible();
});

test("Shows has its own grid and poster captions with seasons", async ({ page }) => {
  await page.goto(shows);
  await expect(page.getByText(/^\d+ shows of \d+ shows$/)).toBeVisible();
  await expect(page.getByRole("link", { name: /^After the Flood, 1 season, 19 min left/ })).toBeVisible();
});

test("a poster's title menu is reused and opens at the pointer", async ({ page }) => {
  await page.goto(films);
  await page.getByRole("link", { name: /^Ice Bound/ }).click({ button: "right" });
  await expect(page.getByRole("menu", { name: /Ice Bound/ })).toBeVisible();
  await expect(page.getByRole("menuitem", { name: "Details" })).toBeVisible();
  await page.keyboard.press("Escape");
  await expect(page.getByRole("menu")).toHaveCount(0);
});

test("a crowded library mounts a screenful and keeps letters, keys, Back and filtering", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(`${appAddress}?crowd=12400#/films`);
  const grid = page.getByRole("grid", { name: "Films" });
  await expect(grid.getByRole("link").first()).toBeVisible();
  expect(await grid.getByRole("link").count()).toBeLessThan(200);
  expect(Number(await grid.getAttribute("aria-rowcount"))).toBeGreaterThan(1000);

  const index = page.getByRole("navigation", { name: "Jump to a letter" });
  await index.focus();
  await page.keyboard.press("z");
  await expect(page.getByRole("button", { name: "Jump to a letter Z" })).toBeInViewport({ ratio: 1 });
  await expect(index).toBeInViewport({ ratio: 1 });
  await index.press("Enter");
  const focused = page.locator(":focus");
  await expect(focused).toHaveAccessibleName(/^X Marks the Spot|^Yarrow|^Z/);
  await expect(focused).toBeInViewport();

  await page.keyboard.press("End");
  await expect(focused).toHaveAccessibleName(/^Zero Hour/);
  await page.keyboard.press("ArrowLeft");
  const name = await focused.getAttribute("aria-label");
  const before = await page.evaluate(() => Math.round(window.scrollY));
  await page.keyboard.press("Enter");
  await expect(page.getByRole("heading", { level: 1 })).toBeFocused();
  await page.goBack();
  await expect(focused).toHaveAttribute("aria-label", name ?? "");
  // Firefox restores a scroll this deep to within a rounded pixel.
  await expect.poll(() => page.evaluate((saved) => Math.abs(Math.round(window.scrollY) - saved), before)).toBeLessThanOrEqual(1);

  // Scrolled away, the one Tab stop stays mounted and the rows on screen arrive.
  await page.evaluate(() => window.scrollTo({ top: 0, behavior: "instant" }));
  await expect(grid.getByRole("link", { name: /^7 Days South/ })).toBeInViewport();
  await expect(focused).toHaveAttribute("aria-label", name ?? "");

  await page.getByRole("checkbox", { name: /Not watched yet/ }).click();
  await expect(page.getByText(/of 12,4\d\d films$/)).toBeVisible();
  expect(await grid.getByRole("link").count()).toBeLessThan(200);
});

test("Escape closes the filter sheet with focus back on Filters", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 740 });
  await page.goto(films);
  const button = page.getByRole("button", { name: "Filters" });
  await button.focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("dialog").getByRole("button", { name: "Cancel" })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(button).toBeFocused();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("dialog").getByRole("button", { name: "Cancel" })).toBeFocused();
  await page.keyboard.press("Tab");
  await page.keyboard.press("Space");
  await expect(page).toHaveURL(/filter=not-watched/);
  await page.keyboard.press("Escape");
  await expect(page.getByRole("dialog")).toHaveCount(0);
  await expect(button).toBeFocused();
});

test("a sort menu opens on the chosen sort and keeps focus on Tab", async ({ page }) => {
  await page.goto(`${films}?sort=newest`);
  await page.getByRole("button", { name: "Sort" }).press("Enter");
  const chosen = page.getByRole("menuitemradio", { name: "Newest added" });
  await expect(chosen).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(chosen).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(page.getByRole("button", { name: "Sort" })).toBeFocused();
});
