import { expect, test } from "@playwright/test";
import { appAddress } from "./servers.ts";

const settings = `${appAddress}#/settings/keyboard`;
const storageKey = "octave.web.preferences";
const searchName = "Search films and shows";

test("local playback choices save at once and survive a reload", async ({ page }) => {
  await page.goto(`${appAddress}#/settings/playback`);
  const autoplay = page.getByRole("switch", { name: "Play the next episode by itself" });
  await expect(autoplay).toBeChecked();
  await autoplay.click();
  await expect(autoplay).not.toBeChecked();
  await page.getByLabel("Skip back and forward by").selectOption("30");
  await page.reload();
  await expect(autoplay).not.toBeChecked();
  await expect(page.getByLabel("Skip back and forward by")).toHaveValue("30");
});

test("single-key shortcuts persist and control both search and letter keys", async ({ page }) => {
  await page.goto(appAddress);
  await page.keyboard.press("/");
  await expect(page.getByRole("combobox", { name: searchName })).toBeFocused();

  await page.goto(settings);
  const singleKeys = page.getByRole("switch", { name: "Single-key shortcuts" });
  await singleKeys.click();
  await expect(singleKeys).not.toBeChecked();
  await page.reload();
  await expect(singleKeys).not.toBeChecked();
  await singleKeys.focus();
  await page.keyboard.press("/");
  await expect(singleKeys).toBeFocused();

  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto(`${appAddress}#/films`);
  const letters = page.getByRole("navigation", { name: "Jump to a letter" });
  await letters.focus();
  await page.keyboard.press("m");
  await expect(page.getByRole("button", { name: "Jump to a letter #" })).toHaveAttribute("aria-current", "true");

  await page.goto(settings);
  await singleKeys.click();
  await page.keyboard.press("/");
  await expect(page.getByRole("combobox", { name: searchName })).toBeFocused();
});

test("the search shortcut leaves typing, IME and modified keys alone", async ({ page }) => {
  await page.goto(appAddress);
  const field = page.getByRole("combobox", { name: searchName });
  await field.focus();
  await page.keyboard.press("/");
  await expect(field).toHaveValue("/");
  await field.fill("");
  await page.getByRole("heading", { level: 1, name: "Home" }).focus();

  for (const init of [
    { ctrlKey: true },
    { metaKey: true },
    { altKey: true },
    { isComposing: true },
  ]) {
    const prevented = await page.evaluate((eventInit) => {
      const event = new KeyboardEvent("keydown", { key: "/", bubbles: true, cancelable: true, ...eventInit });
      document.activeElement?.dispatchEvent(event);
      return event.defaultPrevented;
    }, init);
    expect(prevented).toBe(false);
    await expect(page.getByRole("heading", { level: 1, name: "Home" })).toBeFocused();
  }

  await page.keyboard.press("/");
  await expect(field).toBeFocused();
});

test("invalid and hostile stored values are ignored and unknown fields are never kept", async ({ page }) => {
  const errors: string[] = [];
  page.on("pageerror", (error) => errors.push(error.message));
  await page.goto(settings);
  const hostile = JSON.stringify({
    singleKeys: "false",
    autoplay: 0,
    skipStep: "10",
    filmsSort: "newest\"><img src=x onerror=alert(1)>",
    showsSort: "__proto__",
    token: "never-read-this",
    query: "never-store-this",
    title: "never-store-this-either",
  });
  for (const value of ["{", "null", "[]", hostile]) {
    await page.evaluate(({ key, stored }) => localStorage.setItem(key, stored), { key: storageKey, stored: value });
    await page.goto(settings);
    await page.reload();
    await expect(page.getByRole("switch", { name: "Single-key shortcuts" })).toBeChecked();
    await page.goto(`${appAddress}#/settings/playback`);
    await expect(page.getByRole("switch", { name: "Play the next episode by itself" })).toBeChecked();
    await expect(page.getByLabel("Skip back and forward by")).toHaveValue("10");
    await page.goto(`${appAddress}#/films`);
    await page.getByRole("button", { name: "Sort" }).click();
    await expect(page.getByRole("menuitemradio", { name: "Title, A to Z" })).toBeChecked();
    await page.keyboard.press("Escape");
  }

  await page.goto(settings);
  await page.getByRole("switch", { name: "Single-key shortcuts" }).click();
  const stored = await page.evaluate((key) => JSON.parse(localStorage.getItem(key) ?? "null") as unknown, storageKey);
  expect(stored).toEqual({
    singleKeys: false,
    autoplay: true,
    skipStep: 10,
    filmsSort: "titleAsc",
    showsSort: "titleAsc",
  });
  expect(errors).toEqual([]);
  await expect(page.locator("img[src='x']")).toHaveCount(0);
});

test("unavailable storage does not prevent a choice for the open app", async ({ page }) => {
  const errors: string[] = [];
  page.on("pageerror", (error) => errors.push(error.message));
  await page.addInitScript(() => {
    Object.defineProperty(window, "localStorage", {
      configurable: true,
      get() { throw new DOMException("Storage is blocked", "SecurityError"); },
    });
  });
  await page.goto(settings);
  const singleKeys = page.getByRole("switch", { name: "Single-key shortcuts" });
  await singleKeys.click();
  await expect(singleKeys).not.toBeChecked();
  await page.getByRole("link", { name: "Playback", exact: true }).click();
  await page.getByLabel("Skip back and forward by").selectOption("30");
  await expect(page.getByLabel("Skip back and forward by")).toHaveValue("30");
  expect(errors).toEqual([]);
});

test("full storage does not prevent a choice for the open app", async ({ page }) => {
  const errors: string[] = [];
  page.on("pageerror", (error) => errors.push(error.message));
  await page.addInitScript(() => {
    Storage.prototype.setItem = () => { throw new DOMException("Storage is full", "QuotaExceededError"); };
  });
  await page.goto(settings);
  const singleKeys = page.getByRole("switch", { name: "Single-key shortcuts" });
  await singleKeys.click();
  await expect(singleKeys).not.toBeChecked();
  await singleKeys.focus();
  await page.keyboard.press("/");
  await expect(singleKeys).toBeFocused();
  expect(errors).toEqual([]);
});

test("Every shortcut hides character-key hints when they are off", async ({ page }) => {
  await page.goto(settings);
  await page.evaluate(() => document.body.dispatchEvent(new KeyboardEvent("keydown", { key: "?", bubbles: true, cancelable: true })));
  await expect(page.getByRole("definition").filter({ hasText: searchName })).toBeVisible();
  await page.getByRole("switch", { name: "Single-key shortcuts" }).click();
  await expect(page.getByRole("definition").filter({ hasText: searchName })).toHaveCount(0);
  await expect(page.getByText("Play or pause", { exact: true })).toBeVisible();
});
