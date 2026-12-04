// Words the server or another person sends: cleaned, and isolated so their direction never reorders the words
// around them.

// Controls and direction overrides would let a name reorder or hide the words around it.
const unsafeCharacters = /[\p{Cc}؜‎‏‪-‮⁦-⁩]/gu;

export function cleanName(name: string): string {
  // Line breaks and tabs become spaces first, so the words they separate stay apart.
  return name.replace(/\s+/g, " ").replace(unsafeCharacters, "").replace(/ {2,}/g, " ").trim();
}

// A name keeps its own direction without reordering the words around it.
export function isolate(name: string): string {
  return `⁨${name}⁩`;
}

// Cleaned and isolated; nothing for words that clean to nothing.
export function untrusted(text: string | null | undefined): string | undefined {
  const cleaned = cleanName(text ?? "");
  return cleaned === "" ? undefined : isolate(cleaned);
}
