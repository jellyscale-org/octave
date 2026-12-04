import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import type { Episode, FilmDetails, Season, Track, Version } from "../contract/models.ts";
import {
  episodeAction,
  episodeNotReady,
  episodeTitle,
  lengthMinutes,
  namedTracks,
  notReadyVersions,
  orderedEpisodes,
  orderedSeasons,
  readyVersions,
  seasonAt,
  seasonLabel,
  trackNames,
  versionNames,
  versionProblem,
} from "./titleDetails.ts";

interface ContractDocument {
  paths: Record<string, { get: { responses: Record<string, { content?: { "application/json"?: { examples?: Record<string, { value: unknown }> } } }> } }>;
}

const contract: ContractDocument = JSON.parse(readFileSync(new URL("../../../shared/contract/contract.json", import.meta.url), "utf8"));
const film = contract.paths["/api/{version}/titles/{titleId}"]?.get.responses["200"]?.content?.["application/json"]?.examples?.film?.value as FilmDetails;

function track(fields: Partial<Track>): Track {
  return {
    id: "track", kind: "audio", codec: "aac", language: "eng", title: null, channels: 2, text: false, image: false,
    beside: false, default: false, forced: false, hearingImpaired: false, audioDescription: false, commentary: false, ...fields,
  };
}

function version(width: number, hdr = "sdr"): Version {
  return { id: `v${width}`, state: "ready", lengthMs: 6_000_000, chapters: [], tracks: [], picture: { codec: "hevc", width, height: 0, hdr } };
}

function episode(fields: Partial<Episode>): Episode {
  return {
    id: "episode", number: 1, lastNumber: null, name: null, ready: true, seasonName: null, seasonNumber: 1,
    seasonSpecials: false, showName: "The Harbour", ...fields,
  };
}

test("the contract's film plays its one ready version, named by its picture, and says why the other can't", () => {
  const ready = readyVersions(film.versions);
  assert.equal(ready.length, 1);
  assert.deepEqual(versionNames(ready, false), ["4K"]);
  assert.deepEqual(versionNames(ready, true), ["4K HDR10"]);
  assert.equal(lengthMinutes(ready[0]), 95);
  assert.deepEqual(notReadyVersions(film.versions).map(versionProblem), ["Couldn’t be read. It will be tried again."]);
  assert.deepEqual(namedTracks(ready[0], "audio").map((named) => named.name), ["English 5.1"]);
  assert.deepEqual(namedTracks(ready[0], "subtitle").map((named) => named.name), ["English, for the deaf or hard of hearing"]);
});

test("versions alike are numbered in the server's order, and each kind not ready says why", () => {
  assert.deepEqual(versionNames([version(1920), version(3840, "dolby-vision"), version(1920), version(1280), version(720)], true), [
    "1080p", "4K Dolby Vision", "1080p (2)", "720p", "SD",
  ]);
  const problems = [
    { state: "waiting" }, { state: "failed", reason: "limit" }, { state: "failed", reason: "not-a-video" },
    { state: "failed", reason: "no-picture" }, { state: "unsupported" },
  ].map((fields) => versionProblem({ ...version(0), ...fields, lengthMs: null, picture: null, tracks: null, chapters: null }));
  assert.deepEqual(problems, ["Not ready yet", "Couldn’t be read in full", "Not a video", "Has no picture", "A disc image or folder, which can’t play here"]);
  assert.equal(lengthMinutes({ ...version(0), lengthMs: null }), undefined);
});

test("tracks named alike take the file's own title, and are numbered only when still alike", () => {
  const names = trackNames([
    track({ channels: 6 }),
    track({ channels: 6, title: "Director’s commentary" }),
    track({ channels: 6 }),
    track({ language: null, channels: 1 }),
    track({ language: "fre", channels: 2, audioDescription: true }),
    track({ language: "spa", commentary: true }),
  ]);
  assert.deepEqual(names, [
    "English 5.1", "Director’s commentary", "English 5.1 (2)", "Undetermined language mono",
    "French stereo, audio description", "Spanish stereo, commentary",
  ]);
  assert.deepEqual(trackNames([track({ kind: "subtitle", channels: null, forced: true })]), ["English, signs and foreign words only"]);
});

test("episodes say their numbers, their own name, or that they have none, and the action names what plays", () => {
  assert.equal(episodeTitle(episode({ number: 4, lastNumber: 5 })), "Episodes 4 and 5");
  assert.equal(episodeTitle(episode({ number: 4, lastNumber: 6 })), "Episodes 4 to 6");
  assert.equal(episodeTitle(episode({ number: 4 })), "Episode 4");
  assert.equal(episodeTitle(episode({ number: null })), "Unnumbered episode");
  assert.equal(episodeTitle(episode({ number: null, name: "Pilot" })), "Pilot");
  assert.equal(episodeAction(episode({ number: 4 }), true), "Resume episode 4");
  assert.equal(episodeAction(episode({ number: 4 }), false, 2), "Play season 2, episode 4");
  assert.equal(episodeAction(episode({ number: 4, lastNumber: 5 }), true), "Resume episodes 4 and 5");
  assert.equal(episodeAction(episode({ number: null, name: "Pilot" }), true), "Resume “Pilot”");
  assert.equal(episodeAction(episode({ number: null }), false), "Play the unnumbered episode");
  assert.equal(episodeNotReady(episode({ number: 4 })), "Episode 4 isn’t ready to play yet.");
});

test("unnumbered episodes follow the numbered ones, specials come last, and an address finds its season", () => {
  const order = orderedEpisodes([episode({ id: "pilot", number: null }), episode({ id: "two", number: 2 }), episode({ id: "one", number: 1 })]);
  assert.deepEqual(order.map((item) => item.id), ["one", "two", "pilot"]);
  const seasons: Season[] = [
    { id: "specials", number: 0, name: null, specials: true, episodes: [] },
    { id: "one", number: 1, name: null, specials: false, episodes: [] },
    { id: "three", number: 3, name: "The Last Winter", specials: false, episodes: [] },
  ];
  const ordered = orderedSeasons(seasons);
  assert.deepEqual(ordered.map(seasonLabel), ["Season 1", "The Last Winter", "Specials"]);
  assert.equal(seasonAt(ordered, "2")?.id, "one");
  assert.equal(seasonAt(ordered, "specials")?.id, "specials");
  assert.equal(seasonAt(ordered, undefined)?.id, "one");
});
