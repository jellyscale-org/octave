import assert from "node:assert/strict";
import test from "node:test";

import { decodeIdentity, decodeRefusal, nextAction } from "../../web/src/contract/answers.ts";
import { renderContractModels } from "./emit-contract.mjs";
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

test("unknown fields and other capitals do not break an identity answer", () => {
  for (const vector of cases.identities) {
    const identity = decodeIdentity(vector.body);
    assert.equal(identity.release, vector.release, vector.name);
    assert.equal(identity.versions[0].version, vector.version, vector.name);
    assert.deepEqual([...identity.versions[0].operations], vector.operations, vector.name);
  }
});

test("a refusal keeps its reason and gives an action this release can follow", () => {
  for (const vector of cases.refusals) {
    const refusal = decodeRefusal(vector.body);
    assert.equal(refusal.reason, vector.reason, vector.name);
    assert.equal(nextAction(refusal), vector.action, vector.name);
  }
});

test("foreign and ambiguous answers are rejected", () => {
  for (const vector of cases.rejectedIdentities) {
    assert.throws(() => decodeIdentity(vector.body), vector.name);
  }
  for (const vector of cases.rejectedRefusals) {
    assert.throws(() => decodeRefusal(vector.body), vector.name);
  }
});

test("a schema the models cannot express stops generation", () => {
  const unsupported = [
    { type: "integer" },
    { type: "boolean" },
    { type: "number" },
    { $ref: "#/components/schemas/Other" },
    { type: "string", enum: ["one"] },
    { allOf: [{ type: "string" }] },
    { oneOf: [{ type: "string" }] },
    { anyOf: [{ type: "string" }] },
    { type: ["string", "null"] },
    { type: "object" },
  ];
  for (const schema of unsupported) {
    for (const property of [schema, { type: "array", items: schema }]) {
      const model = { type: "object", properties: { value: property } };
      const document = { components: { schemas: { Model: model } }, "x-actions": {} };
      assert.throws(() => renderContractModels(document), /unsupported/, JSON.stringify(property));
    }
  }
  for (const model of [{ type: "string" }, { type: "object", properties: {}, additionalProperties: true }]) {
    const document = { components: { schemas: { Model: model } }, "x-actions": {} };
    assert.throws(() => renderContractModels(document), /unsupported/, JSON.stringify(model));
  }
});
