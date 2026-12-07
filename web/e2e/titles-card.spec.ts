import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Locator, type Page } from "@playwright/test";
import { appAddress, goesStraightToRobin } from "./servers.ts";

// A film's and a show's page in a wide window: a stage edge to edge, the picture behind the words. The narrow layout is in titles.spec.ts.
test.use({ viewport: { width: 1440, height: 900 } });

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];
const film = `${appAddress}#/title/glasshouse`;
const show = `${appAddress}#/title/saltmarsh-radio`;
// A title whose action row fits on one line, so its round buttons rest as circles.
const oneLine = `${appAddress}#/title/the-cartographer`;

// Whether a round button's words can be seen: shown, and not clipped away to the circle.
function wordsShown(button: Locator): Promise<boolean> {
  return button.evaluate((element) => {
    const words = element.querySelector(".round__words");
    if (!words) return false;
    const box = words.getBoundingClientRect();
    const own = element.getBoundingClientRect();
    // At rest the clip starts at the button's edge; open, it reaches past it to hold the focus ring.
    const clip = getComputedStyle(element).clipPath;
    const open = clip === "none" || clip.startsWith("inset(-");
    return getComputedStyle(words).opacity === "1" && box.width > 0 && own.width > 0 && open;
  });
}

// Where a round button answers at rest: its circle, at the end it keeps.
async function circle(button: Locator): Promise<{ x: number; y: number }> {
  const box = await button.boundingBox();
  const opensLeft = await button.evaluate((element) => element.classList.contains("round--left"));
  const radius = (box?.height ?? 0) / 2;
  return { x: opensLeft ? (box?.width ?? 0) - radius : radius, y: radius };
}

async function openCard(page: Page, address: string) {
  await page.emulateMedia({ reducedMotion: "reduce" });
  await page.goto(address);
  await expect(page.getByRole("heading", { level: 1 })).toBeVisible();
}

test("a labeled cut keeps its label on its own page", async ({ page }) => {
  await openCard(page, `${appAddress}?crowd=1#/title/the-understudies-cut`);
  await expect(page.getByText(/Director's Cut/)).toBeVisible();
});

test("a film's card says its facts, description, place and credits, with its people below and no tiles", async ({ page }) => {
  await openCard(page, film);
  await expect(page.getByText("Film · Drama · 2022 · 1 h 43 min", { exact: true })).toBeVisible();
  // The place is on Resume, in its words and its name, and nowhere else on the card.
  await expect(page.getByRole("button", { name: /^Glasshouse, Resume, 51 minutes left, ends at \d/ })).toBeVisible();
  await expect(page.getByText("51 min left", { exact: true })).toHaveCount(0);
  await expect(page.getByText("Starring Ines Halvorsen, Tomas Adeyemi, Ruth Calloway", { exact: true })).toBeVisible();
  await expect(page.getByText("Director Mara Lindqvist", { exact: true })).toBeVisible();
  const cast = page.getByRole("region", { name: "Cast and crew" });
  await expect(cast.getByRole("listitem")).toHaveCount(6);
  await expect(cast.getByRole("link")).toHaveCount(0);
  await expect(page.getByRole("region", { name: "About this film" })).toHaveCount(0);
  await expect(page.locator(".tile")).toHaveCount(0);
});

test.describe("at a known time", () => {
  test.use({ locale: "en-GB", timezoneId: "UTC" });

  test("Resume shows its time left short, and a screen reader hears it in words", async ({ page }) => {
    await page.clock.install({ time: new Date("2026-12-01T22:00:00Z") });
    await openCard(page, `${appAddress}#/title/copper-sky`);
    await expect(page.getByText("1 h 10 min left, ends at 23:10", { exact: true })).toBeVisible();
    await expect(page.getByRole("button", { name: "Copper Sky, Resume, 1 hour, 10 minutes left, ends at 23:10", exact: true })).toBeVisible();
  });

  test("a film with no place offers Play, saying when it would end", async ({ page }) => {
    await page.clock.install({ time: new Date("2026-12-01T22:00:00Z") });
    await openCard(page, `${appAddress}#/title/northbound`);
    await expect(page.getByRole("button", { name: "Northbound, Play, Ends at 23:38", exact: true })).toBeVisible();
    await expect(page.getByText("Ends at 23:38", { exact: true })).toBeVisible();
    await expect(page.getByRole("button", { name: /Resume/ })).toHaveCount(0);
  });
});

for (const { width, height } of [{ width: 1440, height: 900 }, { width: 2560, height: 1440 }, { width: 1001, height: 700 }]) {
  test(`at ${width} by ${height} the stage runs edge to edge under the top bar, and the page never scrolls sideways`, async ({ page }) => {
    await page.setViewportSize({ width, height });
    await openCard(page, film);
    const stage = await page.locator(".title-card").boundingBox();
    const header = await page.locator(".header").boundingBox();
    const window = await page.evaluate(() => ({ width: document.documentElement.clientWidth, scrolls: document.documentElement.scrollWidth > document.documentElement.clientWidth }));
    expect(stage?.x).toBe(0);
    expect(stage?.width).toBeCloseTo(window.width, 0);
    expect(stage?.y).toBeCloseTo((header?.y ?? 0) + (header?.height ?? 0), 0);
    expect(window.scrolls).toBe(false);
    // The section beneath peeks above the fold.
    const below = await page.getByRole("heading", { name: "Cast and crew" }).boundingBox();
    expect(below?.y).toBeLessThan(height);
  });
}

test("a film's card works from the keyboard alone, in screen order", async ({ page }) => {
  await openCard(page, film);
  await page.getByRole("heading", { level: 1, name: "Glasshouse" }).focus();
  const button = (name: string) => page.getByRole("button", { name, exact: true });
  const order = [
    button("More").first(), page.getByRole("button", { name: /^Glasshouse, Resume, 51 minutes left/ }), button("Audio English 5.1"), button("Subtitles Off"), button("Version 4K"),
    button("Mark as watched"), button("More").last(),
  ];
  for (const control of order) {
    await page.keyboard.press("Tab");
    await expect(control).toBeFocused();
  }
  // The choices open their menus as everywhere: focus on the one in use, Escape back to the button.
  const audio = page.getByRole("button", { name: "Audio English 5.1" });
  await audio.focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("menuitemradio", { name: "English 5.1" })).toBeFocused();
  await page.keyboard.press("ArrowDown");
  await page.keyboard.press("Enter");
  await expect(page.getByRole("button", { name: "Audio English stereo" })).toBeFocused();
});

test("More opens the whole description in place as Less, keeping focus, and the action row stays where it was", async ({ page }) => {
  await openCard(page, film);
  const more = page.getByRole("button", { name: "More", exact: true }).first();
  const resume = page.getByRole("button", { name: "Glasshouse, Resume" });
  const description = page.getByText(/^A botanist inherits a greenhouse/);
  await expect(more).toHaveAttribute("aria-expanded", "false");
  const before = { row: await resume.boundingBox(), text: await description.boundingBox() };
  await more.click();
  const less = page.getByRole("button", { name: "Less" });
  await expect(less).toHaveAttribute("aria-expanded", "true");
  await expect(less).toBeFocused();
  expect((await description.boundingBox())?.height).toBeGreaterThan(before.text?.height ?? 0);
  expect((await resume.boundingBox())?.y).toBe(before.row?.y);
  await less.press("Enter");
  await expect(page.getByRole("button", { name: "More", exact: true }).first()).toHaveAttribute("aria-expanded", "false");

  // A description that fits needs no More: the only More opens the title's menu.
  await openCard(page, show);
  await expect(page.getByRole("button", { name: "More", exact: true })).toHaveAttribute("aria-haspopup", "menu");
});

test("a round button shows its words on hover and keyboard focus, and Escape hides them until the next", async ({ page }) => {
  await openCard(page, oneLine);
  const mark = page.getByRole("button", { name: "Mark as watched" });
  expect(await wordsShown(mark)).toBe(false);

  await mark.hover({ position: await circle(mark) });
  expect(await wordsShown(mark)).toBe(true);
  await page.keyboard.press("Escape");
  expect(await wordsShown(mark)).toBe(false);
  await page.mouse.move(0, 0);
  await mark.hover({ position: await circle(mark) });
  expect(await wordsShown(mark)).toBe(true);
  await page.mouse.move(0, 0);

  await mark.focus();
  await page.keyboard.press("Shift+Tab");
  await page.keyboard.press("Tab");
  await expect(mark).toBeFocused();
  expect(await wordsShown(mark)).toBe(true);
  await page.keyboard.press("Escape");
  await expect(mark).toBeFocused();
  expect(await wordsShown(mark)).toBe(false);
  await page.keyboard.press("Tab");
  await page.keyboard.press("Shift+Tab");
  expect(await wordsShown(mark)).toBe(true);

  // Pressing it marks what it plays, and its words say what it will do next.
  await page.keyboard.press("Enter");
  await expect(page.getByRole("status")).toHaveText("Marked as watched.");
  await expect(page.getByRole("button", { name: "Mark as not watched" })).toBeFocused();
});

test("at rest only the circle answers the pointer, so the space a round button keeps presses nothing", async ({ page }) => {
  await openCard(page, oneLine);
  const mark = page.getByRole("button", { name: "Mark as watched" });
  const box = await mark.boundingBox();
  if (!box) throw new Error("no button to press");
  await page.mouse.click(box.x + 4, box.y + box.height / 2);
  await expect(page.getByRole("button", { name: "Mark as watched" })).toBeVisible();
  await page.mouse.click(box.x + box.width - box.height / 2, box.y + box.height / 2);
  await expect(page.getByRole("button", { name: "Mark as not watched" })).toBeVisible();
});

test("where the action row wraps, Mark as watched and More start the next line together, words shown, and hovering moves nothing", async ({ page }) => {
  await page.setViewportSize({ width: 1100, height: 900 });
  await openCard(page, film);
  const resume = await page.getByRole("button", { name: "Glasshouse, Resume" }).boundingBox();
  const mark = page.getByRole("button", { name: "Mark as watched" });
  const more = page.getByRole("button", { name: "More", exact: true }).last();
  const markBox = await mark.boundingBox();
  const moreBox = await more.boundingBox();
  expect(markBox?.y).toBeGreaterThan((resume?.y ?? 0) + (resume?.height ?? 0));
  expect(markBox?.x).toBeCloseTo(resume?.x ?? 0, 0);
  expect(moreBox?.y).toBe(markBox?.y);
  expect(await wordsShown(mark)).toBe(true);
  expect(await wordsShown(more)).toBe(true);

  await mark.hover();
  await more.hover();
  expect(await mark.boundingBox()).toEqual(markBox);
  expect(await more.boundingBox()).toEqual(moreBox);
  await more.click();
  await expect(page.getByRole("menuitem", { name: "Start over" })).toBeVisible();
});

test("a film's More holds Start over and the rest of the title's menu", async ({ page }) => {
  await openCard(page, film);
  const more = page.getByRole("button", { name: "More", exact: true }).last();
  await expect(more).toHaveAttribute("aria-haspopup", "menu");
  await more.click({ position: await circle(more) });
  await expect(page.getByRole("menuitem", { name: "Start over" })).toHaveAttribute("href", /#\/watch\/glasshouse\?start=beginning$/);
  await page.keyboard.press("Escape");
  await expect(more).toBeFocused();
  await page.getByRole("button", { name: "Glasshouse, Resume" }).click();
  await expect(page).toHaveURL(/#\/watch\/glasshouse$/);
});

test("a title with no picture keeps the same card, with no description it has no More, and no people means no Cast and crew", async ({ page }) => {
  await openCard(page, `${appAddress}#/title/northbound`);
  await expect(page.getByRole("heading", { level: 1, name: "Northbound" })).toBeVisible();
  await expect(page.locator(".title-card img")).toHaveCount(0);
  await expect(page.getByText("Film · 2026 · 1 h 38 min", { exact: true })).toBeVisible();
  await expect(page.getByRole("button", { name: "More", exact: true })).toHaveCount(1);
  await expect(page.getByRole("heading", { name: "Cast and crew" })).toHaveCount(0);
  await expect(page.getByText(/^Starring/)).toHaveCount(0);
  await expect(page.getByRole("button", { name: "Northbound, Play" })).toBeVisible();
});

test("a show's card names its next episode, and its season opens from the heading as a menu", async ({ page }) => {
  await openCard(page, show);
  await expect(page.getByText("Show · Drama · 2024 · 3 seasons", { exact: true })).toBeVisible();
  await expect(page.locator(".title-card__note")).toHaveText("\u2068Storm Signal\u2069");
  await expect(page.getByRole("button", { name: /^Saltmarsh Radio, Resume episode 4, 38 minutes left, ends at \d/ })).toBeVisible();
  await expect(page.getByText(/^Starring Della Moreau/)).toBeVisible();

  const season = page.getByRole("button", { name: "Season 2, 3 seasons" });
  await season.click();
  await expect(page.getByRole("menuitemradio", { name: "Season 2, 5 episodes" })).toBeFocused();
  await page.keyboard.press("ArrowDown");
  await page.keyboard.press("Enter");
  await expect(page).toHaveURL(/#\/title\/saltmarsh-radio\/season\/3$/);
  await expect(page.getByRole("button", { name: "Season 3, 3 seasons" })).toBeFocused();
  // Another season open, the action names the season it plays from.
  await expect(page.getByRole("button", { name: "Saltmarsh Radio, Resume season 2, episode 4" })).toBeVisible();
});

test("a show's episodes are cards that play, each with its own More, in order from the keyboard", async ({ page }) => {
  await openCard(page, show);
  await expect(page.locator(".episode-card__meta")).toHaveText([
    "Episode 1 · 53 min", "Episode 2 · 49 min · Watched", "Episode 3 · 52 min", "Episode 4 · 38 min left", "Episode 5 · 54 min",
  ]);
  const current = page.getByRole("link", { name: "Episode 4, \u2068Storm Signal\u2069, 38 min left, you stopped here" });
  await expect(current).toBeVisible();

  await page.getByRole("button", { name: "Season 2, 3 seasons" }).focus();
  await page.keyboard.press("Tab");
  await expect(page.getByRole("link", { name: /^Episode 1, \u2068The Crossing\u2069/ })).toBeFocused();
  await page.keyboard.press("Tab");
  const more = page.getByRole("button", { name: "More for \u2068The Crossing\u2069" });
  await expect(more).toBeFocused();
  await expect(more).toBeVisible();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("menuitem", { name: "Play S2 E1" })).toBeVisible();
  await page.keyboard.press("Escape");
  await expect(more).toBeFocused();

  await current.click();
  await expect(page).toHaveURL(/#\/watch\/saltmarsh-radio\?season=2&episode=4$/);
});

test("a show's page works from the keyboard alone: action, choices, mark and More, then the season and its episodes", async ({ page }) => {
  await openCard(page, show);
  await page.getByRole("heading", { level: 1 }).focus();
  for (const name of [/^Saltmarsh Radio, Resume episode 4, 38 minutes left/, "Audio English 5.1", "Subtitles Off", "Mark as watched", "More", "Season 2, 3 seasons"]) {
    await page.keyboard.press("Tab");
    await expect(page.getByRole("button", { name, exact: typeof name === "string" })).toBeFocused();
  }
  // The show's mark is for the episode its action plays.
  await page.keyboard.press("Shift+Tab");
  await page.keyboard.press("Shift+Tab");
  await expect(page.getByRole("button", { name: "Mark as watched" })).toBeFocused();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("link", { name: "Episode 4, \u2068Storm Signal\u2069, 52 min, Watched" })).toBeVisible();
});

test("the layout follows the window: the wide stage above 1000 px, the compact stage down to 600, and the one-column layout under 600 px or taller than wide, keeping focus", async ({ page }) => {
  await openCard(page, film);
  const resume = page.getByRole("button", { name: "Glasshouse, Resume" });
  await resume.focus();

  await page.setViewportSize({ width: 1001, height: 900 });
  await expect(page.getByRole("button", { name: "Audio English 5.1" })).toBeVisible();
  await expect(resume).toBeFocused();

  await page.setViewportSize({ width: 1000, height: 900 });
  await expect(page.getByRole("button", { name: "Subtitles and audio" })).toBeVisible();
  await expect(page.getByRole("button", { name: "Audio English 5.1" })).toHaveCount(0);
  await expect(resume).toBeFocused();

  await page.setViewportSize({ width: 599, height: 900 });
  await expect(page.locator(".play-group")).toBeVisible();
  await expect(resume).toBeFocused();

  await page.setViewportSize({ width: 900, height: 1000 });
  await expect(page.locator(".play-group")).toBeVisible();
  await expect(resume).toBeFocused();
});

test("with doubled text a window still wider than the breakpoint keeps the card, which grows to hold its words", async ({ page }) => {
  await page.setViewportSize({ width: 2200, height: 900 });
  await openCard(page, film);
  await page.evaluate(() => document.documentElement.style.setProperty("font-size", "200%"));
  await page.evaluate(() => new Promise((resolve) => requestAnimationFrame(() => requestAnimationFrame(resolve))));
  await expect(page.locator(".title-card")).toBeVisible();
  const problems = await page.evaluate(() => {
    const found: string[] = [];
    const card = document.querySelector(".title-card")?.getBoundingClientRect();
    if (!card) return ["no card"];
    if (document.documentElement.scrollWidth > document.documentElement.clientWidth) found.push("the page scrolls sideways");
    for (const part of document.querySelectorAll<HTMLElement>(".title-card__body *, .title-card__credits *")) {
      const box = part.getBoundingClientRect();
      if (box.width === 0 || part.closest(".visually-hidden")) continue;
      if (box.left < card.left - 1 || box.right > card.right + 1 || box.top < card.top - 1 || box.bottom > card.bottom + 1) found.push(part.className || part.tagName);
    }
    return found;
  });
  expect(problems).toEqual([]);
});

test("on a wide touch screen, round buttons always show their words and are 48 px targets", async ({ browser, browserName }) => {
  test.skip(browserName !== "chromium", "only Chromium emulates a touch screen with no hover");
  const context = await browser.newContext({ viewport: { width: 1180, height: 820 }, hasTouch: true, isMobile: true, storageState: goesStraightToRobin });
  const page = await context.newPage();
  await openCard(page, film);
  for (const name of ["Mark as watched", "More"]) {
    const button = page.getByRole("button", { name, exact: true }).last();
    expect(await wordsShown(button)).toBe(true);
    expect((await button.boundingBox())?.height).toBeGreaterThanOrEqual(48);
  }
  await context.close();
});

for (const address of [film, show, `${appAddress}#/title/paper-lanterns`]) {
  test(`${new URL(address).hash} card has no serious accessibility finding`, async ({ page }) => {
    await openCard(page, address);
    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
    expect(results.violations.filter(({ impact }) => impact === "serious" || impact === "critical")).toEqual([]);
  });
}
