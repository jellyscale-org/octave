import { expect, test } from "@playwright/test";
import { releaseAddress } from "./servers.ts";

test("a release build shows no invented titles", async ({ page }) => {
  await page.goto(`${releaseAddress}?crowd=50#/films`);
  await expect(page.getByText("No films here yet")).toBeVisible();
  await expect(page.getByRole("grid")).toHaveCount(0);
  await page.goto(`${releaseAddress}#/title/browse-ice-bound`);
  await expect(page.getByRole("heading", { name: "Ice Bound" })).toHaveCount(0);
});
