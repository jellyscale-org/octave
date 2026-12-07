import { expect, test, type Locator, type Page, type Response, type Route } from "@playwright/test";
import { emptyBrowser, fakeServerAddress } from "./servers.ts";
import { recordRequests, seedSignIn } from "./signIn.ts";

// A release build signed in to the local fake of jellyscale. Resting the pointer or focus on a title's card, a
// touch on it, and Home's lead ask for the title's details ahead, so its page draws them at once.
test.use({ storageState: emptyBrowser, viewport: { width: 1280, height: 800 } });

const pause = 200;
const harbour = "0d8c3a52-7b1e-4a4c-9c2f-6f1b2a9d4e11";
const quietCoast = "5eb97db7-0e14-4f7e-a883-38f7173f875f";
const roomsName = "12 Rooms, 2004, no picture";

function titlesAsked(sent: readonly { url: string }[]): string[] {
  return sent.map((request) => new URL(request.url).pathname).filter((path) => path.startsWith("/api/v1/titles/"));
}

function titleAsked(id: string) {
  return (response: Response) => new URL(response.url()).pathname === `/api/v1/titles/${id}`;
}

function grid(page: Page): Locator {
  return page.locator("#browse-grid").getByRole("link");
}

// Films, its cards drawn, with the page's clock stopped so that every pause is run through by the test.
async function openFilmsStill(page: Page): Promise<{ url: string }[]> {
  await seedSignIn(page, page.request);
  await page.clock.install();
  await page.goto(`${fakeServerAddress}#/films`);
  await expect(grid(page).first()).toBeVisible();
  await page.clock.pauseAt(await page.evaluate(() => Date.now() + 1_000));
  return recordRequests(page);
}

// Title answers wait until let go.
async function holdTitles(page: Page): Promise<() => void> {
  let release = () => {};
  const held = new Promise<void>((resolve) => {
    release = resolve;
  });
  await page.route("**/api/v1/titles/**", async (route: Route) => {
    await held;
    await route.continue();
  });
  return release;
}

function idOf(link: Locator): Promise<string> {
  return link.evaluate((element) => decodeURIComponent((element as HTMLAnchorElement).hash.split("/").pop() ?? ""));
}

test("resting on a card asks for its title once, after a pause, and changes nothing on screen", async ({ page }) => {
  const sent = await openFilmsStill(page);
  const card = page.getByRole("link", { name: roomsName, exact: true });
  await card.focus();
  const address = page.url();

  await page.clock.runFor(pause - 1);
  const answered = page.waitForResponse(titleAsked("film-rooms"));
  await page.clock.runFor(1);
  await answered;
  await page.clock.runFor(5_000);
  await expect(card).toBeFocused();
  expect(page.url()).toBe(address);
  await expect(page.getByRole("alert")).toHaveCount(0);

  // The next card rested on is the next asked for: the first was asked for only once.
  const next = grid(page).nth(1);
  await next.hover();
  await page.clock.runFor(pause);
  await expect.poll(() => titlesAsked(sent)).toEqual(["/api/v1/titles/film-rooms", `/api/v1/titles/${await idOf(next)}`]);
});

test("a title asked for ahead opens with its details drawn at once, then asks for itself again", async ({ page }) => {
  const sent = await openFilmsStill(page);
  const card = page.getByRole("link", { name: roomsName, exact: true });
  await card.hover();
  const answered = page.waitForResponse(titleAsked("film-rooms"));
  await page.clock.runFor(pause);
  await answered;
  await page.clock.resume();

  const release = await holdTitles(page);
  await card.click();
  await expect(page.getByRole("heading", { level: 1, name: "12 Rooms" })).toBeVisible();
  await expect(page.getByText("Film · 2004 · 1 h 52 min", { exact: true })).toBeVisible();
  await expect(page.getByText("Loading…")).toHaveCount(0);
  release();
  await expect.poll(() => titlesAsked(sent)).toEqual(["/api/v1/titles/film-rooms", "/api/v1/titles/film-rooms"]);
});

test("a pointer sweeping across cards asks for none of them; only the card it rests on is asked for", async ({ page }) => {
  const sent = await openFilmsStill(page);
  const cards = grid(page);
  const first = await cards.nth(0).boundingBox();
  const last = await cards.nth(4).boundingBox();
  if (!first || !last) throw new Error("the first row's cards are not drawn");
  const row = first.y + first.height / 2;
  await page.mouse.move(first.x + first.width / 2, row);
  await page.mouse.move(last.x + last.width / 2, row, { steps: 40 });
  await expect(cards.nth(4)).toBeVisible();

  await page.clock.runFor(pause);
  await expect.poll(() => titlesAsked(sent)).toEqual([`/api/v1/titles/${await idOf(cards.nth(4))}`]);
});

test("focus moved quickly through cards from the keyboard asks only for the card it stops on", async ({ page }) => {
  const sent = await openFilmsStill(page);
  const cards = grid(page);
  await cards.first().focus();
  for (let press = 0; press < 4; press += 1) await page.keyboard.press("ArrowRight");
  await expect(cards.nth(4)).toBeFocused();

  await page.clock.runFor(pause);
  await expect.poll(() => titlesAsked(sent)).toEqual([`/api/v1/titles/${await idOf(cards.nth(4))}`]);
});

test("while the server is too busy nothing is asked for ahead, nothing shows, and nothing is kept", async ({ page }) => {
  const sent = await openFilmsStill(page);
  await page.route("**/api/v1/titles/**", (route: Route) => route.fulfill({ status: 429, json: { service: "jellyscale", reason: "too-busy", action: "retry" } }));
  const cards = grid(page);
  const [first, second, third] = [cards.nth(0), cards.nth(1), cards.nth(2)];

  await first.hover();
  const refused = page.waitForResponse(titleAsked(await idOf(first)));
  await page.clock.runFor(pause);
  await refused;
  await second.hover();
  await page.clock.runFor(pause);
  // The wait after a first refusal is at least half a second and at most a second.
  await page.clock.runFor(1_000);
  await third.hover();
  await page.clock.runFor(pause);
  await expect.poll(() => titlesAsked(sent)).toEqual([`/api/v1/titles/${await idOf(first)}`, `/api/v1/titles/${await idOf(third)}`]);
  await expect(page.getByRole("alert")).toHaveCount(0);

  await page.clock.resume();
  await page.unroute("**/api/v1/titles/**");
  const release = await holdTitles(page);
  await first.click();
  await expect(page.getByRole("status")).toHaveText("Loading…");
  release();
  await expect(page.getByRole("heading", { level: 1 })).toBeVisible();
});

test.describe("on a touch screen", () => {
  test.use({ hasTouch: true });

  test("a touch on a card asks for its title as the finger lands", async ({ page }) => {
    const sent = await openFilmsStill(page);
    const card = page.getByRole("link", { name: roomsName, exact: true });
    await card.dispatchEvent("touchstart");
    await expect.poll(() => titlesAsked(sent)).toEqual(["/api/v1/titles/film-rooms"]);
  });
});

test("a title asked for ahead for one viewer never shows at once once who is watching changes", async ({ page }) => {
  await seedSignIn(page, page.request);
  await page.goto(`${fakeServerAddress}#/films`);
  const card = page.getByRole("link", { name: roomsName, exact: true });
  const answered = page.waitForResponse(titleAsked("film-rooms"));
  await card.hover();
  await answered;

  await page.getByRole("button", { name: /^Account/ }).click();
  await page.getByRole("menuitem", { name: /^Watch with others/ }).click();
  await page.getByRole("navigation", { name: "Main" }).getByRole("link", { name: "Films" }).click();
  const release = await holdTitles(page);
  await card.click();
  await expect(page.getByRole("status")).toHaveText("Loading…");
  await expect(page.getByRole("heading", { level: 1, name: "12 Rooms" })).toHaveCount(0);
  release();
  await expect(page.getByRole("heading", { level: 1, name: "12 Rooms" })).toBeVisible();
});

test("after signing out, a title asked for ahead never shows from memory", async ({ page }) => {
  await seedSignIn(page, page.request);
  await page.goto(`${fakeServerAddress}#/films`);
  const answered = page.waitForResponse(titleAsked("film-rooms"));
  await page.getByRole("link", { name: roomsName, exact: true }).hover();
  await answered;

  await page.getByRole("button", { name: /^Account/ }).click();
  await page.getByRole("menuitem", { name: "Sign out", exact: true }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Sign out", exact: true }).click();
  await expect(page.getByRole("link", { name: roomsName, exact: true })).toHaveCount(0);

  const release = await holdTitles(page);
  await seedSignIn(page, page.request);
  await page.goto(`${fakeServerAddress}#/title/film-rooms`);
  await expect(page.getByRole("status")).toHaveText("Loading…");
  release();
  await expect(page.getByRole("heading", { level: 1, name: "12 Rooms" })).toBeVisible();
});

test("Home's lead is asked for ahead once, and its Details opens drawn at once", async ({ page }) => {
  const sent = recordRequests(page);
  await seedSignIn(page, page.request);
  await page.goto(fakeServerAddress);
  await page.waitForResponse(titleAsked(harbour));
  const details = page.locator("[data-focus-key='lead/details']");
  await expect(details).toBeVisible();

  const release = await holdTitles(page);
  await details.click();
  await expect(page.getByRole("heading", { level: 1, name: "The Harbour" })).toBeVisible();
  release();
  await expect.poll(() => titlesAsked(sent).filter((path) => path === `/api/v1/titles/${harbour}`)).toHaveLength(2);
});

// No routes here: a page with routes skips the browser's cache, which is what this measures.
test("each poster is fetched from the server at most once in a visit, through Back, a revisit and asking ahead", async ({ page }) => {
  const seed = await seedSignIn(page, page.request);
  await page.goto(fakeServerAddress);
  const lead = page.locator(".lead__picture img");
  await expect.poll(() => lead.evaluate((image: HTMLImageElement) => image.complete && image.naturalWidth > 0)).toBe(true);

  // Resting on The Harbour's card asks for it ahead, poster included; then its page, Back, and Home again.
  const shows = page.getByRole("region", { name: "Shows" });
  const harbourCard = shows.getByRole("link", { name: "The Harbour 2012", exact: true });
  await harbourCard.scrollIntoViewIfNeeded();
  await harbourCard.hover();
  await harbourCard.click();
  await expect(page.getByRole("heading", { level: 1, name: "The Harbour" })).toBeVisible();
  await page.goBack();
  await expect(harbourCard).toBeVisible();

  // The Quiet Coast's listed link is stale; its page gives the current one.
  await page.goto(`${fakeServerAddress}#/title/${quietCoast}`);
  await expect(page.getByRole("heading", { level: 1, name: "The Quiet Coast" })).toBeVisible();
  await page.getByRole("navigation", { name: "Main" }).getByRole("link", { name: "Films" }).click();
  await expect(grid(page).first()).toBeVisible();
  await page.goBack();
  await page.goBack();
  await expect(harbourCard).toBeVisible();
  await expect.poll(() => lead.evaluate((image: HTMLImageElement) => image.complete && image.naturalWidth > 0)).toBe(true);

  const asked: { path: string; served: boolean }[] = await (await page.request.get(`${fakeServerAddress}fake/posters-asked?session=${seed.session}`)).json();
  const served = asked.filter((poster) => poster.served).map((poster) => poster.path);
  expect(served.length).toBeGreaterThan(0);
  expect(served.filter((path, index) => served.indexOf(path) !== index)).toEqual([]);
});
