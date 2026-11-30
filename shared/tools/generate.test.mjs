import assert from "node:assert/strict";
import test from "node:test";

import { renderAndroidStrings } from "./emit-words-android.mjs";
import { findStale } from "./generate.mjs";
import { readJson } from "./token-source.mjs";
import { wordEntries } from "./word-source.mjs";
import { words } from "../../web/src/words.ts";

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
