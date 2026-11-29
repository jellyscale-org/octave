import { Link, useNavigate } from "react-router";
import type { DisplayTitle } from "../data/display.ts";
import { titleMeta } from "../data/display.ts";
import { words } from "../words.ts";
import { Artwork } from "./Artwork.tsx";
import { PlaceLine } from "./PlaceLine.tsx";

export function Featured({ title }: { title: DisplayTitle }) {
  const navigate = useNavigate();
  const resume = `${words["action.resume"]()} ${title.name}`;

  return (
    <section className="featured" aria-labelledby="featured-title">
      <div className="featured__art">
        <Artwork seed={title.seed} shape="wide" />
      </div>
      <div className="featured__words">
        <h2 className="featured__title" id="featured-title">{title.name}</h2>
        <p className="featured__meta">{titleMeta(title)}</p>
        {title.place && <PlaceLine title={title} place={title.place} />}
        {title.note && <p className="featured__note">{title.note}</p>}
        <div className="featured__actions">
          <button className="button button--primary" type="button" aria-label={resume} data-focus-key="lead/resume" onClick={() => navigate(`/watch/${title.id}`)}>
            {words["action.resume"]()}
          </button>
          <Link className="button button--quiet" to={`/title/${title.id}`} data-focus-key="lead/details">{words["action.details"]()}</Link>
        </div>
      </div>
    </section>
  );
}
