import { expect, test, type Page } from "@playwright/test";
import { appAddress } from "./servers.ts";

async function tokenValue(page: Page, property: string) {
  return page.evaluate((name) => getComputedStyle(document.documentElement).getPropertyValue(name).trim(), property);
}

async function tokenPixels(page: Page, property: string) {
  return Number.parseFloat(await tokenValue(page, property));
}

async function columnCount(page: Page, selector: string) {
  return page.locator(selector).evaluate((element) => getComputedStyle(element).gridTemplateColumns.split(" ").length);
}

test("header and page insets follow their breakpoint tokens", async ({ page }) => {
  await page.goto(appAddress);
  const headerCompact = await tokenPixels(page, "--ref-breakpoint-width-header-compact-max");
  const compactPadding = await tokenValue(page, "--sys-space-m");
  const regularPadding = await tokenValue(page, "--sys-space-gutter");
  const pageRoomy = await tokenPixels(page, "--ref-breakpoint-width-page-roomy-min");
  const roomyPadding = await tokenValue(page, "--sys-space-inset-x");

  await page.setViewportSize({ width: headerCompact, height: 900 });
  await expect(page.locator(".header")).toHaveCSS("padding-left", compactPadding);
  await page.setViewportSize({ width: headerCompact + 1, height: 900 });
  await expect(page.locator(".header")).toHaveCSS("padding-left", regularPadding);

  await page.setViewportSize({ width: pageRoomy - 1, height: 900 });
  expect(await page.locator(".main").evaluate((element) => getComputedStyle(element).getPropertyValue("--page-padding").trim())).toBe(regularPadding);
  await page.setViewportSize({ width: pageRoomy, height: 900 });
  expect(await page.locator(".main").evaluate((element) => getComputedStyle(element).getPropertyValue("--page-padding").trim())).toBe(roomyPadding);
});

test("browse columns follow their width and height breakpoint tokens", async ({ page }) => {
  await page.goto(`${appAddress}#/films`);
  const compactWidth = await tokenPixels(page, "--ref-breakpoint-width-browse-compact-max");
  const compactHeight = await tokenPixels(page, "--ref-breakpoint-height-browse-compact-max");
  const verticalHeight = await tokenPixels(page, "--ref-breakpoint-height-short");

  await page.setViewportSize({ width: compactWidth, height: verticalHeight });
  expect(await columnCount(page, ".browse__body")).toBe(1);
  await page.setViewportSize({ width: compactWidth + 1, height: verticalHeight });
  expect(await columnCount(page, ".browse__body")).toBe(2);
  await page.setViewportSize({ width: compactWidth + 1, height: compactHeight });
  expect(await columnCount(page, ".browse__body")).toBe(1);
  await page.setViewportSize({ width: compactWidth + 1, height: verticalHeight });
  expect(await columnCount(page, ".browse__body")).toBe(2);
});

test("Home layout and short-window spacing follow their breakpoint tokens", async ({ page }) => {
  await page.goto(appAddress);
  const narrowWidth = await tokenPixels(page, "--ref-breakpoint-width-content-narrow-max");
  const shortHeight = await tokenPixels(page, "--ref-breakpoint-height-short");
  const defaultGap = await tokenValue(page, "--sys-space-xl");
  const narrowGap = await tokenValue(page, "--sys-space-l");
  const compactGap = await tokenValue(page, "--sys-space-s");

  await page.setViewportSize({ width: narrowWidth, height: 900 });
  expect(await columnCount(page, ".featured")).toBe(1);
  await page.setViewportSize({ width: narrowWidth + 1, height: 900 });
  expect(await columnCount(page, ".featured")).toBe(2);

  await page.setViewportSize({ width: narrowWidth, height: shortHeight });
  await expect(page.locator(".featured")).toHaveCSS("row-gap", compactGap);
  await page.setViewportSize({ width: narrowWidth + 1, height: shortHeight });
  await expect(page.locator(".featured")).toHaveCSS("row-gap", defaultGap);
  await page.setViewportSize({ width: narrowWidth, height: shortHeight + 1 });
  await expect(page.locator(".featured")).toHaveCSS("row-gap", narrowGap);
});

test("a title menu follows the narrow-window breakpoint token", async ({ page }) => {
  await page.goto(`${appAddress}#/title/the-long-quiet`);
  const narrowWidth = await tokenPixels(page, "--ref-breakpoint-width-content-narrow-max");
  await page.setViewportSize({ width: narrowWidth, height: 900 });
  await page.getByRole("button", { name: "More", exact: true }).click();
  await expect(page.getByRole("menu")).toHaveCSS("max-width", "none");
  await page.setViewportSize({ width: narrowWidth + 1, height: 900 });
  await expect(page.getByRole("menu")).not.toHaveCSS("max-width", "none");
});

test("title details and tracks follow their breakpoint tokens", async ({ page }) => {
  await page.goto(`${appAddress}#/title/the-long-quiet`);
  const stackedWidth = await tokenPixels(page, "--ref-breakpoint-width-title-stacked-max");
  const narrowWidth = await tokenPixels(page, "--ref-breakpoint-width-content-narrow-max");

  await page.setViewportSize({ width: stackedWidth, height: 900 });
  expect(await columnCount(page, ".detail")).toBe(1);
  await page.setViewportSize({ width: stackedWidth + 1, height: 900 });
  expect(await columnCount(page, ".detail")).toBe(2);

  await page.setViewportSize({ width: narrowWidth, height: 900 });
  expect(await columnCount(page, ".tracks")).toBe(1);
  await page.setViewportSize({ width: narrowWidth + 1, height: 900 });
  expect(await columnCount(page, ".tracks")).toBe(2);
});
