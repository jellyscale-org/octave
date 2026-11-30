import { useEffect, useRef } from "react";
import { Link } from "react-router";
import { words } from "../words.ts";

// The reason's words on the dark ground, with its action focused; the screen never goes blank.
export function CantPlay({ kind, back, onRetry }: {
  kind: string;
  back: { to: string; word: string };
  onRetry?: () => void;
}) {
  const retry = useRef<HTMLButtonElement>(null);
  const leave = useRef<HTMLAnchorElement>(null);
  useEffect(() => (retry.current ?? leave.current)?.focus(), []);

  if (!onRetry) {
    return (
      <div className="player__message" role="alert">
        <h1>{words["reason.server.nothing-to-play.title"]({ kind })}</h1>
        <p>{words["reason.server.nothing-to-play.body"]({ kind })}</p>
        <Link ref={leave} className="button button--primary" to={back.to}>{back.word}</Link>
      </div>
    );
  }

  return (
    <div className="player__message" role="alert">
      <h1>{words["reason.octave.player-failed.title"]({ kind })}</h1>
      <p>{words["reason.octave.player-failed.body"]()}</p>
      <div className="player__message-actions">
        <button ref={retry} className="button button--primary" type="button" onClick={onRetry}>{words["action.tryAgain"]()}</button>
        <Link className="button button--quiet" to={back.to}>{back.word}</Link>
      </div>
    </div>
  );
}
