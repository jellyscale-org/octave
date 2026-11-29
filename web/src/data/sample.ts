import type { DisplayTitle, Episode, HomeRow, Place, Season } from "./display.ts";

// Invented titles and written art. Nothing here is a real film, show or picture.
function film(
  id: string,
  name: string,
  year: number,
  minutes: number,
  seed: number,
  note?: string,
  place?: Place,
): DisplayTitle {
  return { id, name, kind: "film", year, minutes, seed, note, place };
}

function show(
  id: string,
  name: string,
  year: number,
  minutes: number,
  seed: number,
  note?: string,
  place?: Place,
  seasons?: readonly Season[],
): DisplayTitle {
  return { id, name, kind: "show", year, minutes, seed, note, place, seasons };
}

function episode(
  number: number,
  minutes: number,
  seed: number,
  name?: string,
  note?: string,
  place?: Place,
  watched?: boolean,
  isNew?: boolean,
): Episode {
  return { number, minutes, seed, name, note, place, watched, isNew };
}

const saltmarshSeasons: readonly Season[] = [
  { number: 1, episodes: [episode(1, 51, 0, "Low Water", "The station loses its night voice.", undefined, true), episode(2, 50, 1, "A Long Wave", undefined, undefined, true)] },
  {
    number: 2,
    episodes: [
      episode(1, 53, 2, "The Crossing", "A ferry brings a stranger into town."),
      episode(2, 49, 3, "Night Frequency", undefined, undefined, true),
      episode(3, 52, 4, "Dead Air"),
      episode(4, 52, 5, "Storm Signal", "The storm cuts the coast road.", { durationMinutes: 52, leftMinutes: 38 }),
      episode(5, 54, 0, "The Listener", undefined, undefined, false, true),
    ],
  },
  { number: 3, episodes: [episode(1, 50, 1, "After the Storm", undefined, undefined, false, true)] },
];

const signalFiresSeasons: readonly Season[] = [
  {
    number: 1,
    episodes: [
      episode(1, 45, 4, "The Beacon"),
      episode(2, 44, 5, "Three Generations", "Messages cross the water.", { durationMinutes: 44, leftMinutes: 12 }),
      episode(3, 46, 2, "The Long Night"),
    ],
  },
  { number: 2, episodes: [episode(1, 45, 3, "A New Keep", undefined, undefined, false, true)] },
];

const underTheSameRoofSeasons: readonly Season[] = [
  {
    number: 3,
    episodes: [
      episode(1, 43, 0, "The Same Door", undefined, { durationMinutes: 43, leftMinutes: 21 }),
      episode(2, 42, 1, "Another Floor"),
    ],
  },
];

const fieldInWinterSeasons: readonly Season[] = [{ number: 1, episodes: [] }];

// Six seasons take the tabs past the point where a Season button takes over.
const cartographerSeasons: readonly Season[] = Array.from({ length: 6 }, (_unused, index) => ({
  number: index + 1,
  episodes: [episode(1, 50 + index, index % 6, index === 0 ? "The First Map" : undefined)],
}));

const winterShow = show("empty-show", "The Quiet Channel", 2026, 40, 3, "A station before its first broadcast.", undefined, [{ number: 1, episodes: [] }]);

const longQuiet = film(
  "the-long-quiet",
  "The Long Quiet",
  2023,
  116,
  1,
  "Two surveyors map a valley that is about to disappear under a new reservoir.",
  { durationMinutes: 116, leftMinutes: 24 },
);
longQuiet.originalTitle = "El largo silencio";
longQuiet.audio = "Spanish 5.1";
longQuiet.subtitles = "English";
longQuiet.audioTracks = ["Spanish 5.1", "English stereo"];
longQuiet.subtitleTracks = ["English", "French"];
longQuiet.people = [
  { name: "Imani Okafor", role: "Director", seed: 1, hasPhoto: true },
  { name: "Tomas Vidal", role: "Surveyor", seed: 4, hasPhoto: true },
  { name: "Ada Ferris", role: "Sound", seed: 2, hasPhoto: false },
];

const winterLight = film("winter-light", "Winter Light", 2019, 101, 5, undefined, { durationMinutes: 101, leftMinutes: 88 });
winterLight.watched = true;

export const sampleRows: readonly HomeRow[] = [
  {
    id: "continue-watching",
    heading: "heading.continueWatching",
    layout: "wide",
    titles: [
      show("saltmarsh-radio", "Saltmarsh Radio", 2024, 52, 0,
        "A late-night voice on a coastal station keeps a town company through a long storm.",
        { durationMinutes: 52, leftMinutes: 38, season: 2, episode: 4 }, saltmarshSeasons),
      longQuiet,
      show("signal-fires", "Signal Fires", 2025, 44, 4,
        "A family of lighthouse keepers trades messages across three generations.",
        { durationMinutes: 44, leftMinutes: 12, season: 1, episode: 2 }, signalFiresSeasons),
      film("glasshouse", "Glasshouse", 2022, 103, 2,
        "A botanist inherits a greenhouse and the secrets its previous owner grew in it.",
        { durationMinutes: 103, leftMinutes: 51 }),
      film("copper-sky", "Copper Sky", 2021, 112, 4, undefined, { durationMinutes: 112, leftMinutes: 70 }),
      film("the-glass-sea", "The Glass Sea", 2020, 126, 2, undefined, { durationMinutes: 126, leftMinutes: 33 }),
      show("under-the-same-roof", "Under the Same Roof", 2022, 43, 0, undefined,
        { durationMinutes: 43, leftMinutes: 21, season: 3, episode: 1 }, underTheSameRoofSeasons),
      winterLight,
    ],
  },
  {
    id: "recently-added",
    heading: "heading.recentlyAdded",
    layout: "poster",
    titles: [
      film("northbound", "Northbound", 2026, 98, 3),
      film("paper-lanterns", "Paper Lanterns", 2025, 107, 5),
      show("a-field-in-winter", "A Field in Winter", 2024, 48, 2, undefined, undefined, fieldInWinterSeasons),
      film("halfway-to-morning", "Halfway to Morning", 2026, 121, 0),
      show("the-cartographer", "The Cartographer", 2023, 51, 4, undefined, undefined, cartographerSeasons),
      film("blue-hour", "Blue Hour", 2025, 94, 1),
      show("low-tide", "Low Tide", 2026, 46, 5, undefined, undefined, [{ number: 1, episodes: [episode(1, 46, 5, "First Light")] }]),
      film("night-jar", "Night Jar", 2024, 89, 3),
      // Also on Continue watching: one title can be in several rows.
      show("signal-fires", "Signal Fires", 2025, 44, 4, undefined,
        { durationMinutes: 44, leftMinutes: 12, season: 1, episode: 2 }, signalFiresSeasons),
      winterShow,
      film("quiet-weather", "Quiet Weather", 2017, 119, 5),
      film("the-old-line", "The Old Line", 2020, 104, 1),
      show("moon-through-cloud", "Moon Through Cloud", 2022, 45, 3),
      film("a-good-distance", "A Good Distance", 2016, 132, 0),
      show("the-harbour-room", "The Harbour Room", 2023, 50, 4),
    ],
  },
];

export const allSampleTitles: readonly DisplayTitle[] = sampleRows.flatMap((row) => row.titles);

// This pretend server declares what it can do. A real server must say so too before these actions show.
export const sampleCapabilities = {
  placeActions: true,
  keepPlaceWhenMarking: true,
  markWholeShow: false,
};
