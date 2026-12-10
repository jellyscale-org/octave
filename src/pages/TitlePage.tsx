import { useEffect, useRef, useState } from "react";
import { Link, Navigate, useParams, useSearchParams } from "react-router";
import { useFocusOnNavigate } from "../components/focus.ts";
import { refusalWords } from "../components/ListStates.tsx";
import { TitleColor } from "../components/useTitleColor.ts";
import { useWideTitle } from "../components/useWideTitle.ts";
import type { TitleDetails } from "../data/catalog.ts";
import { findTitle } from "../data/home.ts";
import { displayed } from "../data/serverLists.ts";
import { seasonSlug } from "../data/titleDetails.ts";
import { useTitle, type TitleState } from "../data/titles.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { FilmPage } from "./FilmPage.tsx";
import { ShowPage } from "./ShowPage.tsx";

// Where a season's or an episode's id leads: its show's page, at its season.
function showAddress(details: TitleDetails): string | undefined {
  if (details.kind === "season") return `/title/${details.showId}/season/${seasonSlug(details)}`;
  if (details.kind === "episode") {
    return `/title/${details.showId}/season/${seasonSlug({ number: details.seasonNumber, specials: details.seasonSpecials })}`;
  }
  return undefined;
}

export function TitlePage() {
  const { titleId = "", seasonId } = useParams();
  const [search] = useSearchParams();
  const viewer = useViewer();
  const [attempt, setAttempt] = useState(0);
  const state = useTitle(titleId, viewer.historyOf, attempt);
  const { wide, compact, probe, compactProbe } = useWideTitle();

  if (state.status === "loading") return <p className="visually-hidden" role="status">{words["state.loading"]()}</p>;
  if (state.status !== "ok") return <TitleProblem state={state} onRetry={() => setAttempt((count) => count + 1)} />;

  const { details } = state;
  const elsewhere = showAddress(details);
  if (elsewhere) return <Navigate to={elsewhere} replace />;
  // A title joined into another answers under that one's id.
  if (details.id !== titleId) return <Navigate to={seasonId ? `/title/${details.id}/season/${seasonId}` : `/title/${details.id}`} replace />;

  const sample = findTitle(details.id, viewer.historyOf);
  if (details.kind !== "film" && details.kind !== "show") return null;
  return (
    <>
      <TitleColor key={details.id} title={sample ?? displayed(details, details.kind)} />
      <span className="title-layout-probe" ref={probe} aria-hidden="true" />
      <span className="title-layout-probe title-layout-probe--compact" ref={compactProbe} aria-hidden="true" />
      {details.kind === "film"
        ? <FilmPage key={details.id} details={details} sample={sample} wide={wide} compact={compact} />
        : <ShowPage key={details.id} details={details} sample={sample} seasonId={seasonId ?? search.get("season") ?? undefined} wide={wide} compact={compact} />}
    </>
  );
}

interface TitleProblemProps {
  state: Exclude<TitleState, { status: "loading" | "ok" }>;
  onRetry: () => void;
}

// A title that is gone says so with Back; any other problem says why, with Try again where trying again can help.
function TitleProblem({ state, onRetry }: TitleProblemProps) {
  const heading = useFocusOnNavigate();
  const retryButton = useRef<HTMLButtonElement>(null);
  const reason = state.status === "refused" ? state.reason : "failed";
  const action = state.status === "refused" ? state.action : "retry";
  const gone = reason === "title-not-found";
  const canRetry = !gone && (action === "retry" || action === "reload");

  useEffect(() => {
    if (canRetry) retryButton.current?.focus();
  }, [canRetry]);

  if (gone) {
    return (
      <>
        <h1 className="page-title" tabIndex={-1} ref={heading}>
          {words["reason.server.title-not-found.title"]({ kind: "other" })}
        </h1>
        <p className="title-page__note title-page__message">{words["reason.server.title-not-found.body"]()}</p>
        <Link className="button button--quiet" to="/">{words["action.back"]()}</Link>
      </>
    );
  }
  const { title, body } = refusalWords(reason, action);
  return (
    <div role="alert">
      <h1 className="page-title" tabIndex={-1} ref={heading}>{title}</h1>
      <p className="title-page__note title-page__message">{body}</p>
      {canRetry && (
        <button className="button button--secondary" type="button" ref={retryButton} onClick={onRetry}>
          {words["action.tryAgain"]()}
        </button>
      )}
    </div>
  );
}
