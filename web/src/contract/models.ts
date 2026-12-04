// Generated from shared/contract/contract.json by shared/tools/generate.mjs. Do not edit.

export interface Device {
  credential: string;
  device?: SignedInDevice;
}

export interface DeviceList {
  devices: readonly SignedInDevice[];
}

export interface DeviceRequest {
  code: string;
  name?: string;
  verifier: string;
}

export interface Film {
  id: string;
  label: string | null;
  name: string;
  poster: string | null;
  year: number | null;
}

export interface FilmList {
  films: readonly Film[];
  next: string | null;
}

export interface IdentityVersion {
  operations: readonly string[];
  optionalFields?: Readonly<Record<string, readonly string[]>>;
  version: string;
}

export interface Identity {
  release: string;
  service: string;
  versions: readonly IdentityVersion[];
}

export interface LetterListLetter {
  from: string;
  letter: string;
}

export interface LetterList {
  letters: readonly LetterListLetter[];
}

export interface Me {
  isOperator: boolean;
}

export interface Refusal {
  action: string;
  reason: string;
  service: string;
}

export interface Show {
  id: string;
  name: string;
  poster: string | null;
  year: number | null;
}

export interface ShowList {
  next: string | null;
  shows: readonly Show[];
}

export interface SignedInDevice {
  app: string;
  current: boolean;
  id: string;
  lastUsedAt: string;
  name: string | null;
  signedInAt: string;
}

export interface WebDevice {
  device: SignedInDevice;
}

export interface WebSignInRequest {
  code: string;
  name?: string;
  pageKey: string;
}

export const service = "jellyscale";
export const actions = ["ask-operator", "check-address", "reload", "retry", "sign-in", "update-app"] as const;
export type Action = (typeof actions)[number];
