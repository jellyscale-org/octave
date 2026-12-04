import { Link, useParams, useSearchParams } from "react-router";
import { useFocusOnNavigate } from "../components/focus.ts";
import { findTitle } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { FilmPage } from "./FilmPage.tsx";
import { ShowPage } from "./ShowPage.tsx";

export function TitlePage() {
  const { titleId, seasonId } = useParams();
  const [search] = useSearchParams();
  const title = findTitle(titleId, useViewer().historyOf);
  if (!title) return <MissingTitle />;
  return title.kind === "film"
    ? <FilmPage key={title.id} title={title} />
    : <ShowPage key={title.id} title={title} seasonId={seasonId ?? search.get("season") ?? undefined} />;
}

function MissingTitle() {
  const heading = useFocusOnNavigate();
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
