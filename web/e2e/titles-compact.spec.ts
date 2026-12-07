import AxeBuilder from "@axe-core/playwright";
import { expect, test } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress, emptyBrowser, fakeServerAddress } from "./servers.ts";
import { seedSignIn } from "./signIn.ts";

// A film's or show's page on the compact stage: a window at least 600 px wide, at most the wide stage's breakpoint,
// and at least as wide as tall. The narrow layout is in titles.spec.ts; the wide stage in titles-card.spec.ts.
test.use({ viewport: { width: 900, height: 700 } });

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];
const film = `${appAddress}#/title/glasshouse`;
const show = `${appAddress}#/title/saltmarsh-radio`;
const harbour = "0d8c3a52-7b1e-4a4c-9c2f-6f1b2a9d4e11";
const quietCoast = "5eb97db7-0e14-4f7e-a883-38f7173f875f";

test("a film's compact stage puts every choice behind one named button, which the keyboard opens, chooses from and returns to", async ({ page }) => {
  await page.goto(film);
  const button = page.getByRole("button", { name: "Subtitles and audio", exact: true });
  await expect(button).toBeVisible();
  // The wide stage's separate choice buttons are gone at this size.
  await expect(page.getByRole("button", { name: "Audio English 5.1" })).toHaveCount(0);
  await expect(page.getByRole("button", { name: "Version 4K" })).toHaveCount(0);

  await page.getByRole("heading", { level: 1 }).focus();
  await page.keyboard.press("Tab");
  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: /^Glasshouse, Resume/ })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(button).toBeFocused();

  await page.keyboard.press("Enter");
  await expect(page.getByRole("menu", { name: "Subtitles and audio" })).toBeVisible();
  await expect(page.getByRole("group", { name: "Audio" })).toBeVisible();
  await expect(page.getByRole("group", { name: "Subtitles" })).toBeVisible();
  await expect(page.getByRole("group", { name: "Version" })).toBeVisible();
  const english = page.getByRole("menuitemradio", { name: "English 5.1" });
  await expect(english).toHaveAttribute("aria-checked", "true");
  await expect(english).toBeFocused();

  // Four rows down to French, chosen in one press, and the button has focus back.
  for (let step = 0; step < 4; step += 1) await page.keyboard.press("ArrowDown");
  await expect(page.getByRole("menuitemradio", { name: "French" })).toBeFocused();
  await page.keyboard.press("Enter");
  await expect(button).toBeFocused();

  // The choice kept: reopening lands on the first choice in use, and French is still checked.
  await page.keyboard.press("Enter");
  await expect(page.getByRole("menuitemradio", { name: "French" })).toHaveAttribute("aria-checked", "true");
  await expect(english).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(button).toBeFocused();
});

test("a show's compact stage keeps its choice button through a change of season", async ({ page }) => {
  await page.goto(show);
  const button = page.getByRole("button", { name: "Subtitles and audio", exact: true });
  await expect(button).toBeVisible();
  await expect(page.getByRole("button", { name: "Audio English 5.1" })).toHaveCount(0);

  await page.getByRole("button", { name: "Season 2, 3 seasons" }).click();
  await page.getByRole("menuitemradio", { name: /^Season 3/ }).click();
  await expect(button).toBeVisible();
  await button.click();
  await expect(page.getByRole("group", { name: "Audio" })).toBeVisible();
  await expect(page.getByRole("group", { name: "Subtitles" })).toBeVisible();
  await expect(page.getByRole("group", { name: "Version" })).toHaveCount(0);
});

test.describe("on a server's show", () => {
  test.use({ storageState: emptyBrowser });

  test("the stage waits while the episode's tracks answer, then Subtitles and audio opens them", async ({ page }) => {
    let release = () => {};
    const held = new Promise<void>((resolve) => {
      release = resolve;
    });
    // Only the episodes' own details wait; the show answers at once.
    await page.route((address) => address.pathname.startsWith("/api/v1/titles/") && !address.pathname.endsWith(harbour), async (route) => {
      await held;
      await route.continue();
    });
    await seedSignIn(page, page.request);
    await page.goto(`${fakeServerAddress}#/title/${harbour}`);
    await expect(page.getByRole("heading", { level: 1, name: "The Harbour" })).toBeVisible();
    await expect(page.getByRole("button", { name: "Subtitles and audio" })).toHaveCount(0);

    release();
    const button = page.getByRole("button", { name: "Subtitles and audio", exact: true });
    await expect(button).toBeVisible();
    await button.click();
    await expect(page.getByRole("group", { name: "Audio" })).toBeVisible();
    await expect(page.getByRole("group", { name: "Subtitles" })).toBeVisible();
    await expect(page.getByRole("group", { name: "Version" })).toHaveCount(0);
  });
});

test.describe("at 600 by 600, the narrowest compact stage", () => {
  test.use({ storageState: emptyBrowser, viewport: { width: 600, height: 600 } });

  test("a poster-only film keeps its action and its choice button reachable, with no serious accessibility finding", async ({ page }) => {
    await seedSignIn(page, page.request);
    await page.goto(`${fakeServerAddress}#/title/${quietCoast}`);
    const heading = page.getByRole("heading", { level: 1, name: "The Quiet Coast" });
    await expect(heading).toBeVisible();
    const play = page.getByRole("button", { name: /^The Quiet Coast, Play/ });
    const choices = page.getByRole("button", { name: "Subtitles and audio", exact: true });

    await heading.focus();
    await page.keyboard.press("Tab");
    await expect(play).toBeFocused();
    await page.keyboard.press("Tab");
    await expect(choices).toBeFocused();
    await page.keyboard.press("Enter");
    await expect(page.getByRole("group", { name: "Subtitles" })).toBeVisible();
    await page.keyboard.press("Escape");
    await expect(choices).toBeFocused();

    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
    expect(results.violations.filter(({ impact }) => impact === "serious" || impact === "critical")).toEqual([]);
  });
});

test("at 200% zoom the compact stage keeps its button and never scrolls sideways", async ({ page }) => {
  // A 1440 by 900 window at 200% zoom is 720 by 450 CSS pixels.
  await page.setViewportSize({ width: 720, height: 450 });
  await page.goto(film);
  const button = page.getByRole("button", { name: "Subtitles and audio", exact: true });
  await expect(button).toBeVisible();
  await button.click();
  await expect(page.getByRole("menu", { name: "Subtitles and audio" })).toBeVisible();
  expect(await page.evaluate(() => document.documentElement.scrollWidth > document.documentElement.clientWidth)).toBe(false);
});

test("a classic scrollbar's width never draws the compact stage before the wide one", async ({ page }) => {
  await page.setViewportSize({ width: 1015, height: 900 });
  // A classic scrollbar: the script's clientWidth leaves it out while the media queries count it, as real ones do.
  await page.addInitScript(() => {
    const drawn: string[] = [];
    (window as unknown as { drawnForms: string[] }).drawnForms = drawn;
    const observer = new MutationObserver((records) => {
      for (const record of records) {
        for (const node of record.addedNodes) {
          if (!(node instanceof Element)) continue;
          for (const card of [node, ...node.querySelectorAll(".title-card, .stacked")]) {
            if (card.classList.contains("stacked")) drawn.push("stacked");
            else if (card.classList.contains("title-card--compact")) drawn.push("compact");
            else if (card.classList.contains("title-card")) drawn.push("wide");
          }
        }
      }
    });
    observer.observe(document, { childList: true, subtree: true });
    const descriptor = Object.getOwnPropertyDescriptor(Element.prototype, "clientWidth");
    Object.defineProperty(Element.prototype, "clientWidth", {
      get() {
        if (this === document.documentElement) return 1000;
        return descriptor?.get?.call(this);
      },
      configurable: true,
    });
  });
  await page.goto(film);
  await expect(page.getByRole("button", { name: "Audio English 5.1" })).toBeVisible();
  const drawn = await page.evaluate(() => [...new Set((window as unknown as { drawnForms: string[] }).drawnForms)]);
  expect(drawn).toEqual(["wide"]);
});

for (const address of [film, show]) {
  test(`${new URL(address).hash} on the compact stage has no serious accessibility finding`, async ({ page }) => {
    await page.goto(address);
    await screenReady(page);
    await expect(page.getByRole("button", { name: "Subtitles and audio", exact: true })).toBeVisible();
    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
    expect(results.violations.filter(({ impact }) => impact === "serious" || impact === "critical")).toEqual([]);
  });
}
