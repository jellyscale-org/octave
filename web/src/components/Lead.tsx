import { useEffect } from "react";
import { Link, useNavigate } from "react-router";
import { askAhead, askAheadPause, stopAskingAhead } from "../data/askAhead.ts";
import type { DisplayTitle } from "../data/display.ts";
import { durationWord, factLine, placeEpisode, placeKey, placeWatched, resumes, watchPath } from "../data/display.ts";
import { onContinue } from "../data/home.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Picture } from "./Picture.tsx";
import { playDetail, PlayButton } from "./PlayButton.tsx";
import { Stage } from "./Stage.tsx";
import { CardDescription } from "./TitleCard.tsx";
import { TitleMenu } from "./TitleMenu.tsx";
import { isLongTitle } from "./TitleName.tsx";
import { useMinuteClock } from "./useClock.ts";
import { TitleColor } from "./useTitleColor.ts";
import { useWideTitle } from "./useWideTitle.ts";

// The lead's fact line. A title known only from the server's list has no running time or seasons yet.
function leadFacts(title: DisplayTitle): string {
  const extent = title.kind === "film" ? durationWord(title.minutes) : words["format.seasonCount"]({ count: title.seasons?.length ?? 1 });
  return factLine({ kind: title.kind, genre: title.genre, year: title.year || null, extent: title.listOnly ? undefined : extent });
}

// The episode the lead resumes, for a show with one.
function leadEpisode(title: DisplayTitle, hasPlace: boolean): string | undefined {
  if (title.resume?.episode) return title.resume.episode.long;
  const current = hasPlace ? placeEpisode(title) : undefined;
  const season = current?.season.number;
  if (!current || season === undefined) return undefined;
  const { episode } = current;
  if (!episode.name) return words["format.seasonEpisode"]({ season, episode: episode.number });
  return words["format.episodeLong"]({ season, episode: episode.number, title: episode.name });
}

// A film's length, for when it would end. A show's lead without a place has no one episode to time.
function leadMinutes(title: DisplayTitle): number | undefined {
  if (title.kind !== "film" || title.listOnly) return undefined;
  return title.minutes;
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
  const episode = leadEpisode(title, hasPlace);
  const { wide, compact, probe, compactProbe } = useWideTitle();
  // The lead is the title most likely opened next; Home's own lists are asked for first.
  useEffect(() => {
    const timer = window.setTimeout(() => askAhead(title.id), askAheadPause);
    return () => {
      window.clearTimeout(timer);
      stopAskingAhead(title.id);
    };
  }, [title.id]);
  // Removing the lead makes the next title the lead, under the same Resume; with none left, the next row's first card.
  const afterRemove = () => {
    const resume = document.querySelector<HTMLElement>("[data-focus-key='lead/resume']");
    const nextRow = document.querySelector<HTMLElement>("[data-title-row] [data-title-focus][tabindex='0']");
    (resume ?? nextRow)?.focus();
  };

  const facts = leadFacts(title);
  const actions = (
    <>
      <PlayButton
        action={play}
        title={title.name}
        titleFirst={false}
        detail={playDetail(now, place, leadMinutes(title))}
        place={place}
        focusKey="lead/resume"
        onClick={() => navigate(watchPath(title))}
      />
      <Link className="button button--secondary" to={`/title/${title.id}`} data-focus-key="lead/details">{words["action.details"]()}</Link>
    </>
  );

  // A window wider than tall sets the lead on the stage a title's page has there, wide or compact; a narrower one
  // keeps its picture above or beside the words, as a title's page does.
  const stage = (
    <Stage title={title} compact={compact}>
      <div className="title-card__intro">
        <h2 className="title-card__name" id="lead-title">{title.name}</h2>
        {episode && <p className="title-card__label">{episode}</p>}
        {facts && <p className="title-card__facts">{facts}</p>}
        {note && <CardDescription text={note} />}
      </div>
      <div className="title-card__actions">{actions}</div>
    </Stage>
  );
  const inset = (
    <>
      <h2 className={isLongTitle(title.name) ? "lead__title lead__title--long" : "lead__title"} id="lead-title">{title.name}</h2>
      <p className="lead__facts">{facts}</p>
      {episode && <p className="lead__what">{episode}</p>}
      {note && <p className="lead__note">{note}</p>}
      <div className="lead__actions">{actions}</div>
      <div className="lead__picture">
        <Picture title={title} shape="wide" priority initialOnly />
      </div>
    </>
  );

  const lead = (
    <section className={wide || compact ? "lead lead--stage" : "lead"} aria-labelledby="lead-title">
      <TitleColor key={title.id} title={title} />
      <span className="title-layout-probe" ref={probe} aria-hidden="true" />
      <span className="title-layout-probe title-layout-probe--compact" ref={compactProbe} aria-hidden="true" />
      {wide || compact ? stage : inset}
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
