import { readJson } from "./token-source.mjs";

const header = "// Generated from shared/contract/contract.json by shared/tools/generate.mjs. Do not edit.\n";

function capitalize(value) {
  return value[0].toUpperCase() + value.slice(1);
}

function nestedName(parent, key) {
  const singular = key.endsWith("s") ? key.slice(0, -1) : key;
  return parent + capitalize(singular);
}

function quote(value) {
  return JSON.stringify(value);
}

const supportedKeywords = {
  object: ["type", "properties", "required", "additionalProperties", "oneOf", "example", "description"],
  array: ["type", "items", "example", "description"],
  string: ["type", "const", "enum", "example", "pattern", "format", "description"],
  boolean: ["type", "example", "description"],
  integer: ["type", "example", "minimum", "description"],
  number: ["type", "example", "description"],
};

// A string's enum stays a plain string: the contract's sets of values are open.
// The contract marks a field that may be null as ["string", "null"], ["integer", "null"] or
// ["array", "null"]; no other union is modelled.
function schemaType(schema, name) {
  if (!Array.isArray(schema.type)) return schema.type;
  const union = [...schema.type].sort().join();
  if (union === "null,string") return "string";
  if (union === "integer,null") return "integer";
  if (union === "array,null") return "array";
  throw new Error(`${name}: unsupported schema type in ${quote(schema)}`);
}

function isNullable(schema) {
  return Array.isArray(schema.type);
}

// The contract marks a reference that may be null as oneOf with a null beside it.
function nullableReference(schema) {
  const options = schema.oneOf;
  if (!Array.isArray(options) || options.length !== 2) return null;
  const reference = options.find((option) => Object.hasOwn(option, "$ref"));
  const absent = options.find((option) => option.type === "null");
  if (!reference || !absent) return null;
  return reference;
}

function referenceName(schema, document) {
  const prefix = "#/components/schemas/";
  const name = schema.$ref?.startsWith(prefix) ? schema.$ref.slice(prefix.length) : "";
  if (!name || !document.components?.schemas?.[name]) {
    throw new Error(`unsupported reference ${quote(schema.$ref)}`);
  }
  return name;
}

// An object may say which of its optional fields come together; the model keeps them all optional.
function isFieldChoice(schema) {
  return schema.type === "object" && schema.oneOf.every((option) => Object.keys(option).join() === "required");
}

// Guessing a type would ship a model that silently misreads the server, so stop instead.
function assertSupported(schema, name, document) {
  if (Object.hasOwn(schema, "$ref")) {
    const unknown = Object.keys(schema).filter((keyword) => keyword !== "$ref");
    if (unknown.length > 0) throw new Error(`${name}: unsupported schema keywords: ${unknown.join(", ")}`);
    return;
  }
  if (Object.hasOwn(schema, "oneOf") && !isFieldChoice(schema)) {
    const reference = nullableReference(schema);
    if (!reference) throw new Error(`${name}: unsupported schema in ${quote(schema)}`);
    referenceName(reference, document);
    return;
  }
  const type = schemaType(schema, name);
  if (!Object.hasOwn(supportedKeywords, type)) {
    throw new Error(`${name}: unsupported schema type in ${quote(schema)}`);
  }
  const unknown = Object.keys(schema).filter((keyword) => !supportedKeywords[type].includes(keyword));
  if (unknown.length > 0) throw new Error(`${name}: unsupported schema keywords: ${unknown.join(", ")}`);
  if (type === "object" && !schema.properties && !schema.additionalProperties) {
    throw new Error(`${name}: unsupported object without properties`);
  }
  // A map type would drop the named fields, and a record type the other keys.
  if (type === "object" && schema.properties && schema.additionalProperties) {
    throw new Error(`${name}: unsupported object with both properties and additionalProperties`);
  }
  if (type === "object" && schema.additionalProperties) assertSupported(schema.additionalProperties, name, document);
}

function assertSupportedModel(schema, name) {
  if (schema.type !== "object") throw new Error(`${name}: unsupported model that is not an object`);
}

// A name that means one thing in every model keeps its value as a constant; a name that means
// something else in another model, such as a title's kind, has no single value and is left out.
function constants(document) {
  const found = new Map();
  const differing = new Set();
  for (const schema of Object.values(document.components.schemas)) {
    for (const [key, property] of Object.entries(schema.properties ?? {})) {
      if (property.const === undefined || differing.has(key)) continue;
      if (found.has(key) && found.get(key) !== property.const) {
        found.delete(key);
        differing.add(key);
        continue;
      }
      found.set(key, property.const);
    }
  }
  return found;
}

function renderTypeScript(document) {
  const lines = [header];
  for (const [name, schema] of Object.entries(document.components.schemas)) {
    assertSupportedModel(schema, name);
    emitTypeScriptObject(name, schema, lines, document);
  }
  for (const [key, value] of constants(document)) lines.push(`export const ${key} = ${quote(value)};`);
  const actions = Object.keys(document["x-actions"]).map(quote).join(", ");
  lines.push(`export const actions = [${actions}] as const;`, "export type Action = (typeof actions)[number];", "");
  return lines.join("\n");
}

function emitTypeScriptObject(name, schema, lines, document) {
  assertSupported(schema, name, document);
  const required = new Set(schema.required ?? []);
  const fields = Object.entries(schema.properties ?? {}).map(([key, property]) => {
    const optional = required.has(key) ? "" : "?";
    const type = typeScriptType(property, nestedName(name, key), lines, document);
    return `  ${key}${optional}: ${type};`;
  });
  lines.push(`export interface ${name} {`, ...fields, "}", "");
}

function typeScriptType(schema, name, lines, document) {
  if (Object.hasOwn(schema, "$ref")) return referenceName(schema, document);
  assertSupported(schema, name, document);
  const nullable = nullableReference(schema);
  if (nullable) return `${referenceName(nullable, document)} | null`;
  const type = schemaType(schema, name);
  if (type === "array") {
    const list = `readonly ${typeScriptType(schema.items, name, lines, document)}[]`;
    return isNullable(schema) ? `${list} | null` : list;
  }
  if (type === "boolean") return "boolean";
  if (type === "object" && schema.additionalProperties) {
    return `Readonly<Record<string, ${typeScriptType(schema.additionalProperties, name, lines, document)}>>`;
  }
  if (type === "object") {
    emitTypeScriptObject(name, schema, lines, document);
    return name;
  }
  if (type === "number") return "number";
  if (type === "integer") return isNullable(schema) ? "number | null" : "number";
  return isNullable(schema) ? "string | null" : "string";
}

function renderKotlin(document) {
  const lines = [header, "package dev.octave.contract", "", "import kotlinx.serialization.Serializable", ""];
  for (const [name, schema] of Object.entries(document.components.schemas)) {
    assertSupportedModel(schema, name);
    emitKotlinObject(name, schema, lines, document);
  }
  for (const [key, value] of constants(document)) lines.push(`const val ${key} = ${quote(value)}`);
  lines.push("enum class Action(val wire: String) {");
  for (const action of Object.keys(document["x-actions"])) {
    lines.push(`    ${action.replace(/[^A-Za-z0-9]+/g, "_").toUpperCase()}(${quote(action)}),`);
  }
  lines.push("}", "");
  return lines.join("\n");
}

// Kotlin's hard keywords: a field of that name is written in backticks, which keeps its wire name.
const kotlinKeywords = new Set(
  ("as break class continue do else false for fun if in interface is null object package return super this throw " +
    "true try typealias typeof val var when while").split(" "),
);

function kotlinName(key) {
  return kotlinKeywords.has(key) ? `\`${key}\`` : key;
}

function emitKotlinObject(name, schema, lines, document) {
  assertSupported(schema, name, document);
  const required = new Set(schema.required ?? []);
  const fields = Object.entries(schema.properties ?? {}).map(([key, property]) => {
    const type = kotlinType(property, nestedName(name, key), lines, document);
    const optional = required.has(key) ? "" : type.endsWith("?") ? " = null" : "? = null";
    return `    val ${kotlinName(key)}: ${type}${optional},`;
  });
  lines.push("@Serializable", `data class ${name}(`, ...fields, ")", "");
}

function kotlinType(schema, name, lines, document) {
  if (Object.hasOwn(schema, "$ref")) return referenceName(schema, document);
  assertSupported(schema, name, document);
  const nullable = nullableReference(schema);
  if (nullable) return `${referenceName(nullable, document)}?`;
  const type = schemaType(schema, name);
  if (type === "array") {
    const list = `List<${kotlinType(schema.items, name, lines, document)}>`;
    return isNullable(schema) ? `${list}?` : list;
  }
  if (type === "boolean") return "Boolean";
  if (type === "object" && schema.additionalProperties) {
    return `Map<String, ${kotlinType(schema.additionalProperties, name, lines, document)}>`;
  }
  if (type === "object") {
    emitKotlinObject(name, schema, lines, document);
    return name;
  }
  if (type === "number") return "Double";
  if (type === "integer") return isNullable(schema) ? "Int?" : "Int";
  return isNullable(schema) ? "String?" : "String";
}

export function renderContractModels(document = readJson("shared/contract/contract.json")) {
  return [
    { path: "web/src/contract/models.ts", content: renderTypeScript(document) },
    { path: "android/contract/src/main/kotlin/dev/octave/contract/Models.kt", content: renderKotlin(document) },
  ];
}
