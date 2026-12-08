# Testing

## Historical failures

### Android TV: the focus gate lost a focus read after a Down on Home

`dev.octave.tv.FocusTest`, `thirdRun` (seed 3), tap 120 of 500 failed on `emulator-5556` through `android/app-tv/scripts/focus-gate.sh` with "LOST focus right after KEYCODE_DPAD_DOWN" on Home. The failure screenshot showed the ring already drawn on The Long Quiet. The same seed then passed alone (471.9 s) with no code change, and a cold-booted full gate passed (`OK (3 tests)`, 1,461.6 s).

Cause: the gate's `focusRightAfterKey` (`android/app-tv/src/androidTest/kotlin/dev/octave/tv/Remote.kt`) reads the accessibility tree after the key and once more 10 ms later (`TREE_AGAIN_MILLIS`). After a Down that moves the page to the next row, the tree can take longer than 10 ms to report a focus the app has already drawn. This was a harness race, not focus lost in the app.

Fix: none. The retry stays at 10 ms and the race is recorded here rather than closed by the passing rerun. A wider retry window, or a read each frame until one answers, would cover it; the gate's settled check after every step still catches focus that is really lost.

### Android TV: a season's first card had no focus when Left and Down arrived together

`android/app-tv/src/test/kotlin/dev/octave/tv/ShowPageTest.kt`, "downStraightAfterMovingAlongTheTabsEntersTheNewSeason", failed on the `android-tv-release-apk` job, twice on a branch and once on `main`, at the assertion that focus reached the season's first card. It passed five reruns on this machine without `main`'s newest changes, and passed pinned to one core.

Cause unverified. The test asserted focus in the frame the two presses came back in, while the page draws the row before the card takes focus, so a runner that draws between them can leave the card unfocused.

Fix: the test waits for focus on the card instead of asserting it in the same frame. A press the app really dropped still fails, once the wait runs out.

### Web: Home showed row errors before every list had answered

`web/e2e/home-server.spec.ts`, "a refusal with nothing to try again shows its words and no Try again", failed once in Chrome on `main` with a strict-mode violation: two alerts on the page.

Cause: when Continue watching and Films were refused before Shows answered, Home showed each row's error, then replaced them with its one whole-page message once Shows was refused too. A viewer saw the words jump and a screen reader announced more than one alert. A strict-mode violation in a Playwright assertion fails at once instead of retrying, so the test failed whenever it looked inside that moment.

Fix: while lists asked together (Home opening, or Home's own Try again) are still answering, a row's error waits as a placeholder. A single row's Try again ends the wait, so other rows' errors stay where they are. A list that never answers fails when the client stops waiting, which ends the wait. Tests hold one list's answer to prove each case.
