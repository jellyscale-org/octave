const header = `<?xml version="1.0" encoding="utf-8"?>
<!-- Generated from shared/words/ by shared/tools/generate.mjs. Do not edit. -->
`;

function escapeAndroid(text) {
  const escaped = text
    .replace(/\\/g, "\\\\")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
  return /^[?@]/.test(escaped) ? `\\${escaped}` : escaped;
}

// The source is ICU; android.icu.text.MessageFormat formats it with a named-argument map.
export function renderAndroidStrings(entries) {
  const lines = [header, "<resources>"];
  for (const entry of entries) {
    lines.push(`  <string name="${entry.resource}">${escapeAndroid(entry.template)}</string>`);
  }
  lines.push("</resources>", "");
  return lines.join("\n");
}
