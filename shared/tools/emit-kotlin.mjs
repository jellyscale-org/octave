import { isDeepStrictEqual } from "node:util";

import { resolveFor } from "./token-source.mjs";

const header = "// Generated from shared/tokens/ by shared/tools/generate.mjs. Do not edit.\n";
const outputDirectory = "android/design/src/main/kotlin/dev/octave/design";

const baseConfigurations = [
  { name: "PhoneDark", appearance: "dark", formFactor: "phone" },
  { name: "PhoneLight", appearance: "light", formFactor: "phone" },
  { name: "TabletDark", appearance: "dark", formFactor: "tablet" },
  { name: "TabletLight", appearance: "light", formFactor: "tablet" },
  { name: "TvDark", appearance: "dark", formFactor: "tv" },
];

const variants = [
  { suffix: "MoreContrast", contrast: "more", motion: "full" },
  { suffix: "ReducedMotion", contrast: "standard", motion: "reduced" },
  { suffix: "MoreContrastReducedMotion", contrast: "more", motion: "reduced" },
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

function numberType(value) {
  return Number.isInteger(value) ? "Int" : "Double";
}

function kotlinType(value) {
  if (isColor(value)) return "String";
  if (isDimension(value)) return numberType(value.value);
  if (Array.isArray(value)) return value.every((item) => typeof item === "number") ? "FloatArray" : "String";
  if (typeof value === "number") return numberType(value);
  if (typeof value === "boolean") return "Boolean";
  return "String";
}

function emitInterfaceValue(name, value, lines) {
  if (isColor(value)) {
    lines.push(`  val ${name}: String`);
    if ((value.alpha ?? 1) < 1) lines.push(`  val ${name}Alpha: ${numberType(value.alpha)}`);
    return;
  }
  if (isDimension(value)) {
    lines.push(`  val ${name}: ${numberType(value.value)}`);
    return;
  }
  if (Array.isArray(value)) {
    lines.push(`  val ${name}: ${kotlinType(value)}`);
    return;
  }
  if (value && typeof value === "object") {
    for (const [key, child] of Object.entries(value)) {
      emitInterfaceValue(`${name}${camel(key)[0].toUpperCase() + camel(key).slice(1)}`, child, lines);
    }
    return;
  }
  lines.push(`  val ${name}: ${kotlinType(value)}`);
}

function emitValue(name, value, lines, declaration) {
  if (isColor(value)) {
    lines.push(`  ${declaration} ${name} = "${value.hex.toLowerCase()}"`);
    if ((value.alpha ?? 1) < 1) lines.push(`  ${declaration} ${name}Alpha = ${value.alpha}`);
    return;
  }
  if (isDimension(value)) {
    const units = name.startsWith("refBreakpoint") ? "CSS px on web, dp on Android" : "dp on handheld, canvas px on TV";
    lines.push(`  ${declaration} ${name} = ${value.value} // ${value.unit} (${units})`);
    return;
  }
  if (Array.isArray(value)) {
    if (value.every((item) => typeof item === "number")) {
      const factors = value.map((item) => `${item}f`).join(", ");
      lines.push(`  ${declaration} ${name} = floatArrayOf(${factors})`);
    } else {
      lines.push(`  ${declaration} ${name} = "${value.join(", ")}"`);
    }
    return;
  }
  if (value && typeof value === "object") {
    for (const [key, child] of Object.entries(value)) {
      emitValue(`${name}${camel(key)[0].toUpperCase() + camel(key).slice(1)}`, child, lines, declaration);
    }
    return;
  }
  const literal = typeof value === "string" ? `"${value}"` : String(value);
  lines.push(`  ${declaration} ${name} = ${literal}`);
}

function resolve(configuration) {
  return resolveFor({
    appearance: configuration.appearance,
    formFactor: configuration.formFactor,
    contrast: configuration.contrast,
    motion: configuration.motion,
  });
}

function renderInterface(configuration) {
  const tokens = resolve({ ...configuration, contrast: "standard", motion: "full" });
  const lines = [
    header,
    "package dev.octave.design",
    "",
    `/** Every token in the resolved ${configuration.name} design configuration. */`,
    `interface ${configuration.name}Tokens {`,
  ];
  const sorted = [...tokens].sort(([first], [second]) => first.localeCompare(second));
  for (const [path, value] of sorted) {
    emitInterfaceValue(pathName(path), value, lines);
  }
  lines.push("}", "");
  return { path: `${outputDirectory}/${configuration.name}Tokens.kt`, content: lines.join("\n") };
}

function renderVariant(lines, configuration, variant, baseTokens) {
  const tokens = resolve({ ...configuration, contrast: variant.contrast, motion: variant.motion });
  const name = `OctaveTokens${configuration.name}${variant.suffix}`;
  lines.push(
    "",
    `/** Resolved design tokens for ${name}. */`,
    `object ${name} : ${configuration.name}Tokens by OctaveTokens${configuration.name} {`,
  );
  const changed = [...tokens]
    .filter(([path, value]) => !isDeepStrictEqual(baseTokens.get(path), value))
    .sort(([first], [second]) => first.localeCompare(second));
  for (const [path, value] of changed) {
    emitValue(pathName(path), value, lines, "override val");
  }
  lines.push("}");
}

function renderConfiguration(configuration) {
  const baseTokens = resolve({ ...configuration, contrast: "standard", motion: "full" });
  const lines = [
    header,
    "package dev.octave.design",
    "",
    `/** Resolved design tokens for ${configuration.name}. */`,
    `object OctaveTokens${configuration.name} : ${configuration.name}Tokens {`,
  ];
  const sorted = [...baseTokens].sort(([first], [second]) => first.localeCompare(second));
  for (const [path, value] of sorted) {
    emitValue(pathName(path), value, lines, "override val");
  }
  lines.push("}");
  for (const variant of variants) {
    renderVariant(lines, configuration, variant, baseTokens);
  }
  lines.push("");
  const fileName = `OctaveTokens${configuration.name}.kt`;
  return { path: `${outputDirectory}/${fileName}`, content: lines.join("\n") };
}

export function renderKotlin() {
  return baseConfigurations.flatMap((configuration) => [renderInterface(configuration), renderConfiguration(configuration)]);
}
