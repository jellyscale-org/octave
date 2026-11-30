import assert from "node:assert/strict";
import test from "node:test";

import { checkColorPairs, contrastRatio } from "./contrast.mjs";
import { renderAndroidStrings } from "./emit-words-android.mjs";
import { findContrastFailures, findStale } from "./generate.mjs";
import { readJson, resolveFor } from "./token-source.mjs";
import { wordEntries } from "./word-source.mjs";
import { words } from "../../web/src/words.ts";

const base = { appearance: "dark", formFactor: "phone", contrast: "standard", motion: "full" };

test("resolves aliases and modifiers from the one source", () => {
  const dark = resolveFor(base);
  assert.equal(dark.get("ref.color.ink.900").hex, "#0e1335");
  assert.equal(dark.get("sys.color.ground").hex, "#0e1335");
  assert.deepEqual(dark.get("sys.type.body").fontFamily, ["Noto Sans", "sans-serif"]);

  const highContrast = resolveFor({ ...base, contrast: "more" });
  assert.equal(highContrast.get("sys.color.text.secondary").hex, highContrast.get("sys.color.text.primary").hex);
  assert.equal(highContrast.get("sys.color.text.tertiary").hex, highContrast.get("sys.color.text.primary").hex);
  assert.equal(highContrast.get("sys.color.line.subtle").hex, highContrast.get("sys.color.line.strong").hex);

  const reduced = resolveFor({ ...base, motion: "reduced" });
  for (const role of ["focus", "enter", "exit", "crossfade"]) {
    assert.equal(reduced.get(`sys.motion.duration.${role}`).value, 0);
  }
  for (const role of ["dwell", "patience", "linger"]) {
    assert.deepEqual(reduced.get(`sys.motion.duration.${role}`), dark.get(`sys.motion.duration.${role}`));
  }

  const tv = resolveFor({ ...base, formFactor: "tv", appearance: "light" });
  assert.equal(tv.get("sys.color.ground").hex, "#101010");
});

test("contrast uses the WCAG ratio", () => {
  assert.equal(contrastRatio("#ffffff", "#000000"), 21);
});

test("a colour pair below its threshold is refused", () => {
  const pairs = {
    thresholds: { text: 4.5 },
    pairs: [{ kind: "text", foreground: "ink", background: "paper", where: "a test pair" }],
  };
  const tokens = new Map([
    ["ink", { hex: "#888888" }],
    ["paper", { hex: "#ffffff" }],
  ]);
  const failures = checkColorPairs(pairs, [{ label: "test", formFactor: "phone", tokens }]);
  assert.equal(failures.length, 1);
  assert.match(failures[0], /below 4.5:1/);
});

test("the contrast gate checks the higher-contrast variants", () => {
  const pairs = {
    thresholds: { text: 22 },
    pairs: [{ kind: "text", foreground: "sys.color.text.primary", background: "sys.color.ground", where: "an impossible threshold" }],
  };
  const failures = findContrastFailures(pairs);
  assert.ok(failures.some((failure) => failure.includes(" more)")));
});

test("a hand edit makes the generated file stale", () => {
  const outputs = [{ path: "web/src/tokens.css", content: "from the generator" }];
  assert.deepEqual(findStale(outputs, () => "from the generator"), []);
  assert.deepEqual(findStale(outputs, () => "hand edited"), ["web/src/tokens.css"]);
});

test("the catalog gives every word an Android name", () => {
  const entries = wordEntries();
  assert.ok(entries.length > 100);
  for (const entry of entries) {
    assert.match(entry.resource, /^[a-z][a-z0-9_]*$/);
  }
});

test("Android string resources escape text and keep the message intact", () => {
  const template = 'Use <{name}> & "quotes" with {count, plural, one {# film} other {# films}}';
  const xml = renderAndroidStrings([{ resource: "sample", template }]);
  assert.match(xml, /Use &lt;\{name\}&gt; &amp; &quot;quotes&quot;/);
  assert.match(xml, /one \{# film\} other \{# films\}/);
  assert.doesNotMatch(xml, /<\{/);
});

test("web words say time left and running time as the cases require", () => {
  for (const entry of readJson("shared/words/time-left.en.json").cases) {
    const left = entry.hours === 0 ? words["format.minutesLeft"]({ minutes: entry.minutes }) : words["format.hoursMinutesLeft"]({ hours: entry.hours, minutes: entry.minutes });
    const running = words["format.duration"]({ hours: entry.hours, minutes: entry.minutes });
    assert.equal(left, entry.timeLeft);
    assert.equal(running, entry.duration);
  }
});

test("web words say episode labels as the cases require", () => {
  for (const entry of readJson("shared/words/episode-labels.en.json").cases) {
    const labels = { season: entry.season, episode: entry.episode, title: entry.title };
    assert.equal(words["format.episodeShort"](labels), entry.short);
    assert.equal(words["format.episodeLong"](labels), entry.long);
    assert.equal(words["format.episodeUntitled"]({ episode: entry.episode }), entry.untitled);
    assert.equal(words["action.resumeEpisode"](labels), entry.resume);
    assert.equal(words["action.playEpisode"](labels), entry.play);
  }
});

test("web words choose plural, exact and select forms", () => {
  assert.equal(words["format.filmCount"]({ count: 1204 }), "1,204 films");
  assert.equal(words["format.filmCount"]({ count: 1 }), "1 film");
  assert.equal(words["format.duration"]({ hours: 0, minutes: 52 }), "52 min");
  assert.equal(words["signIn.failedBody"]({ serverNamed: "yes", serverName: "Fernhill" }), "Try again. If it keeps happening, tell whoever runs Fernhill.");
  assert.equal(words["signIn.failedBody"]({ serverNamed: "other" }), "Try again. If it keeps happening, tell whoever runs the server.");
  assert.equal(words["reason.octave.unknown-reason.title"]({ serverNamed: "yes", serverName: "Fernhill" }), "Fernhill couldn’t do that.");
});
