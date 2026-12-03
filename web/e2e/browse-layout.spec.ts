import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress } from "./servers.ts";
import { watchPolicy } from "./violations.ts";

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];
const films = `${appAddress}#/films`;
const sizes = [
  { width: 1440, height: 900 },
  { width: 720, height: 450 },
  { width: 390, height: 740 },
  { width: 320, height: 640 },
];

// Back on screen from top to bottom, below the header rather than behind it; its row scrolls sideways itself.
async function expectBackInView(locator: ReturnType<Page["getByRole"]>) {
  await expect.poll(() => locator.evaluate((element) => {
    const box = element.getBoundingClientRect();
    const header = document.querySelector("header")?.getBoundingClientRect();
    return box.top >= Math.max(0, header?.bottom ?? 0) - 1 && box.bottom <= window.innerHeight + 1;
  })).toBe(true);
}

async function insideWindow(page: Page, locator: ReturnType<Page["getByRole"]>) {
  const box = await locator.boundingBox();
  const size = page.viewportSize();
  if (!box || !size) throw new Error("nothing to measure");
  expect(box.x).toBeGreaterThanOrEqual(-1);
  expect(box.y).toBeGreaterThanOrEqual(-1);
  expect(box.x + box.width).toBeLessThanOrEqual(size.width + 1);
  expect(box.y + box.height).toBeLessThanOrEqual(size.height + 1);
}

for (const size of sizes) {
  test(`menus stay inside a ${size.width} by ${size.height} window`, async ({ page }) => {
    await page.setViewportSize(size);
    await page.goto(films);

    const sort = page.getByRole("button", { name: "Sort" });
    await sort.click();
    await insideWindow(page, page.getByRole("menu", { name: "Sort" }));
    await page.keyboard.press("Escape");

    const card = page.getByRole("link", { name: /^Ice Bound/ });
    await card.scrollIntoViewIfNeeded();
    await card.click({ button: "right" });
    await insideWindow(page, page.getByRole("menu", { name: /Ice Bound/ }));
    await page.keyboard.press("Escape");

    if (size.width > 700) {
      // A short window keeps the index, folded, with every letter inside the window and no Jump to a letter.
      await expect(page.getByRole("button", { name: "Jump to a letter", exact: true })).toHaveCount(0);
      const index = page.getByRole("navigation", { name: "Letters" });
      await index.focus();
      await page.keyboard.press("End");
      await insideWindow(page, index);
      await expect(page.getByRole("button", { name: "Jump to Z" })).toBeInViewport({ ratio: 1 });
    } else {
      // Deep in the list the line of controls has gone; a viewer scrolls up to bring it back, then presses.
      const jump = page.getByRole("button", { name: "Jump to a letter", exact: true });
      await page.mouse.move(size.width / 2, size.height / 2);
      await page.mouse.wheel(0, -200);
      await expectBackInView(jump);
      await jump.click();
      const sheet = page.getByRole("dialog", { name: "Jump to a letter" });
      await insideWindow(page, sheet);
      await expect(sheet.getByRole("button", { name: "Jump to Z" })).toBeInViewport({ ratio: 1 });
      await page.keyboard.press("Escape");

      await page.getByRole("button", { name: /^Filters/ }).click();
      await insideWindow(page, page.getByRole("dialog", { name: "Filters" }));
      await expect(page.getByRole("button", { name: "Show 40 titles" })).toBeInViewport({ ratio: 1 });
      await page.keyboard.press("Escape");
    }

  });
}

// The narrow line scrolls sideways, so each control is checked once the keyboard has reached it.
for (const width of [320, 390, 720]) {
  for (const textSize of ["100%", "200%"]) {
    test(`at ${width} px and ${textSize} text the page never scrolls sideways and the keyboard reaches every control`, async ({ page }) => {
      await page.setViewportSize({ width, height: 640 });
      await page.goto(films);
      await screenReady(page, "Films");
      await page.evaluate((size) => document.documentElement.style.setProperty("font-size", size), textSize);
      const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
      expect(overflow).toBeLessThanOrEqual(0);
      const names = [/^Sort/, "Not watched yet", "In progress", "Finish by: any time", "Search"];
      if (width <= 700) names.unshift(/^Filters/, "Jump to a letter");
      for (const name of names) {
        const control = page.getByRole("button", { name, exact: typeof name === "string" });
        await control.focus();
        await expect(control).toBeInViewport({ ratio: 1 });
      }
      await expect(page.getByRole("button", { name: "Account: Robin" })).toBeInViewport({ ratio: 1 });
      if (width > 700) {
        const index = page.getByRole("navigation", { name: "Letters" });
        await index.focus();
        await page.keyboard.press("End");
        await expect(page.getByRole("button", { name: "Jump to Z" })).toBeInViewport({ ratio: 1 });
      }
    });
  }
}

test("a poster's menu opens on the keyboard and closes on Tab", async ({ page }) => {
  await page.setViewportSize({ width: 320, height: 640 });
  await page.goto(films);
  const card = page.getByRole("link", { name: /^Ash and Amber/ });
  await card.focus();
  await card.press("Shift+F10");
  await expect(page.getByRole("menu")).toBeVisible();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("menu")).toHaveCount(0);
  await expect(card).toBeFocused();
});

for (const route of ["films", "shows"]) {
  test(`${route} has no serious accessibility finding`, async ({ page }) => {
    await page.goto(`${appAddress}#/${route}`);
    await screenReady(page);
    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
    const serious = results.violations.filter(({ impact }) => impact === "serious" || impact === "critical");
    expect(serious).toEqual([]);
  });
}

test("the policy holds on Films and no request leaves the app", async ({ page }) => {
  const violations = await watchPolicy(page);
  await page.goto(films, { waitUntil: "networkidle" });
  expect(await violations()).toEqual([]);
});
