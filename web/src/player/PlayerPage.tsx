import { useEffect, useMemo, useState } from "react";
import { useLocation, useParams, useSearchParams } from "react-router";
import { episodeName, placeEpisode, type DisplayTitle, type Episode, type Season } from "../data/display.ts";
import { sampleSource } from "../data/films.ts";
import { findTitle } from "../data/home.ts";
import { listsFromServer } from "../data/serverLists.ts";
import { useViewer } from "../data/viewer.tsx";
import { takePlayerStart } from "../data/who.ts";
import { words } from "../words.ts";
import { CantPlay } from "./CantPlay.tsx";
import { Player } from "./Player.tsx";
import { ServerPlayer } from "./ServerPlayer.tsx";
import "./player.css";
import "./timeline.css";
import "./panels.css";

// The episode the address names, or else the one the viewer's place is in.
function chosenEpisode(title: DisplayTitle, search: URLSearchParams): { season: Season; episode: Episode } | undefined {
  const seasonId = search.get("season");
  const number = search.get("episode");
  if (!seasonId || !number) return placeEpisode(title);
  const season = title.seasons?.find((item) => String(item.number ?? "specials") === seasonId);
  const episode = season?.episodes.find((item) => String(item.number) === number);
  if (!season || !episode) return undefined;
  return { season, episode };
}

// "Season 2, episode 4: Night Shift" on the band, under the show's name.
function episodeLine(title: DisplayTitle, search: URLSearchParams): string | undefined {
  if (title.kind !== "show") return undefined;
  const chosen = chosenEpisode(title, search);
  if (!chosen) return undefined;
  const { season, episode } = chosen;
  if (season.number === undefined) return episodeName(episode);
  if (!episode.name) return words["format.seasonEpisode"]({ season: season.number, episode: episode.number });
  return words["format.episodeLong"]({ season: season.number, episode: episode.number, title: episode.name });
}

// The address holds only the title and the version chosen: never the media link.
export default function PlayerPage() {
  const { titleId = "" } = useParams();
  const [search, setSearch] = useSearchParams();
  const { pathname, search: query } = useLocation();
  const [startAt] = useState(() => takePlayerStart(`${pathname}${query}`));
  const [fromStart] = useState(() => search.get("start") === "beginning");
  // Asked once: a reload, or Who's watching? coming back, starts at the viewer's place, never over again.
  useEffect(() => {
    if (!listsFromServer || !search.has("start")) return;
    setSearch((current) => {
      current.delete("start");
      return current;
    }, { replace: true });
  }, [search, setSearch]);
  if (listsFromServer) return <ServerPlayer titleId={titleId} versionId={search.get("version") ?? undefined} resumeAt={startAt} fromStart={fromStart} />;
  return <SamplePlayer titleId={titleId} search={search} startAt={startAt} />;
}

function SamplePlayer({ titleId, search, startAt }: { titleId: string; search: URLSearchParams; startAt: number | undefined }) {
  const title = findTitle(titleId, useViewer().historyOf);
  const kind = title?.kind ?? "other";
  // By kind alone: hiding the history in place changes the title's facts, never the film playing.
  // Where this person's film paused when the question came back, waiting there; otherwise from the beginning.
  const source = useMemo(() => {
    const sample = kind === "other" ? undefined : sampleSource(kind);
    if (!sample || startAt === undefined) return sample;
    return { ...sample, start: { at: startAt, paused: true } };
  }, [kind, startAt]);
  const back = title?.kind === "show"
    ? { to: `/title/${title.id}`, word: words["action.backToShow"]() }
    : { to: title ? `/title/${title.id}` : "/", word: words["action.backToDetails"]() };

  if (!title || !source) {
    return (
      <div className="player">
        <CantPlay kind={kind} back={back} />
      </div>
    );
  }
  // A new title gets a new <video>: an element that held one engine is not reused by the next.
  return <Player key={title.id} title={title.name} episode={episodeLine(title, search)} kind={kind} back={back} source={source} />;
}
