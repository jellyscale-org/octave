import assert from "node:assert/strict";
import test from "node:test";

import { decodeDevice, decodeIdentity, decodeMe, decodeRefusal, nextAction } from "../../web/src/contract/answers.ts";
import { renderContractModels } from "./emit-contract.mjs";
import { readJson } from "./token-source.mjs";

const contract = readJson("shared/contract/contract.json");
const cases = readJson("shared/cases/contract-tolerance.json");

function exampleAnswers() {
  const found = [];
  for (const methods of Object.values(contract.paths)) {
    for (const operation of Object.values(methods)) {
      for (const response of Object.values(operation.responses)) {
        const answer = response.content?.["application/json"];
        if (answer?.example) found.push({ schema: answer.schema?.$ref, example: answer.example });
      }
    }
  }
  for (const reason of Object.values(contract["x-reasons"])) {
    found.push({ schema: "#/components/schemas/Refusal", example: reason.example });
  }
  return found;
}

test("every published example answer decodes", () => {
  const examples = exampleAnswers();
  assert.ok(examples.length >= 12);
  for (const { schema, example } of examples) {
    if (schema === "#/components/schemas/Refusal") {
      const refusal = decodeRefusal(example);
      assert.equal(refusal.reason, example.reason);
      assert.equal(nextAction(refusal), example.action);
    } else if (schema === "#/components/schemas/Identity") {
      const identity = decodeIdentity(example);
      assert.equal(identity.release, example.release);
      assert.ok(identity.versions.length > 0);
    } else if (schema === "#/components/schemas/Me") {
      assert.equal(decodeMe(example).isOperator, example.isOperator);
    } else if (schema === "#/components/schemas/Device") {
      assert.equal(decodeDevice(example).credential, example.credential);
    } else {
      assert.equal(example.openapi, "3.1.0");
    }
  }
});

test("a boolean answer keeps its wire type", () => {
  assert.equal(decodeMe({ ISOPERATOR: true }).isOperator, true);
  for (const value of ["true", 1, null, {}]) {
    assert.throws(() => decodeMe({ isOperator: value }), /not a boolean/);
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

test("booleans and string patterns keep their types in both models", () => {
  const document = {
    components: {
      schemas: {
        Sample: {
          type: "object",
          required: ["flag", "token"],
          properties: {
            flag: { type: "boolean" },
            token: { type: "string", pattern: "^[a-z]+$" },
          },
        },
      },
    },
    "x-actions": {},
  };
  const outputs = renderContractModels(document);
  const typescript = outputs.find((output) => output.path.endsWith("models.ts")).content;
  const kotlin = outputs.find((output) => output.path.endsWith("Models.kt")).content;
  assert.match(typescript, /flag: boolean;/);
  assert.match(typescript, /token: string;/);
  assert.match(kotlin, /val flag: Boolean,/);
  assert.match(kotlin, /val token: String,/);
});

test("a schema the models cannot express stops generation", () => {
  const unsupported = [
    { type: "integer" },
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
