import { expect, test } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { emptyBrowser, fakeServerAddress } from "./servers.ts";
import { seedSignIn } from "./signIn.ts";

// A release build signed in through the local fake server, which serves its own lists of titles.
test.use({ storageState: emptyBrowser });

test.beforeEach(async ({ page, request }) => {
  await seedSignIn(page, request);
});

test("skip links focus a release library", async ({ page }) => {
  for (const kind of ["films", "shows"]) {
    const heading = kind === "films" ? "Films" : "Shows";
    await page.goto(`${fakeServerAddress}#/${kind}`);
    await screenReady(page, heading);
    const skip = page.getByRole("link", { name: `Skip to ${kind}` });
    await skip.focus();
    await page.keyboard.press("Enter");
    await expect(page.locator("#browse-grid")).toBeFocused();
  }
});

test("a release build's Home has nothing invented: only the server's rows, with no lead and only the server's posters", async ({ page }) => {
  await page.goto(fakeServerAddress);
  await screenReady(page, "Home");
  await expect(page.getByRole("region", { name: "Shows" })).toBeVisible();
  await expect(page.getByRole("region")).toHaveCount(2);
  await expect(page.getByRole("region", { name: "Films" })).toBeVisible();
  await expect(page.getByRole("button", { name: /^Resume/ })).toHaveCount(0);
  await expect(page.getByText("Nothing to continue yet")).toHaveCount(0);
  // The one picture is The Harbour's poster, from the server.
  await expect(page.locator("img")).toHaveCount(1);
  await expect(page.locator("img")).toHaveAttribute("src", /\/api\/stream\/v1\/pictures\//);
});

test("a release build shows no invented titles", async ({ page }) => {
  await page.goto(`${fakeServerAddress}?crowd=50#/films`);
  await expect(page.getByRole("link", { name: "12 Rooms, 2004, no picture", exact: true })).toBeVisible();
  await expect(page.getByRole("link", { name: /Crowded Film|Ash and Amber|7 Days South/ })).toHaveCount(0);
  await page.goto(`${fakeServerAddress}#/title/browse-ice-bound`);
  await screenReady(page, "This isn’t available any more.");
  await expect(page.getByRole("heading", { name: "Ice Bound" })).toHaveCount(0);
});

test("a release build invents nobody: only the one sign-in, unnamed, with an account menu", async ({ page }) => {
  await page.goto(`${fakeServerAddress}?people=3#/`);
  await screenReady(page, "Home");
  await expect(page.getByText(/Robin|Sam|Viewer/)).toHaveCount(0);
  await page.getByRole("button", { name: "Account", exact: true }).click();
  await expect(page.getByRole("menuitem", { name: "Settings" })).toBeVisible();
  await expect(page.getByRole("menuitem", { name: "Sign out" })).toBeVisible();
});
