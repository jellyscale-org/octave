import { expect, test, type Page } from "@playwright/test";
import { black, png, showWide, white } from "./pictures.ts";
import { appAddress, goesStraightToRobin } from "./servers.ts";

// A wide picture's stage: its scrim no stronger than the pixels under the words need.
test.use({ viewport: { width: 1440, height: 900 } });

const film = `${appAddress}#/title/glasshouse`;
// The read limit, after which a picture that can't be read has settled for good.
const settled = 2500;

function scrimStrength(page: Page): Promise<number> {
  return page.locator(".title-card__scrim").evaluate((scrim) => Number(getComputedStyle(scrim).opacity));
}

async function openOver(page: Page, picture: Buffer) {
  await page.emulateMedia({ reducedMotion: "reduce" });
  // Leave first, so a second picture loads a fresh page rather than only changing the address's hash.
  await page.goto("about:blank");
  await page.unrouteAll();
  await showWide(page, "b-glasshouse", picture);
  await page.goto(film);
  await expect(page.getByRole("heading", { level: 1, name: "Glasshouse" })).toBeVisible();
}

test("over a black picture the scrim rests at its floor, and over a white one it is strong enough, short of the safe ceiling", async ({ page }) => {
  await openOver(page, black);
  await expect.poll(() => scrimStrength(page)).toBe(0.4);

  await openOver(page, white);
  await expect.poll(() => scrimStrength(page)).toBeLessThan(0.94);
  // Well above its floor over white: the title page's secondary text is the foundations' light gray, so it needs
  // about 0.7 here, not the safe ceiling.
  expect(await scrimStrength(page)).toBeGreaterThan(0.6);
});

test("a picture whose pixels can't be read keeps the safe scrim", async ({ page }) => {
  await page.addInitScript(() => {
    OffscreenCanvasRenderingContext2D.prototype.getImageData = () => {
      throw new DOMException("The canvas has been tainted by cross-origin data.", "SecurityError");
    };
  });
  await openOver(page, black);
  await page.waitForTimeout(settled);
  expect(await scrimStrength(page)).toBe(0.94);
});

test("with more contrast asked for, the scrim keeps the safe strength over any picture", async ({ page }) => {
  await page.emulateMedia({ contrast: "more" });
  await openOver(page, black);
  await page.waitForTimeout(settled);
  expect(await scrimStrength(page)).toBe(0.94);
});

// The scrim's strength in the frame that first draws the page at `size`: read a frame later, once it has painted.
async function strengthAfterResize(page: Page, size: { width: number; height: number }): Promise<number> {
  await page.setViewportSize(size);
  return page.evaluate(() => new Promise<number>((resolve) => {
    requestAnimationFrame(() => requestAnimationFrame(() => {
      const scrim = document.querySelector(".title-card__scrim");
      resolve(scrim ? Number(getComputedStyle(scrim).opacity) : Number.NaN);
    }));
  }));
}

test("words a resize moves onto a brighter part raise the scrim in the same frame, and it lowers only once the size holds still", async ({ page }) => {
  // White above, black below: in a tall window the words sit on the black; a shorter one lifts them into the white.
  await page.setViewportSize({ width: 2560, height: 1440 });
  await openOver(page, png(1280, 720, (_, row) => (row < 300 ? [255, 255, 255] : [0, 0, 0])));
  await expect.poll(() => scrimStrength(page)).toBe(0.4);

  const raised = await strengthAfterResize(page, { width: 2560, height: 1000 });
  expect(raised).toBeGreaterThan(0.5);

  // A dwell long enough that the frame after the resize is read well inside it.
  await page.evaluate(() => document.documentElement.style.setProperty("--sys-motion-duration-dwell", "1s"));
  expect(await strengthAfterResize(page, { width: 2560, height: 1440 })).toBe(raised);
  await expect.poll(() => scrimStrength(page)).toBe(0.4);
});

// Black, with a one-pixel white line every sixth row: detail that reading too coarsely averages away.
const fineLines = png(1920, 1080, (_, row) => (row % 6 === 0 ? [255, 255, 255] : [0, 0, 0]));

test("a picture drawn finer than its screen alone would suggest is read as finely as it is drawn", async ({ browser }) => {
  const strengthOn = async (screen: { width: number; height: number }) => {
    const context = await browser.newContext({ viewport: { width: 1440, height: 900 }, screen, storageState: goesStraightToRobin });
    const page = await context.newPage();
    await openOver(page, fineLines);
    await expect.poll(() => scrimStrength(page)).toBeLessThan(0.94);
    const found = await scrimStrength(page);
    await context.close();
    return found;
  };
  // On a screen a third the picture's size, a picture covering the whole screen would be drawn at a third of its
  // pixels; this stage draws it at three quarters, as a picture covering a 1440 by 810 screen would be.
  expect(await strengthOn({ width: 640, height: 360 })).toBe(await strengthOn({ width: 1440, height: 810 }));
});
