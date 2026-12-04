import assert from "node:assert/strict";
import test from "node:test";

import { decodeDevice, decodeDeviceList, decodeFilmList, decodeIdentity, decodeLetterList, decodeMe, decodeRefusal, decodeShowList, decodeWebDevice, nextAction } from "../../web/src/contract/answers.ts";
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
      assert.deepEqual(identity.versions[0].optionalFields, example.versions[0].optionalFields);
    } else if (schema === "#/components/schemas/Me") {
      assert.equal(decodeMe(example).isOperator, example.isOperator);
    } else if (schema === "#/components/schemas/Device") {
      const device = decodeDevice(example);
      assert.equal(device.credential, example.credential);
      assert.equal(device.device?.id, example.device.id);
    } else if (schema === "#/components/schemas/DeviceList") {
      const list = decodeDeviceList(example);
      assert.equal(list.devices.length, example.devices.length);
      assert.equal(list.devices[0].id, example.devices[0].id);
    } else if (schema === "#/components/schemas/WebDevice") {
      assert.equal(decodeWebDevice(example).device.id, example.device.id);
    } else if (schema === "#/components/schemas/FilmList") {
      const list = decodeFilmList(example);
      assert.equal(list.films.length, example.films.length);
      assert.equal(list.films[0].id, example.films[0].id);
      assert.equal(list.films[0].year, example.films[0].year);
      assert.equal(list.next, example.next);
    } else if (schema === "#/components/schemas/ShowList") {
      const list = decodeShowList(example);
      assert.equal(list.shows.length, example.shows.length);
      assert.equal(list.shows[0].id, example.shows[0].id);
      assert.equal(list.shows[0].year, example.shows[0].year);
      assert.equal(list.next, example.next);
    } else if (schema === "#/components/schemas/LetterList") {
      const list = decodeLetterList(example);
      assert.equal(list.letters.length, example.letters.length);
      assert.equal(list.letters[0].letter, example.letters[0].letter);
      assert.equal(list.letters[0].from, example.letters[0].from);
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

test("optional parts of the identity and device answers decode in any capitals, or stay absent", () => {
  const identity = decodeIdentity({
    service: "jellyscale",
    release: "1.0.0",
    versions: [
      { version: "v1", operations: ["createDevice"], OPTIONALFIELDS: { createDevice: ["name"] } },
      { version: "v2", operations: [] },
    ],
  });
  assert.deepEqual(identity.versions[0].optionalFields, { createDevice: ["name"] });
  assert.equal(identity.versions[1].optionalFields, undefined);
  assert.throws(() => decodeIdentity({ service: "jellyscale", release: "1", versions: [{ version: "v1", operations: [], optionalFields: { createDevice: "name" } }] }), /not an array/);

  const signedIn = { id: "one", app: "web", name: null, signedInAt: "now", lastUsedAt: "now", current: true };
  assert.equal(decodeDevice({ credential: "secret", Device: signedIn }).device?.id, "one");
  assert.equal(decodeDevice({ credential: "secret" }).device, undefined);
  assert.throws(() => decodeDevice({ credential: "secret", device: { id: "one" } }), /not a string/);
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

test("references, nullable strings, maps and formats keep their wire types in both models", () => {
  const document = {
    components: {
      schemas: {
        Owner: {
          type: "object",
          required: ["name"],
          properties: { name: { type: ["string", "null"] } },
        },
        Holder: {
          type: "object",
          properties: {
            owner: { $ref: "#/components/schemas/Owner" },
            owners: { type: "array", items: { $ref: "#/components/schemas/Owner" } },
            counts: { type: "object", additionalProperties: { type: "array", items: { type: "string" } } },
            seen: { type: "string", format: "date-time", description: "When it was seen." },
          },
        },
      },
    },
    "x-actions": {},
  };
  const outputs = renderContractModels(document);
  const typescript = outputs.find((output) => output.path.endsWith("models.ts")).content;
  const kotlin = outputs.find((output) => output.path.endsWith("Models.kt")).content;
  assert.match(typescript, /name: string \| null;/);
  assert.match(typescript, /owner\?: Owner;/);
  assert.match(typescript, /owners\?: readonly Owner\[\];/);
  assert.match(typescript, /counts\?: Readonly<Record<string, readonly string\[\]>>;/);
  assert.match(typescript, /seen\?: string;/);
  assert.match(kotlin, /val name: String\?,/);
  assert.match(kotlin, /val owner: Owner\? = null,/);
  assert.match(kotlin, /val owners: List<Owner>\? = null,/);
  assert.match(kotlin, /val counts: Map<String, List<String>>\? = null,/);
});

test("integers and nullable integers keep their wire types in both models", () => {
  const document = {
    components: {
      schemas: {
        Counted: {
          type: "object",
          required: ["count", "year"],
          properties: {
            count: { type: "integer" },
            year: { type: ["integer", "null"] },
          },
        },
      },
    },
    "x-actions": {},
  };
  const outputs = renderContractModels(document);
  const typescript = outputs.find((output) => output.path.endsWith("models.ts")).content;
  const kotlin = outputs.find((output) => output.path.endsWith("Models.kt")).content;
  assert.match(typescript, /count: number;/);
  assert.match(typescript, /year: number \| null;/);
  assert.match(kotlin, /val count: Int,/);
  assert.match(kotlin, /val year: Int\?,/);
});

test("a schema the models cannot express stops generation", () => {
  const unsupported = [
    { type: "number" },
    { type: ["string", "integer"] },
    { $ref: "other.json#/owner" },
    { type: "string", enum: ["one"] },
    { allOf: [{ type: "string" }] },
    { oneOf: [{ type: "string" }] },
    { anyOf: [{ type: "string" }] },
    { type: "object" },
    { type: "object", properties: { name: { type: "string" } }, additionalProperties: { type: "string" } },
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
