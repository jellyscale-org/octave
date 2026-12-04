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

export interface Person {
  name: string;
  role: string;
  hasPhoto?: boolean;
  seed: number;
}

export interface Episode {
  number: number;
  name?: string;
  note?: string;
  minutes: number;
  seed: number;
  // A 16:9 still's address; without one the row keeps the placeholder tone.
  still?: string;
  place?: Place;
  watched?: boolean;
  isNew?: boolean;
}

export interface EpisodeAt {
  season: Season;
  episode: Episode;
}

export interface Season {
  number?: number;
  episodes: readonly Episode[];
}

// Picture addresses: a 16:9 picture and a 2:3 poster, each optional.
export interface TitleArt {
  wide?: string;
  poster?: string;
}

export interface DisplayTitle {
  id: string;
  art?: TitleArt;
  name: string;
  kind: "film" | "show";
  year: number;
  minutes: number;
  seed: number;
  note?: string;
  place?: Place;
  originalTitle?: string;
  audio?: string;
  subtitles?: string;
  audioTracks?: readonly string[];
  subtitleTracks?: readonly string[];
  people?: readonly Person[];
  watched?: boolean;
  seasons?: readonly Season[];
  added?: number;
  // Known only from the server's list: no running time, seasons or history, and no page of its own yet.
  listOnly?: boolean;
}

export interface HomeRow {
  id: string;
  heading: PlainWordKey;
  layout: "wide" | "poster";
  titles: readonly DisplayTitle[];
}

// Name order leaves out a leading article, as the server's does; a name that is only an article keeps it.
export function withoutArticle(name: string): string {
  return name.replace(/^(the|a|an)\s+/i, "") || name;
}

// The letter a card without a picture shows: the one the title is filed under.
export function cardLetter(name: string): string | undefined {
  return Array.from(withoutArticle(name))[0];
}

export function timeLeft(place: Place): string {
  if (place.leftMinutes < 60) return words["format.minutesLeft"]({ minutes: String(place.leftMinutes) });
  const hours = String(Math.floor(place.leftMinutes / 60));
  const minutes = String(place.leftMinutes % 60);
  return words["format.hoursMinutesLeft"]({ hours, minutes });
}

export function durationWord(minutes: number): string {
  return words["format.duration"]({ hours: Math.floor(minutes / 60), minutes: String(minutes % 60) });
}

export function titleMeta(title: DisplayTitle, hasPlace = true): string {
  const place = hasPlace ? title.place : undefined;
  if (place?.season !== undefined && place.episode !== undefined) {
    return words["format.episodeShort"]({ season: place.season, episode: place.episode });
  }
  if (title.kind === "film") return durationWord(title.minutes);
  return words["format.seasonCount"]({ count: title.seasons?.length ?? 1 });
}

// A title page's one meta line: the year, then a film's running time or a show's seasons.
export function titleFacts(title: DisplayTitle): string {
  const detail = title.kind === "film"
    ? durationWord(title.minutes)
    : words["format.seasonCount"]({ count: title.seasons?.length ?? 1 });
  return words["format.titleMeta"]({ year: title.year, detail });
}

// This episode and every one after it, in the order the player plays them.
export function episodesFrom(title: DisplayTitle, from: EpisodeAt): EpisodeAt[] {
  const all = (title.seasons ?? []).flatMap((season) => season.episodes.map((episode) => ({ season, episode })));
  const start = all.findIndex((entry) => entry.episode === from.episode);
  return start < 0 ? [] : all.slice(start);
}

export function cardName(title: DisplayTitle, hasPlace = true): string {
  const meta = titleMeta(title, hasPlace);
  if (!title.place || !hasPlace) return `${title.name} ${meta}`;
  return `${title.name} ${meta}, ${timeLeft(title.place)}`;
}

export function seasonName(season: Season): string {
  if (season.number === undefined) return words["format.specials"]();
  return words["format.season"]({ season: season.number });
}

export function seasonPath(title: DisplayTitle, season: Season): string {
  if (season.number === undefined) return `/title/${title.id}/season/specials`;
  return `/title/${title.id}/season/${season.number}`;
}

export function findSeason(title: DisplayTitle, seasonId: string | undefined): Season {
  const seasons = title.seasons ?? [];
  const fallback = title.place?.season;
  const wanted = seasonId ?? (fallback === undefined ? undefined : String(fallback));
  if (wanted === "specials") return seasons.find((season) => season.number === undefined) ?? seasons[0] ?? { episodes: [] };
  const number = Number(wanted);
  const numbered = seasons.filter((season) => season.number !== undefined);
  if (!Number.isFinite(number) || numbered.length === 0) return seasons[0] ?? { episodes: [] };
  // A season that isn't there shows the nearest one, so an old address still lands close.
  const distance = (season: Season) => Math.abs((season.number ?? 0) - number);
  return numbered.reduce((nearest, season) => (distance(season) < distance(nearest) ? season : nearest));
}

export function episodeName(episode: Episode): string {
  return episode.name ?? words["format.episodeUntitled"]({ episode: episode.number });
}

export function episodeLabel(season: Season, episode: Episode): string {
  if (season.number === undefined) return words["format.episodeUntitled"]({ episode: episode.number });
  return words["format.seasonEpisode"]({ season: season.number, episode: episode.number });
}

export function episodeMeta(episode: Episode, hasPlace: boolean): string {
  if (episode.place && hasPlace) return words["state.youStoppedHere"]({ timeLeft: timeLeft(episode.place) });
  if (episode.isNew) return words["format.newWithDuration"]({ duration: durationWord(episode.minutes) });
  return durationWord(episode.minutes);
}

export function episodeKey(title: DisplayTitle, season: Season, episode: Episode): string {
  return `${title.id}@${season.number ?? "specials"}.${episode.number}`;
}

export function nextEpisode(title: DisplayTitle): { season: Season; episode: Episode } | undefined {
  for (const season of title.seasons ?? []) {
    const current = season.episodes.find((episode) => episode.place);
    if (current) return { season, episode: current };
  }
  const [first] = title.seasons ?? [];
  const [firstEpisode] = first?.episodes ?? [];
  if (!first || !firstEpisode) return undefined;
  return { season: first, episode: firstEpisode };
}

export function placeEpisode(title: DisplayTitle): { season: Season; episode: Episode } | undefined {
  const place = title.place;
  if (place?.season === undefined || place.episode === undefined) return undefined;
  const season = title.seasons?.find((item) => item.number === place.season);
  const episode = season?.episodes.find((item) => item.number === place.episode);
  return season && episode ? { season, episode } : undefined;
}

// A poster in Films or Shows says the year of a film and the seasons of a show.
// A fact the server didn't report is left out.
export function posterMeta(title: DisplayTitle): string {
  if (title.listOnly) return title.year ? String(title.year) : "";
  if (title.kind === "film") return String(title.year);
  return words["format.seasonCount"]({ count: title.seasons?.length ?? 1 });
}

// What a title's own card stands for: a show with a place stands for that episode.
export function placeKey(title: DisplayTitle): string {
  const current = placeEpisode(title);
  return current ? episodeKey(title, current.season, current.episode) : title.id;
}

export function placeWatched(title: DisplayTitle): boolean | undefined {
  const current = placeEpisode(title);
  return current ? current.episode.watched : title.watched;
}
