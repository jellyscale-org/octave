import { writeFileSync } from "node:fs";
import { join } from "node:path";

import { readJson, root } from "./token-source.mjs";

const pinPath = "shared/contract/source.json";
const pin = readJson(pinPath);
const [commit = pin.commit] = process.argv.slice(2);
const base = `https://raw.githubusercontent.com/jellyscale-org/jellyscale/${commit}/internal/contract/v1/`;

async function fragment(name) {
  const response = await fetch(`${base}${name}`);
  if (!response.ok) throw new Error(`Cannot read ${name} at ${commit}: HTTP ${response.status}`);
  return response.json();
}

// jellyscale marshals its joined document with Go's encoding/json: object keys
// in byte order and HTML characters escaped. Match it so the pin is the served bytes.
function canonical(value) {
  if (Array.isArray(value)) return value.map(canonical);
  if (value && typeof value === "object") {
    return Object.fromEntries(Object.keys(value).sort().map((key) => [key, canonical(value[key])]));
  }
  return value;
}

function stringify(value) {
  return JSON.stringify(value)
    .replace(/</g, "\\u003c")
    .replace(/>/g, "\\u003e")
    .replace(/&/g, "\\u0026")
    .replace(/\u2028/g, "\\u2028")
    .replace(/\u2029/g, "\\u2029");
}

function joinFragments(fragments) {
  const document = { ...fragments[0] };
  for (const part of fragments.slice(1)) {
    for (const path of Object.entries(part.paths ?? {})) {
      document.paths ??= {};
      document.paths[path[0]] = { ...document.paths[path[0]], ...path[1] };
    }
    for (const section of ["x-reasons", "x-actions"]) {
      if (part[section]) document[section] = { ...document[section], ...part[section] };
    }
    for (const schema of Object.entries(part.components?.schemas ?? {})) {
      document.components ??= {};
      document.components.schemas ??= {};
      document.components.schemas[schema[0]] = schema[1];
    }
  }
  return canonical(document);
}

const fragments = await Promise.all(pin.fragments.map(fragment));
writeFileSync(join(root, "shared/contract/contract.json"), `${stringify(joinFragments(fragments))}\n`);
if (commit !== pin.commit) {
  writeFileSync(join(root, pinPath), `${JSON.stringify({ ...pin, commit }, null, 2)}\n`);
}
console.log(`pinned the contract served at jellyscale ${commit}`);
