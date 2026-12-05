import { expect, test, type Locator, type Page } from "@playwright/test";
import { emptyBrowser, fakeServerAddress } from "./servers.ts";
import { recordRequests, seedSignIn } from "./signIn.ts";

// A release build signed in to the local fake of jellyscale, which serves a few posters from invented art: The Harbour's
// as listed, The Quiet Coast's under a link gone stale in the lists, Birch 1's, and a link to another origin for Dune 1.
test.use({ storageState: emptyBrowser });

const quietCoast = "5eb97db7-0e14-4f7e-a883-38f7173f875f";
const harbour = "0d8c3a52-7b1e-4a4c-9c2f-6f1b2a9d4e11";
const quietCoastPoster = `/api/stream/v1/pictures/${quietCoast}/q8bVb0d2mJx4Lk1nT7pZcA3sR9yE6uWf0hG2jK5oN1M`;
const harbourPoster = `/api/stream/v1/pictures/${harbour}/Vn3Kp8sQ1xD7cF0bH4mJ2wL9tR6yA5eG1uZ3iO8kN0E`;

async function open(page: Page, address: string) {
  await seedSignIn(page, page.request);
  await page.goto(`${fakeServerAddress}${address}`);
}

// The picture drawn, not only asked for.
async function expectDrawn(picture: Locator, path: string) {
  await expect(picture).toHaveAttribute("src", `${fakeServerAddress.slice(0, -1)}${path}`);
  await expect.poll(() => picture.evaluate((image: HTMLImageElement) => image.complete && image.naturalWidth > 0)).toBe(true);
}

test("Home's rows show a title's poster, sized before it loads, and a title without one keeps its letter", async ({ page }) => {
  const sent = recordRequests(page);
  await open(page, "");
  const shows = page.getByRole("region", { name: "Shows" });
  const card = shows.getByRole("link", { name: "The Harbour 2012", exact: true });
  const picture = card.locator("img");
  await card.scrollIntoViewIfNeeded();
  await expectDrawn(picture, harbourPoster);
  await expect(picture).toHaveAttribute("width", "600");
  await expect(picture).toHaveAttribute("height", "900");
  await expect(picture).toHaveAttribute("loading", "lazy");
  await expect(shows.getByRole("link", { name: "Atlas 2019, no picture", exact: true }).locator(".type-card")).toBeVisible();

  // A poster needs no sign-in: nothing of the account's key goes with it.
  const posters = sent.filter((request) => new URL(request.url).pathname.startsWith("/api/stream/v1/pictures/"));
  expect(posters.length).toBeGreaterThan(0);
  expect(posters.every((request) => request.pageKey === undefined)).toBe(true);
});

test("a poster link gone stale is replaced by the title's current one", async ({ page }) => {
  await open(page, "#/films?sort=oldest");
  const card = page.getByRole("link", { name: "The Quiet Coast, 1961", exact: true });
  await expectDrawn(card.locator("img"), quietCoastPoster);
});

test("a card drawn again after a stale link goes straight to the current one", async ({ page }) => {
  const sent = recordRequests(page);
  await open(page, "#/films?sort=oldest");
  const card = page.getByRole("link", { name: "The Quiet Coast, 1961", exact: true });
  await expectDrawn(card.locator("img"), quietCoastPoster);
  const before = sent.length;

  await page.getByRole("link", { name: "Shows", exact: true }).click();
  await page.goBack();
  await expectDrawn(card.locator("img"), quietCoastPoster);
  const after = sent.slice(before).map((request) => new URL(request.url).pathname);
  expect(after.filter((path) => path === `/api/v1/titles/${quietCoast}`)).toEqual([]);
  expect(after.filter((path) => path.startsWith(`/api/stream/v1/pictures/${quietCoast}/`) && path !== quietCoastPoster)).toEqual([]);
});

test("a server too busy to send a poster is asked again, and the slot never says there is no picture", async ({ page }) => {
  let busy = 2;
  await page.route((address) => address.pathname.startsWith("/api/stream/v1/pictures/film-1/"), (route) => {
    if (busy === 0) return route.continue();
    busy -= 1;
    return route.fulfill({ status: 429, json: { service: "jellyscale", reason: "too-busy", action: "retry" } });
  });
  await open(page, "#/films");
  const card = page.getByRole("link", { name: "Birch 1, 1951", exact: true });
  await card.scrollIntoViewIfNeeded();
  await expect(card.locator(".type-card")).toHaveCount(0);
  await expect.poll(() => busy).toBe(0);
  await expect(card.locator(".type-card")).toHaveCount(0);
  await expect.poll(() => card.locator("img").evaluate((image: HTMLImageElement) => image.complete && image.naturalWidth > 0)).toBe(true);
});

test("a poster on another origin is never asked for, and its card keeps its letter", async ({ page }) => {
  const sent = recordRequests(page);
  await open(page, "#/films");
  const card = page.getByRole("link", { name: /^Dune 1, 1953/ });
  await card.scrollIntoViewIfNeeded();
  await expect(card.locator(".type-card")).toBeVisible();
  expect(sent.filter((request) => new URL(request.url).hostname === "elsewhere.invalid")).toEqual([]);
});

test.describe("a title's page", () => {
  test.use({ viewport: { width: 1000, height: 800 } });

  test("in a narrow window shows a film's poster whole in the picture's place", async ({ page }) => {
    await open(page, `#/title/${quietCoast}`);
    await expect(page.getByRole("heading", { level: 1, name: "The Quiet Coast" })).toBeVisible();
    const slot = page.locator(".title-page__picture .picture--poster-in-wide");
    await expect(slot).toBeVisible();
    await expectDrawn(slot.locator("img"), quietCoastPoster);
    await expect(slot.locator("img")).toHaveAttribute("loading", "eager");
  });

  test("in a narrow window shows a show's poster, and a title with none its initial", async ({ page }) => {
    await open(page, `#/title/${harbour}`);
    await expect(page.getByRole("heading", { level: 1, name: "The Harbour" })).toBeVisible();
    await expectDrawn(page.locator(".title-page__picture img"), harbourPoster);

    await page.goto(`${fakeServerAddress}#/title/film-rooms`);
    await expect(page.getByRole("heading", { level: 1, name: "12 Rooms" })).toBeVisible();
    await expect(page.locator(".title-page__picture .type-card")).toBeVisible();
  });
});

test.describe("a title's card in a wide window", () => {
  test.use({ viewport: { width: 1440, height: 900 } });

  test("keeps the plain card for a title with only a poster, which is no wide picture", async ({ page }) => {
    await open(page, `#/title/${quietCoast}`);
    await expect(page.getByRole("heading", { level: 1, name: "The Quiet Coast" })).toBeVisible();
    await expect(page.locator(".title-page--card")).toBeVisible();
    await expect(page.locator(".title-page--card img")).toHaveCount(0);
  });
});
