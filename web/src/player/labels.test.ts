import assert from "node:assert/strict";
import { test } from "node:test";
import { languageName, languageNames, trackLabels } from "./labels.ts";

test("a region or script names a track only where another track of that language differs", () => {
  assert.equal(languageName("por-BR"), "Portuguese");
  assert.deepEqual(languageNames(["por-BR"]), ["Portuguese"]);
  assert.deepEqual(languageNames(["sk-SK"]), ["Slovak"]);
  assert.deepEqual(languageNames(["por-BR", "por-PT"]), ["Brazilian Portuguese", "European Portuguese"]);
  assert.deepEqual(languageNames(["zho-Hant", "zho-Hans"]), ["Traditional Chinese", "Simplified Chinese"]);
  assert.deepEqual(languageNames(["por-BR", "por-BR"]), ["Portuguese", "Portuguese"]);
});

test("an unknown or missing code keeps its name and never crashes", () => {
  assert.deepEqual(languageNames([null, "und", "not-a-code"]), [
    "Undetermined language", "Undetermined language", "Undetermined language",
  ]);
});

test("a mark stays after the language, including where a script tells tracks apart", () => {
  assert.deepEqual(trackLabels([
    { language: "eng", forced: true },
    { language: "eng", forDeaf: true },
  ]), ["English, signs and foreign words only", "English, for the deaf or hard of hearing"]);
  assert.deepEqual(trackLabels([{ language: "zho-Hant" }, { language: "zho-Hans" }]), [
    "Traditional Chinese", "Simplified Chinese",
  ]);
  assert.deepEqual(trackLabels([{ language: "zho-Hant", forced: true }, { language: "zho-Hans" }]), [
    "Traditional Chinese, signs and foreign words only", "Simplified Chinese",
  ]);
});

test("alike tracks in the player keep one name each", () => {
  assert.deepEqual(trackLabels([{ language: "eng" }, { language: "eng" }]), ["English", "English (2)"]);
});
