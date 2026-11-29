// Generated from shared/contract/contract.json by shared/tools/generate.mjs. Do not edit.

export interface Device {
  credential: string;
}

export interface DeviceRequest {
  code: string;
  verifier: string;
}

export interface IdentityVersion {
  operations: readonly string[];
  version: string;
}

export interface Identity {
  release: string;
  service: string;
  versions: readonly IdentityVersion[];
}

export interface Me {
  isOperator: boolean;
}

export interface Refusal {
  action: string;
  reason: string;
  service: string;
}

export const service = "jellyscale";
export const actions = ["ask-operator", "check-address", "retry", "sign-in", "update-app"] as const;
export type Action = (typeof actions)[number];
