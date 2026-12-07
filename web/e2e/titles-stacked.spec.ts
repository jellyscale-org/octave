import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress } from "./servers.ts";

// The stacked form: a window under 600 px wide, or taller than wide: the picture edge to edge, then the words, the
// play group, the tiles and the people. The wide stage is in titles-card.spec.ts, the compact stage in
// titles-compact.spec.ts, and the one-column page's words in titles.spec.ts.
test.use({ viewport: { width: 390, height: 844 } });

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];
// A film with a wide picture and short words, a film with only a poster and long ones, and a show with both.
const film = `${appAddress}#/title/glasshouse`;
const posterFilm = `${appAddress}#/title/paper-lanterns`;
const show = `${appAddress}#/title/saltmarsh-radio`;

async function open(page: Page, address: string) {
  await page.goto(address);
  await screenReady(page);
  await expect(page.locator(".stacked")).toBeVisible();
}

// What a viewer would see go wrong on a phone: the page scrolling sideways, or words cut off.
function findProblems(page: Page) {
  return page.evaluate(() => {
    const found: string[] = [];
    const width = document.documentElement.clientWidth;
    if (document.documentElement.scrollWidth > width) found.push("the page scrolls sideways");
    for (const part of document.querySelectorAll<HTMLElement>("main *")) {
      if (part.closest(".visually-hidden")) continue;
      if (getComputedStyle(part).overflowY === "visible" || !part.textContent) continue;
      if (part.classList.contains("card-description__text")) continue;
      if (part.scrollHeight > part.clientHeight + 1) found.push(`${part.className || part.tagName} is cut`);
    }
    return found;
  });
}

for (const size of [{ width: 390, height: 844 }, { width: 375, height: 667 }]) {
  test(`at ${size.width} by ${size.height} a film opens with its title focused and Resume on the first screen`, async ({ page }) => {
    await page.setViewportSize(size);
    await open(page, film);
    await expect(page.getByRole("heading", { level: 1, name: "Glasshouse" })).toBeVisible();
    await expect(page.getByRole("button", { name: /^Glasshouse, Resume/ })).toBeInViewport({ ratio: 1 });
  });
}

test("a film's stacked page works from the keyboard alone, in screen order", async ({ page }) => {
  await open(page, film);
  await page.getByRole("heading", { level: 1, name: "Glasshouse" }).focus();
  // The description's More comes first, as on the stage.
  await page.keyboard.press("Tab");
  await expect(page.locator(".stacked__words").getByRole("button", { name: "More", exact: true })).toBeFocused();
  for (const name of [/^Glasshouse, Resume/, "Audio English 5.1", "Subtitles Off", "Version 4K", "Start over", "Mark as watched"]) {
    await page.keyboard.press("Tab");
    await expect(page.getByRole("button", { name, exact: typeof name === "string" })).toBeFocused();
  }
  await page.keyboard.press("Tab");
  await expect(page.locator(".tiles").getByRole("button", { name: "More", exact: true })).toBeFocused();
  // The choices open their menus as everywhere, and give focus back.
  const audio = page.getByRole("button", { name: "Audio English 5.1" });
  await audio.focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("menuitemradio", { name: "English 5.1" })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(audio).toBeFocused();
});

test("a show's stacked page puts its action and choices before the seasons, and its episode rows play", async ({ page }) => {
  await open(page, show);
  await page.getByRole("heading", { level: 1, name: "Saltmarsh Radio" }).focus();
  for (const name of [/^Saltmarsh Radio, Resume episode 4/, "Audio English 5.1", "Subtitles Off"]) {
    await page.keyboard.press("Tab");
    await expect(page.getByRole("button", { name, exact: typeof name === "string" })).toBeFocused();
  }
  await page.keyboard.press("Tab");
  await expect(page.getByRole("tab", { name: "Season 1" })).toBeFocused();
  await page.getByRole("link", { name: /^4, \u2068Storm Signal\u2069/ }).click();
  await expect(page).toHaveURL(/#\/watch\/saltmarsh-radio\?season=2&episode=4$/);
});

for (const size of [{ width: 900, height: 1000 }, { width: 1440, height: 1600 }]) {
  test(`at ${size.width} by ${size.height} a taller-than-wide window is stacked too, with separate choices`, async ({ page }) => {
    await page.setViewportSize(size);
    await open(page, `${appAddress}#/title/the-long-quiet`);
    await expect(page.getByRole("button", { name: "Subtitles and audio", exact: true })).toHaveCount(0);
    await expect(page.getByRole("button", { name: "Audio Spanish 5.1" })).toBeVisible();
    await expect(page.locator(".play-group")).toBeVisible();
  });
}

test("at 1440 by 1600 the stacked form is drawn, not the wide stage", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 1600 });
  await open(page, film);
  await expect(page.locator(".title-card")).toHaveCount(0);
  await expect(page.getByRole("heading", { level: 1, name: "Glasshouse" })).toBeVisible();
});

test("a poster arriving moves nothing: the picture's place is set by the list, before anything loads", async ({ page }) => {
  let release = () => {};
  const held = new Promise<void>((resolve) => {
    release = resolve;
  });
  await page.route("**/p-paper-lanterns-*.webp", async (route) => {
    await held;
    await route.continue();
  });
  // The held poster stops the page's load event until it is released.
  await page.goto(posterFilm, { waitUntil: "domcontentloaded" });
  await expect(page.getByRole("heading", { level: 1, name: "Paper Lanterns" })).toBeVisible();
  const before = await page.evaluate(() => ({
    heading: document.querySelector("h1")?.getBoundingClientRect().top,
    resume: document.querySelector(".play-group .button")?.getBoundingClientRect().top,
    place: document.querySelector(".stacked__place")?.getBoundingClientRect().height,
  }));
  release();
  await expect.poll(() => page.locator(".stacked__place img").evaluate((image: HTMLImageElement) => image.complete && image.naturalWidth > 0)).toBe(true);
  const after = await page.evaluate(() => ({
    heading: document.querySelector("h1")?.getBoundingClientRect().top,
    resume: document.querySelector(".play-group .button")?.getBoundingClientRect().top,
    place: document.querySelector(".stacked__place")?.getBoundingClientRect().height,
  }));
  expect(after).toEqual(before);
});

for (const size of [{ width: 390, height: 844 }, { width: 375, height: 667 }]) {
  test(`at ${size.width} by ${size.height} a long description shows two lines and More, and Resume is on the first screen`, async ({ page }) => {
    await page.setViewportSize(size);
    await open(page, posterFilm);
    const resume = page.getByRole("button", { name: /^Paper Lanterns, Play/ });
    await expect(resume).toBeInViewport({ ratio: 1 });
    const words = page.locator(".stacked__words");
    const more = words.getByRole("button", { name: "More", exact: true });
    await expect(more).toHaveAttribute("aria-expanded", "false");
    await more.click();
    const less = words.getByRole("button", { name: "Less", exact: true });
    await expect(less).toHaveAttribute("aria-expanded", "true");
    await expect(less).toBeFocused();
    await less.click();
    await expect(words.getByRole("button", { name: "More", exact: true })).toBeFocused();
    await expect(resume).toBeInViewport({ ratio: 1 });
  });
}

for (const address of [film, posterFilm, show]) {
  test(`${new URL(address).hash} keeps every word whole and inside the window at 200% text`, async ({ page }) => {
    await open(page, address);
    await page.evaluate(() => document.documentElement.style.setProperty("font-size", "200%"));
    await page.evaluate(() => new Promise((resolve) => requestAnimationFrame(() => requestAnimationFrame(resolve))));
    expect(await findProblems(page)).toEqual([]);
  });
}

test("Home's lead takes the stacked form, its Resume on the first screen and reached by keyboard", async ({ page }) => {
  await page.goto(appAddress);
  await expect(page.getByRole("heading", { level: 1, name: "Home" })).toBeVisible();
  const lead = page.getByRole("region", { name: "Saltmarsh Radio" });
  await expect(lead.locator(".stacked")).toBeVisible();
  await expect(lead.getByRole("button", { name: "Resume Saltmarsh Radio" })).toBeInViewport({ ratio: 1 });
  await page.getByRole("main").focus();
  await page.keyboard.press("Tab");
  await expect(lead.getByRole("button", { name: "Resume Saltmarsh Radio" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(lead.getByRole("link", { name: "Details" })).toBeFocused();
});

test("in a taller-than-wide window Home's lead is stacked, with no scrim over a picture", async ({ page }) => {
  await page.setViewportSize({ width: 900, height: 1000 });
  await page.goto(appAddress);
  const lead = page.getByRole("region", { name: "Saltmarsh Radio" });
  await expect(lead.locator(".stacked")).toBeVisible();
  await expect(lead.locator(".title-card__scrim")).toHaveCount(0);
  await expect(lead.getByRole("button", { name: "Resume Saltmarsh Radio" })).toBeVisible();
});

for (const address of [film, show]) {
  test(`${new URL(address).hash} on the stacked form has no serious accessibility finding`, async ({ page }) => {
    await open(page, address);
    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
    expect(results.violations.filter(({ impact }) => impact === "serious" || impact === "critical")).toEqual([]);
  });
}
