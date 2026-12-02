import { useEffect, useRef, type ReactNode } from "react";
import { Link } from "react-router";
import { words } from "../words.ts";

function Message({ heading, body, children }: { heading: string; body: string; children: ReactNode }) {
  return (
    <div className="player__message" role="alert">
      <span className="player__message-mark" aria-hidden="true" />
      <h1 className="player__message-heading">{heading}</h1>
      <p className="player__message-body">{body}</p>
      <div className="player__message-actions">{children}</div>
    </div>
  );
}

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
      <Message heading={words["reason.server.nothing-to-play.title"]({ kind })} body={words["reason.server.nothing-to-play.body"]({ kind })}>
        <Link ref={leave} className="button button--primary" to={back.to}>{back.word}</Link>
      </Message>
    );
  }

  return (
    <Message heading={words["reason.octave.player-failed.title"]({ kind })} body={words["reason.octave.player-failed.body"]()}>
      <button ref={retry} className="button button--primary" type="button" onClick={onRetry}>{words["action.tryAgain"]()}</button>
      <Link className="button button--quiet" to={back.to}>{back.word}</Link>
    </Message>
  );
}
