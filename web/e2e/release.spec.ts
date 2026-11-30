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

test("a release build shows no invented titles", async ({ page }) => {
  await page.goto(`${releaseAddress}?crowd=50#/films`);
  await expect(page.getByText("No films here yet")).toBeVisible();
  await expect(page.getByRole("grid")).toHaveCount(0);
  await page.goto(`${releaseAddress}#/title/browse-ice-bound`);
  await screenReady(page, "This isn’t available any more.");
  await expect(page.getByRole("heading", { name: "Ice Bound" })).toHaveCount(0);
});
