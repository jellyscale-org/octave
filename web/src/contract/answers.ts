import { actions, service, type Action, type Device, type DeviceList, type Film, type FilmList, type Identity, type IdentityVersion, type LetterList, type LetterListLetter, type Me, type Refusal, type Show, type ShowList, type SignedInDevice, type WebDevice } from "./models.ts";

function object(value: unknown, name: string): Record<string, unknown> {
  if (typeof value !== "object" || value === null || Array.isArray(value)) {
    throw new Error(`${name} is not an object`);
  }
  return value as Record<string, unknown>;
}

function array(value: unknown, name: string): unknown[] {
  if (!Array.isArray(value)) throw new Error(`${name} is not an array`);
  return value;
}

function text(value: unknown, name: string): string {
  if (typeof value !== "string") throw new Error(`${name} is not a string`);
  return value;
}

function bool(value: unknown, name: string): boolean {
  if (typeof value !== "boolean") throw new Error(`${name} is not a boolean`);
  return value;
}

function wholeNumber(value: unknown, name: string): number {
  if (typeof value !== "number" || !Number.isInteger(value)) throw new Error(`${name} is not a whole number`);
  return value;
}

// The contract matches body field names in any capitals. Two matches are ambiguous, so neither is trusted.
function field(entry: Record<string, unknown>, name: string): unknown {
  const matches = Object.entries(entry).filter(([key]) => key.toLowerCase() === name.toLowerCase());
  if (matches.length > 1) throw new Error(`${name} appears more than once in different capitals`);
  return matches[0]?.[1];
}

// Anything that does not name jellyscale is a foreign answer, to be judged by its HTTP status.
function jellyscaleAnswer(body: unknown, name: string): Record<string, unknown> {
  const answer = object(body, name);
  if (field(answer, "service") !== service) throw new Error(`${name} is not from ${service}`);
  return answer;
}

function texts(value: unknown, name: string): string[] {
  return array(value, name).map((item) => text(item, name));
}

// Operation names are map keys, kept as the server wrote them.
function optionalFields(value: unknown): Record<string, string[]> {
  const entries = Object.entries(object(value, "version.optionalFields"));
  return Object.fromEntries(entries.map(([operation, fields]) => [operation, texts(fields, `optionalFields.${operation}`)]));
}

function version(value: unknown): IdentityVersion {
  const entry = object(value, "a version");
  const optional = field(entry, "optionalFields");
  const decoded = {
    version: text(field(entry, "version"), "version.version"),
    operations: texts(field(entry, "operations"), "version.operations"),
  };
  if (optional === undefined || optional === null) return decoded;
  return { ...decoded, optionalFields: optionalFields(optional) };
}

export function decodeIdentity(body: unknown): Identity {
  const answer = jellyscaleAnswer(body, "the identity answer");
  return {
    service,
    release: text(field(answer, "release"), "release"),
    versions: array(field(answer, "versions"), "versions").map(version),
  };
}

export function decodeRefusal(body: unknown): Refusal {
  const answer = jellyscaleAnswer(body, "the refusal");
  const action = field(answer, "action");
  return {
    service,
    reason: text(field(answer, "reason"), "reason"),
    action: typeof action === "string" ? action : "retry",
  };
}

export function decodeMe(body: unknown): Me {
  const answer = object(body, "the me answer");
  return { isOperator: bool(field(answer, "isOperator"), "isOperator") };
}

function signedInDevice(value: unknown): SignedInDevice {
  const entry = object(value, "a device");
  const name = field(entry, "name");
  return {
    id: text(field(entry, "id"), "device.id"),
    app: text(field(entry, "app"), "device.app"),
    name: name === null ? null : text(name, "device.name"),
    signedInAt: text(field(entry, "signedInAt"), "device.signedInAt"),
    lastUsedAt: text(field(entry, "lastUsedAt"), "device.lastUsedAt"),
    current: bool(field(entry, "current"), "device.current"),
  };
}

export function decodeDevice(body: unknown): Device {
  const answer = object(body, "the device answer");
  const device = field(answer, "device");
  const credential = text(field(answer, "credential"), "credential");
  if (device === undefined || device === null) return { credential };
  return { credential, device: signedInDevice(device) };
}

export function decodeDeviceList(body: unknown): DeviceList {
  const answer = object(body, "the device list");
  return { devices: array(field(answer, "devices"), "devices").map(signedInDevice) };
}

export function decodeWebDevice(body: unknown): WebDevice {
  const answer = object(body, "the web device answer");
  return { device: signedInDevice(field(answer, "device")) };
}

function film(value: unknown): Film {
  const entry = object(value, "a film");
  const label = field(entry, "label");
  const year = field(entry, "year");
  const poster = field(entry, "poster");
  return {
    id: text(field(entry, "id"), "film.id"),
    name: text(field(entry, "name"), "film.name"),
    label: label === null ? null : text(label, "film.label"),
    year: year === null ? null : wholeNumber(year, "film.year"),
    poster: poster === null ? null : text(poster, "film.poster"),
  };
}

function show(value: unknown): Show {
  const entry = object(value, "a show");
  const year = field(entry, "year");
  const poster = field(entry, "poster");
  return {
    id: text(field(entry, "id"), "show.id"),
    name: text(field(entry, "name"), "show.name"),
    year: year === null ? null : wholeNumber(year, "show.year"),
    poster: poster === null ? null : text(poster, "show.poster"),
  };
}

function letter(value: unknown): LetterListLetter {
  const entry = object(value, "a letter");
  return {
    letter: text(field(entry, "letter"), "letter.letter"),
    from: text(field(entry, "from"), "letter.from"),
  };
}

export function decodeFilmList(body: unknown): FilmList {
  const answer = object(body, "the film list");
  const next = field(answer, "next");
  return {
    films: array(field(answer, "films"), "films").map(film),
    next: next === null ? null : text(next, "next"),
  };
}

export function decodeShowList(body: unknown): ShowList {
  const answer = object(body, "the show list");
  const next = field(answer, "next");
  return {
    shows: array(field(answer, "shows"), "shows").map(show),
    next: next === null ? null : text(next, "next"),
  };
}

export function decodeLetterList(body: unknown): LetterList {
  const answer = object(body, "the letter list");
  return { letters: array(field(answer, "letters"), "letters").map(letter) };
}

export function nextAction(refusal: Refusal): Action {
  return actions.find((action) => action === refusal.action) ?? "retry";
}
