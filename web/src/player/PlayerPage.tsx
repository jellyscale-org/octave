import { useMemo } from "react";
import { useParams } from "react-router";
import { sampleSource } from "../data/films.ts";
import { findTitle } from "../data/home.ts";
import { words } from "../words.ts";
import { CantPlay } from "./CantPlay.tsx";
import { Player } from "./Player.tsx";
import "./player.css";

// The address holds only the title: never the media link.
export default function PlayerPage() {
  const { titleId } = useParams();
  const title = findTitle(titleId);
  const source = useMemo(() => (title ? sampleSource(title) : undefined), [title]);
  const back = title?.kind === "show"
    ? { to: `/title/${title.id}`, word: words["action.backToShow"]() }
    : { to: title ? `/title/${title.id}` : "/", word: words["action.backToDetails"]() };
  const kind = title?.kind ?? "other";

  if (!title || !source) {
    return (
      <div className="player">
        <CantPlay kind={kind} back={back} />
      </div>
    );
  }
  // A new title gets a new <video>: an element that held one engine is not reused by the next.
  return <Player key={title.id} title={title.name} kind={kind} back={back} source={source} />;
}
