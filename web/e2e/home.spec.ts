import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Locator, type Page } from "@playwright/test";
import { initialScreenReady, screenReady } from "./ready.ts";
import { appAddress } from "./servers.ts";
import { watchPolicy } from "./violations.ts";

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];

function row(page: Page, name: string) {
  return page.getByRole("region", { name });
}

function scrollOffsets(track: Locator) {
  return track.evaluate((element) => ({ page: Math.round(window.scrollY), row: Math.round(element.scrollLeft) }));
}

// What the viewer sees of one row, measured against the window's own edges.
function cardViews(track: Locator) {
  return track.evaluate((element) => {
    const windowWidth = document.documentElement.clientWidth;
    return Array.from(element.children, (card) => {
      const box = card.getBoundingClientRect();
      const caption = card.querySelector(".card__caption");
      return {
        onScreen: box.right > 1 && box.left < windowWidth - 1,
        cut: box.left < -1 || box.right > windowWidth + 1,
        cutAtEnd: box.left < windowWidth - 16 && box.right > windowWidth + 16,
        wordsShow: caption !== null && getComputedStyle(caption).opacity === "1",
      };
    });
  });
}

async function wrongCards(track: Locator) {
  const views = await cardViews(track);
  return views.filter((card) => card.onScreen && card.cut === card.wordsShow).length;
}

test("a keyboard-only journey reaches Resume, then a title's page", async ({ page }) => {
  const violations = await watchPolicy(page);
  await page.goto(appAddress, { waitUntil: "networkidle" });
  await initialScreenReady(page, "Home");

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
  await expect(page.getByRole("heading", { level: 1, name: "Saltmarsh Radio" })).toBeFocused();

  await page.goBack();
  await expect(page.getByRole("link", { name: "Details" })).toBeFocused();
  expect(await violations()).toEqual([]);
});

test("a Continue watching picture resumes and its title opens the page", async ({ page }) => {
  await page.goto(appAddress);
  await page.getByRole("link", { name: "Resume Saltmarsh Radio S2 E4, 38 min left" }).click();
  await expect(page).toHaveURL(/#\/watch\/saltmarsh-radio$/);

  await page.goBack();
  await page.getByRole("link", { name: "Saltmarsh Radio", exact: true }).click();
  await expect(page.getByRole("heading", { level: 1, name: "Saltmarsh Radio" })).toBeVisible();
});

for (const input of ["keyboard", "mouse"] as const) {
  test(`Back returns to the same card and scroll position after using the ${input}`, async ({ page }) => {
    await page.setViewportSize({ width: 800, height: 500 });
    await page.goto(appAddress);
    // Signal Fires is also on Continue watching, with the same page address.
    const recent = row(page, "Recently added");
    const track = recent.getByRole("list");
    const card = recent.getByRole("link", { name: /^Signal Fires/ });
    await card.evaluate((element) => element.scrollIntoView({ block: "center", inline: "center", behavior: "instant" }));
    await expect.poll(async () => (await scrollOffsets(track)).row).toBeGreaterThan(0);
    const before = await scrollOffsets(track);
    expect(before.page).toBeGreaterThan(0);

    if (input === "mouse") await card.click();
    if (input === "keyboard") {
      await card.focus();
      await page.keyboard.press("Enter");
    }
    await expect(page.getByRole("heading", { level: 1, name: "Signal Fires" })).toBeFocused();
    expect(await page.evaluate(() => window.scrollY)).toBe(0);

    // A reload forgets everything the page held in memory.
    await page.reload();
    await expect(page.getByRole("heading", { level: 1, name: "Signal Fires" })).toBeVisible();

    await page.goBack();
    await expect(card).toBeFocused();
    await expect.poll(() => scrollOffsets(track)).toEqual(before);

    await page.goForward();
    await expect(page.getByRole("heading", { level: 1, name: "Signal Fires" })).toBeVisible();
    await page.goBack();
    await expect(card).toBeFocused();
    await expect.poll(() => scrollOffsets(track)).toEqual(before);
  });
}

test("refreshing Home keeps the focused card and both scroll positions, also after Back and Forward", async ({ page }) => {
  await page.setViewportSize({ width: 800, height: 500 });
  await page.goto(appAddress);
  const recent = row(page, "Recently added");
  const track = recent.getByRole("list");
  await recent.getByRole("link", { name: /^Northbound/ }).focus();
  // Keys only and nothing activated: along the row to the second link to Signal Fires.
  for (let press = 0; press < 8; press += 1) await page.keyboard.press("ArrowRight");
  const card = recent.getByRole("link", { name: /^Signal Fires/ });
  await expect(card).toBeFocused();
  // Wait for the sliding row to come to rest.
  let last = -1;
  await expect.poll(async () => {
    const previous = last;
    last = (await scrollOffsets(track)).row;
    return last > 0 && last === previous;
  }).toBe(true);
  const before = await scrollOffsets(track);
  expect(before.page).toBeGreaterThan(0);

  await page.reload();
  await expect(card).toBeFocused();
  await expect.poll(() => scrollOffsets(track)).toEqual(before);

  await page.getByRole("link", { name: "Films", exact: true }).evaluate((link) => {
    if (link instanceof HTMLElement) link.click();
  });
  await expect(page.getByRole("heading", { level: 1, name: "Films" })).toBeFocused();
  await page.goBack();
  await expect.poll(() => scrollOffsets(track)).toEqual(before);
  await page.goForward();
  await expect(page.getByRole("heading", { level: 1, name: "Films" })).toBeVisible();
  await page.reload();
  await screenReady(page, "Films");
  await page.goBack();
  await expect(card).toBeFocused();
  await expect.poll(() => scrollOffsets(track)).toEqual(before);
});

test("a poster opens its title's page", async ({ page }) => {
  await page.goto(appAddress);
  await page.getByRole("link", { name: /^Northbound / }).click();
  await expect(page.getByRole("heading", { level: 1, name: "Northbound" })).toBeVisible();
});

test("the search box takes a query to the search page", async ({ page }) => {
  await page.goto(appAddress);
  await screenReady(page, "Home");
  const box = page.getByRole("combobox", { name: "Search films and shows" });
  await box.fill("low tide");
  await box.press("Enter");
  await expect(page).toHaveURL(/#\/search\?q=low(%20|\+)tide$/);
});

test("arrow keys move within a row and Down reaches the next row", async ({ page }) => {
  await page.goto(appAddress);
  await row(page, "Continue watching").getByRole("link", { name: /^Resume Saltmarsh Radio/ }).focus();

  await page.keyboard.press("ArrowRight");
  await expect(page.locator(":focus")).toHaveAccessibleName(/The Long Quiet/);
  await page.keyboard.press("End");
  await expect(page.locator(":focus")).toHaveAccessibleName(/Winter Light/);
  await expect(page.locator(":focus")).toBeInViewport({ ratio: 1 });
  await page.keyboard.press("ArrowLeft");
  await expect(page.locator(":focus")).toHaveAccessibleName(/Under the Same Roof/);

  await page.keyboard.press("ArrowDown");
  await expect(row(page, "Recently added").locator(":focus")).toHaveCount(1);
});

test("at every width the window's edge cuts a card, which shows its picture only", async ({ page }) => {
  test.slow();
  await page.goto(appAddress);
  for (let width = 320; width <= 2560; width += 64) {
    await page.setViewportSize({ width, height: 800 });
    for (const name of ["Continue watching", "Recently added"]) {
      const track = row(page, name).getByRole("list");
      const cutAtEnd = async () => (await cardViews(track)).filter((card) => card.cutAtEnd).length;
      await expect.poll(cutAtEnd, `${name} at ${width} px`).toBe(1);
      await expect.poll(() => wrongCards(track), `${name} at ${width} px`).toBe(0);
    }
  }
});

test("a scrolled row shows the words of exactly its whole cards, and keeps every name", async ({ page }) => {
  await page.setViewportSize({ width: 1024, height: 800 });
  await page.goto(appAddress);
  const continueWatching = row(page, "Continue watching");
  const track = continueWatching.getByRole("list");
  await continueWatching.getByRole("button", { name: "Scroll Continue watching forward" }).click();
  await expect(continueWatching.getByRole("button", { name: "Scroll Continue watching back" })).toBeEnabled();
  await expect.poll(() => wrongCards(track)).toBe(0);

  // Winter Light is beyond the edge: its words are unseen but still there to be read and reached.
  const snapshot = await continueWatching.ariaSnapshot();
  expect(snapshot).toContain('link "Winter Light"');
});

test("a focused card shows its words even where the window cuts it", async ({ page }) => {
  await page.setViewportSize({ width: 1024, height: 800 });
  await page.goto(appAddress);
  const track = row(page, "Continue watching").getByRole("list");
  await track.getByRole("link", { name: /^Resume Saltmarsh Radio/ }).focus();
  await track.evaluate((element) => element.scrollTo({ left: 100, behavior: "instant" }));
  await expect.poll(async () => (await cardViews(track))[0]).toMatchObject({ cut: true, wordsShow: true });
});

for (const width of [320, 640]) {
  test(`at ${width} px the page never scrolls sideways and keeps every header control`, async ({ page }) => {
    await page.setViewportSize({ width, height: 640 });
    await page.goto(appAddress);
    await screenReady(page, "Home");
    const pageOverflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
    expect(pageOverflow).toBeLessThanOrEqual(0);
    await expect(page.getByRole("link", { name: "Account" })).toBeInViewport({ ratio: 1 });
    await expect(page.getByRole("button", { name: "Search" })).toBeInViewport({ ratio: 1 });
    await expect(page.getByRole("button", { name: "Resume Saltmarsh Radio" })).toBeInViewport({ ratio: 1 });
  });
}

test("with reduced motion a row jumps instead of sliding", async ({ page }) => {
  await page.emulateMedia({ reducedMotion: "reduce" });
  await page.goto(appAddress);
  const forward = row(page, "Continue watching").getByRole("button", { name: "Scroll Continue watching forward" });
  // Read in the same task as the click: a sliding row would not have moved yet.
  const moved = await forward.evaluate((button) => {
    if (!(button instanceof HTMLButtonElement)) return 0;
    button.click();
    return button.closest("section")?.querySelector("ul")?.scrollLeft ?? 0;
  });
  expect(moved).toBeGreaterThan(200);
});

for (const colorScheme of ["light", "dark"] as const) {
  test(`Home has no serious accessibility finding in ${colorScheme}`, async ({ page }) => {
    await page.emulateMedia({ colorScheme });
    await page.goto(appAddress);
    await screenReady(page, "Home");
    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
    const serious = results.violations.filter(({ impact }) => impact === "serious" || impact === "critical");
    expect(serious).toEqual([]);
  });
}
