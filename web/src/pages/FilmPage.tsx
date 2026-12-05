import { useState } from "react";
import { useNavigate } from "react-router";
import type { FilmDetails } from "../contract/models.ts";
import type { DisplayTitle } from "../data/display.ts";
import { durationWord } from "../data/display.ts";
import { onContinue, serverCan } from "../data/home.ts";
import { lengthMinutes, namedTracks, notReadyVersions, readyVersions, versionNames, versionProblem } from "../data/titleDetails.ts";
import { untrusted } from "../data/untrusted.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Description } from "../components/Description.tsx";
import { Icon } from "../components/Icons.tsx";
import { People } from "../components/People.tsx";
import { Picture } from "../components/Picture.tsx";
import { PlaceLine } from "../components/PlaceLine.tsx";
import { ChoiceRow, chosenSubtitle, chosenTrack, PlayGroup, TrackRows, useDisplayShowsHdr } from "../components/PlayGroup.tsx";
import { TitleMenu } from "../components/TitleMenu.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { endsAt, useMinuteClock } from "../components/useClock.ts";
import { TitleName } from "../components/TitleName.tsx";

interface FilmPageProps {
  details: FilmDetails;
  // A sample build's own extras: its pictures, note, people and the viewer's place. A server gives none of them yet.
  sample?: DisplayTitle;
}

// Year and running time, each only where known.
function factLine(year: number | null, minutes: number | undefined): string {
  return [year === null ? undefined : String(year), minutes === undefined ? undefined : durationWord(minutes)]
    .filter((fact) => fact !== undefined)
    .join(", ");
}

export function FilmPage({ details, sample }: FilmPageProps) {
  const heading = useFocusOnNavigate();
  const navigate = useNavigate();
  const viewer = useViewer();
  const now = useMinuteClock();
  const showsHdr = useDisplayShowsHdr();
  const [chosenVersion, setChosenVersion] = useState<string>();
  const [chosenAudio, setChosenAudio] = useState<string>();
  const [chosenSubtitles, setChosenSubtitles] = useState<string>();

  const ready = readyVersions(details.versions);
  const names = versionNames(ready, showsHdr);
  const version = ready.find((item) => item.id === chosenVersion) ?? ready[0];
  const versionName = names[version ? ready.indexOf(version) : 0] ?? "";
  const minutes = lengthMinutes(version);
  const audio = namedTracks(version, "audio");
  const subtitles = namedTracks(version, "subtitle");
  const facts = factLine(details.year, minutes);
  const label = untrusted(details.label);

  // Only a sample build marks and keeps a place: the server remembers none yet.
  const watched = sample ? viewer.isWatched(sample.id, sample.watched) : false;
  const place = sample && viewer.hasPlace(sample.id, Boolean(sample.place)) ? sample.place : undefined;
  const canMark = Boolean(sample) && serverCan.placeActions && (serverCan.keepPlaceWhenMarking || !place);
  const play = place ? words["action.resume"]() : words["action.play"]();

  function time() {
    if (place && sample) return <PlaceLine title={sample} place={place} endsAt={endsAt(now, place.leftMinutes)} />;
    if (minutes === undefined) return undefined;
    return <p className="play-group__ends">{words["format.endsAt"]({ length: durationWord(minutes), time: endsAt(now, minutes) })}</p>;
  }

  // A sample plays its own film. A server's plays the version chosen here, or the one the server chooses for this device.
  const watch = sample ? `/watch/${sample.id}` : `/watch/${details.id}${chosenVersion ? `?${new URLSearchParams({ version: chosenVersion })}` : ""}`;
  const action = (
    <button className="button button--primary" type="button" data-focus-key="title/primary" onClick={() => navigate(watch)}>
      <Icon name="play" />
      <span><span className="visually-hidden">{details.name}, </span>{play}</span>
    </button>
  );

  const audioNames = audio.map((named) => named.name);
  const subtitleNames = subtitles.map((named) => named.name);
  const notReady = notReadyVersions(details.versions);

  return (
    <article className="title-page title-page--film">
      {sample && (
        <div className="title-page__picture">
          <Picture title={sample} shape="wide" priority initialOnly />
        </div>
      )}
      <div className="title-page__words">
        <TitleName name={details.name} headingRef={heading} />
        {label && <p className="title-page__label">{label}</p>}
        {facts && <p className="title-page__meta">{facts}</p>}
        {sample?.note && <Description text={sample.note} />}
        {ready.length === 0 ? (
          <p className="title-page__not-ready" role="status">{words["title.notReady"]()}</p>
        ) : (
          <PlayGroup action={action} time={time()}>
            <TrackRows
              audio={audio}
              subtitles={subtitles}
              chosenAudio={chosenTrack(audio, chosenAudio)?.track.id}
              chosenSubtitles={chosenSubtitle(subtitles, chosenSubtitles)}
              onAudio={setChosenAudio}
              onSubtitles={setChosenSubtitles}
            />
            {ready.length > 1 && (
              <ChoiceRow
                label={words["heading.version"]()}
                value={versionName}
                choices={ready.map((item, index) => ({ id: item.id, label: names[index] ?? "", selected: item === version }))}
                onPick={setChosenVersion}
              />
            )}
          </PlayGroup>
        )}
      </div>
      {sample && (
        <div className="tiles">
          {place && (
            <button className="tile" type="button" onClick={() => navigate(`/watch/${sample.id}?start=beginning`)}>
              <Icon name="start-over" />
              <span>{words["action.startOver"]()}</span>
            </button>
          )}
          {canMark && (
            <button className="tile" type="button" onClick={() => viewer.mark(sample.id, !watched)}>
              <Icon name={watched ? "mark-not-watched" : "check"} />
              <span>{watched ? words["action.markNotWatched"]() : words["action.markWatched"]()}</span>
            </button>
          )}
          <TitleMenu
            target={{
              title: sample,
              key: sample.id,
              watched,
              onContinue: onContinue(sample.id, viewer.historyOf),
              hasPlace: Boolean(sample.place),
              showDetails: false,
            }}
          >
            <button className="tile" type="button" data-menu-open>
              <Icon name="more" />
              <span>{words["action.more"]()}</span>
            </button>
          </TitleMenu>
        </div>
      )}
      <section className="title-page__about" aria-labelledby="about-film">
        {sample?.people && (
          <>
            <h2 className="title-page__heading">{words["heading.castAndCrew"]()}</h2>
            <People people={sample.people} />
          </>
        )}
        <h2 className="title-page__heading" id="about-film">{words["details.aboutFilm"]()}</h2>
        <dl className="about">
          {sample?.originalTitle && (
            <div className="about__item">
              <dt>{words["heading.originalTitle"]()}</dt>
              <dd>{sample.originalTitle}</dd>
            </div>
          )}
          {audioNames.length > 0 && (
            <div className="about__item">
              <dt>{words["details.audioInFilm"]()}</dt>
              <dd>{audioNames.join("; ")}</dd>
            </div>
          )}
          {subtitleNames.length > 0 && (
            <div className="about__item">
              <dt>{words["details.subtitlesInFilm"]()}</dt>
              <dd>{subtitleNames.join("; ")}</dd>
            </div>
          )}
          {details.versions.length > 0 && (
            <div className="about__item">
              <dt>{words["details.versionsInFilm"]()}</dt>
              {names.map((name) => <dd key={name}>{name}</dd>)}
              {notReady.map((item) => <dd key={item.id}>{words["version.another"]({ state: versionProblem(item) })}</dd>)}
            </div>
          )}
        </dl>
      </section>
    </article>
  );
}

