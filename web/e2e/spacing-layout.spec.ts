import { expect, test, type APIRequestContext, type BrowserContext, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress, emptyBrowser, fakeServerAddress, goesStraightToRobin } from "./servers.ts";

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
    // Rows that scroll sideways may run past the edge by design; what they hold is reached by scrolling them. A box
    // that only clips is no such row: what it cuts at the window's edge can't be reached.
    const scrolls = (style: CSSStyleDeclaration) => style.overflowX === "auto" || style.overflowX === "scroll";
    const scrollsSideways = (element: Element) => {
      for (let parent = element.parentElement; parent; parent = parent.parentElement) {
        if (scrolls(getComputedStyle(parent))) return true;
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

// One leading edge: the header's wordmark, each page's first words, Films' first poster, and the wordmark on
// Who's watching? and Approve all start the same distance from the window's left edge.
const edgeWindows = [
  { name: "a phone", width: 390, height: 844, text: "100%" },
  { name: "a tablet", width: 768, height: 1024, text: "100%" },
  { name: "a laptop", width: 1440, height: 900, text: "100%" },
  { name: "a wide screen", width: 2560, height: 1440, text: "100%" },
  { name: "1440 by 900 at 200% zoom", width: 720, height: 450, text: "100%" },
  { name: "1440 by 900 with 200% text", width: 1440, height: 900, text: "200%" },
];

const pagesWithHeader = [
  { name: "Home", path: "#/" },
  { name: "Films", path: "#/films" },
  { name: "Shows", path: "#/shows" },
  { name: "a film", path: "#/title/the-long-quiet" },
  { name: "a show", path: "#/title/saltmarsh-radio" },
  { name: "Settings", path: "#/settings" },
];

// A page may still draw, or draw again at a new text size, as it is measured: a part between drawings has no box yet.
async function leftOf(page: Page, selector: string) {
  const box = await page.locator(selector).first().boundingBox({ timeout: 1000 });
  return box?.x;
}

async function edgeOf(page: Page) {
  let edge = 0;
  await expect.poll(async () => {
    edge = (await leftOf(page, ".header__brand")) ?? 0;
    return edge;
  }).toBeGreaterThan(0);
  return edge;
}

async function expectOnEdge(page: Page, selector: string, edge: number, message: string) {
  await expect.poll(() => leftOf(page, selector), { message }).toBeCloseTo(edge, 0);
}

async function opened(context: BrowserContext, address: string, text: string) {
  const page = await context.newPage();
  await page.goto(address);
  await screenReady(page);
  await page.evaluate((size) => document.documentElement.style.setProperty("font-size", size), text);
  return page;
}

// The device-approval page, at its fallback for a server that can't prove who approves: it needs no sign-in.
async function approvalPage(context: BrowserContext, request: APIRequestContext, text: string) {
  const answer = await (await request.post(`${fakeServerAddress}fake/tv?name=Shield%20TV`)).json();
  await context.addCookies([{ name: "fake-identity", value: "no-prove-for", url: fakeServerAddress }]);
  return opened(context, `${fakeServerAddress}tv#code=${answer.code}`, text);
}

const firstWords = "#content :is(h1, h2):not(.visually-hidden)";

for (const size of edgeWindows) {
  test(`on ${size.name}, the header, every page, Who's watching? and Approve share one left edge`, async ({ browser, request }) => {
    const viewport = { width: size.width, height: size.height };
    const signedIn = await browser.newContext({ viewport, storageState: goesStraightToRobin });
    const edge = await edgeOf(await opened(signedIn, appAddress, size.text));

    for (const screen of pagesWithHeader) {
      const page = await opened(signedIn, `${appAddress}${screen.path}`, size.text);
      await expectOnEdge(page, ".header__brand", edge, `${screen.name}: the header`);
      await expectOnEdge(page, firstWords, edge, `${screen.name}: the first words`);
      if (screen.path.endsWith("films") || screen.path.endsWith("shows")) {
        await expectOnEdge(page, ".browse__item", edge, `${screen.name}: the first poster`);
      }
    }
    await signedIn.close();

    const signedOut = await browser.newContext({ viewport, storageState: emptyBrowser });
    await expectOnEdge(await opened(signedOut, appAddress, size.text), ".who__brand", edge, "Who's watching?");
    await expectOnEdge(await approvalPage(signedOut, request, size.text), ".who__brand", edge, "Approve");
    await signedOut.close();
  });
}
