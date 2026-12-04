// Generated from shared/contract/contract.json by shared/tools/generate.mjs. Do not edit.

export interface Chapter {
  name: string | null;
  startMs: number;
}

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

export interface Episode {
  id: string;
  lastNumber: number | null;
  name: string | null;
  number: number | null;
  ready: boolean;
  seasonName: string | null;
  seasonNumber: number;
  seasonSpecials: boolean;
  showName: string;
}

export interface EpisodeDetails {
  id: string;
  kind: string;
  lastNumber: number | null;
  name: string | null;
  number: number | null;
  ready: boolean;
  seasonId: string;
  seasonName: string | null;
  seasonNumber: number;
  seasonSpecials: boolean;
  showId: string;
  showName: string;
  versions: readonly Version[];
}

export interface Film {
  id: string;
  label: string | null;
  name: string;
  poster: string | null;
  year: number | null;
}

export interface FilmDetails {
  id: string;
  kind: string;
  label: string | null;
  name: string;
  poster: string | null;
  ready: boolean;
  versions: readonly Version[];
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

export interface Picture {
  codec: string;
  hdr: string;
  height: number;
  width: number;
}

export interface Refusal {
  action: string;
  reason: string;
  service: string;
}

export interface Season {
  episodes: readonly Episode[];
  id: string;
  name: string | null;
  number: number;
  specials: boolean;
}

export interface SeasonDetails {
  episodes: readonly Episode[];
  id: string;
  kind: string;
  name: string | null;
  number: number;
  showId: string;
  showName: string;
  specials: boolean;
}

export interface Show {
  id: string;
  name: string;
  poster: string | null;
  year: number | null;
}

export interface ShowDetails {
  id: string;
  kind: string;
  name: string;
  poster: string | null;
  seasons: readonly Season[];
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

export interface Track {
  audioDescription: boolean;
  beside: boolean;
  channels: number | null;
  codec: string;
  commentary: boolean;
  default: boolean;
  forced: boolean;
  hearingImpaired: boolean;
  id: string;
  image: boolean;
  kind: string;
  language: string | null;
  text: boolean;
  title: string | null;
}

export interface Version {
  chapters: readonly Chapter[] | null;
  id: string;
  lengthMs: number | null;
  picture: Picture | null;
  reason?: string;
  state: string;
  tracks: readonly Track[] | null;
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
