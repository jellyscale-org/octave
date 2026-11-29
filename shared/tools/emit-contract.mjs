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
  object: ["type", "properties", "required"],
  array: ["type", "items", "example"],
  string: ["type", "const", "example", "pattern"],
  boolean: ["type", "example"],
};

// Guessing a type would ship a model that silently misreads the server, so stop instead.
function assertSupported(schema, name) {
  if (!Object.hasOwn(supportedKeywords, schema.type)) {
    throw new Error(`${name}: unsupported schema type in ${quote(schema)}`);
  }
  const unknown = Object.keys(schema).filter((keyword) => !supportedKeywords[schema.type].includes(keyword));
  if (unknown.length > 0) throw new Error(`${name}: unsupported schema keywords: ${unknown.join(", ")}`);
  if (schema.type === "object" && !schema.properties) throw new Error(`${name}: unsupported object without properties`);
}

function assertSupportedModel(schema, name) {
  if (schema.type !== "object") throw new Error(`${name}: unsupported model that is not an object`);
}

function constants(document) {
  const found = new Map();
  for (const schema of Object.values(document.components.schemas)) {
    for (const [key, property] of Object.entries(schema.properties ?? {})) {
      if (property.const !== undefined) found.set(key, property.const);
    }
  }
  return found;
}

function renderTypeScript(document) {
  const lines = [header];
  for (const [name, schema] of Object.entries(document.components.schemas)) {
    assertSupportedModel(schema, name);
    emitTypeScriptObject(name, schema, lines);
  }
  for (const [key, value] of constants(document)) lines.push(`export const ${key} = ${quote(value)};`);
  const actions = Object.keys(document["x-actions"]).map(quote).join(", ");
  lines.push(`export const actions = [${actions}] as const;`, "export type Action = (typeof actions)[number];", "");
  return lines.join("\n");
}

function emitTypeScriptObject(name, schema, lines) {
  assertSupported(schema, name);
  const required = new Set(schema.required ?? []);
  const fields = Object.entries(schema.properties ?? {}).map(([key, property]) => {
    const optional = required.has(key) ? "" : "?";
    const type = typeScriptType(property, nestedName(name, key), lines);
    return `  ${key}${optional}: ${type};`;
  });
  lines.push(`export interface ${name} {`, ...fields, "}", "");
}

function typeScriptType(schema, name, lines) {
  assertSupported(schema, name);
  if (schema.type === "array") return `readonly ${typeScriptType(schema.items, name, lines)}[]`;
  if (schema.type === "boolean") return "boolean";
  if (schema.type === "object") {
    emitTypeScriptObject(name, schema, lines);
    return name;
  }
  return "string";
}

function renderKotlin(document) {
  const lines = [header, "package dev.octave.contract", "", "import kotlinx.serialization.Serializable", ""];
  for (const [name, schema] of Object.entries(document.components.schemas)) {
    assertSupportedModel(schema, name);
    emitKotlinObject(name, schema, lines);
  }
  for (const [key, value] of constants(document)) lines.push(`const val ${key} = ${quote(value)}`);
  lines.push("enum class Action(val wire: String) {");
  for (const action of Object.keys(document["x-actions"])) {
    lines.push(`    ${action.replace(/[^A-Za-z0-9]+/g, "_").toUpperCase()}(${quote(action)}),`);
  }
  lines.push("}", "");
  return lines.join("\n");
}

function emitKotlinObject(name, schema, lines) {
  assertSupported(schema, name);
  const required = new Set(schema.required ?? []);
  const fields = Object.entries(schema.properties ?? {}).map(([key, property]) => {
    const type = kotlinType(property, nestedName(name, key), lines);
    const optional = required.has(key) ? "" : "? = null";
    return `    val ${key}: ${type}${optional},`;
  });
  lines.push("@Serializable", `data class ${name}(`, ...fields, ")", "");
}

function kotlinType(schema, name, lines) {
  assertSupported(schema, name);
  if (schema.type === "array") return `List<${kotlinType(schema.items, name, lines)}>`;
  if (schema.type === "boolean") return "Boolean";
  if (schema.type === "object") {
    emitKotlinObject(name, schema, lines);
    return name;
  }
  return "String";
}

export function renderContractModels(document = readJson("shared/contract/contract.json")) {
  return [
    { path: "web/src/contract/models.ts", content: renderTypeScript(document) },
    { path: "android/contract/src/main/kotlin/dev/octave/contract/Models.kt", content: renderKotlin(document) },
  ];
}
