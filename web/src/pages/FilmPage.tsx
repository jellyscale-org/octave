import { useState } from "react";
import { useNavigate } from "react-router";
import type { FilmDetails } from "../contract/models.ts";
import type { DisplayTitle } from "../data/display.ts";
import { durationWord, timeLeft } from "../data/display.ts";
import { onContinue, serverCan } from "../data/home.ts";
import { displayed } from "../data/serverLists.ts";
import { lengthMinutes, namedTracks, notReadyVersions, readyVersions, versionNames, versionProblem } from "../data/titleDetails.ts";
import { untrusted } from "../data/untrusted.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Icon } from "../components/Icons.tsx";
import { People } from "../components/People.tsx";
import { Picture } from "../components/Picture.tsx";
import { PlaceLine } from "../components/PlaceLine.tsx";
import { CastRow } from "../components/CastRow.tsx";
import { ChoiceRow, chosenSubtitle, chosenTrack, PlayGroup, TrackRows, useDisplayShowsHdr } from "../components/PlayGroup.tsx";
import { RoundButton } from "../components/RoundButton.tsx";
import { CardChoice, dotted, TitleCard } from "../components/TitleCard.tsx";
import { TitleMenu } from "../components/TitleMenu.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { endsAt, useMinuteClock } from "../components/useClock.ts";
import { TitleName } from "../components/TitleName.tsx";

interface FilmPageProps {
  details: FilmDetails;
  // A sample build's own extras: its pictures, note, people and the viewer's place. A server gives none of them yet.
  sample?: DisplayTitle;
  // A wide window draws the card; a narrow one, the one-column layout.
  wide: boolean;
}

// Year and running time, each only where known.
function factLine(year: number | null, minutes: number | undefined): string {
  return [year === null ? undefined : String(year), minutes === undefined ? undefined : durationWord(minutes)]
    .filter((fact) => fact !== undefined)
    .join(", ");
}

export function FilmPage({ details, sample, wide }: FilmPageProps) {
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
    <button className={wide ? "card-play" : "button button--primary"} type="button" data-focus-key="title/primary" onClick={() => navigate(watch)}>
      <Icon name="play" />
      <span><span className="visually-hidden">{details.name}, </span>{play}</span>
    </button>
  );

  const audioNames = audio.map((named) => named.name);
  const subtitleNames = subtitles.map((named) => named.name);
  const notReady = notReadyVersions(details.versions);
  const Row = wide ? CardChoice : ChoiceRow;
  const choices = (
    <>
      <TrackRows
        audio={audio}
        subtitles={subtitles}
        chosenAudio={chosenTrack(audio, chosenAudio)?.track.id}
        chosenSubtitles={chosenSubtitle(subtitles, chosenSubtitles)}
        onAudio={setChosenAudio}
        onSubtitles={setChosenSubtitles}
        Row={Row}
      />
      {ready.length > 1 && (
        <Row
          label={words["heading.version"]()}
          value={versionName}
          choices={ready.map((item, index) => ({ id: item.id, label: names[index] ?? "", selected: item === version }))}
          onPick={setChosenVersion}
        />
      )}
    </>
  );
  const notReadyNote = <p className="title-page__not-ready" role="status">{words["title.notReady"]()}</p>;
  const menu = sample && {
    title: sample,
    key: sample.id,
    watched,
    onContinue: onContinue(sample.id, viewer.historyOf),
    hasPlace: Boolean(sample.place),
    showDetails: false,
  };

  if (wide) {
    return (
      <article className="title-page title-page--card">
        <TitleCard
          name={details.name}
          headingRef={heading}
          picture={sample?.art?.wide}
          label={label}
          facts={dotted([words["title.kindFilm"](), sample?.genre, details.year === null ? undefined : String(details.year), minutes === undefined ? undefined : durationWord(minutes)])}
          description={sample?.note}
          note={place ? timeLeft(place) : undefined}
          people={sample?.people}
          actions={(
            <>
              {ready.length === 0 ? notReadyNote : <>{action}<div className="card-choices">{choices}</div></>}
            </>
          )}
          rounds={(
            <>
              {sample && canMark && (
                <RoundButton
                  icon={watched ? "mark-not-watched" : "check"}
                  label={watched ? words["action.markNotWatched"]() : words["action.markWatched"]()}
                  opens="left"
                  data-focus-key="title/mark"
                  onClick={() => viewer.mark(sample.id, !watched)}
                />
              )}
              {menu && (
                <TitleMenu target={menu}>
                  <RoundButton icon="more" label={words["action.more"]()} opens="right" data-focus-key="title/more" data-menu-open />
                </TitleMenu>
              )}
            </>
          )}
        />
        {sample?.people && <CastRow people={sample.people} />}
      </article>
    );
  }

  return (
    <article className="title-page title-page--film">
      <div className="title-page__picture">
        <Picture title={sample ?? displayed(details, "film")} shape="wide" priority initialOnly />
      </div>
      <div className="title-page__words">
        <TitleName name={details.name} headingRef={heading} />
        {label && <p className="title-page__label">{label}</p>}
        {facts && <p className="title-page__meta">{facts}</p>}
        {sample?.note && <p className="title-page__note">{sample.note}</p>}
        {ready.length === 0 ? notReadyNote : <PlayGroup action={action} time={time()}>{choices}</PlayGroup>}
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
            <button className="tile" type="button" data-focus-key="title/mark" onClick={() => viewer.mark(sample.id, !watched)}>
              <Icon name={watched ? "mark-not-watched" : "check"} />
              <span>{watched ? words["action.markNotWatched"]() : words["action.markWatched"]()}</span>
            </button>
          )}
          {menu && (
            <TitleMenu target={menu}>
              <button className="tile" type="button" data-focus-key="title/more" data-menu-open>
                <Icon name="more" />
                <span>{words["action.more"]()}</span>
              </button>
            </TitleMenu>
          )}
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

