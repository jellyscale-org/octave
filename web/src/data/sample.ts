import type { DisplayTitle, HomeRow, Place } from "./display.ts";

// Invented titles and written art. Nothing here is a real film, show or picture.
function film(id: string, name: string, year: number, minutes: number, seed: number, note?: string, place?: Place): DisplayTitle {
  return { id, name, kind: "film", year, minutes, seed, note, place };
}

function show(id: string, name: string, year: number, minutes: number, seed: number, note?: string, place?: Place): DisplayTitle {
  return { id, name, kind: "show", year, minutes, seed, note, place };
}

export const sampleRows: readonly HomeRow[] = [
  {
    id: "continue-watching",
    heading: "heading.continueWatching",
    layout: "wide",
    titles: [
      show("saltmarsh-radio", "Saltmarsh Radio", 2024, 52, 0,
        "A late-night voice on a coastal station keeps a town company through a long storm.",
        { durationMinutes: 52, leftMinutes: 38, season: 2, episode: 4 }),
      film("the-long-quiet", "The Long Quiet", 2023, 116, 1,
        "Two surveyors map a valley that is about to disappear under a new reservoir.",
        { durationMinutes: 116, leftMinutes: 24 }),
      show("signal-fires", "Signal Fires", 2025, 44, 4,
        "A family of lighthouse keepers trades messages across three generations.",
        { durationMinutes: 44, leftMinutes: 12, season: 1, episode: 2 }),
      film("glasshouse", "Glasshouse", 2022, 103, 2,
        "A botanist inherits a greenhouse and the secrets its previous owner grew in it.",
        { durationMinutes: 103, leftMinutes: 51 }),
    ],
  },
  {
    id: "recently-added",
    heading: "heading.recentlyAdded",
    layout: "poster",
    titles: [
      film("northbound", "Northbound", 2026, 98, 3),
      film("paper-lanterns", "Paper Lanterns", 2025, 107, 5),
      show("a-field-in-winter", "A Field in Winter", 2024, 48, 2),
      film("halfway-to-morning", "Halfway to Morning", 2026, 121, 0),
      show("the-cartographer", "The Cartographer", 2023, 51, 4),
      film("blue-hour", "Blue Hour", 2025, 94, 1),
      show("low-tide", "Low Tide", 2026, 46, 5),
      film("night-jar", "Night Jar", 2024, 89, 3),
    ],
  },
  {
    id: "picked-for-today",
    heading: "heading.pickedForToday",
    layout: "poster",
    titles: [
      film("copper-sky", "Copper Sky", 2021, 112, 4),
      film("the-glass-sea", "The Glass Sea", 2020, 126, 2),
      show("under-the-same-roof", "Under the Same Roof", 2022, 43, 0),
      film("winter-light", "Winter Light", 2019, 101, 5),
      show("a-small-country", "A Small Country", 2023, 47, 1),
      film("second-spring", "Second Spring", 2018, 108, 3),
      film("the-far-bank", "The Far Bank", 2021, 96, 2),
      show("ember-road", "Ember Road", 2024, 49, 4),
    ],
  },
  {
    id: "highly-rated",
    heading: "heading.highlyRated",
    layout: "poster",
    titles: [
      film("quiet-weather", "Quiet Weather", 2017, 119, 5),
      film("the-old-line", "The Old Line", 2020, 104, 1),
      show("moon-through-cloud", "Moon Through Cloud", 2022, 45, 3),
      film("a-good-distance", "A Good Distance", 2016, 132, 0),
      show("the-harbour-room", "The Harbour Room", 2023, 50, 4),
      film("after-the-fern", "After the Fern", 2019, 97, 2),
    ],
  },
];

export const allSampleTitles: readonly DisplayTitle[] = sampleRows.flatMap((row) => row.titles);
