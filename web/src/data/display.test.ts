import assert from "node:assert/strict";
import { test } from "node:test";
import { cardLetter, factLine } from "./display.ts";

test("a card without a picture shows the letter after a leading article", () => {
  assert.equal(cardLetter("The Polyquorum"), "P");
  assert.equal(cardLetter("a Quiet Coast"), "Q");
  assert.equal(cardLetter("AN  Orchard"), "O");
});

test("a name that is only an article, or only starts like one, keeps its first letter", () => {
  assert.equal(cardLetter("The"), "T");
  assert.equal(cardLetter("A "), "A");
  assert.equal(cardLetter("Theodora"), "T");
  assert.equal(cardLetter("Anchor"), "A");
});

test("the fact line gives kind, genre, year and length or seasons, skipping any not reported", () => {
  assert.equal(factLine({ kind: "film", genre: "Drama", year: 2022, extent: "1 h 43 min" }), "Film · Drama · 2022 · 1 h 43 min");
  assert.equal(factLine({ kind: "show", genre: "Drama", year: 2018, extent: "3 seasons" }), "Show · Drama · 2018 · 3 seasons");
  assert.equal(factLine({ kind: "film", year: null }), "Film");
});
