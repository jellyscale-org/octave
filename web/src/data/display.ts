import { words } from "../words.ts";

// Keys whose word needs no values: headings and one-line copy.
export type PlainWordKey = {
  [Key in keyof typeof words]: Parameters<(typeof words)[Key]> extends [] ? Key : never;
}[keyof typeof words];

export interface Place {
  durationMinutes: number;
  leftMinutes: number;
  season?: number;
  episode?: number;
}

export interface DisplayTitle {
  id: string;
  name: string;
  kind: "film" | "show";
  year: number;
  minutes: number;
  seed: number;
  note?: string;
  place?: Place;
}

export interface HomeRow {
  id: string;
  heading: PlainWordKey;
  layout: "wide" | "poster";
  titles: readonly DisplayTitle[];
}

export function timeLeft(place: Place): string {
  if (place.leftMinutes < 60) return words["format.minutesLeft"]({ minutes: String(place.leftMinutes) });
  const hours = String(Math.floor(place.leftMinutes / 60));
  const minutes = String(place.leftMinutes % 60);
  return words["format.hoursMinutesLeft"]({ hours, minutes });
}

export function titleMeta(title: DisplayTitle): string {
  const place = title.place;
  if (place?.season !== undefined && place.episode !== undefined) {
    return words["format.episodeShort"]({ season: place.season, episode: place.episode });
  }
  if (title.kind === "film") {
    const hours = Math.floor(title.minutes / 60);
    const minutes = String(title.minutes % 60);
    return words["format.duration"]({ hours, minutes });
  }
  return words["format.seasonCount"]({ count: 1 });
}

export function cardName(title: DisplayTitle): string {
  const meta = titleMeta(title);
  if (!title.place) return `${title.name} ${meta}`;
  return `${title.name} ${meta}, ${timeLeft(title.place)}`;
}
