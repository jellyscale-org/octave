import { expect, test, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress } from "./servers.ts";

async function expectInsideWindow(page: Page) {
  const box = await page.getByRole("menu").boundingBox();
  const size = page.viewportSize();
  if (!box || !size) throw new Error("no menu or window to measure");
  expect(box.x).toBeGreaterThanOrEqual(0);
  expect(box.y).toBeGreaterThanOrEqual(0);
  expect(box.x + box.width).toBeLessThanOrEqual(size.width);
  expect(box.y + box.height).toBeLessThanOrEqual(size.height);
}

for (const size of [{ width: 1440, height: 900 }, { width: 800, height: 260 }, { width: 390, height: 740 }]) {
  test(`a card's menu stays inside a ${size.width} by ${size.height} window`, async ({ page }) => {
    await page.setViewportSize(size);
    await page.goto(appAddress);
    const card = page.getByRole("link", { name: "The Long Quiet", exact: true });
    await card.scrollIntoViewIfNeeded();
    const box = await card.boundingBox();
    if (!box) throw new Error("no card to press");
    await card.click({ button: "right", position: { x: box.width - 2, y: box.height - 2 } });
    await expectInsideWindow(page);
    await page.keyboard.press("End");
    await expect(page.getByRole("menuitem").last()).toBeInViewport({ ratio: 1 });
    await page.keyboard.press("Escape");
    await card.press("Shift+F10");
    await expectInsideWindow(page);
  });
}

test("removing on an episode row takes the show off Continue watching everywhere", async ({ page }) => {
  await page.goto(`${appAddress}#/title/saltmarsh-radio`);
  await page.getByRole("button", { name: "More, Storm Signal" }).click();
  await page.getByRole("menuitem", { name: "Remove from Continue watching" }).click();
  await expect(page.getByRole("button", { name: "More", exact: true })).toHaveCount(0);
  await page.getByRole("link", { name: "Home", exact: true }).click();
  await screenReady(page, "Home");
  await expect(page.getByRole("region", { name: "Continue watching" }).getByRole("link", { name: /Saltmarsh Radio/ })).toHaveCount(0);
});

test("a show with no season list is not offered a film's mark", async ({ page }) => {
  await page.goto(appAddress);
  await page.getByRole("link", { name: /^Moon Through Cloud/ }).click({ button: "right" });
  await expect(page.getByRole("menuitem")).toHaveText(["Details", "Open in new tab", "Play"]);
});

test("a cleared place leaves the card, its name and the show's page", async ({ page }) => {
  await page.goto(appAddress);
  await page.getByRole("link", { name: "Saltmarsh Radio", exact: true }).click({ button: "right" });
  await page.getByRole("menuitem", { name: "Clear your place" }).click();
  const dialog = page.getByRole("dialog");
  const cancel = await dialog.getByRole("button", { name: "Cancel" }).boundingBox();
  const clear = await dialog.getByRole("button", { name: "Clear your place" }).boundingBox();
  if (!cancel || !clear) throw new Error("no buttons to measure");
  expect(clear.y).toBeGreaterThanOrEqual(cancel.y + cancel.height);
  await dialog.getByRole("button", { name: "Clear your place" }).click();

  const continueWatching = page.getByRole("region", { name: "Continue watching" });
  await expect(continueWatching.getByRole("link", { name: "Play Saltmarsh Radio 3 seasons", exact: true })).toBeVisible();
  await continueWatching.getByRole("link", { name: "Saltmarsh Radio", exact: true }).click();
  await expect(page.getByRole("button", { name: /Saltmarsh Radio, Play S2 E4/ })).toBeVisible();
  await expect(page.getByText(/38 min left/)).toHaveCount(0);
});

for (const button of ["left", "right"] as const) {
  test(`a ${button} press on another card only closes the open menu`, async ({ page }) => {
    await page.setViewportSize({ width: 1440, height: 900 });
    await page.goto(appAddress);
    await page.getByRole("link", { name: /^Northbound/ }).click({ button: "right" });
    const other = page.getByRole("link", { name: /^Blue Hour/ });
    await other.click({ button, position: { x: 10, y: 10 } });
    await expect(page.getByRole("menu")).toHaveCount(0);
    await expect(page).toHaveURL(appAddress);
    // A later activation with no press of its own, as assistive technology sends it.
    await page.getByRole("link", { name: /^Northbound/ }).dispatchEvent("click");
    await expect(page.getByRole("heading", { level: 1, name: "Northbound" })).toBeVisible();
    await page.goBack();
    await other.click({ button: "right" });
    await expect(page.getByRole("menu", { name: /Blue Hour/ })).toBeVisible();
  });
}

test("card links keep the browser's own selection out of a press and hold", async ({ page }) => {
  await page.goto(appAddress);
  await expect(page.getByRole("link", { name: /^Northbound/ })).toHaveCSS("user-select", "none");
});

test("Start over has its own address, and More says it opens a menu", async ({ page }) => {
  await page.goto(`${appAddress}#/title/the-long-quiet`);
  const more = page.getByRole("button", { name: "More", exact: true });
  await expect(more).toHaveAttribute("aria-haspopup", "menu");
  await expect(more).toHaveAttribute("aria-expanded", "false");
  await more.click();
  await expect(more).toHaveAttribute("aria-expanded", "true");
  await expect(page.getByRole("menuitem", { name: "Resume" })).toHaveAttribute("href", /#\/watch\/the-long-quiet$/);
  await expect(page.getByRole("menuitem", { name: "Start over" })).toHaveAttribute("href", /\?start=beginning$/);
  await page.keyboard.press("Escape");
  await page.getByRole("button", { name: "Start over" }).click();
  await expect(page).toHaveURL(/#\/watch\/the-long-quiet\?start=beginning$/);
});

test("a show's Continue watching card marks its episode, as the show's page does", async ({ page }) => {
  await page.goto(appAddress);
  const card = page.getByRole("link", { name: "Saltmarsh Radio", exact: true });
  await card.click({ button: "right" });
  await page.getByRole("menuitem", { name: "Mark as watched" }).click();
  await card.click({ button: "right" });
  await expect(page.getByRole("menuitem", { name: "Mark as not watched" })).toBeVisible();
  await page.keyboard.press("Escape");
  await card.click();
  await expect(page.getByRole("link", { name: /Storm Signal Watched/ })).toBeVisible();
  await page.getByRole("button", { name: "More, Storm Signal" }).click();
  await page.getByRole("menuitem", { name: "Mark as not watched" }).click();
  await page.getByRole("link", { name: "Home", exact: true }).click();
  await screenReady(page, "Home");
  await card.click({ button: "right" });
  await expect(page.getByRole("menuitem", { name: "Mark as watched" })).toBeVisible();
});

test("a show's poster anywhere else is not offered its episode's mark", async ({ page }) => {
  await page.goto(appAddress);
  await page.getByRole("region", { name: "Recently added" }).getByRole("link", { name: /^Signal Fires/ }).click({ button: "right" });
  await expect(page.getByRole("menuitem", { name: "Details" })).toBeVisible();
  await expect(page.getByRole("menuitem", { name: /^Mark as/ })).toHaveCount(0);
});
