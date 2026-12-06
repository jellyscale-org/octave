import assert from "node:assert/strict";
import test from "node:test";

import { findFailures, isExceptedPath } from "./spelling.mjs";
import { readJson } from "./token-source.mjs";

const { exceptions } = readJson("shared/tools/spelling.json");

test("a British viewer word fails and names its American form", () => {
  const failures = findFailures([{ where: "shared/words/vocabulary.en.json.messages.settings.licences", text: "Licences" }]);
  assert.equal(failures.length, 1);
  assert.match(failures[0], /'Licences' is British; write license/);
});

test("British spellings are caught in any form, inside identifiers too", () => {
  const text = "Customise the colours; it was cancelled, normalised and greyed out in keptColour";
  const words = findFailures([{ where: "sample", text }]).map((failure) => failure.match(/'(.+)'/)[1]);
  assert.deepEqual(words.sort(), ["Colour", "Customise", "cancelled", "colours", "greyed", "normalised"]);
});

test("American spellings and look-alike words pass", () => {
  const text = "Licenses, color, behavior, center, catalog, gray, canceled. Promise, realistic, emphasis, cancellation, analyses, hour, genre";
  assert.deepEqual(findFailures([{ where: "sample", text }]), []);
});

test("an exception keeps its spelling", () => {
  const text = "Play Colour Me Kubrick";
  const titleException = { word: "Colour Me Kubrick", reason: "A film's title." };
  assert.equal(findFailures([{ where: "sample", text }]).length, 1);
  assert.deepEqual(findFailures([{ where: "sample", text }], [titleException]), []);
  assert.ok(isExceptedPath("android/app-tv/src/main/assets/licences/okhttp.txt", exceptions));
  assert.ok(!isExceptedPath("android/app-tv/src/main/kotlin/Settings.kt", exceptions));
});
