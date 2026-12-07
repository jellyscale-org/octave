import { useState } from "react";
import { useNavigate } from "react-router";
import type { FilmDetails } from "../contract/models.ts";
import type { DisplayTitle } from "../data/display.ts";
import { durationWord, factLine } from "../data/display.ts";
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
import { playDetail, PlayButton } from "../components/PlayButton.tsx";
import { CastRow } from "../components/CastRow.tsx";
import { ChoiceRow, chosenSubtitle, chosenTrack, PlayGroup, SubtitlesAndAudio, trackGroups, TrackRows, useDisplayShowsHdr } from "../components/PlayGroup.tsx";
import { RoundButton } from "../components/RoundButton.tsx";
import { CardChoice, TitleCard } from "../components/TitleCard.tsx";
import { TitleMenu } from "../components/TitleMenu.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { endsAt, useMinuteClock } from "../components/useClock.ts";
import { TitleName } from "../components/TitleName.tsx";

interface FilmPageProps {
  details: FilmDetails;
  // A sample build's own extras: its pictures, note, people and the viewer's place. A server gives none of them yet.
  sample?: DisplayTitle;
  // A wide window draws the wide stage; a compact one, the same stage filling the window; a narrow one, the one-column layout.
  wide: boolean;
  compact: boolean;
}

export function FilmPage({ details, sample, wide, compact }: FilmPageProps) {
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
  const facts = factLine({ kind: "film", genre: sample?.genre, year: details.year, extent: minutes === undefined ? undefined : durationWord(minutes) });
  const label = untrusted(details.label);

  // Only a sample build marks and keeps a place: the server remembers none yet.
  const watched = sample ? viewer.isWatched(sample.id, sample.watched) : false;
  const place = sample && viewer.hasPlace(sample.id, Boolean(sample.place)) ? sample.place : undefined;
  const canMark = Boolean(sample) && serverCan.placeActions && (serverCan.keepPlaceWhenMarking || !place);
  const play = place ? words["action.resume"]() : words["action.play"]();
  const staged = wide || compact;

  function time() {
    if (place && sample) return <PlaceLine title={sample} place={place} endsAt={endsAt(now, place.leftMinutes)} />;
    if (minutes === undefined) return undefined;
    return <p className="play-group__ends">{words["format.endsAt"]({ length: durationWord(minutes), time: endsAt(now, minutes) })}</p>;
  }

  // A sample plays its own film. A server's plays the version chosen here, or the one the server chooses for this device.
  const watch = sample ? `/watch/${sample.id}` : `/watch/${details.id}${chosenVersion ? `?${new URLSearchParams({ version: chosenVersion })}` : ""}`;
  const action = staged ? (
    <PlayButton
      action={play}
      title={details.name}
      titleFirst
      detail={playDetail(now, place, minutes)}
      place={place}
      focusKey="title/primary"
      onClick={() => navigate(watch)}
    />
  ) : (
    <button className="button button--primary" type="button" data-focus-key="title/primary" onClick={() => navigate(watch)}>
      <Icon name="play" />
      <span><span className="visually-hidden">{details.name}, </span>{play}</span>
    </button>
  );

  const audioNames = audio.map((named) => named.name);
  const subtitleNames = subtitles.map((named) => named.name);
  const notReady = notReadyVersions(details.versions);
  const Row = staged ? CardChoice : ChoiceRow;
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
  // The compact stage keeps every choice one step away, behind one button.
  const compactGroups = compact
    ? trackGroups(audio, subtitles, chosenAudio, chosenSubtitles, setChosenAudio, setChosenSubtitles)
    : [];
  if (compact && ready.length > 1) {
    compactGroups.push({
      name: words["heading.version"](),
      onPick: setChosenVersion,
      choices: ready.map((item, index) => ({ id: item.id, label: names[index] ?? "", selected: item === version })),
    });
  }
  // A film whose only ready version has no tracks has nothing to choose, as on the wide stage.
  const stagedChoices = compact
    ? compactGroups.length > 0 && <SubtitlesAndAudio groups={compactGroups} />
    : <div className="card-choices">{choices}</div>;
  const notReadyNote = <p className="title-page__not-ready" role="status">{words["title.notReady"]()}</p>;
  const menu = sample && {
    title: sample,
    key: sample.id,
    watched,
    onContinue: onContinue(sample.id, viewer.historyOf),
    hasPlace: Boolean(sample.place),
    showDetails: false,
  };

  if (staged) {
    return (
      <article className="title-page title-page--card">
        <TitleCard
          name={details.name}
          headingRef={heading}
          title={sample ?? displayed(details, "film")}
          label={label}
          facts={facts}
          description={sample?.note}
          people={sample?.people}
          compact={compact}
          actions={(
            <>
              {ready.length === 0 ? notReadyNote : <>{action}{stagedChoices}</>}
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

