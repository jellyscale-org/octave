import { expect, test, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress, emptyBrowser, goesStraightToRobin } from "./servers.ts";

// A phone, and a laptop at 200% zoom: a 1440 by 900 window takes the tablet's spacing, a 1280 by 800 window the phone's.
const windows = [
  { name: "a phone", width: 390, height: 844 },
  { name: "1440 by 900 at 200% zoom", width: 720, height: 450 },
  { name: "1280 by 800 at 200% zoom", width: 640, height: 400 },
];

const screens = [
  { name: "Home", path: "#/", storageState: goesStraightToRobin },
  { name: "Films", path: "#/films", storageState: goesStraightToRobin },
  { name: "a film", path: "#/title/the-long-quiet", storageState: goesStraightToRobin },
  { name: "a show", path: "#/title/saltmarsh-radio", storageState: goesStraightToRobin },
  { name: "Settings", path: "#/settings", storageState: goesStraightToRobin },
  { name: "Who's watching?", path: "#/", storageState: emptyBrowser },
];

// What a viewer would see go wrong: the page scrolling sideways, words or a control reaching past the window's edge, or words cut off.
function findProblems(page: Page) {
  return page.evaluate(() => {
    const found: string[] = [];
    const tolerance = 1;
    const width = document.documentElement.clientWidth;
    if (document.documentElement.scrollWidth > width) found.push("the page scrolls sideways");
    // Rows that scroll sideways may run past the edge by design; what they hold is reached by scrolling them.
    const scrollsSideways = (element: Element) => {
      for (let parent = element.parentElement; parent; parent = parent.parentElement) {
        if (getComputedStyle(parent).overflowX !== "visible") return true;
      }
      return false;
    };
    const named = (element: Element) => (element as HTMLElement).className || element.tagName;
    for (const part of document.querySelectorAll("a, button, input, h1, h2, p")) {
      const box = part.getBoundingClientRect();
      if (box.width === 0 || part.closest(".visually-hidden") || scrollsSideways(part)) continue;
      if (box.left < -tolerance || box.right > width + tolerance) found.push(`${named(part)} reaches past the window's edge`);
    }
    // Only words in a box that clips them can be cut.
    for (const words of document.querySelectorAll<HTMLElement>("h1, h2, p, button, a")) {
      if (getComputedStyle(words).overflowY === "visible" || !words.textContent || words.closest(".visually-hidden")) continue;
      if (words.scrollHeight > words.clientHeight + tolerance) found.push(`${named(words)} is cut`);
    }
    return found;
  });
}

for (const size of windows) {
  for (const screen of screens) {
    test(`on ${size.name}, ${screen.name} keeps every word and control inside the window`, async ({ browser }) => {
      const context = await browser.newContext({ viewport: { width: size.width, height: size.height }, storageState: screen.storageState });
      const page = await context.newPage();
      await page.goto(`${appAddress}${screen.path}`);
      await screenReady(page);

      expect(await findProblems(page)).toEqual([]);
      await context.close();
    });
  }
}
