import { useEffect, useRef, type ReactNode } from "react";
import { Link } from "react-router";
import { knownReason, refusalWords, unknownReasonWords } from "../components/ListStates.tsx";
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

export interface Refusal {
  reason: string;
  action: string;
}

// A refusal's words: one that can't play here on this device says so, any other has its reason's words, and an
// unknown reason the general ones.
function refusalMessage(refusal: Refusal, kind: string): { heading: string; body: string } {
  if (refusal.reason === "title-not-found") {
    return { heading: words["reason.server.title-not-found.title"]({ kind }), body: words["reason.server.title-not-found.body"]() };
  }
  if (refusal.action === "choose-another" && knownReason(refusal.reason)) {
    return { heading: words["reason.octave.player-failed.title"]({ kind }), body: words["reason.server.nothing-to-play.body"]({ kind: "other" }) };
  }
  const { title, body } = refusalWords(refusal.reason, refusal.action);
  return { heading: title, body };
}

// The reason's words on the dark ground, with its action focused; the screen never goes blank.
// unknownAnswer: the server's Play answer is one this release does not know, so it gets the general message, never
// a claim about the device.
export function CantPlay({ kind, back, onRetry, refusal, unknownAnswer }: {
  kind: string;
  back: { to: string; word: string; name?: string };
  onRetry?: () => void;
  refusal?: Refusal;
  unknownAnswer?: boolean;
}) {
  const retry = useRef<HTMLButtonElement>(null);
  const leave = useRef<HTMLAnchorElement>(null);
  useEffect(() => (retry.current ?? leave.current)?.focus(), []);

  if (unknownAnswer) {
    const { title, body } = unknownReasonWords("choose-another");
    return (
      <Message heading={title} body={body}>
        <Link ref={leave} className="button button--primary" to={back.to}>{back.name ?? back.word}</Link>
      </Message>
    );
  }

  if (refusal) {
    const { heading, body } = refusalMessage(refusal, kind);
    return (
      <Message heading={heading} body={body}>
        {onRetry && <button ref={retry} className="button button--primary" type="button" onClick={onRetry}>{words["action.tryAgain"]()}</button>}
        <Link ref={leave} className={onRetry ? "button button--quiet" : "button button--primary"} to={back.to}>{back.name ?? back.word}</Link>
      </Message>
    );
  }

  if (!onRetry) {
    return (
      <Message heading={words["reason.server.nothing-to-play.title"]({ kind })} body={words["reason.server.nothing-to-play.body"]({ kind })}>
        <Link ref={leave} className="button button--primary" to={back.to}>{back.name ?? back.word}</Link>
      </Message>
    );
  }

  return (
    <Message heading={words["reason.octave.player-failed.title"]({ kind })} body={words["reason.octave.player-failed.body"]()}>
      <button ref={retry} className="button button--primary" type="button" onClick={onRetry}>{words["action.tryAgain"]()}</button>
      <Link className="button button--quiet" to={back.to}>{back.name ?? back.word}</Link>
    </Message>
  );
}
