import { expect, test, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress, goesStraightToRobin } from "./servers.ts";

const widths = [320, 360, 390];
const longTitle = "The Extraordinarily Long Road Home from the Lighthouse at the Very End of Winter";
const longMeta = "Season 12, episode 104, the one where everything happens";
const longTime = "11 h 59 min left, ends at 11:59 PM";

// The longest words a grid card can carry.
async function lengthenWords(page: Page) {
  await page.evaluate(({ title, meta, time }) => {
    const write = (selector: string, text: string) => {
      for (const element of document.querySelectorAll(`[role=grid] ${selector}`)) element.textContent = text;
    };
    write(".poster-card__title", title);
    write(".poster-card__meta", meta);
    write(".place__time", time);
  }, { title: longTitle, meta: longMeta, time: longTime });
}

// What a viewer would see go wrong: a card's words reaching past its card or into the row below, or cards over each other.
function findCollisions(page: Page) {
  return page.evaluate(() => {
    const found: string[] = [];
    const tolerance = 1;
    const rows = Array.from(document.querySelectorAll<HTMLElement>("[role=grid] [role=row]"));
    rows.forEach((row, rowIndex) => {
      const below = rows[rowIndex + 1]?.getBoundingClientRect().top ?? Infinity;
      const cells = Array.from(row.querySelectorAll<HTMLElement>("[role=gridcell]"));
      cells.forEach((cell, index) => {
        const card = cell.getBoundingClientRect();
        for (const part of cell.querySelectorAll<HTMLElement>("*")) {
          // What shows: the part's box, cut by any ancestor inside the card that clips its overflow.
          const box = { ...part.getBoundingClientRect().toJSON() };
          for (let parent = part.parentElement; parent && parent !== cell; parent = parent.parentElement) {
            if (getComputedStyle(parent).overflow === "visible") continue;
            const clip = parent.getBoundingClientRect();
            box.left = Math.max(box.left, clip.left);
            box.right = Math.min(box.right, clip.right);
            box.bottom = Math.min(box.bottom, clip.bottom);
          }
          if (box.right - box.left <= 0 || box.height === 0) continue;
          if (box.left < card.left - tolerance || box.right > card.right + tolerance) found.push(`row ${rowIndex} card ${index}: ${part.className || part.tagName} reaches outside its card`);
          if (box.bottom > below + tolerance) found.push(`row ${rowIndex} card ${index}: ${part.className || part.tagName} reaches into the next row`);
        }
        const next = cells[index + 1]?.getBoundingClientRect();
        if (next && next.left < card.right - tolerance) found.push(`row ${rowIndex} card ${index} overlaps the next`);
      });
    });
    return found;
  });
}

for (const width of widths) {
  test(`on a ${width} px phone, every grid card keeps long words inside it, at the default and doubled text`, async ({ browser, browserName }) => {
    const context = await browser.newContext({
      viewport: { width, height: 780 },
      hasTouch: true,
      isMobile: browserName === "chromium",
      locale: "en-GB",
      timezoneId: "UTC",
      storageState: goesStraightToRobin,
    });
    const page = await context.newPage();
    await page.clock.setFixedTime(new Date("2026-12-01T21:10:00Z"));
    // Finish by on: the longest captions, a place line with when it ends.
    await page.goto(`${appAddress}#/films?finish=00:00`);
    await screenReady(page, "Films");
    await lengthenWords(page);
    expect(await findCollisions(page)).toEqual([]);

    await page.evaluate(() => document.documentElement.style.setProperty("font-size", "200%"));
    await expect.poll(async () => {
      await lengthenWords(page);
      return findCollisions(page);
    }).toEqual([]);
    const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
    expect(overflow).toBeLessThanOrEqual(0);
    await context.close();
  });
}
