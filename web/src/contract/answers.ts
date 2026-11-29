import { actions, type Action, type Identity, type IdentityVersion, type Refusal } from "./models.ts";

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

function version(value: unknown): IdentityVersion {
  const entry = object(value, "a version");
  return {
    version: text(entry.version, "version.version"),
    operations: array(entry.operations, "version.operations").map((item) => text(item, "an operation")),
  };
}

export function decodeIdentity(body: unknown): Identity {
  const answer = object(body, "the identity answer");
  return {
    service: text(answer.service, "service"),
    release: text(answer.release, "release"),
    versions: array(answer.versions, "versions").map(version),
  };
}

export function decodeRefusal(body: unknown): Refusal {
  const answer = object(body, "the refusal");
  return {
    service: text(answer.service, "service"),
    reason: text(answer.reason, "reason"),
    action: text(answer.action, "action"),
  };
}

export function nextAction(refusal: Refusal): Action {
  return actions.find((action) => action === refusal.action) ?? "retry";
}
