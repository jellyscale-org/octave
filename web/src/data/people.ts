import { samplePeople } from "./sample.ts";
import { sessionState, subscribeSession } from "../signIn/session.ts";

// Vite replaces this at build time, so a release build drops the sample module entirely.
const useSample = import.meta.env.DEV || import.meta.env.VITE_SAMPLE_DATA === "true";

export interface Profile {
  id: string;
  // Null when the server gives none, as for a web sign-in today.
  name: string | null;
}

// Controls and direction overrides would let a name reorder or hide the words around it.
const unsafeCharacters = /[\p{Cc}؜‎‏‪-‮⁦-⁩]/gu;

export function cleanName(name: string): string {
  return name.replace(unsafeCharacters, "").replace(/\s+/g, " ").trim();
}

// Inside a sentence, a name keeps its own direction without reordering the words around it.
export function isolate(name: string): string {
  return `⁨${name}⁩`;
}

// The one sign-in a browser holds. The server gives no account name or id yet: it stays unnamed, with a fixed id.
export const signedInPerson: Profile = { id: "web", name: null };

// Who is signed in on this browser: the web holds one sign-in; a sample build invents its people.
export function signedInPeople(): readonly Profile[] {
  if (useSample) return samplePeople().map((person) => ({ id: person.id, name: cleanName(person.name) }));
  return sessionState().status === "signed-in" ? [signedInPerson] : [];
}

export const subscribePeople = subscribeSession;
