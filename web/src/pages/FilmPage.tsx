import { useNavigate } from "react-router";
import type { DisplayTitle } from "../data/display.ts";
import { titleFacts } from "../data/display.ts";
import { onContinue, serverCan } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { BeforeYouPlay } from "../components/BeforeYouPlay.tsx";
import { Icon } from "../components/Icons.tsx";
import { People } from "../components/People.tsx";
import { Picture } from "../components/Picture.tsx";
import { PlaceLine } from "../components/PlaceLine.tsx";
import { TitleMenu } from "../components/TitleMenu.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { TitleName } from "../components/TitleName.tsx";

export function FilmPage({ title }: { title: DisplayTitle }) {
  const heading = useFocusOnNavigate();
  const navigate = useNavigate();
  const viewer = useViewer();
  const watched = viewer.isWatched(title.id, title.watched);
  const hasPlace = viewer.hasPlace(title.id, Boolean(title.place));
  const place = hasPlace ? title.place : undefined;
  const canMark = serverCan.placeActions && (serverCan.keepPlaceWhenMarking || !hasPlace);
  const play = place ? words["action.resume"]() : words["action.play"]();

  return (
    <article className="title-page title-page--film">
      <div className="title-page__picture">
        <Picture title={title} shape="wide" priority initialOnly />
      </div>
      <div className="title-page__words">
        <TitleName title={title} headingRef={heading} />
        <p className="title-page__meta">{titleFacts(title)}</p>
        {place && <div className="title-page__place"><PlaceLine title={title} place={place} /></div>}
        <div className="title-page__actions">
          <button
            className="button button--primary"
            type="button"
            data-focus-key="title/primary"
            onClick={() => navigate(`/watch/${title.id}`)}
          >
            <Icon name="play" />
            <span><span className="visually-hidden">{title.name}, </span>{play}</span>
          </button>
          {place && (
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
              onContinue: onContinue(title.id, viewer.historyOf),
              hasPlace: Boolean(title.place),
              showDetails: false,
            }}
          >
            <button className="icon-button title-page__more" type="button" data-menu-open aria-label={words["action.more"]()} title={words["action.more"]()}>
              <Icon name="more" />
            </button>
          </TitleMenu>
        </div>
        <BeforeYouPlay title={title} minutesLeft={place?.leftMinutes ?? title.minutes} fromPlace={Boolean(place)} />
        {title.note && <p className="title-page__note">{title.note}</p>}
        {title.people && <People people={title.people} />}
      </div>
    </article>
  );
}
