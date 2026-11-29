import assert from "node:assert/strict";
import test from "node:test";

import { decodeIdentity, decodeRefusal, nextAction } from "../../web/src/contract/answers.ts";
import { readJson } from "./token-source.mjs";

const contract = readJson("shared/contract/contract.json");
const cases = readJson("shared/cases/contract-tolerance.json");

function exampleAnswers() {
  const found = [];
  for (const methods of Object.values(contract.paths)) {
    for (const operation of Object.values(methods)) {
      for (const response of Object.values(operation.responses)) {
        const example = response.content?.["application/json"]?.example;
        if (example) found.push(example);
      }
    }
  }
  for (const reason of Object.values(contract["x-reasons"])) found.push(reason.example);
  return found;
}

test("every published example answer decodes", () => {
  const examples = exampleAnswers();
  assert.ok(examples.length >= 12);
  for (const example of examples) {
    if (typeof example.reason === "string") {
      assert.equal(decodeRefusal(example).reason, example.reason);
    } else if (typeof example.release === "string") {
      const identity = decodeIdentity(example);
      assert.equal(identity.release, example.release);
      assert.ok(identity.versions.length > 0);
    } else {
      assert.equal(example.openapi, "3.1.0");
    }
  }
});

test("unknown fields do not break an answer", () => {
  const vector = cases.identityWithUnknownFields;
  const identity = decodeIdentity(vector.body);
  assert.equal(identity.release, vector.release);
  assert.equal(identity.versions[0].version, vector.version);
  assert.deepEqual([...identity.versions[0].operations], vector.operations);
});

test("an unknown reason keeps its action and an unknown action becomes retry", () => {
  for (const vector of cases.refusals) {
    const refusal = decodeRefusal(vector.body);
    assert.equal(refusal.reason, vector.reason);
    assert.equal(nextAction(refusal), vector.action);
  }
});
