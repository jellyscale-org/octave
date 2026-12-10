import { expect, test, type Page } from "@playwright/test";
import { initialScreenReady, screenReady } from "./ready.ts";
import { appAddress, goesStraightToRobin } from "./servers.ts";

const films = `${appAddress}#/films`;
const shows = `${appAddress}#/shows`;

test("five keys from page load reach the first film", async ({ page }) => {
  await page.goto(films);
  await initialScreenReady(page, "Films");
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
  await expect(page.getByText(/^40 films$/)).toBeVisible();
  const grid = page.getByRole("grid", { name: "Films" });
  await expect(grid.getByRole("link")).toHaveCount(40);
  expect(await grid.locator("button").count()).toBe(0);
  await expect(grid.getByRole("gridcell")).toHaveCount(40);
  await expect(page.getByRole("link", { name: "Ash and Amber, 2024, no picture", exact: true })).toBeVisible();
  await expect(page.getByRole("link", { name: /^7 Days South/ })).toBeVisible();
});

test("a card with no picture shows the letter its title is filed under, after a leading article", async ({ page }) => {
  await page.goto(films);
  const card = page.getByRole("link", { name: "The Paper Orchard, 2021, no picture", exact: true });
  await expect(card.locator(".type-card__initial")).toHaveAttribute("data-words", "P");
  await page.getByRole("button", { name: "Jump to P" }).click();
  await expect(card).toBeInViewport();
});

test("Not watched yet filters at once and Clear all restores the list", async ({ page }) => {
  await page.goto(films);
  const filters = page.getByRole("group", { name: "Filters" });
  const clear = filters.getByRole("button", { name: "Clear all" });
  const unwatched = filters.getByRole("button", { name: "Not watched yet" });
  await expect(filters.getByRole("button", { name: "All", exact: true })).toHaveCount(0);
  await expect(clear).toHaveAttribute("aria-disabled", "true");
  await expect(unwatched).toHaveAttribute("aria-pressed", "false");
  await unwatched.click();
  await expect(unwatched).toHaveAttribute("aria-pressed", "true");
  await expect(page).toHaveURL(/filter=not-watched/);
  const counted = await page.getByText(/^\d+ of 40 films$/).textContent();
  expect(counted).not.toMatch(/^40 of/);
  await expect(page.getByRole("link", { name: /^Borrowed Time/ })).toHaveCount(0);
  await expect(clear).toHaveAttribute("aria-disabled", "false");
  await clear.click();
  await expect(clear).toHaveAttribute("aria-disabled", "true");
  await expect(clear).toBeFocused();
  await expect(unwatched).toHaveAttribute("aria-pressed", "false");
  await expect(page.getByText(/^40 films$/)).toBeVisible();
});

test("the filters in use are kept for Films on this device, apart from Shows", async ({ page }) => {
  await page.goto(films);
  const unwatched = page.getByRole("button", { name: "Not watched yet" });
  await unwatched.click();
  const counted = await page.getByText(/^\d+ of 40 films$/).textContent();
  await page.getByRole("link", { name: "Home", exact: true }).click();
  await screenReady(page, "Home");
  await page.getByRole("link", { name: "Shows", exact: true }).click();
  await expect(page.getByRole("button", { name: "Not watched yet" })).toHaveAttribute("aria-pressed", "false");
  await page.getByRole("link", { name: "Films", exact: true }).click();
  await expect(page).toHaveURL(/#\/films$/);
  await expect(unwatched).toHaveAttribute("aria-pressed", "true");
  await expect(page.getByText(counted ?? "")).toBeVisible();
  await page.reload();
  await expect(unwatched).toHaveAttribute("aria-pressed", "true");
  await page.getByRole("button", { name: "Clear all" }).click();
  await page.reload();
  await expect(unwatched).toHaveAttribute("aria-pressed", "false");
  await expect(page.getByText(/^40 films$/)).toBeVisible();
});

test("with storage blocked, filters still filter and only remembering them fails, quietly", async ({ page }) => {
  await page.addInitScript(() => {
    Storage.prototype.setItem = () => { throw new DOMException("Storage is full", "QuotaExceededError"); };
  });
  await page.goto(films);
  const unwatched = page.getByRole("button", { name: "Not watched yet" });
  await unwatched.click();
  await expect(unwatched).toHaveAttribute("aria-pressed", "true");
  await expect(page).toHaveURL(/filter=not-watched/);
  await expect(page.getByText(/^\d+ of 40 films$/)).toBeVisible();
  await expect(page.getByRole("link", { name: /^Borrowed Time/ })).toHaveCount(0);
  await expect(page.getByRole("alert")).toHaveCount(0);
  await page.getByRole("button", { name: "Clear all" }).click();
  await expect(page.getByText(/^40 films$/)).toBeVisible();
  await expect(page.getByRole("alert")).toHaveCount(0);
});

test("In progress keeps only started titles with their place", async ({ page }) => {
  await page.goto(films);
  const filters = page.getByRole("group", { name: "Filters" });
  await filters.getByRole("button", { name: "In progress" }).click();
  await expect(page).toHaveURL(/filter=in-progress/);
  await expect(page.getByText(/^7 of 40 films$/)).toBeVisible();
  const grid = page.getByRole("grid", { name: "Films" });
  await expect(grid.getByRole("link", { name: /^7 Days South, 2026, 37 min left/ })).toBeVisible();
  await expect(grid.getByText(/^\d+( h \d+)? min left$/)).toHaveCount(7);
});

test("a length filter from an old address or kept on this device is ignored", async ({ page }) => {
  await page.goto(`${films}?filter=under`);
  await expect(page.getByText(/^40 films$/)).toBeVisible();
  await expect(page.getByRole("button", { name: /^Under/ })).toHaveCount(0);
  await expect(page).toHaveURL(/#\/films\?filter=none$/);
  await page.goto(`${films}?filter=under&filter=in-progress`);
  await expect(page).toHaveURL(/#\/films\?filter=in-progress$/);
  await expect(page.getByText(/^7 of 40 films$/)).toBeVisible();

  await page.evaluate(() => localStorage.setItem("octave.web.preferences", JSON.stringify({ goStraight: "robin", withOthers: false, filmsFilters: ["under", "in-progress"], showsFilters: ["under"] })));
  await page.goto(films);
  await page.reload();
  await expect(page.getByRole("button", { name: "In progress" })).toHaveAttribute("aria-pressed", "true");
  await expect(page.getByText(/^7 of 40 films$/)).toBeVisible();
});

test("full filters, their sheet and the sample filters stay unavailable before server filtering", async ({ page }) => {
  await page.goto(`${films}?filter=audio:Spanish&filter=genre:Drama&sheet=filters`);
  await expect(page.getByText(/^40 films$/)).toBeVisible();
  await expect(page.getByRole("button", { name: "Filters", exact: true })).toHaveCount(0);
  await expect(page.getByRole("dialog")).toHaveCount(0);
  await expect(page.getByRole("checkbox")).toHaveCount(0);
  await expect(page.getByText(/Audio in|Subtitles in|Genre|4K|HDR|Sample|Save as/)).toHaveCount(0);
});

test("sorting has its own address, one Back leaves the list, and each kind keeps its sort", async ({ page }) => {
  await page.goto(appAddress);
  await screenReady(page, "Home");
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
  await screenReady(page, "Films");
  await page.getByRole("link", { name: "Shows", exact: true }).click();
  await expect(page).toHaveURL(/#\/shows$/);
  await page.getByRole("button", { name: "Sort" }).click();
  await expect(page.getByRole("menuitemradio", { name: "Title, A to Z" })).toHaveAttribute("aria-checked", "true");
  await page.keyboard.press("Escape");
  await page.getByRole("link", { name: "Films", exact: true }).click();
  await expect(page).toHaveURL(/#\/films\?sort=newest$/);
  await expect(page.getByRole("button", { name: "Sort" })).toBeVisible();
  await page.getByRole("button", { name: "Sort" }).click();
  await expect(page.getByRole("menuitemradio", { name: "Newest added" })).toHaveAttribute("aria-checked", "true");
  await page.keyboard.press("Escape");
  await page.goBack();
  await expect(page.getByRole("heading", { level: 1, name: "Shows" })).toBeVisible();
  await page.goBack();
  await expect(page.getByRole("heading", { level: 1, name: "Films" })).toBeVisible();
});

test("a failed sort save keeps the current list and explains why", async ({ page }) => {
  const errors: string[] = [];
  page.on("pageerror", (error) => errors.push(error.message));
  await page.addInitScript(() => {
    Storage.prototype.setItem = () => { throw new DOMException("Storage is full", "QuotaExceededError"); };
  });
  await page.goto(films);
  const firstTitle = page.getByRole("grid", { name: "Films" }).getByRole("link").first();
  await expect(firstTitle).toHaveAccessibleName(/^7 Days South/);
  await page.getByRole("button", { name: "Sort" }).click();
  await page.getByRole("menuitemradio", { name: "Newest added" }).click();
  await expect(page.getByRole("alert")).toHaveText("Something went wrong in Octave. Try again.");
  await expect(page).toHaveURL(/#\/films$/);
  await expect(firstTitle).toHaveAccessibleName(/^7 Days South/);
  await page.getByRole("button", { name: "Sort" }).click();
  await expect(page.getByRole("menuitemradio", { name: "Title, A to Z" })).toBeChecked();
  await page.keyboard.press("Escape");
  await page.goto(films);
  await expect(firstTitle).toHaveAccessibleName(/^7 Days South/);
  expect(errors).toEqual([]);
});

test("Films and Shows remember separate sorts after a reload without a sort in the address", async ({ page }) => {
  await page.goto(films);
  await page.getByRole("button", { name: "Sort" }).click();
  await page.getByRole("menuitemradio", { name: "Newest added" }).click();
  await page.goto(films);
  await page.getByRole("button", { name: "Sort" }).click();
  await expect(page.getByRole("menuitemradio", { name: "Newest added" })).toBeChecked();
  await page.keyboard.press("Escape");

  await page.goto(shows);
  await page.getByRole("button", { name: "Sort" }).click();
  await page.getByRole("menuitemradio", { name: "Oldest added" }).click();
  await page.goto(shows);
  await page.getByRole("button", { name: "Sort" }).click();
  await expect(page.getByRole("menuitemradio", { name: "Oldest added" })).toBeChecked();
  await page.keyboard.press("Escape");

  await page.goto(films);
  await page.getByRole("button", { name: "Sort" }).click();
  await expect(page.getByRole("menuitemradio", { name: "Newest added" })).toBeChecked();
});

test("the letter index jumps to a letter and follows the keyboard", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(films);
  const index = page.getByRole("navigation", { name: "Letters" });
  await expect(index).toBeVisible();
  await index.focus();
  await expect(page.getByRole("button", { name: "Jump to #" })).toHaveAttribute("aria-current", "true");
  await page.keyboard.press("m");
  await expect(page.getByRole("button", { name: "Jump to M" })).toHaveAttribute("aria-current", "true");
  await expect(index).toBeFocused();
  await index.press("Enter");
  await expect(page.locator(":focus")).toHaveAccessibleName(/^Marrow and Stone/);
  await expect(page.getByRole("status")).toHaveText("");
});

test("a letter chosen in another order switches to title order, says so, and keeps it", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(films);
  const sort = page.getByRole("button", { name: /^Sort/ });
  await expect(sort).toHaveText("Sort: Title, A to Z");
  await sort.click();
  await page.getByRole("menuitemradio", { name: "Newest added" }).click();
  await expect(sort).toHaveText("Sort: Newest added");
  const index = page.getByRole("navigation", { name: "Letters" });
  await expect(index).toBeVisible();
  await expect(index.locator("[aria-current]")).toHaveCount(0);

  await page.getByRole("button", { name: "Jump to M" }).click();
  await expect(sort).toHaveText("Sort: Title, A to Z");
  await expect(page.getByRole("status")).toHaveText("Sorted by title, A to Z, to jump to M.");
  await expect(page.locator(":focus")).toHaveAccessibleName(/^Marrow and Stone/);
  await expect(page.getByRole("button", { name: "Jump to M" })).toHaveAttribute("aria-current", "true");
  await expect(page).toHaveURL(/#\/films$/);
  await expect(page.getByRole("button", { name: "Not watched yet" })).toHaveAttribute("aria-pressed", "false");

  await page.reload();
  await expect(sort).toHaveText("Sort: Title, A to Z");
  await expect(page.getByRole("status")).toHaveText("");

  await sort.click();
  await page.getByRole("menuitemradio", { name: "Newest added" }).click();
  await expect(page.getByRole("grid", { name: "Films" }).getByRole("link").first()).toHaveAccessibleName(/^Zero Hour/);
});

test("after a new sort the letter index marks the top title's letter, not the one jumped to before", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(films);
  await page.getByRole("button", { name: "Jump to M" }).click();
  await expect(page.getByRole("button", { name: "Jump to M" })).toHaveAttribute("aria-current", "true");

  await page.getByRole("button", { name: /^Sort/ }).click();
  await page.getByRole("menuitemradio", { name: "Title, Z to A" }).click();
  const topName = await page.getByRole("grid", { name: "Films" }).getByRole("link").first().getAttribute("aria-label");
  const index = page.getByRole("navigation", { name: "Letters" });
  await expect(index.locator("[aria-current]")).toHaveCount(1);
  await expect(index.locator("[aria-current]")).toHaveAccessibleName(`Jump to ${topName?.charAt(0).toUpperCase()}`);
  await expect(page.getByRole("button", { name: "Jump to M" })).not.toHaveAttribute("aria-current", "true");
});

test("a letter switches the order but keeps the filters in use", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(`${films}?sort=newest&filter=in-progress`);
  await page.getByRole("navigation", { name: "Letters" }).focus();
  await page.keyboard.press("k");
  await expect(page.getByRole("status")).toHaveText("Sorted by title, A to Z, to jump to K.");
  await expect(page).toHaveURL(/#\/films\?filter=in-progress$/);
  await expect(page.getByText(/^7 of 40 films$/)).toBeVisible();
  await page.getByRole("button", { name: "Not watched yet" }).click();
  await expect(page.getByRole("status")).toHaveText("");
});

test("modified letters do not jump the letter index", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(films);
  const index = page.getByRole("navigation", { name: "Letters" });
  await index.focus();
  await page.keyboard.press("Control+m");
  await expect(page.getByRole("button", { name: "Jump to #" })).toHaveAttribute("aria-current", "true");
  await expect(index).toBeFocused();
});

test("composing letters do not jump the letter index", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(films);
  const index = page.getByRole("navigation", { name: "Letters" });
  await index.focus();
  const prevented = await index.evaluate((element) => {
    const event = new KeyboardEvent("keydown", { key: "m", isComposing: true, bubbles: true, cancelable: true });
    element.dispatchEvent(event);
    return event.defaultPrevented;
  });
  expect(prevented).toBe(false);
  await expect(page.getByRole("button", { name: "Jump to #" })).toHaveAttribute("aria-current", "true");
  await expect(index).toBeFocused();
});

test("letter index arrows follow the drawn list when titles are Z to A", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(`${films}?sort=titleDesc`);
  const index = page.getByRole("navigation", { name: "Letters" });
  await index.focus();
  await page.keyboard.press("m");
  await expect(page.getByRole("button", { name: "Jump to M" })).toHaveAttribute("aria-current", "true");
  await page.keyboard.press("ArrowDown");
  await expect(page.getByRole("button", { name: "Jump to N" })).toHaveAttribute("aria-current", "true");
  await page.keyboard.press("ArrowUp");
  await expect(page.getByRole("button", { name: "Jump to M" })).toHaveAttribute("aria-current", "true");
});

test("in a short window, Skip to letters reaches the folded index, whose arrows move by column", async ({ page }) => {
  await page.setViewportSize({ width: 1280, height: 400 });
  await page.goto(films);
  await initialScreenReady(page, "Films");
  await expect(page.getByRole("button", { name: "Jump to a letter", exact: true })).toHaveCount(0);
  await page.keyboard.press("Tab");
  await page.keyboard.press("Tab");
  await page.keyboard.press("Tab");
  await expect(page.getByRole("link", { name: "Skip to letters" })).toBeFocused();
  await page.keyboard.press("Enter");
  const index = page.getByRole("navigation", { name: "Letters" });
  await expect(index).toBeFocused();

  const current = index.locator("[aria-current]");
  await page.keyboard.press("Home");
  await expect(current).toHaveAccessibleName("Jump to #");
  await page.keyboard.press("ArrowLeft");
  await expect(current).toHaveAccessibleName("Jump to #");
  await page.keyboard.press("ArrowRight");
  await expect(current).not.toHaveAccessibleName("Jump to #");
  await page.keyboard.press("ArrowLeft");
  await expect(current).toHaveAccessibleName("Jump to #");
  await page.keyboard.press("End");
  await expect(current).toHaveAccessibleName("Jump to Z");
  await expect(index.getByRole("button", { name: "Jump to Z" })).toBeInViewport({ ratio: 1 });
  await index.press("Enter");
  await expect(page.locator(":focus")).toHaveAccessibleName(/^Zero Hour/);
});

test("on a touch screen just past the narrow layout, every letter is reachable without the index scrolling", async ({ browser, browserName }) => {
  const context = await browser.newContext({
    viewport: { width: 701, height: 800 },
    hasTouch: true,
    isMobile: browserName === "chromium",
    storageState: goesStraightToRobin,
  });
  const page = await context.newPage();
  await page.goto(films);
  await screenReady(page, "Films");
  const index = page.getByRole("navigation", { name: "Letters" });
  await expect.poll(() => index.evaluate((element) => element.scrollHeight - element.clientHeight)).toBeLessThanOrEqual(0);
  for (const letter of ["#", "A", "M", "N", "Z"]) {
    await expect(index.getByRole("button", { name: `Jump to ${letter}` })).toBeInViewport({ ratio: 1 });
  }
  await context.close();
});

test("responsive letter controls keep focus across the breakpoint", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(films);
  const index = page.getByRole("navigation", { name: "Letters" });
  await index.focus();
  await page.setViewportSize({ width: 390, height: 640 });
  await expect(page.getByRole("navigation", { name: "Letters" }).getByRole("button", { name: "Jump to #" })).toBeFocused();
  await page.setViewportSize({ width: 1440, height: 900 });
  await expect(index).toBeFocused();
  const sort = page.getByRole("button", { name: "Sort" });
  await sort.focus();
  await page.setViewportSize({ width: 390, height: 640 });
  await expect(sort).toBeFocused();
});

test("a narrow window's quick filters apply at once, and Filters counts them", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 740 });
  await page.goto(films);
  const filtersButton = page.getByRole("button", { name: /^Filters/ });
  await expect(filtersButton).toHaveText("Filters");
  const unwatched = page.getByRole("button", { name: "Not watched yet" });
  await unwatched.click();
  await expect(unwatched).toHaveAttribute("aria-pressed", "true");
  await expect(page).toHaveURL(/filter=not-watched/);
  await expect(page.getByRole("dialog")).toHaveCount(0);
  await expect(filtersButton).toHaveText("Filters (1)");
  await expect(page.getByRole("button", { name: "Clear all" })).toHaveCount(0);
});

test("a narrow window's Filters sheet applies each filter at once and clears them all", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 740 });
  await page.goto(films);
  const filtersButton = page.getByRole("button", { name: /^Filters/ });
  await filtersButton.press("Enter");
  const sheet = page.getByRole("dialog", { name: "Filters" });
  const inProgress = sheet.getByRole("checkbox", { name: "In progress" });
  await expect(sheet.getByRole("checkbox", { name: "Not watched yet" })).toBeFocused();
  await inProgress.check();
  await expect(page).toHaveURL(/filter=in-progress/);
  await expect(sheet.getByRole("button", { name: "Show 7 titles" })).toBeVisible();
  await sheet.getByRole("radio", { name: "Newest added" }).check();
  await expect(page).toHaveURL(/sort=newest/);
  await expect(sheet.getByText(/Save as|Your filters|For everyone|Sample/)).toHaveCount(0);

  await sheet.getByRole("button", { name: "Show 7 titles" }).click();
  await expect(sheet).toHaveCount(0);
  await expect(filtersButton).toBeFocused();
  await expect(filtersButton).toHaveText("Filters (1)");
  await expect(page.getByRole("button", { name: /^Sort/ })).toHaveText("Sort: Newest added");

  await filtersButton.click();
  const clear = sheet.getByRole("button", { name: "Clear all" });
  await clear.click();
  await expect(clear).toHaveAttribute("aria-disabled", "true");
  await expect(clear).toBeFocused();
  await expect(inProgress).not.toBeChecked();
  await page.keyboard.press("Escape");
  await expect(sheet).toHaveCount(0);
  await expect(filtersButton).toHaveText("Filters");
  await expect(page.getByText(/^40 films$/)).toBeVisible();
});

const stripLetters = [..."#ABCDEFGHIJKLMNOPQRSTUVWXYZ"];

// The spot of a letter on the strip, which is one control shared by 27 letters top to bottom.
async function stripSpots(page: Page) {
  const box = await page.getByRole("navigation", { name: "Letters" }).boundingBox();
  if (!box) throw new Error("no letter strip");
  expect(box.width).toBeGreaterThanOrEqual(48);
  return {
    box,
    at: (letter: string) => ({ x: box.x + box.width / 2, y: box.y + (stripLetters.indexOf(letter) + 0.5) * (box.height / stripLetters.length) }),
  };
}

for (const size of [{ width: 320, height: 640 }, { width: 360, height: 740 }]) {
  test(`on an upright ${size.width} by ${size.height} phone the letter strip draws every letter below the full-width line of controls and stays put as the page scrolls`, async ({ page }) => {
    await page.setViewportSize(size);
    await page.goto(films);
    await screenReady(page, "Films");
    const strip = page.getByRole("navigation", { name: "Letters" });
    await expect(strip.locator("li")).toHaveText(stripLetters);
    const before = await stripSpots(page);
    const line = page.locator(".browse__line-scroll");
    const lineBox = async () => {
      const box = await line.boundingBox();
      if (!box) throw new Error("no line of controls");
      return box;
    };
    const atTop = await lineBox();
    expect(atTop.x + atTop.width).toBeGreaterThanOrEqual(size.width - 1);
    expect(before.box.y).toBeGreaterThanOrEqual(atTop.y + atTop.height);

    await page.mouse.move(size.width / 2, size.height / 2);
    await page.mouse.wheel(0, 1600);
    await expect.poll(() => page.evaluate(() => window.scrollY)).toBeGreaterThan(1000);
    expect(await strip.boundingBox()).toEqual(before.box);
    await page.mouse.wheel(0, -120);
    await expect(page.getByRole("button", { name: /^Filters/ })).toBeInViewport();
    expect(await strip.boundingBox()).toEqual(before.box);
    await page.waitForFunction(() => document.getAnimations().length === 0);
    const returned = await lineBox();
    expect(before.box.y).toBeGreaterThanOrEqual(returned.y + returned.height);
  });
}

test("where 27 letters can't fit, at 200% text on a short phone, the strip skips letters but keeps both ends", async ({ page }) => {
  await page.setViewportSize({ width: 320, height: 640 });
  await page.goto(films);
  await screenReady(page, "Films");
  await page.evaluate(() => document.documentElement.style.setProperty("font-size", "200%"));
  const spots = page.getByRole("navigation", { name: "Letters" }).locator("li");
  await expect(spots.first()).toHaveText("#");
  await expect(spots.last()).toHaveText("Z");
  await expect(spots.nth(1)).not.toHaveText("A");
});

test("a tap on a narrow window's letter strip in another order switches to title order, and Back returns to the place", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 740 });
  await page.goto(`${films}?sort=newest`);
  await screenReady(page, "Films");
  await expect(page.getByRole("button", { name: "Jump to a letter", exact: true })).toHaveCount(0);
  await page.evaluate(() => window.scrollTo({ top: 600, behavior: "instant" }));
  const spots = await stripSpots(page);

  // A spot whose letter has no films chooses the next letter that has some.
  await page.mouse.click(spots.at("T").x, spots.at("T").y);
  await expect(page.getByRole("button", { name: /^Sort/ })).toHaveText("Sort: Title, A to Z");
  await expect(page.getByRole("status")).toHaveText("Sorted by title, A to Z, to jump to U.");
  await expect(page.getByRole("link", { name: /^Uphill/ })).toBeInViewport();

  await page.getByRole("button", { name: "Back to Newest added" }).click();
  await expect(page.getByRole("button", { name: /^Sort/ })).toHaveText("Sort: Newest added");
  await expect(page).toHaveURL(/sort=newest/);
  await expect(page.getByRole("status")).toHaveText("");
  await expect(page.getByRole("button", { name: "Back to Newest added" })).toHaveCount(0);
  await expect.poll(() => page.evaluate(() => window.scrollY)).toBe(600);
});

test("a finger on a narrow window's letter strip shows the letter large, moves the grid, and cancels when slid off", async ({ browser, browserName }) => {
  // Only Chromium takes touch moves from a test, through its DevTools protocol.
  test.skip(browserName !== "chromium", "touch moves need Chromium");
  const context = await browser.newContext({ viewport: { width: 390, height: 740 }, hasTouch: true, isMobile: true, storageState: goesStraightToRobin });
  const page = await context.newPage();
  await page.goto(films);
  await screenReady(page, "Films");
  const spots = await stripSpots(page);
  const touch = await context.newCDPSession(page);
  const large = page.locator(".letter-strip__bubble");
  const drag = async (path: readonly { x: number; y: number }[]) => {
    for (const [step, point] of path.entries()) {
      await touch.send("Input.dispatchTouchEvent", { type: step === 0 ? "touchStart" : "touchMove", touchPoints: [point] });
    }
  };

  await drag(["A", "E", "J", "M"].map(spots.at));
  await expect(large).toHaveText("M");
  await expect(page.getByRole("link", { name: /^Marrow and Stone/ })).toBeInViewport();
  await touch.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] });
  await expect(large).toHaveCount(0);
  await expect(page.getByRole("link", { name: /^Marrow and Stone/ })).toBeInViewport();
  await expect(page.getByRole("link", { name: /^7 Days South/ })).not.toBeInViewport();

  // Sliding off sideways before lifting puts the grid back where it was.
  const off = { x: spots.box.x - 80, y: spots.at("Z").y };
  await drag([spots.at("W"), spots.at("Z"), off]);
  await expect(large).toHaveCount(0);
  await touch.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] });
  await expect(page.getByRole("link", { name: /^Marrow and Stone/ })).toBeInViewport();
  await expect(page.getByRole("link", { name: /^Zero Hour/ })).not.toBeInViewport();
  await context.close();
});

test("a narrow window's letter strip is one Tab stop, reached by Skip to letters, whose arrows skip letters with no titles", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 740 });
  await page.goto(`${films}?sort=newest`);
  await initialScreenReady(page, "Films");
  await page.keyboard.press("Tab");
  await page.keyboard.press("Tab");
  await page.keyboard.press("Tab");
  await expect(page.getByRole("link", { name: "Skip to letters" })).toBeFocused();
  await page.keyboard.press("Enter");
  const strip = page.getByRole("navigation", { name: "Letters" });
  await expect(strip.getByRole("button", { name: "Jump to #" })).toBeFocused();
  await expect(strip.getByRole("button", { name: "Jump to T" })).toHaveCount(0);

  await page.keyboard.press("End");
  await expect(strip.getByRole("button", { name: "Jump to Z" })).toBeFocused();
  for (const letter of ["Y", "X", "W", "V", "U", "S"]) {
    await page.keyboard.press("ArrowUp");
    await expect(strip.getByRole("button", { name: `Jump to ${letter}` })).toBeFocused();
  }
  await expect(page.locator(".letter-strip__bubble")).toHaveText("S");
  await page.keyboard.press("Shift+Tab");
  await expect(page.locator(":focus")).not.toHaveAccessibleName(/^Jump to/);
  await page.keyboard.press("Tab");
  await expect(strip.getByRole("button", { name: "Jump to S" })).toBeFocused();

  // Nothing is chosen until Enter, which switches to title order and focuses the letter's first title.
  await expect(page.getByRole("button", { name: /^Sort/ })).toHaveText("Sort: Newest added");
  await page.keyboard.press("Enter");
  await expect(page.locator(":focus")).toHaveAccessibleName(/^Salt and Light/);
  await expect(page.getByRole("status")).toHaveText("Sorted by title, A to Z, to jump to S.");
});

test("a screen reader's press on a strip letter, a click with no pointer gesture, jumps and focuses the first title", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 740 });
  await page.goto(films);
  await screenReady(page, "Films");
  const letter = page.getByRole("navigation", { name: "Letters" }).getByRole("button", { name: "Jump to S" });
  await letter.dispatchEvent("click", { detail: 1 });
  await expect(page.locator(":focus")).toHaveAccessibleName(/^Salt and Light/);
});

test("a narrow window's line of controls goes as the page scrolls down and comes back on the way up", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 740 });
  await page.goto(films);
  const filtersButton = page.getByRole("button", { name: /^Filters/ });
  const uncovered = () => filtersButton.evaluate((element) => {
    const box = element.getBoundingClientRect();
    const found = document.elementFromPoint(box.left + box.width / 2, box.top + box.height / 2);
    return box.top >= 0 && Boolean(found && element.contains(found));
  });
  await page.mouse.move(150, 500);
  await page.mouse.wheel(0, 1600);
  await expect.poll(uncovered).toBe(false);
  await page.mouse.wheel(0, -120);
  await expect.poll(uncovered).toBe(true);
  expect(await page.evaluate(() => window.scrollY)).toBeGreaterThan(1000);

  // Tabbing on into the grid takes the line away again, so it never covers the focused title.
  await filtersButton.focus();
  await expect.poll(uncovered).toBe(true);
  await page.evaluate(() => {
    const cards = Array.from(document.querySelectorAll<HTMLElement>("[role=grid] a"));
    cards.find((card) => card.getBoundingClientRect().top > window.innerHeight / 2)?.focus();
  });
  await expect(page.locator("[role=grid] a:focus")).toHaveCount(1);
  await expect.poll(uncovered).toBe(false);
});

test("Home and End jump through a crowded grid without blanking the app", async ({ page }) => {
  const errors: string[] = [];
  page.on("pageerror", (error) => errors.push(error.message));
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(`${appAddress}?crowd=12400#/films`);
  const first = page.getByRole("link", { name: /^7 Days South/ });
  await first.focus();
  await page.keyboard.press("End");
  const focused = page.locator(":focus");
  await expect(focused).toHaveAccessibleName(/^Zero Hour/);
  await expect(focused).toBeInViewport();
  await page.keyboard.press("Home");
  await expect(focused).toHaveAccessibleName(/^7 Days South/);
  await expect(focused).toBeInViewport();
  await expect(page.getByRole("grid", { name: "Films" })).toBeVisible();
  expect(errors).toEqual([]);
});

test("resizing keeps a far-down title focused and revealed", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(`${appAddress}?crowd=12400#/films`);
  const first = page.getByRole("link", { name: /^7 Days South/ });
  await first.focus();
  await page.keyboard.press("End");
  const focused = page.locator(":focus");
  const focusKey = await focused.getAttribute("data-focus-key");
  for (const width of [720, 320]) {
    await page.setViewportSize({ width, height: 640 });
    await expect(focused).toHaveAttribute("data-focus-key", focusKey ?? "");
    await expect(focused).toHaveAccessibleName(/^Zero Hour/);
    await expect(focused).toBeInViewport();
  }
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
  await expect(page.getByText(/^\d+ shows$/)).toBeVisible();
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

  const index = page.getByRole("navigation", { name: "Letters" });
  await index.focus();
  await page.keyboard.press("z");
  await expect(page.getByRole("button", { name: "Jump to Z" })).toBeInViewport({ ratio: 1 });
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

  await page.getByRole("button", { name: "Not watched yet" }).click();
  await expect(page.getByText(/of 12,4\d\d films$/)).toBeVisible();
  expect(await grid.getByRole("link").count()).toBeLessThan(200);
});

test("the page's height stays put as a crowded grid draws and undraws rows on the way down and back", async ({ page }) => {
  await page.setViewportSize({ width: 800, height: 500 });
  await page.goto(`${appAddress}?crowd=12400#/films`);
  const grid = page.getByRole("grid", { name: "Films" });
  await expect(grid.getByRole("link").first()).toBeVisible();
  // Rows out of sight are stood in for by one gap, so most of the list is never drawn. Scrolling through those gaps
  // must not move the page: a drawn row and the gap standing in for it are the same height.
  expect(await grid.getByRole("link").count()).toBeLessThan(200);
  const height = () => page.evaluate(() => document.documentElement.scrollHeight);
  const deepest = await page.evaluate(() => document.documentElement.scrollHeight - window.innerHeight);
  expect(deepest).toBeGreaterThan(10_000);
  const heights: number[] = [];
  for (const part of [0, 1 / 4, 1 / 2, 3 / 4, 1, 1 / 3, 0]) {
    await page.evaluate((top) => window.scrollTo({ top, behavior: "instant" }), Math.round(deepest * part));
    await page.waitForTimeout(150);
    heights.push(await height());
  }
  expect(Math.max(...heights) - Math.min(...heights)).toBeLessThanOrEqual(1);
});

test("quick filters work from the keyboard", async ({ page }) => {
  await page.setViewportSize({ width: 720, height: 740 });
  await page.goto(films);
  const clear = page.getByRole("button", { name: "Clear all", exact: true });
  const unwatched = page.getByRole("button", { name: "Not watched yet" });
  await unwatched.focus();
  await page.keyboard.press("Space");
  await expect(unwatched).toHaveAttribute("aria-pressed", "true");
  await expect(page).toHaveURL(/filter=not-watched/);
  await clear.focus();
  await page.keyboard.press("Enter");
  await expect(clear).toHaveAttribute("aria-disabled", "true");
  await expect(clear).toBeFocused();
  await expect(page).toHaveURL(/#\/films$/);
  await expect(page.getByRole("dialog")).toHaveCount(0);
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

test("without Finish by, a film's label ends its meta line and is in its name", async ({ page }) => {
  await page.goto(`${appAddress}?crowd=1#/films`);
  const grid = page.getByRole("grid", { name: "Films" });
  await expect(grid.getByRole("link", { name: "The Understudies, 2017", exact: true })).toBeVisible();
  const cut = grid.getByRole("link", { name: "The Understudies, 2017, Director's Cut", exact: true });
  await expect(cut.locator(".poster-card__meta")).toHaveText("2017 · Director's Cut");
  await expect(cut.locator(".poster-card__meta")).toHaveAttribute("title", "Director's Cut");
  // With no year, the label stands alone.
  const workprint = grid.getByRole("link", { name: "Harbour Lights, Workprint", exact: true });
  await expect(workprint.locator(".poster-card__meta")).toHaveText("Workprint");
});

test.describe("Finish by", () => {
  test.use({ locale: "en-GB", timezoneId: "UTC" });

  test.beforeEach(async ({ page }) => {
    await page.clock.setFixedTime(new Date("2026-12-01T21:10:00Z"));
  });

  test("offers five half hours from 45 minutes away and keeps only what ends by the chosen one", async ({ page }) => {
    await page.goto(films);
    const finish = page.getByRole("button", { name: "Finish by: any time" });
    await finish.click();
    const times = page.getByRole("menuitemradio");
    await expect(times).toHaveText(["Finish by: any time", "22:00", "22:30", "23:00", "23:30", /^0?0:00$/]);
    await expect(times.first()).toBeFocused();
    await page.getByRole("menuitemradio", { name: "22:00" }).click();
    await expect(page.getByRole("button", { name: "Finish by 22:00" })).toBeFocused();
    await expect(page).toHaveURL(/finish=22%3A00|finish=22:00/);
    await expect(page.getByText(/^4 of 40 films$/)).toBeVisible();
    const grid = page.getByRole("grid", { name: "Films" });
    await expect(grid.getByRole("link", { name: /^7 Days South, 1 h 44 min, 37 min left, ends at 21:47/ })).toBeVisible();
    await expect(grid.getByText("37 min left, ends at 21:47")).toBeVisible();

    await page.getByRole("button", { name: "Finish by 22:00" }).click();
    await page.getByRole("menuitemradio", { name: "23:30" }).click();
    await expect(grid.getByRole("link", { name: /^Ash and Amber, 1 h 51 min, ends at 23:01/ })).toBeVisible();
    await expect(grid.getByText("1 h 51 min, ends at 23:01")).toBeVisible();
  });

  test("a filter that finds nothing says so, and Clear all shows everything again", async ({ page }) => {
    await page.goto(`${films}?filter=not-watched&finish=21:15`);
    await expect(page.getByText("No films match these filters")).toBeVisible();
    await expect(page.getByText(/^0 of 40 films$/)).toBeVisible();
    await page.getByRole("button", { name: "Clear all" }).last().click();
    await expect(page.getByText(/^40 films$/)).toBeVisible();
    await expect(page.getByRole("button", { name: "Finish by: any time" })).toBeVisible();
    await expect(page.getByRole("group", { name: "Filters" }).getByRole("button").first()).toBeFocused();
    await expect(page).toHaveURL(/#\/films$/);
  });

  test("in a narrow window, the controls stay when nothing matches, with no letter to jump to", async ({ page }) => {
    await page.setViewportSize({ width: 390, height: 740 });
    await page.goto(`${films}?filter=not-watched&finish=21:15`);
    await expect(page.getByText("No films match these filters")).toBeVisible();
    await expect(page.getByRole("navigation", { name: "Letters" }).getByRole("button")).toHaveCount(0);
    await expect(page.getByRole("button", { name: "Filters (2)" })).toBeVisible();
    await page.getByRole("button", { name: "Clear all" }).click();
    await expect(page.getByText(/^40 films$/)).toBeVisible();
    await expect(page.getByRole("button", { name: "Not watched yet" })).toBeFocused();
  });

  test("the address wins over the filters this device kept", async ({ page }) => {
    await page.goto(films);
    await page.getByRole("button", { name: "Not watched yet" }).click();
    await page.goto(`${films}?filter=in-progress`);
    await expect(page.getByRole("button", { name: "In progress" })).toHaveAttribute("aria-pressed", "true");
    await expect(page.getByRole("button", { name: "Not watched yet" })).toHaveAttribute("aria-pressed", "false");
    await expect(page.getByText(/^7 of 40 films$/)).toBeVisible();
  });

  test("an address naming only a time that has passed shows everything, not the kept filters", async ({ page }) => {
    await page.goto(films);
    await page.getByRole("button", { name: "Not watched yet" }).click();
    await page.goto(`${films}?finish=21:00`);
    await expect(page.getByRole("button", { name: "Finish by: any time" })).toBeVisible();
    await expect(page.getByRole("button", { name: "Not watched yet" })).toHaveAttribute("aria-pressed", "false");
    await expect(page.getByText(/^40 films$/)).toBeVisible();
  });

  test("a kept Finish by time survives a reload, and is dropped once it has passed", async ({ page }) => {
    await page.goto(films);
    await page.getByRole("button", { name: "Finish by: any time" }).click();
    await page.getByRole("menuitemradio", { name: "22:00" }).click();
    await page.goto(`${appAddress}#/shows`);
    await page.goto(films);
    await page.reload();
    await expect(page.getByRole("button", { name: "Finish by 22:00" })).toBeVisible();
    await expect(page.getByText(/^4 of 40 films$/)).toBeVisible();
    await page.clock.setFixedTime(new Date("2026-12-01T22:05:00Z"));
    await page.reload();
    await expect(page.getByRole("button", { name: "Finish by: any time" })).toBeVisible();
    await expect(page.getByText(/^40 films$/)).toBeVisible();
  });

  test("two cuts of one film are told apart by name, and each label has its own line under the time", async ({ page }) => {
    await page.setViewportSize({ width: 390, height: 844 });
    await page.goto(`${appAddress}?crowd=1#/films?finish=23:30`);
    const grid = page.getByRole("grid", { name: "Films" });
    const theatrical = grid.getByRole("link", { name: "The Understudies, 1 h 59 min, ends at 23:09", exact: true });
    const cut = grid.getByRole("link", { name: "The Understudies, 2 h 11 min, ends at 23:21, Director's Cut", exact: true });
    await expect(theatrical).toBeVisible();
    await expect(cut).toBeVisible();
    await expect(cut.locator(".poster-card__meta")).toHaveText("2 h 11 min, ends at 23:21");
    await expect(cut.locator(".card-label-line")).toHaveText("Director's Cut");

    // Every label's line lies inside its caption, so none is hidden under the time. Rows mount as they near the
    // window, so the page is scrolled through.
    const shown = new Set<string>();
    for (let step = 0; step < 60 && shown.size < 5; step += 1) {
      const lines = await grid.locator(".card-label-line").evaluateAll((elements) => elements.map((element) => {
        const caption = element.closest(".poster-card__caption")?.getBoundingClientRect();
        const box = element.getBoundingClientRect();
        const inside = caption !== undefined && box.height > 0 && box.bottom <= caption.bottom + 0.5;
        return { text: element.textContent ?? "", inside };
      }));
      for (const line of lines) {
        expect(line.inside, line.text).toBe(true);
        shown.add(line.text);
      }
      await page.mouse.wheel(0, 700);
    }
    expect([...shown].sort()).toEqual(["Director's Cut", "Director's Cut Pt 2", "Extended Cut Restored from the Original Camera Negative", "Workprint", "النسخة الممتدة"]);
  });

  test("a chosen time that has passed returns to any time", async ({ page }) => {
    await page.goto(`${films}?finish=21:00`);
    await expect(page.getByRole("button", { name: "Finish by: any time" })).toBeVisible();
    await expect(page.getByText(/^40 films$/)).toBeVisible();
    await expect(page).toHaveURL(/#\/films\?filter=none$/);
  });
});
