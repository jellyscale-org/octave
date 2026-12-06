import { expect, test, type Page, type Route } from "@playwright/test";
import { emptyBrowser, fakeServerAddress } from "./servers.ts";
import { recordRequests, seedSignIn } from "./signIn.ts";

// A release build signed in to the local fake of jellyscale: 354 films and 4 shows, each list in the order added.
test.use({ storageState: emptyBrowser });

function refusal(reason: string, action: string, status: number) {
  return (route: Route) => route.fulfill({ status, json: { service: "jellyscale", reason, action } });
}

function isList(kind: "films" | "shows" | "continue-watching") {
  return (address: URL) => address.pathname === `/api/v1/${kind}`;
}

async function openHome(page: Page) {
  await seedSignIn(page, page.request);
  await page.goto(fakeServerAddress);
}

function row(page: Page, name: string) {
  return page.getByRole("region", { name });
}

test("Home shows the server's newest films and shows", async ({ page }) => {
  const sent = recordRequests(page);
  await openHome(page);

  const films = row(page, "Films");
  const shows = row(page, "Shows");
  await expect(films.getByRole("link", { name: /no picture$/ })).toHaveCount(20);
  await expect(films.getByRole("link", { name: /no picture$/ }).first()).toHaveAccessibleName("North 10 1969, no picture");
  const showCards = shows.locator(".poster-card");
  await expect(showCards).toHaveCount(4);
  const newestShows = ["Under the Ice, no picture", "Night Ferry 2021, no picture", "Atlas 2019, no picture", "The Harbour 2012"];
  for (const [index, name] of newestShows.entries()) await expect(showCards.nth(index)).toHaveAccessibleName(name);
  // The server gives no count, so only a row it answered in full has one.
  await expect(films.getByText(/titles$/)).toHaveCount(0);
  await expect(shows.getByText("4 titles")).toBeVisible();

  const asked = sent.map((request) => new URL(request.url)).filter((address) => /^\/api\/v1\/(films|shows)$/.test(address.pathname));
  expect(asked).toHaveLength(2);
  expect(asked.every((address) => address.searchParams.get("sort") === "added" && address.searchParams.get("order") === "desc")).toBe(true);
});

test("a card opens its title's page, and See all opens the list newest first", async ({ page }) => {
  await openHome(page);
  const card = row(page, "Shows").getByRole("link", { name: "Atlas 2019, no picture" });
  await card.focus();
  await page.keyboard.press("Enter");
  await expect(page).toHaveURL(`${fakeServerAddress}#/title/show-atlas`);
  await expect(page.getByRole("heading", { level: 1, name: "Atlas" })).toBeFocused();

  await page.goBack();
  await row(page, "Films").getByRole("link", { name: "See all Films" }).click();
  await expect(page).toHaveURL(`${fakeServerAddress}#/films?sort=newest`);
  await expect(page.getByRole("button", { name: /^Sort: Newest added/ })).toBeVisible();
});

test("a row that fails holds its error and Try again, and the other row works", async ({ page }) => {
  let refuse = true;
  await page.route(isList("films"), (route) => (refuse ? refusal("unavailable", "retry", 503)(route) : route.continue()));
  await openHome(page);

  const films = row(page, "Films");
  await expect(films.getByRole("alert")).toBeVisible();
  await expect(row(page, "Shows").getByRole("link", { name: "Atlas 2019, no picture" })).toBeVisible();

  refuse = false;
  await films.getByRole("button", { name: "Try again" }).focus();
  await page.keyboard.press("Enter");
  const newest = films.getByRole("link", { name: "North 10 1969, no picture" });
  await expect(newest).toBeVisible();
  // Focus stays in the row as Try again goes, and the next Tab reaches its cards.
  await expect(films.getByRole("heading", { name: "Films" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(films.getByRole("link", { name: "See all Films" })).toBeFocused();
});

test("Try again on a row that fails again keeps focus on that row's heading", async ({ page }) => {
  await page.route(isList("films"), refusal("unavailable", "retry", 503));
  await openHome(page);
  const films = row(page, "Films");
  await films.getByRole("button", { name: "Try again" }).focus();
  await page.keyboard.press("Enter");
  await expect(films.getByRole("heading", { name: "Films" })).toBeFocused();
  await expect(films.getByRole("button", { name: "Try again" })).toBeVisible();
  await expect(films.getByRole("heading", { name: "Films" })).toBeFocused();
});

test("when every row fails, Home gives the reason's words with Try again, which takes focus", async ({ page }) => {
  let refuse = true;
  for (const kind of ["films", "shows", "continue-watching"] as const) {
    await page.route(isList(kind), (route) => (refuse ? refusal("failed", "retry", 500)(route) : route.continue()));
  }
  await openHome(page);

  const retry = page.getByRole("button", { name: "Try again" });
  await expect(retry).toBeFocused();
  await expect(retry).toHaveCount(1);
  await expect(page.getByRole("region")).toHaveCount(0);

  refuse = false;
  await retry.click();
  await expect(row(page, "Continue watching")).toBeVisible();
  await expect(row(page, "Films")).toBeVisible();
  await expect(row(page, "Shows")).toBeVisible();
});

test("a refusal with nothing to try again shows its words and no Try again", async ({ page }) => {
  for (const kind of ["films", "shows", "continue-watching"] as const) await page.route(isList(kind), refusal("invalid-request", "update-app", 400));
  await openHome(page);
  await expect(page.getByRole("alert")).toBeFocused();
  await expect(page.getByRole("button", { name: "Try again" })).toHaveCount(0);
});

test("a row's refusal waits for the other lists, so Home's one message is all a viewer sees", async ({ page }) => {
  let release = () => {};
  const held = new Promise<void>((resolve) => {
    release = resolve;
  });
  for (const kind of ["films", "continue-watching"] as const) await page.route(isList(kind), refusal("invalid-request", "update-app", 400));
  await page.route(isList("shows"), async (route) => {
    await held;
    await refusal("invalid-request", "update-app", 400)(route);
  });
  await openHome(page);
  await expect(page.locator("[data-placeholders]")).not.toHaveCount(0);
  await expect(page.getByRole("alert")).toHaveCount(0);
  release();
  await expect(page.getByRole("alert")).toBeFocused();
});

test("Try again on one failed row leaves the other row's error and Try again in place", async ({ page }) => {
  let release = () => {};
  const held = new Promise<void>((resolve) => {
    release = resolve;
  });
  let filmAsks = 0;
  await page.route(isList("shows"), refusal("unavailable", "retry", 503));
  await page.route(isList("films"), async (route) => {
    filmAsks += 1;
    if (filmAsks > 1) await held;
    await refusal("unavailable", "retry", 503)(route);
  });
  await openHome(page);
  const films = row(page, "Films");
  const shows = row(page, "Shows");
  await expect(films.getByRole("alert")).toHaveCount(1);
  await expect(shows.getByRole("alert")).toHaveCount(1);

  await films.getByRole("button", { name: "Try again" }).click();
  await expect(films.getByRole("alert")).toHaveCount(0);
  await expect(shows.getByRole("alert")).toHaveCount(1);
  await expect(shows.getByRole("button", { name: "Try again" })).toBeVisible();

  release();
  await expect(films.getByRole("alert")).toHaveCount(1);
  await expect(shows.getByRole("alert")).toHaveCount(1);
});

test("when Home's Try again fails again, one list answering late still gives one message", async ({ page }) => {
  let release = () => {};
  const held = new Promise<void>((resolve) => {
    release = resolve;
  });
  let showAsks = 0;
  for (const kind of ["films", "continue-watching"] as const) await page.route(isList(kind), refusal("failed", "retry", 500));
  await page.route(isList("shows"), async (route) => {
    showAsks += 1;
    if (showAsks > 1) await held;
    await refusal("failed", "retry", 500)(route);
  });
  await openHome(page);
  await page.getByRole("button", { name: "Try again" }).click();
  await expect(page.locator("[data-placeholders]")).not.toHaveCount(0);
  await expect(page.getByRole("alert")).toHaveCount(0);

  release();
  await expect(page.getByRole("button", { name: "Try again" })).toBeFocused();
  await expect(page.getByRole("alert")).toHaveCount(1);
});

test("an empty library says so, and a kind with nothing in it has no row", async ({ page }) => {
  await page.route(isList("continue-watching"), (route) => route.fulfill({ json: { entries: [], next: null } }));
  await page.route(isList("films"), (route) => route.fulfill({ json: { films: [], next: null } }));
  await openHome(page);
  await expect(row(page, "Shows")).toBeVisible();
  await expect(row(page, "Films")).toHaveCount(0);

  await page.route(isList("shows"), (route) => route.fulfill({ json: { shows: [], next: null } }));
  await page.reload();
  await expect(page.getByRole("heading", { name: "No films or shows here yet" })).toBeVisible();
  await expect(page.getByRole("heading", { name: "Nothing to continue yet" })).toBeVisible();
  await expect(page.getByRole("region")).toHaveCount(0);
});

test("while the lists load, the rows' placeholders show, then the titles take their place", async ({ page }) => {
  let release = () => {};
  const held = new Promise<void>((resolve) => {
    release = resolve;
  });
  await page.route(isList("films"), async (route) => {
    await held;
    await route.continue();
  });
  await openHome(page);
  await expect(page.locator("[data-placeholders]")).toHaveCount(1);
  release();
  await expect(page.locator("[data-placeholders]")).toHaveCount(0);
  await expect(row(page, "Films").getByRole("link", { name: "North 10 1969, no picture" })).toBeVisible();
});
