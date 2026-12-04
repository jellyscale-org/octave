import assert from "node:assert/strict";
import { test } from "node:test";
import { cardLetter } from "./display.ts";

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
