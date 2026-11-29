import { messageArguments, parseMessage } from "./icu.mjs";
import { readJson } from "./token-source.mjs";

function reasonEntries(reasons) {
  const entries = [];
  for (const group of ["server", "octave"]) {
    for (const [key, reason] of Object.entries(reasons[group])) {
      entries.push({ key: `reason.${group}.${key}.title`, template: reason.title });
      if (reason.body) entries.push({ key: `reason.${group}.${key}.body`, template: reason.body });
      for (const action of reason.actions) {
        if (action.sentence) entries.push({ key: `reason.action.${key}.sentence`, template: action.sentence });
      }
    }
  }
  return entries;
}

export function wordEntries() {
  const vocabulary = readJson("shared/words/vocabulary.en.json");
  const reasons = readJson("shared/words/reasons.en.json");
  const entries = [
    ...Object.entries(vocabulary.messages).map(([key, template]) => ({ key, template })),
    ...reasonEntries(reasons),
  ];
  const resources = new Set();
  for (const entry of entries) {
    const nodes = parseMessage(entry.template, entry.key);
    entry.resource = entry.key
      .replace(/([a-z0-9])([A-Z])/g, "$1_$2")
      .replace(/[^A-Za-z0-9_]/g, "_")
      .toLowerCase();
    if (resources.has(entry.resource)) throw new Error(`two words share the Android name ${entry.resource}`);
    resources.add(entry.resource);
    entry.nodes = nodes;
    entry.arguments = messageArguments(nodes);
  }
  const declared = new Set(Object.keys(reasons.arguments));
  for (const entry of entries) {
    if (!entry.key.startsWith("reason.")) continue;
    for (const name of entry.arguments.keys()) {
      if (!declared.has(name)) throw new Error(`${entry.key} uses an undeclared reason argument '${name}'`);
    }
  }
  return entries;
}
