import { expect, test, type Browser, type BrowserContext, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress } from "./servers.ts";

const film = `${appAddress}#/title/the-long-quiet`;
const show = `${appAddress}#/title/saltmarsh-radio`;
const longTitle = "The Extraordinarily Long Road Home from the Lighthouse at the Very End of Winter";
const longEpisode = "The Map That Was Drawn on the Back of the Last Letter Home Before the Snow Came In";
const longMeta = "11 h 59 min left, ends at 11:59 PM";

function phone(browser: Browser, browserName: string, width: number): Promise<BrowserContext> {
  return browser.newContext({ viewport: { width, height: 780 }, deviceScaleFactor: 3, hasTouch: true, isMobile: browserName === "chromium" });
}

// A phone's largest text: the browser's default size doubled, as its text size setting does.
async function doubleText(page: Page) {
  await page.evaluate(() => document.documentElement.style.setProperty("font-size", "200%"));
}

async function lengthenWords(page: Page) {
  await page.evaluate(({ title, episode, meta }) => {
    const write = (selector: string, text: string) => {
      for (const element of document.querySelectorAll(selector)) element.textContent = text;
    };
    write("h1", title);
    write(".episode__name", episode);
    write(".place__time", meta);
  }, { title: longTitle, episode: longEpisode, meta: longMeta });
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
      if (box.width === 0 || part.closest(".visually-hidden")) continue;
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
    // Only words in a box that clips them can be cut.
    for (const words of document.querySelectorAll<HTMLElement>("main *")) {
      if (getComputedStyle(words).overflowY === "visible" || !words.textContent || words.closest(".visually-hidden")) continue;
      if (words.scrollHeight > words.clientHeight + tolerance) found.push(`${words.className || words.tagName} is cut`);
    }
    return found;
  });
}

for (const width of [320, 360, 390]) {
  for (const address of [film, show]) {
    test(`on a ${width} px phone, ${new URL(address).hash} keeps every word whole and inside its row with large, long text`, async ({ browser, browserName }) => {
      const context = await phone(browser, browserName, width);
      const page = await context.newPage();
      await page.goto(address);
      await screenReady(page);
      expect(await findProblems(page)).toEqual([]);

      await doubleText(page);
      await lengthenWords(page);
      expect(await findProblems(page)).toEqual([]);
      await context.close();
    });
  }
}

test("on a phone, a film's track menu sits close under its name and keeps a 48 px touch target", async ({ browser, browserName }) => {
  const context = await phone(browser, browserName, 390);
  const page = await context.newPage();
  await page.goto(film);
  await screenReady(page);
  const menu = page.getByRole("button", { name: "Audio, Spanish 5.1" });
  await menu.scrollIntoViewIfNeeded();
  const layout = await menu.evaluate((button) => {
    const box = button.getBoundingClientRect();
    const name = button.closest(".facts__item")?.querySelector("dt")?.getBoundingClientRect();
    const across = box.left + Math.min(box.width / 2, 12);
    const centre = box.top + box.height / 2;
    // A finger anywhere in the 48 px around the words reaches the menu.
    const reached = [-23, -12, 0, 12, 23].every((offset) => document.elementFromPoint(across, centre + offset)?.closest("button") === button);
    return { gap: box.top - (name?.bottom ?? 0), reached };
  });
  expect(layout.reached).toBe(true);
  expect(layout.gap).toBeLessThanOrEqual(8);
  await context.close();
});
