import { Link, useParams } from "react-router";
import { useFocusOnNavigate } from "../components/focus.ts";
import { findTitle } from "../data/home.ts";
import { titleMeta } from "../data/display.ts";
import { words } from "../words.ts";

export function TitlePage() {
  const heading = useFocusOnNavigate();
  const { titleId } = useParams();
  const title = findTitle(titleId);
  return (
    <>
      <h1 className="page-title" tabIndex={-1} ref={heading}>
        {title?.name ?? words["reason.server.not-found.title"]({ kind: "film" })}
      </h1>
      {title && <p className="featured__meta">{titleMeta(title)}</p>}
      {title?.note && <p className="featured__note">{title.note}</p>}
      <Link className="button button--quiet" to="/">{words["nav.home"]()}</Link>
    </>
  );
}
