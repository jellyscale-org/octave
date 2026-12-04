import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { appAddress } from "./servers.ts";
import { watchPolicy } from "./violations.ts";

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];

function titleAddress(id: string, season?: number) {
  return `${appAddress}#/title/${id}${season ? `/season/${season}` : ""}`;
}

async function openCardMenu(page: Page, name: string | RegExp) {
  const card = page.getByRole("link", { name, exact: true });
  await card.click({ button: "right" });
  await expect(page.getByRole("menu")).toBeVisible();
  return card;
}

test("a film opens with its heading, then the primary action, with the whole note and people", async ({ page }) => {
  const violations = await watchPolicy(page);
  const failures: string[] = [];
  page.on("pageerror", (error) => failures.push(error.message));
  await page.goto(appAddress);
  await page.getByRole("link", { name: "The Long Quiet", exact: true }).click();
  await expect(page.getByRole("heading", { level: 1, name: "The Long Quiet" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: /The Long Quiet, Resume/ })).toBeFocused();
  await expect(page.getByText("Two surveyors map a valley that is about to disappear under a new reservoir.")).toBeVisible();
  await expect(page.getByRole("img", { name: "Ada Ferris, no photo" })).toBeVisible();
  expect(await violations()).toEqual([]);
  expect(failures).toEqual([]);
});

test("a film's play group says what will play and when it ends, and its tracks can be changed there", async ({ page }) => {
  await page.goto(titleAddress("the-long-quiet"));
  await expect(page.getByText(/^24 min left, ends at \d{1,2}:\d{2}/)).toBeVisible();
  const about = page.getByRole("region", { name: "About this film" });
  await expect(about.getByText("El largo silencio")).toBeVisible();
  await expect(about.getByText("Spanish 5.1; English stereo")).toBeVisible();

  const subtitles = page.getByRole("button", { name: "Subtitles English" });
  await subtitles.click();
  await expect(page.getByRole("menuitemradio", { name: "English" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("menu")).toHaveCount(0);
  await expect(subtitles).toBeFocused();
  await subtitles.click();
  await page.getByRole("menuitemradio", { name: "French" }).click();
  await expect(page.getByRole("button", { name: "Subtitles French" })).toBeFocused();

  // A film not started gives its running time and when it would end; one with a single track names it without a menu.
  await page.goto(titleAddress("browse-ash-and-amber"));
  await expect(page.getByText(/^\d+ h \d+ min, ends at /)).toBeVisible();
  await expect(page.getByText("Audio", { exact: true })).toBeVisible();
  await expect(page.getByRole("button", { name: /^Audio/ })).toHaveCount(0);
  await expect(page.getByRole("button", { name: "Start over" })).toHaveCount(0);
  await expect(page.getByRole("button", { name: /^Version/ })).toHaveCount(0);
});

test("a long description stops at four lines in a wide window, and More opens it in place as Less", async ({ page }) => {
  await page.setViewportSize({ width: 1400, height: 900 });
  await page.goto(titleAddress("paper-lanterns"));
  const description = page.getByText(/^A lantern maker’s three grown children/);
  const more = page.getByRole("button", { name: "More", exact: true }).first();
  await expect(more).toHaveAttribute("aria-expanded", "false");
  const short = (await description.boundingBox())?.height ?? 0;
  await more.click();
  const less = page.getByRole("button", { name: "Less" });
  await expect(less).toHaveAttribute("aria-expanded", "true");
  await expect(less).toBeFocused();
  expect((await description.boundingBox())?.height ?? 0).toBeGreaterThan(short);
  await less.click();
  await expect(page.getByRole("button", { name: "More", exact: true }).first()).toHaveAttribute("aria-expanded", "false");

  // A description that fits needs no More: the only More is the tile that opens the title's menu.
  await page.goto(titleAddress("the-long-quiet"));
  await expect(page.getByRole("button", { name: "More", exact: true })).toHaveAttribute("aria-haspopup", "menu");
});

test("a film's other actions are tiles: Start over only with a place, the mark that applies, and More", async ({ page }) => {
  await page.goto(titleAddress("the-long-quiet"));
  const tiles = page.locator(".tiles").getByRole("button");
  await expect(tiles).toHaveText(["Start over", "Mark as watched", "More"]);
  await page.getByRole("button", { name: "Mark as watched" }).click();
  await expect(tiles).toHaveText(["Start over", "Mark as not watched", "More"]);
  await page.goto(titleAddress("browse-ash-and-amber"));
  await expect(page.locator(".tiles").getByRole("button", { name: "Start over" })).toHaveCount(0);
  await expect(page.locator(".tiles").getByRole("button", { name: "More" })).toBeVisible();
});

test("a film's page works from the keyboard alone, in screen order", async ({ page }) => {
  await page.goto(appAddress);
  await page.getByRole("link", { name: "The Long Quiet", exact: true }).focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("heading", { level: 1, name: "The Long Quiet" })).toBeFocused();
  for (const name of [/The Long Quiet, Resume/, "Audio Spanish 5.1", "Subtitles English", "Start over", "Mark as watched", "More"]) {
    await page.keyboard.press("Tab");
    await expect(page.getByRole("button", { name, exact: typeof name === "string" })).toBeFocused();
  }
  await page.getByRole("button", { name: "Audio Spanish 5.1" }).focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("menuitemradio", { name: "Spanish 5.1" })).toBeFocused();
  await page.keyboard.press("ArrowDown");
  await page.keyboard.press("Enter");
  await expect(page.getByRole("button", { name: "Audio English stereo" })).toBeFocused();
});

test("a film's Resume and Start over open the player at the place and at the beginning", async ({ page }) => {
  await page.goto(titleAddress("the-long-quiet"));
  await page.getByRole("button", { name: "Start over" }).click();
  await expect(page).toHaveURL(/#\/watch\/the-long-quiet\?start=beginning$/);
  await page.goBack();
  await page.getByRole("button", { name: /The Long Quiet, Resume/ }).click();
  await expect(page).toHaveURL(/#\/watch\/the-long-quiet$/);
});

test("a film's actions mark, clear and remove from Continue watching", async ({ page }) => {
  await page.goto(titleAddress("the-long-quiet"));
  const mark = page.getByRole("button", { name: "Mark as watched" });
  await mark.click();
  await expect(page.getByRole("status")).toHaveText("Marked as watched.");
  await expect(page.getByRole("button", { name: "Mark as not watched" })).toBeVisible();

  const more = page.getByRole("button", { name: "More", exact: true });
  await more.click();
  await expect(page.getByRole("menuitem", { name: "Remove from Continue watching" })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(more).toBeFocused();

  await page.keyboard.press("Shift+F10");
  await expect(page.getByRole("menu")).toBeVisible();
  await page.getByRole("menuitem", { name: "Clear your place" }).focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("dialog", { name: /Clear your place in The Long Quiet/ })).toBeVisible();
  await expect(page.getByRole("button", { name: "Cancel" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("dialog").getByRole("button", { name: "Clear your place" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: "Cancel" })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(more).toBeFocused();
  await expect(page.getByRole("button", { name: /The Long Quiet, Resume/ })).toBeVisible();

  await more.click();
  await page.getByRole("menuitem", { name: "Clear your place" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Clear your place" }).click();
  await expect(page.getByRole("status")).toHaveText("Your place is cleared.");
  await expect(page.getByRole("button", { name: /The Long Quiet, Play/ })).toBeVisible();
  await expect(page.getByRole("progressbar")).toHaveCount(0);
});

test("a card's menu opens without choosing, keeps its order and closes on Tab", async ({ page }) => {
  const violations = await watchPolicy(page);
  await page.goto(appAddress);
  const card = await openCardMenu(page, /^Northbound/);
  const items = page.getByRole("menuitem");
  await expect(items).toHaveText(["Mark as watched", "Details", "Open in new tab", "Play"]);
  await expect(items.first()).toBeFocused();
  await expect(page).toHaveURL(appAddress);

  await page.keyboard.press("ArrowUp");
  await expect(items.last()).toBeFocused();
  await page.keyboard.press("Home");
  await expect(items.first()).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("menu")).toHaveCount(0);
  await expect(card).toBeFocused();
  expect(await violations()).toEqual([]);
});

test("Open in new tab goes to the title's page without leaving this one", async ({ page }) => {
  await page.goto(appAddress);
  await openCardMenu(page, /^Northbound/);
  const link = page.getByRole("menuitem", { name: "Open in new tab" });
  await expect(link).toHaveAttribute("target", "_blank");
  await expect(link).toHaveAttribute("href", /#\/title\/northbound$/);
  await link.click();
  await expect(page).toHaveURL(appAddress);
});

test("a click outside a menu closes it without pressing what is underneath", async ({ page }) => {
  await page.goto(appAddress);
  const card = await openCardMenu(page, /^Northbound/);
  await page.getByRole("heading", { level: 2, name: "Recently added" }).click();
  await expect(page.getByRole("menu")).toHaveCount(0);
  await expect(page).toHaveURL(appAddress);
  await card.click();
  await expect(page.getByRole("heading", { level: 1, name: "Northbound" })).toBeFocused();
});

test("releasing a touch hold chooses nothing, but a key still opens the title", async ({ page }) => {
  await page.goto(appAddress);
  const card = page.getByRole("link", { name: /^Northbound/ });
  await card.dispatchEvent("pointerdown", { pointerType: "touch", clientX: 120, clientY: 120, bubbles: true });
  await page.waitForTimeout(600);
  await expect(page.getByRole("menu")).toBeVisible();
  await card.dispatchEvent("pointerup", { pointerType: "touch", clientX: 120, clientY: 120, bubbles: true });
  await card.dispatchEvent("click", { detail: 1, bubbles: true });
  await expect(page).toHaveURL(appAddress);
  await expect(page.getByRole("menu")).toBeVisible();
  await page.keyboard.press("Escape");
  await expect(page.getByRole("menu")).toHaveCount(0);
  await card.focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("heading", { level: 1, name: "Northbound" })).toBeFocused();
});

test("removing a card from Continue watching moves focus to the card that replaces it", async ({ page }) => {
  await page.goto(appAddress);
  const card = page.getByRole("link", { name: "The Long Quiet", exact: true });
  await card.click({ button: "right" });
  await page.getByRole("menuitem", { name: "Remove from Continue watching" }).click();
  await expect(page.getByRole("status")).toHaveText("Removed from Continue watching. Your place is kept.");
  await expect(card).toHaveCount(0);
  await expect(page.locator(":focus")).toHaveAccessibleName(/Signal Fires/);
});

test("a show puts its action before the episodes and names its season and place", async ({ page }) => {
  const violations = await watchPolicy(page);
  await page.goto(appAddress);
  await page.getByRole("region", { name: "Saltmarsh Radio" }).getByRole("link", { name: "Details" }).click();
  await expect(page.getByRole("heading", { level: 1, name: "Saltmarsh Radio" })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: /Saltmarsh Radio, Resume episode 4/ })).toBeFocused();
  await expect(page.getByRole("tab", { name: "Season 2" })).toHaveAttribute("aria-selected", "true");

  const more = page.getByRole("button", { name: "More, \u2068Storm Signal\u2069" });
  await more.focus();
  await page.keyboard.press("Shift+F10");
  await expect(page.getByRole("menuitem", { name: "Remove from Continue watching" })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(more).toBeFocused();
  expect(await violations()).toEqual([]);
});

test("changing season keeps focus on its tab and adds no history, so one Back returns to Shows", async ({ page }) => {
  await page.goto(`${appAddress}#/shows`);
  await page.getByRole("link", { name: /^Saltmarsh Radio/ }).first().click();
  await expect(page.getByRole("heading", { level: 1, name: "Saltmarsh Radio" })).toBeFocused();
  await page.getByRole("tab", { name: "Season 3" }).click();
  await expect(page.getByRole("tab", { name: "Season 3" })).toBeFocused();
  await page.keyboard.press("ArrowLeft");
  await expect(page.getByRole("tab", { name: "Season 2" })).toBeFocused();
  await expect(page).toHaveURL(/#\/title\/saltmarsh-radio\/season\/2$/);
  await page.goBack();
  await expect(page).toHaveURL(/#\/shows$/);
});

test("a season that doesn't exist shows the nearest one", async ({ page }) => {
  await page.goto(titleAddress("saltmarsh-radio", 9));
  await expect(page.getByRole("tab", { name: "Season 3" })).toHaveAttribute("aria-selected", "true");
  await expect(page.getByRole("link", { name: /^1, \u2068After the Storm\u2069, / })).toBeVisible();
});

test("a show's More names its episode as the main button does", async ({ page }) => {
  await page.goto(titleAddress("saltmarsh-radio"));
  await expect(page.getByRole("button", { name: /Saltmarsh Radio, Resume episode 4/ })).toBeVisible();
  await page.getByRole("button", { name: "More", exact: true }).click();
  await expect(page.getByRole("menuitem", { name: "Resume S2 E4" })).toBeVisible();
  await expect(page.getByRole("menuitem", { name: "Play S2 E4" })).toHaveCount(0);
});

test("each season has its own address, and more than five use a Season menu", async ({ page }) => {
  await page.goto(titleAddress("saltmarsh-radio"));
  await page.getByRole("tab", { name: "Season 3" }).click();
  await expect(page).toHaveURL(/#\/title\/saltmarsh-radio\/season\/3$/);
  await expect(page.getByRole("link", { name: /1.*\u2068After the Storm\u2069/ })).toBeVisible();
  await page.reload();
  await expect(page.getByRole("tab", { name: "Season 3" })).toHaveAttribute("aria-selected", "true");

  await page.goto(titleAddress("the-cartographer"));
  const seasonButton = page.getByRole("button", { name: "Season 1, 6 seasons" });
  await seasonButton.click();
  await expect(page.getByRole("menu", { name: "Seasons" }).getByRole("menuitemradio")).toHaveCount(6);
  await expect(page.getByRole("menuitemradio", { name: "Season 1, 1 episode" })).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(seasonButton).toBeFocused();
  await seasonButton.click();
  await page.getByRole("menuitemradio", { name: /^Season 4,/ }).click();
  await expect(page).toHaveURL(/#\/title\/the-cartographer\/season\/4$/);
  await expect(page.getByRole("button", { name: "Season 4, 6 seasons" })).toBeFocused();
  await expect(page.getByRole("link", { name: /^1, Episode 1, / })).toBeVisible();
});

test("an episode row plays that episode, names the viewer's place, and arrows move between rows", async ({ page }) => {
  await page.goto(titleAddress("saltmarsh-radio"));
  const current = page.getByRole("link", { name: /^4, \u2068Storm Signal\u2069, 38 min left, ends at .+, you stopped here$/ });
  await expect(current).toBeVisible();
  await expect(page.getByRole("link", { name: "2, \u2068Night Frequency\u2069, Watched" })).toBeVisible();
  await expect(page.getByRole("link", { name: "5, \u2068The Listener\u2069, New, 54 min" })).toBeVisible();

  const first = page.getByRole("link", { name: /^1, \u2068The Crossing\u2069, / });
  await first.focus();
  await page.keyboard.press("ArrowDown");
  await expect(page.getByRole("link", { name: /^2, \u2068Night Frequency\u2069/ })).toBeFocused();
  await page.keyboard.press("End");
  await expect(page.getByRole("link", { name: /^5, \u2068The Listener\u2069/ })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: "More, \u2068The Listener\u2069" })).toBeFocused();

  await page.getByRole("link", { name: /^5, \u2068The Listener\u2069/ }).click();
  await expect(page).toHaveURL(/#\/watch\/saltmarsh-radio\?season=2&episode=5$/);
});

test("a show's page works from the keyboard alone: action, seasons, More, then the episodes, with no Tonight", async ({ page }) => {
  await page.goto(titleAddress("saltmarsh-radio"));
  await page.getByRole("heading", { level: 1 }).focus();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: /Saltmarsh Radio, Resume episode 4/ })).toBeFocused();
  await expect(page.getByRole("group", { name: "Tonight" })).toHaveCount(0);
  await expect(page.getByText("Stop after")).toHaveCount(0);
  await page.keyboard.press("Tab");
  await expect(page.getByRole("tab", { name: "Season 1" })).toBeFocused();
  await page.keyboard.press("ArrowRight");
  await expect(page.getByRole("tab", { name: "Season 2" })).toBeFocused();
  await page.keyboard.press("ArrowRight");
  await expect(page.getByRole("tab", { name: "Season 3" })).toBeFocused();
  await expect(page).toHaveURL(/#\/title\/saltmarsh-radio\/season\/3$/);
  // Another season open, the action names the season it plays from.
  await expect(page.getByRole("button", { name: /Saltmarsh Radio, Resume season 2, episode 4/ })).toBeVisible();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("button", { name: "More", exact: true })).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("link", { name: /^1, \u2068After the Storm\u2069, / })).toBeFocused();
  await page.keyboard.press("Enter");
  await expect(page).toHaveURL(/#\/watch\/saltmarsh-radio\?season=3&episode=1$/);
});

test("a season with no episodes says so, and a film that is gone says why", async ({ page }) => {
  await page.goto(titleAddress("empty-show"));
  await expect(page.getByText("No episodes in this season yet")).toBeVisible();
  await expect(page.getByText("Episodes appear here as soon as they’re added to your library.")).toBeVisible();
  await page.goto(`${appAddress}#/title/not-a-title`);
  await expect(page.getByRole("heading", { level: 1, name: "This isn’t available any more." })).toBeVisible();
});

for (const address of [titleAddress("the-long-quiet"), titleAddress("saltmarsh-radio")]) {
  test(`${new URL(address).hash} has no serious accessibility finding`, async ({ page }) => {
    await page.goto(address);
    await screenReady(page);
    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
    expect(results.violations.filter(({ impact }) => impact === "serious" || impact === "critical")).toEqual([]);
  });

}
