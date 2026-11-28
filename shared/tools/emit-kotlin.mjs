import { resolveFor } from "./token-source.mjs";

const header = "// Generated from shared/tokens/ by shared/tools/generate.mjs. Do not edit.\n";

const configurations = [
  { name: "PhoneDark", appearance: "dark", formFactor: "phone" },
  { name: "PhoneLight", appearance: "light", formFactor: "phone" },
  { name: "TabletDark", appearance: "dark", formFactor: "tablet" },
  { name: "TabletLight", appearance: "light", formFactor: "tablet" },
  { name: "TvDark", appearance: "dark", formFactor: "tv" },
];

function camel(value) {
  const parts = value.replace(/([a-z0-9])([A-Z])/g, "$1 $2").split(/[- ]/);
  return parts.map((part, index) => (index === 0 ? part : part[0].toUpperCase() + part.slice(1))).join("");
}

function pathName(path) {
  return path
    .split(".")
    .map((segment, index) => {
      const value = camel(segment);
      return index === 0 ? value : value[0].toUpperCase() + value.slice(1);
    })
    .join("");
}

function isColor(value) {
  return value && typeof value === "object" && typeof value.hex === "string";
}

function isDimension(value) {
  return value && typeof value === "object" && typeof value.value === "number" && typeof value.unit === "string";
}

function emitValue(name, value, lines) {
  if (isColor(value)) {
    lines.push(`  const val ${name} = "${value.hex.toLowerCase()}"`);
    if ((value.alpha ?? 1) < 1) lines.push(`  const val ${name}Alpha = ${value.alpha}`);
    return;
  }
  if (isDimension(value)) {
    lines.push(`  const val ${name} = ${value.value} // ${value.unit} (dp on handheld, canvas px on TV)`);
    return;
  }
  if (Array.isArray(value)) {
    if (value.every((item) => typeof item === "number")) {
      const factors = value.map((item) => `${item}f`).join(", ");
      lines.push(`  val ${name} = floatArrayOf(${factors})`);
    } else {
      lines.push(`  const val ${name} = "${value.join(", ")}"`);
    }
    return;
  }
  if (value && typeof value === "object") {
    for (const [key, child] of Object.entries(value)) {
      emitValue(`${name}${camel(key)[0].toUpperCase() + camel(key).slice(1)}`, child, lines);
    }
    return;
  }
  const literal = typeof value === "string" ? `"${value}"` : String(value);
  lines.push(`  const val ${name} = ${literal}`);
}

function renderConfiguration(configuration) {
  const tokens = resolveFor({
    appearance: configuration.appearance,
    formFactor: configuration.formFactor,
    contrast: "standard",
    motion: "full",
  });
  const lines = [
    header,
    "package dev.octave.design",
    "",
    `/** Resolved design tokens for ${configuration.name}. */`,
    `object OctaveTokens${configuration.name} {`,
  ];
  const sorted = [...tokens].sort(([first], [second]) => first.localeCompare(second));
  for (const [path, value] of sorted) {
    emitValue(pathName(path), value, lines);
  }
  lines.push("}", "");
  const fileName = `OctaveTokens${configuration.name}.kt`;
  return {
    path: `android/design/src/main/kotlin/dev/octave/design/${fileName}`,
    content: lines.join("\n"),
  };
}

export function renderKotlin() {
  return configurations.map(renderConfiguration);
}
