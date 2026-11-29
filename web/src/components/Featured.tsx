import { Link, useNavigate } from "react-router";
import type { DisplayTitle } from "../data/display.ts";
import { placeKey, placeWatched, titleMeta } from "../data/display.ts";
import { onContinue } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Artwork } from "./Artwork.tsx";
import { PlaceLine } from "./PlaceLine.tsx";
import { TitleMenu } from "./TitleMenu.tsx";

export function Featured({ title }: { title: DisplayTitle }) {
  const navigate = useNavigate();
  const viewer = useViewer();
  const hasPlace = viewer.hasPlace(placeKey(title), Boolean(title.place));
  const play = hasPlace ? words["action.resume"]() : words["action.play"]();
  const afterRemove = () => {
    document.querySelector<HTMLElement>("[data-focus-key^='continue-watching/']")?.focus();
  };

  return (
    <TitleMenu
      target={{
        title,
        key: placeKey(title),
        watched: placeWatched(title),
        standsForEpisode: true,
        onContinue: onContinue(title.id),
        hasPlace: Boolean(title.place),
        showDetails: true,
        afterRemove,
      }}
    >
      <section className="featured" aria-labelledby="featured-title">
        <div className="featured__art">
          <Artwork seed={title.seed} shape="wide" />
        </div>
        <div className="featured__words">
          <h2 className="featured__title" id="featured-title">{title.name}</h2>
          <p className="featured__meta">{titleMeta(title, hasPlace)}</p>
          {title.place && hasPlace && <PlaceLine title={title} place={title.place} />}
          {title.note && <p className="featured__note">{title.note}</p>}
          <div className="featured__actions">
            <button className="button button--primary" type="button" aria-label={`${play} ${title.name}`} data-focus-key="lead/resume" onClick={() => navigate(`/watch/${title.id}`)}>
              {play}
            </button>
            <Link className="button button--quiet" to={`/title/${title.id}`} data-focus-key="lead/details">{words["action.details"]()}</Link>
          </div>
        </div>
      </section>
    </TitleMenu>
  );
}
