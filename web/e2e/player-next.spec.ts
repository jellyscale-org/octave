import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Locator, type Page } from "@playwright/test";
import { words } from "../src/words.ts";
import { screenReady } from "./ready.ts";
import { appAddress } from "./servers.ts";

// The sample's show is the only one with episodes to run on through: its second season has five.
const episode = (season: number, number: number) => `${appAddress}#/watch/saltmarsh-radio?season=${season}&episode=${number}`;
const next = `${appAddress}#/watch/saltmarsh-radio@2.5`;
const stillWatching = words["player.stillWatchingTitle"]();

const video = (page: Page) => page.locator("video");
const currentTime = (page: Page) => video(page).evaluate((element: HTMLVideoElement) => element.currentTime);
const isPaused = (page: Page) => video(page).evaluate((element: HTMLVideoElement) => element.paused);
const nextOffer = (page: Page) => page.getByRole("group", { name: words["action.nextEpisode"]() });

async function startPlaying(page: Page) {
  const play = page.getByRole("button", { name: words["action.play"](), exact: true });
  const pause = page.getByRole("button", { name: words["action.pause"](), exact: true });
  await expect(play.or(pause)).toBeVisible();
  await expect.poll(() => video(page).evaluate((element: HTMLVideoElement) => element.readyState)).toBeGreaterThan(0);
  if (await isPaused(page)) await play.click();
  await expect.poll(() => currentTime(page)).toBeGreaterThan(0.5);
}

// The band hides after 5 s without a pointer; moving the pointer brings it back. Setting the timeline's value presses
// nothing, so the run of pages played without a press is kept.
async function seekNearTheEnd(page: Page) {
  await page.mouse.move(120, 120);
  const timeline = page.getByRole("slider", { name: words["player.timeline"]() });
  await timeline.waitFor();
  const length = Number(await timeline.getAttribute("max"));
  await timeline.fill(String(length - 15));
}

// The page the next episode opens on runs from its own beginning, playing; the URL turns over before React swaps the
// video, so both are read once the new one is in place.
async function playingTheNewPage(page: Page) {
  await expect
    .poll(() => video(page).evaluate((element: HTMLVideoElement) => !element.paused && element.currentTime > 0))
    .toBe(true);
}

// Inside the window, and the top element at its middle is the control itself.
function insideWindow(control: Locator) {
  return control.evaluate((element) => {
    const box = element.getBoundingClientRect();
    const within = box.left >= -1 && box.top >= -1 && box.right <= window.innerWidth + 1 && box.bottom <= window.innerHeight + 1;
    const hit = document.elementFromPoint(box.left + box.width / 2, box.top + box.height / 2);
    return within && hit !== null && (element.contains(hit) || hit.contains(element));
  });
}

test("the next episode is offered near the end of an episode, and Play now takes it", async ({ page }) => {
  await page.goto(episode(2, 4));
  await startPlaying(page);
  await seekNearTheEnd(page);

  const offer = nextOffer(page);
  await expect(offer).toBeVisible();
  await expect(offer).toContainText(words["player.nextUp"]({ episode: words["format.episodeShort"]({ season: 2, episode: 5 }) }));
  await expect(offer).toContainText("The Listener");
  await expect(offer).toContainText(words["player.nextIn"]({ seconds: 10 }));
  await expect(offer.getByRole("button", { name: words["action.playNow"]() })).toBeFocused();

  await offer.getByRole("button", { name: words["action.playNow"]() }).click();
  await expect(page).toHaveURL(next);
  await playingTheNewPage(page);

  const results = await new AxeBuilder({ page }).analyze();
  expect(results.violations.filter((violation) => ["serious", "critical"].includes(violation.impact ?? ""))).toEqual([]);
});

test("at zero the next episode plays by itself", async ({ page }) => {
  await page.goto(episode(2, 4));
  await startPlaying(page);
  await seekNearTheEnd(page);
  await expect(nextOffer(page)).toBeVisible();

  await expect(page).toHaveURL(next, { timeout: 15_000 });
  await playingTheNewPage(page);
});

test("Watch the credits stops the offer and the episode plays on, and it is not offered again", async ({ page }) => {
  await page.goto(episode(2, 4));
  await startPlaying(page);
  await seekNearTheEnd(page);
  const offer = nextOffer(page);
  await expect(offer).toBeVisible();

  await offer.getByRole("button", { name: words["action.watchCredits"]() }).click();
  await expect(offer).toBeHidden();
  expect(await isPaused(page)).toBe(false);

  // Back out of the credits and in again: the viewer already said these credits play on.
  await page.getByRole("slider", { name: words["player.timeline"]() }).fill("2");
  await expect(offer).toBeHidden();
  await seekNearTheEnd(page);
  await expect(offer).toBeHidden();
  await expect(page).toHaveURL(episode(2, 4));
});

test("Escape stops the offer before it hides the band", async ({ page }) => {
  await page.goto(episode(2, 4));
  await startPlaying(page);
  await seekNearTheEnd(page);
  const offer = nextOffer(page);
  await expect(offer).toBeVisible();

  await page.keyboard.press("Escape");
  await expect(offer).toBeHidden();
  // The offer's own buttons went with it: the transport takes the keyboard, and the band stays.
  await expect(page.getByRole("button", { name: words["action.pause"]() })).toBeFocused();
  await expect(page.locator(".player")).toHaveAttribute("data-band", "shown");
  expect(await isPaused(page)).toBe(false);
});

test("with Autoplay next episode off the next episode is not offered", async ({ page }) => {
  await page.goto(`${appAddress}#/settings/playback`);
  await screenReady(page);
  const autoplay = page.getByRole("switch", { name: words["settings.autoplay"]() });
  await autoplay.click();
  await expect(autoplay).not.toBeChecked();

  await page.goto(episode(2, 4));
  await startPlaying(page);
  await seekNearTheEnd(page);
  await expect(page.getByText(words["format.episodeLong"]({ season: 2, episode: 4, title: "Storm Signal" }), { exact: true })).toBeVisible();
  await expect(nextOffer(page)).toHaveCount(0);
});

test("Still watching? asks before a fourth episode starts, and Play takes the one it names", async ({ page }) => {
  test.setTimeout(90_000);
  await page.goto(episode(2, 1));
  await startPlaying(page);

  // Three pages started by themselves with nothing pressed; the fourth waits for an answer.
  for (const number of [2, 3, 4]) {
    await seekNearTheEnd(page);
    await expect(nextOffer(page)).toBeVisible();
    await expect(page).toHaveURL(`${appAddress}#/watch/saltmarsh-radio@2.${number}`, { timeout: 15_000 });
  }
  await seekNearTheEnd(page);
  await expect(nextOffer(page)).toBeVisible();

  const dialog = page.getByRole("dialog", { name: stillWatching });
  await expect(dialog).toBeVisible({ timeout: 15_000 });
  await expect(dialog).toContainText(words["player.stillWatchingBody"]());
  const play = dialog.getByRole("button", { name: words["action.playEpisode"]({ season: 2, episode: 5 }) });
  await expect(play).toBeFocused();
  await expect(dialog.getByRole("button", { name: words["action.backToShow"]() })).toBeVisible();

  await play.click();
  await expect(page).toHaveURL(next);
  await playingTheNewPage(page);
});

test("the end of an episode with nothing next opens the show's page", async ({ page }) => {
  await page.goto(episode(3, 1));
  await startPlaying(page);
  await page.mouse.move(120, 120);
  const timeline = page.getByRole("slider", { name: words["player.timeline"]() });
  await timeline.fill(String(Number(await timeline.getAttribute("max")) - 1));

  await expect(page).toHaveURL(`${appAddress}#/title/saltmarsh-radio`, { timeout: 15_000 });
});

test("in a short window at 200% zoom every control is inside the window and reached with the keyboard", async ({ page }) => {
  // 640 by 300 is 1280 by 600 at 200% zoom, and a phone held sideways.
  await page.setViewportSize({ width: 640, height: 300 });
  await page.goto(episode(2, 4));
  await startPlaying(page);
  await seekNearTheEnd(page);
  const offer = nextOffer(page);
  await expect(offer).toBeVisible();

  const playNow = offer.getByRole("button", { name: words["action.playNow"]() });
  const watchCredits = offer.getByRole("button", { name: words["action.watchCredits"]() });
  await expect(playNow).toBeFocused();
  await page.keyboard.press("Tab");
  await expect(watchCredits).toBeFocused();
  await page.keyboard.press("Shift+Tab");
  await expect(playNow).toBeFocused();
  expect(await insideWindow(playNow)).toBe(true);
  expect(await insideWindow(watchCredits)).toBe(true);

  // The offer is an overlay; once it closes, every control of the band is in the window and takes a press.
  await page.keyboard.press("Escape");
  await expect(offer).toBeHidden();

  const names = [
    words["action.backToShow"](),
    words["player.timeline"](),
    words["action.skipBack"]({ count: 10 }),
    words["action.pause"](),
    words["action.skipForward"]({ count: 10 }),
    words["action.mute"](),
    words["player.volume"](),
    words["action.subtitlesAndAudio"](),
    words["action.howItPlays"](),
  ];
  const reached: string[] = [];
  for (const name of names) {
    const control = page.getByRole("button", { name, exact: true }).or(page.getByRole("slider", { name, exact: true })).or(page.getByRole("link", { name, exact: true }));
    expect(await control.count(), name).toBeGreaterThan(0);
    await control.first().focus();
    expect(await insideWindow(control.first()), name).toBe(true);
    reached.push(name);
  }
  expect(reached).toEqual(names);
});
