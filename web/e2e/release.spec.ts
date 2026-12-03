import { expect, test } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { releaseAddress } from "./servers.ts";

test("skip links focus an empty release library", async ({ page }) => {
  for (const kind of ["films", "shows"]) {
    const heading = kind === "films" ? "Films" : "Shows";
    await page.goto(`${releaseAddress}#/${kind}`);
    await screenReady(page, heading);
    const skip = page.getByRole("link", { name: `Skip to ${kind}` });
    await skip.focus();
    await page.keyboard.press("Enter");
    await expect(page.locator("#browse-grid")).toBeFocused();
  }
});

test("a release build's Home has nothing invented: no lead, rows or pictures", async ({ page }) => {
  await page.goto(releaseAddress);
  await screenReady(page, "Home");
  await expect(page.getByRole("heading", { name: "Nothing to continue yet" })).toBeVisible();
  await expect(page.getByRole("button", { name: /^Resume/ })).toHaveCount(0);
  await expect(page.getByRole("region")).toHaveCount(0);
  await expect(page.locator("img")).toHaveCount(0);
});

test("a release build shows no invented titles", async ({ page }) => {
  await page.goto(`${releaseAddress}?crowd=50#/films`);
  await expect(page.getByText("No films here yet")).toBeVisible();
  await expect(page.getByRole("grid")).toHaveCount(0);
  await page.goto(`${releaseAddress}#/title/browse-ice-bound`);
  await screenReady(page, "This isn’t available any more.");
  await expect(page.getByRole("heading", { name: "Ice Bound" })).toHaveCount(0);
});

test("a release build invents nobody: no question, no names, and the account button opens Settings", async ({ page }) => {
  await page.goto(`${releaseAddress}#/who`);
  await screenReady(page, "Home");
  await expect(page.getByRole("heading", { name: "Who’s watching?" })).toHaveCount(0);
  await expect(page.getByRole("button", { name: /^Account:/ })).toHaveCount(0);
  await expect(page.getByText(/Robin|Sam|Watching with others/)).toHaveCount(0);
  await page.getByRole("link", { name: "Account", exact: true }).click();
  await screenReady(page, "Settings");
  await expect(page.getByRole("navigation", { name: "Settings" }).getByRole("link", { name: "Account" })).toHaveCount(0);
});

test("with nobody signed in, Back after a reload returns to the page", async ({ page }) => {
  await page.goto(`${releaseAddress}#/films`);
  await screenReady(page, "Films");
  await page.getByRole("link", { name: "Shows", exact: true }).click();
  await screenReady(page, "Shows");
  await page.reload();
  await screenReady(page, "Shows");
  await page.goBack();
  await screenReady(page, "Films");
});
