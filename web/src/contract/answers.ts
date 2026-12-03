import { actions, service, type Action, type Device, type DeviceList, type Identity, type IdentityVersion, type Me, type Refusal, type SignedInDevice, type WebDevice } from "./models.ts";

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

function version(value: unknown): IdentityVersion {
  const entry = object(value, "a version");
  return {
    version: text(field(entry, "version"), "version.version"),
    operations: array(field(entry, "operations"), "version.operations").map((item) => text(item, "an operation")),
  };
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

export function decodeDevice(body: unknown): Device {
  const answer = object(body, "the device answer");
  return { credential: text(field(answer, "credential"), "credential") };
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

export function decodeDeviceList(body: unknown): DeviceList {
  const answer = object(body, "the device list");
  return { devices: array(field(answer, "devices"), "devices").map(signedInDevice) };
}

export function decodeWebDevice(body: unknown): WebDevice {
  const answer = object(body, "the web device answer");
  return { device: signedInDevice(field(answer, "device")) };
}

export function nextAction(refusal: Refusal): Action {
  return actions.find((action) => action === refusal.action) ?? "retry";
}
