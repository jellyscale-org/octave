# Testing

## Historical failures

### Android TV: a season's first card had no focus when Left and Down arrived together

`android/app-tv/src/test/kotlin/dev/octave/tv/ShowPageTest.kt`, "downStraightAfterMovingAlongTheTabsEntersTheNewSeason", failed on the `android-tv-release-apk` job, twice on a branch and once on `main`, at the assertion that focus reached the season's first card. It passed five reruns on this machine without `main`'s newest changes, and passed pinned to one core.

Cause unverified. The test asserted focus in the frame the two presses came back in, while the page draws the row before the card takes focus, so a runner that draws between them can leave the card unfocused.

Fix: the test waits for focus on the card instead of asserting it in the same frame. A press the app really dropped still fails, once the wait runs out.

### Web: Home showed row errors before every list had answered

`web/e2e/home-server.spec.ts`, "a refusal with nothing to try again shows its words and no Try again", failed once in Chrome on `main` with a strict-mode violation: two alerts on the page.

Cause: when Continue watching and Films were refused before Shows answered, Home showed each row's error, then replaced them with its one whole-page message once Shows was refused too. A viewer saw the words jump and a screen reader announced more than one alert. A strict-mode violation in a Playwright assertion fails at once instead of retrying, so the test failed whenever it looked inside that moment.

Fix: while lists asked together (Home opening, or Home's own Try again) are still answering, a row's error waits as a placeholder. A single row's Try again ends the wait, so other rows' errors stay where they are. A list that never answers fails when the client stops waiting, which ends the wait. Tests hold one list's answer to prove each case.
