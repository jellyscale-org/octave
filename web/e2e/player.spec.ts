import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Page } from "@playwright/test";
import { words } from "../src/words.ts";
import { appAddress, releaseAddress } from "./servers.ts";
import { watchPolicy } from "./violations.ts";

const film = `${appAddress}#/watch/glasshouse`;
const stream = `${appAddress}#/watch/saltmarsh-radio`;
const failedWords = words["reason.octave.player-failed.title"]({ kind: "show" });

const video = (page: Page) => page.locator("video");
const currentTime = (page: Page) => video(page).evaluate((element: HTMLVideoElement) => element.currentTime);
const isPaused = (page: Page) => video(page).evaluate((element: HTMLVideoElement) => element.paused);
const shownCue = (page: Page) =>
  video(page).evaluate((element: HTMLVideoElement) => {
    const showing = [...element.textTracks].find((track) => track.mode === "showing");
    const cue = showing?.activeCues?.[0];
    return cue instanceof VTTCue ? cue.text : "";
  });

// Where the browser will not start a film with sound, the player waits on Play.
async function startPlaying(page: Page) {
  const play = page.getByRole("button", { name: words["action.play"](), exact: true });
  const pause = page.getByRole("button", { name: words["action.pause"](), exact: true });
  await expect(play.or(pause)).toBeVisible();
  await expect.poll(() => video(page).evaluate((element: HTMLVideoElement) => element.readyState)).toBeGreaterThan(0);
  if (await isPaused(page)) await play.click();
  await expect.poll(() => currentTime(page)).toBeGreaterThan(0.5);
}

function requestedPaths(page: Page): string[] {
  const paths: string[] = [];
  page.on("request", (request) => paths.push(request.url()));
  return paths;
}

test("a converted stream plays, seeks and switches audio and subtitles without pausing", async ({ page }) => {
  const violations = await watchPolicy(page);
  const requested = requestedPaths(page);
  await page.goto(stream);
  await startPlaying(page);

  await page.getByRole("slider", { name: words["player.timeline"]() }).fill("20");
  await expect.poll(() => currentTime(page)).toBeGreaterThanOrEqual(20);

  await page.getByRole("button", { name: words["action.subtitlesAndAudio"]() }).click();
  const menu = page.getByRole("dialog", { name: words["heading.subtitlesAndAudio"]() });
  await expect(menu.getByRole("radio", { name: words["tracks.off"]() })).toBeFocused();

  await menu.getByRole("group", { name: words["heading.audio"]() }).getByRole("radio", { name: "French" }).check();
  await expect.poll(() => requested.some((address) => address.includes("/hls/audio-fr/"))).toBe(true);
  await menu.getByRole("group", { name: words["heading.subtitles"]() }).getByRole("radio", { name: "English" }).check();
  await expect.poll(() => shownCue(page)).toContain("English subtitle");
  expect(await isPaused(page)).toBe(false);

  await page.keyboard.press("Escape");
  await expect(menu).toBeHidden();
  await expect(page.getByRole("button", { name: words["action.subtitlesAndAudio"]() })).toBeFocused();
  expect(await violations()).toEqual([]);
});

test("an original file plays with WebVTT subtitles and the keyboard", async ({ page }) => {
  const violations = await watchPolicy(page);
  await page.goto(film);
  await startPlaying(page);

  await page.keyboard.press("c");
  await expect.poll(() => shownCue(page)).toContain("English subtitle");

  await page.keyboard.press("k");
  await expect.poll(() => isPaused(page)).toBe(true);
  const before = await currentTime(page);
  await page.keyboard.press("l");
  await expect.poll(() => currentTime(page)).toBeGreaterThan(before + 9);
  await page.keyboard.press("ArrowLeft");
  await expect.poll(() => currentTime(page)).toBeLessThan(before + 1);

  await page.keyboard.press("m");
  await expect(page.getByRole("button", { name: words["action.unmute"]() })).toBeVisible();

  await page.getByRole("button", { name: words["action.howItPlays"]() }).click();
  const facts = page.getByRole("dialog", { name: words["heading.howItPlays"]() });
  await expect(facts).toContainText(words["info.asItIs"]({ resolution: "320 × 180" }));
  // A file in Chrome or Firefox reports no audio track, frame rate or connection.
  await expect(facts.getByText(words["info.unknown"](), { exact: true })).toHaveCount(3);
  expect(await violations()).toEqual([]);
});

const hostile = [
  { name: "another origin", child: "http://localhost:4173/films/hls/video/index.m3u8" },
  { name: "a path outside the link", child: "../file/film.m3u8" },
  { name: "an escaped way out of the link", child: "video/..%2F..%2Ffile/index.m3u8" },
];

for (const { name, child } of hostile) {
  test(`a hostile playlist naming ${name} is refused before any request`, async ({ page }) => {
    const requested = requestedPaths(page);
    await page.route("**/films/hls/master.m3u8", (route) =>
      route.fulfill({
        contentType: "application/vnd.apple.mpegurl",
        body: `#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=200000,CODECS="vp09.00.10.08"\n${child}\n`,
      }),
    );
    await page.goto(stream);

    await expect(page.getByRole("alert")).toContainText(failedWords);
    await expect(page.getByRole("button", { name: words["action.tryAgain"]() })).toBeFocused();
    expect(requested.filter((address) => address.includes("film") && !address.includes("/hls/master.m3u8"))).toEqual([]);
  });
}

test("the media link never reaches the address bar or a window", async ({ page }) => {
  const requested = requestedPaths(page);
  await page.goto(stream);
  await startPlaying(page);
  const link = new URL("films/hls/master.m3u8", appAddress).href;
  const asked = () => requested.filter((address) => address === link).length;
  const before = asked();

  expect(await page.evaluate((address) => window.open(address), link)).toBeNull();
  await page.evaluate((address) => {
    window.location.href = address;
  }, link);
  await page.waitForTimeout(500);

  // A download would leave the address alone too, so the proof is that nothing asked for the link.
  expect(asked()).toBe(before);
  expect(page.url()).toBe(stream);
  expect(await page.locator("body").innerText()).not.toContain("films/");
  await expect.poll(() => currentTime(page)).toBeGreaterThan(1);
});

test("a stalled stream stops with the player's words and can be tried again", async ({ page }) => {
  test.setTimeout(60_000);
  await page.route("**/films/hls/video/seg3.m4s", () => undefined);
  await page.goto(stream);
  await startPlaying(page);

  await expect(page.getByRole("alert")).toContainText(failedWords, { timeout: 30_000 });
  await page.unroute("**/films/hls/video/seg3.m4s");
  await page.getByRole("button", { name: words["action.tryAgain"]() }).click();
  await expect.poll(() => currentTime(page), { timeout: 15_000 }).toBeGreaterThan(7);
});

test("player code loads only when a title is opened, and hls.js only for a stream", async ({ page }) => {
  const requested = requestedPaths(page);
  const loaded = (name: string) => requested.some((address) => address.includes(`/assets/${name}`));
  await page.goto(appAddress);
  await expect(page.getByRole("heading", { level: 1 }).first()).toBeVisible();
  expect(loaded("PlayerPage")).toBe(false);

  await page.goto(film);
  await startPlaying(page);
  expect(loaded("PlayerPage")).toBe(true);
  expect(loaded("streamEngine")).toBe(false);

  await page.goto(stream);
  await startPlaying(page);
  expect(loaded("streamEngine")).toBe(true);
});

test("the player has no serious or critical accessibility finding", async ({ page }) => {
  await page.goto(stream);
  await startPlaying(page);
  await page.getByRole("button", { name: words["action.subtitlesAndAudio"]() }).click();
  const results = await new AxeBuilder({ page }).analyze();
  expect(results.violations.filter((violation) => ["serious", "critical"].includes(violation.impact ?? ""))).toEqual([]);
});

test("a release build has nothing to play yet and says so", async ({ page }) => {
  await page.goto(`${releaseAddress}#/watch/glasshouse`);
  await expect(page.getByRole("alert")).toContainText(words["reason.server.nothing-to-play.title"]({ kind: "other" }));
  await expect(page.locator("video")).toHaveCount(0);
});
