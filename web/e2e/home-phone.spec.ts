import { expect, test, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress, goesStraightToRobin } from "./servers.ts";

const widths = [320, 360, 375, 412, 430];
const longTitle = "The Extraordinarily Long Road Home from the Lighthouse at the Very End of Winter";
const longMeta = "Season 12, episode 104, the one where everything happens";
const longTime = "11 h 59 min left, ends at 11:59 PM";

// A phone's largest text: the browser's default size doubled, as its text size setting does.
async function doubleText(page: Page) {
  await page.evaluate(() => document.documentElement.style.setProperty("font-size", "200%"));
}

// The longest words a card can carry, in every row.
async function lengthenWords(page: Page, words: { title: string; meta: string; time: string }) {
  await page.evaluate(({ title, meta, time }) => {
    const write = (selector: string, text: string) => {
      for (const element of document.querySelectorAll(`[data-title-row] ${selector}`)) element.textContent = text;
    };
    write(".poster-card__title, .wide-card__title > span", title);
    write(".poster-card__meta, .wide-card__meta", meta);
    write(".place__time", time);
  }, words);
}

// What a viewer would see go wrong: a card's parts reaching past its card, cards over each other, or a type card's words under the play mark.
function findCollisions(page: Page) {
  return page.evaluate(() => {
    const found: string[] = [];
    const tolerance = 1;
    for (const track of document.querySelectorAll<HTMLElement>("[data-title-row] ul")) {
      const items = Array.from(track.children);
      items.forEach((item, index) => {
        const card = item.getBoundingClientRect();
        for (const part of item.querySelectorAll<HTMLElement>("*")) {
          // What shows: the part's box, cut by any ancestor inside the card that clips its overflow.
          const box = { ...part.getBoundingClientRect().toJSON() };
          for (let parent = part.parentElement; parent && parent !== item; parent = parent.parentElement) {
            if (getComputedStyle(parent).overflowX === "visible") continue;
            const clip = parent.getBoundingClientRect();
            box.left = Math.max(box.left, clip.left);
            box.right = Math.min(box.right, clip.right);
          }
          if (box.right - box.left <= 0 || box.height === 0) continue;
          if (box.left < card.left - tolerance || box.right > card.right + tolerance) {
            found.push(`${track.dataset.scrollKey} card ${index}: ${part.className || part.tagName} reaches outside its card`);
          }
        }
        const next = items[index + 1]?.getBoundingClientRect();
        if (next && next.left < card.right - tolerance) found.push(`${track.dataset.scrollKey} card ${index} overlaps the next`);

        const words = item.querySelector(".type-card__title");
        const mark = item.querySelector(".wide-card__play");
        if (!words || !mark || getComputedStyle(words).display === "none") return;
        const wordsBox = words.getBoundingClientRect();
        const markBox = mark.getBoundingClientRect();
        const apart = wordsBox.right <= markBox.left || markBox.right <= wordsBox.left || wordsBox.bottom <= markBox.top || markBox.bottom <= wordsBox.top;
        if (!apart) found.push(`${track.dataset.scrollKey} card ${index}: the type card's title is under the play mark`);
      });
    }
    return found;
  });
}

for (const width of widths) {
  for (const scale of [2, 3]) {
    test(`on a ${width} px phone at ${scale}x, every card keeps its words inside it with large, long text`, async ({ browser, browserName }) => {
      const context = await browser.newContext({
        viewport: { width, height: 780 },
        deviceScaleFactor: scale,
        hasTouch: true,
        isMobile: browserName === "chromium",
        storageState: goesStraightToRobin,
      });
      const page = await context.newPage();
      await page.goto(appAddress);
      await screenReady(page, "Home");
      expect(await findCollisions(page)).toEqual([]);

      await doubleText(page);
      expect(await findCollisions(page)).toEqual([]);

      await lengthenWords(page, { title: longTitle, meta: longMeta, time: longTime });
      expect(await findCollisions(page)).toEqual([]);
      // At large text nothing is cut: every caption shows all its words.
      const cut = await page.evaluate(() => Array.from(document.querySelectorAll<HTMLElement>(".poster-card__title, .wide-card__title-words, .poster-card__meta, .wide-card__meta"))
        .filter((element) => element.scrollHeight > element.clientHeight + 1)
        .map((element) => element.className));
      expect(cut).toEqual([]);
      await context.close();
    });
  }
}

test("on a phone, a Continue watching title sits close above its details and keeps a 48 px touch target", async ({ browser, browserName }) => {
  const context = await browser.newContext({ viewport: { width: 360, height: 780 }, deviceScaleFactor: 3, hasTouch: true, isMobile: browserName === "chromium", storageState: goesStraightToRobin });
  const page = await context.newPage();
  await page.goto(appAddress);
  await screenReady(page, "Home");
  const title = page.getByRole("region", { name: "Continue watching" }).getByRole("link", { name: "The Long Quiet", exact: true });
  await title.scrollIntoViewIfNeeded();
  const layout = await title.evaluate((link) => {
    const words = link.firstElementChild?.getBoundingClientRect() ?? link.getBoundingClientRect();
    const details = link.parentElement?.querySelector(".wide-card__meta")?.getBoundingClientRect();
    const across = words.left + Math.min(words.width / 2, 12);
    const center = words.top + words.height / 2;
    // A finger anywhere in the 48 px around the words reaches the link.
    const reached = [-23, -12, 0, 12, 23].every((offset) => document.elementFromPoint(across, center + offset)?.closest("a") === link);
    return { gap: (details?.top ?? 0) - words.bottom, reached };
  });
  expect(layout.reached).toBe(true);
  expect(layout.gap).toBeLessThanOrEqual(8);
  await context.close();
});
