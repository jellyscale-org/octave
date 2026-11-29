import { useNavigate } from "react-router";
import type { DisplayTitle } from "../data/display.ts";
import { durationWord, timeLeft } from "../data/display.ts";
import { onContinue, serverCan } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Artwork } from "../components/Artwork.tsx";
import { Icon } from "../components/Icons.tsx";
import { People } from "../components/People.tsx";
import { PlaceLine } from "../components/PlaceLine.tsx";
import { TitleMenu } from "../components/TitleMenu.tsx";
import { TrackSelects } from "../components/TrackSelects.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";

export function FilmPage({ title }: { title: DisplayTitle }) {
  const heading = useFocusOnNavigate();
  const navigate = useNavigate();
  const viewer = useViewer();
  const watched = viewer.isWatched(title.id, title.watched);
  const hasPlace = viewer.hasPlace(title.id, Boolean(title.place));
  const canMark = serverCan.placeActions && (serverCan.keepPlaceWhenMarking || !hasPlace);
  const resumeLabel = hasPlace && title.place ? timeLeft(title.place) : "";

  return (
    <div className="detail">
      <div className="detail__art">
        <Artwork seed={title.seed} shape="wide" />
      </div>
      <div className="detail__words">
        <h1 className="detail__title" tabIndex={-1} ref={heading}>{title.name}</h1>
        <p className="detail__meta">{title.year} · {durationWord(title.minutes)}</p>
        {title.place && hasPlace && <PlaceLine title={title} place={title.place} />}
        {title.note && <p className="detail__note">{title.note}</p>}
        <div className="detail__actions">
          <button
            className="button button--primary"
            type="button"
            data-focus-key="title/primary"
            onClick={() => navigate(`/watch/${title.id}`)}
          >
            <span className="visually-hidden">{title.name}, </span>
            {hasPlace ? words["action.resume"]() : words["action.play"]()}
            {resumeLabel && <> <span className="button__time">{resumeLabel}</span></>}
          </button>
          {hasPlace && (
            <button className="button button--secondary" type="button" onClick={() => navigate(`/watch/${title.id}?start=beginning`)}>
              {words["action.startOver"]()}
            </button>
          )}
          {canMark && (
            <button className="button button--secondary" type="button" onClick={() => viewer.mark(title.id, !watched)}>
              {watched ? words["action.markNotWatched"]() : words["action.markWatched"]()}
            </button>
          )}
          <TitleMenu
            target={{
              title,
              key: title.id,
              watched,
              onContinue: onContinue(title.id),
              hasPlace: Boolean(title.place),
              showDetails: false,
            }}
          >
            <button className="button button--secondary detail__more" type="button" data-menu-open aria-label={words["action.more"]()} title={words["action.more"]()}>
              <Icon name="more" />
            </button>
          </TitleMenu>
        </div>
        <TrackSelects title={title} />
        {title.originalTitle && <p className="detail__fact">{words["details.originalTitle"]({ originalTitle: title.originalTitle })}</p>}
        {title.people && <People people={title.people} />}
      </div>
    </div>
  );
}

