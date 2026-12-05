import { Link, useNavigate } from "react-router";
import type { DisplayTitle } from "../data/display.ts";
import { placeEpisode, placeKey, placeWatched, resumes, titleMeta, watchPath } from "../data/display.ts";
import { onContinue } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Icon } from "./Icons.tsx";
import { Picture } from "./Picture.tsx";
import { PlaceLine } from "./PlaceLine.tsx";
import { TitleMenu } from "./TitleMenu.tsx";
import { endsAt, useMinuteClock } from "./useClock.ts";

// What the lead is: the episode to resume, or the title's running time or seasons.
function leadWhat(title: DisplayTitle, hasPlace: boolean): string {
  if (title.resume?.episode) return title.resume.episode.long;
  const current = hasPlace ? placeEpisode(title) : undefined;
  const season = current?.season.number;
  if (!current || season === undefined) return titleMeta(title, false);
  const { episode } = current;
  if (!episode.name) return words["format.seasonEpisode"]({ season, episode: episode.number });
  return words["format.episodeLong"]({ season, episode: episode.number, title: episode.name });
}

// Continue watching's first title, large. It never follows focus or the pointer.
export function Lead({ title }: { title: DisplayTitle }) {
  const navigate = useNavigate();
  const viewer = useViewer();
  const now = useMinuteClock();
  const hasPlace = viewer.hasPlace(placeKey(title), Boolean(title.place));
  const play = resumes(title, hasPlace) ? words["action.resume"]() : words["action.play"]();
  const place = hasPlace ? title.place : undefined;
  const episodeNote = hasPlace ? placeEpisode(title)?.episode.note : undefined;
  const note = episodeNote ?? title.note;
  const what = leadWhat(title, hasPlace);
  // Removing the lead makes the next title the lead, under the same Resume; with none left, the next row's first card.
  const afterRemove = () => {
    const resume = document.querySelector<HTMLElement>("[data-focus-key='lead/resume']");
    const nextRow = document.querySelector<HTMLElement>("[data-title-row] [data-title-focus][tabindex='0']");
    (resume ?? nextRow)?.focus();
  };

  const lead = (
    <section className="lead" aria-labelledby="lead-title">
      <h2 className="lead__title" id="lead-title">{title.name}</h2>
      {what && <p className="lead__what">{what}</p>}
      {place && <div className="lead__place"><PlaceLine title={title} place={place} endsAt={endsAt(now, place.leftMinutes)} /></div>}
      {note && <p className="lead__note">{note}</p>}
      <div className="lead__actions">
        <button className="button button--primary" type="button" aria-label={`${play} ${title.name}`} data-focus-key="lead/resume" onClick={() => navigate(watchPath(title))}>
          <Icon name="play" />
          {play}
        </button>
        <Link className="button button--secondary" to={`/title/${title.id}`} data-focus-key="lead/details">{words["action.details"]()}</Link>
      </div>
      <div className="lead__picture">
        <Picture title={title} shape="wide" priority />
      </div>
    </section>
  );

  // shortcut: a server's title has no title menu, since the server keeps no marks or removals yet;
  // give it the menu once it does.
  if (title.listOnly) return lead;
  return (
    <TitleMenu
      target={{
        title,
        key: placeKey(title),
        watched: placeWatched(title),
        standsForEpisode: true,
        onContinue: onContinue(title.id, viewer.historyOf),
        hasPlace: Boolean(title.place),
        showDetails: true,
        afterRemove,
      }}
    >
      {lead}
    </TitleMenu>
  );
}
