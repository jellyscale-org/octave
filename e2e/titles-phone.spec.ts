import { expect, test, type Browser, type BrowserContext, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress, goesStraightToRobin } from "./servers.ts";

const film = `${appAddress}#/title/the-long-quiet`;
const show = `${appAddress}#/title/saltmarsh-radio`;

function phone(browser: Browser, browserName: string, width: number): Promise<BrowserContext> {
  return browser.newContext({ viewport: { width, height: 780 }, deviceScaleFactor: 3, hasTouch: true, isMobile: browserName === "chromium", storageState: goesStraightToRobin });
}

// What a viewer would see go wrong: the page scrolling sideways, a part reaching outside the window or its episode row, or words cut off.
function findProblems(page: Page) {
  return page.evaluate(() => {
    const found: string[] = [];
    const tolerance = 1;
    const width = document.documentElement.clientWidth;
    if (document.documentElement.scrollWidth > width) found.push("the page scrolls sideways");
    for (const part of document.querySelectorAll<HTMLElement>("main *")) {
      const box = part.getBoundingClientRect();
      // The picture is decoration, hidden from a reader and clipped by its box: it may bleed past the edge.
      if (box.width === 0 || part.closest(".visually-hidden") || part.closest("[aria-hidden='true']")) continue;
      if (box.left < -tolerance || box.right > width + tolerance) found.push(`${part.className || part.tagName} reaches outside the window`);
    }
    for (const row of document.querySelectorAll<HTMLElement>(".episode")) {
      const outer = row.getBoundingClientRect();
      for (const part of row.querySelectorAll<HTMLElement>("*")) {
        const box = part.getBoundingClientRect();
        if (box.width === 0 || part.closest(".visually-hidden")) continue;
        const outside = box.left < outer.left - tolerance || box.right > outer.right + tolerance || box.top < outer.top - tolerance || box.bottom > outer.bottom + tolerance;
        if (outside) found.push(`${part.className || part.tagName} reaches outside its episode row`);
      }
    }
    // Only words in a box that clips them can be cut; a stage's description is clamped to two lines by design, with More.
    for (const words of document.querySelectorAll<HTMLElement>("main *")) {
      if (getComputedStyle(words).overflowY === "visible" || !words.textContent || words.closest(".visually-hidden")) continue;
      if (words.classList.contains("card-description__text")) continue;
      if (words.scrollHeight > words.clientHeight + tolerance) found.push(`${words.className || words.tagName} is cut`);
    }
    return found;
  });
}

for (const width of [320, 360, 390]) {
  for (const address of [film, show]) {
    test(`on a ${width} px phone, ${new URL(address).hash} keeps every word whole and inside its row`, async ({ browser, browserName }) => {
      const context = await phone(browser, browserName, width);
      const page = await context.newPage();
      await page.goto(address);
      await screenReady(page);
      expect(await findProblems(page)).toEqual([]);
      await context.close();
    });
  }
}

test("on a phone, a film's choice rows keep a 48 px touch target across the play group", async ({ browser, browserName }) => {
  const context = await phone(browser, browserName, 390);
  const page = await context.newPage();
  await page.goto(film);
  await screenReady(page);
  const row = page.getByRole("button", { name: "Audio Spanish 5.1" });
  await row.scrollIntoViewIfNeeded();
  const box = await row.boundingBox();
  const group = await page.locator(".play-group").boundingBox();
  expect(box?.height).toBeGreaterThanOrEqual(48);
  expect(box?.width).toBeGreaterThan((group?.width ?? 0) - 24);
  await context.close();
});

test("on touch, season tabs are 48 px targets", async ({ browser, browserName }) => {
  const context = await phone(browser, browserName, 390);
  const page = await context.newPage();
  await page.goto(show);
  await screenReady(page);
  const heights = await page.getByRole("tab").evaluateAll((tabs) => tabs.map((tab) => tab.getBoundingClientRect().height));
  expect(heights.every((height) => height >= 48)).toBe(true);
  await context.close();
});
