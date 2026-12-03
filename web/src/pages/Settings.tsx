import { useRef, useState } from "react";
import { NavLink, Navigate, useParams } from "react-router";
import { GoStraightConfirm } from "../components/GoStraightConfirm.tsx";
import { Icon } from "../components/Icons.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { ShortcutList } from "../components/Shortcuts.tsx";
import type { SkipStep } from "../data/preferences.ts";
import { useViewer } from "../data/viewer.tsx";
import { isolate } from "../data/people.ts";
import { askEachTime, goStraight, useWho } from "../data/who.ts";
import { words } from "../words.ts";

const allGroups = ["keyboard", "playback", "account"] as const;
const skipSteps: readonly SkipStep[] = [5, 10, 30];
const groupWords = { keyboard: "heading.keyboard", playback: "heading.playback", account: "heading.account" } as const;

interface SwitchSettingProps {
  id: string;
  label: string;
  help: string;
  checked: boolean;
  onChange: () => void;
}

// The setting's name, the word On or Off, and the switch drawn after it; it acts in place.
function SwitchSetting({ id, label, help, checked, onChange }: SwitchSettingProps) {
  return (
    <li className="setting">
      <div className="setting__words">
        <span className="setting__label" id={`${id}-label`}>{label}</span>
        <p className="setting__help" id={`${id}-help`}>{help}</p>
      </div>
      <button
        className="switch"
        type="button"
        role="switch"
        aria-checked={checked}
        aria-labelledby={`${id}-label`}
        aria-describedby={`${id}-help`}
        onClick={onChange}
      >
        <span className="switch__word">{checked ? words["state.on"]() : words["state.off"]()}</span>
        <span className="switch__track" aria-hidden="true"><span className="switch__thumb" /></span>
      </button>
    </li>
  );
}

function SavingError() {
  const viewer = useViewer();
  if (!viewer.preferenceError) return null;
  return (
    <p className="settings__message" role="alert">
      <Icon name="alert" />
      <span>{viewer.preferenceError}</span>
    </p>
  );
}

function KeyboardSettings() {
  const viewer = useViewer();
  return (
    <>
      <ul className="settings__list">
        <SwitchSetting
          id="single-key"
          label={words["settings.singleKey"]()}
          help={words["settings.singleKeyHelp"]()}
          checked={viewer.preferences.singleKeys}
          onChange={() => viewer.setPreference("singleKeys", !viewer.preferences.singleKeys)}
        />
      </ul>
      <SavingError />
      <details className="shortcuts">
        <summary>
          <span>{words["settings.everyShortcut"]()}</span>
          <span className="shortcuts__action">{words["action.showShortcuts"]()}</span>
        </summary>
        <ShortcutList />
      </details>
    </>
  );
}

function PlaybackSettings() {
  const viewer = useViewer();
  return (
    <>
      <p className="settings__intro">{words["settings.playbackHelp"]()}</p>
      <ul className="settings__list">
        <SwitchSetting
          id="autoplay"
          label={words["settings.autoplay"]()}
          help={words["settings.autoplayHelp"]()}
          checked={viewer.preferences.autoplay}
          onChange={() => viewer.setPreference("autoplay", !viewer.preferences.autoplay)}
        />
        <li className="setting">
          <div className="setting__words">
            <label className="setting__label" htmlFor="skip-step">{words["settings.skipStep"]()}</label>
          </div>
          <span className="select">
            <select
              className="select__control"
              id="skip-step"
              value={viewer.preferences.skipStep}
              onChange={(event) => viewer.setPreference("skipStep", Number(event.target.value) as SkipStep)}
            >
              {skipSteps.map((seconds) => (
                <option value={seconds} key={seconds}>{words["format.waitSeconds"]({ count: seconds })}</option>
              ))}
            </select>
            <Icon name="down" />
          </span>
        </li>
      </ul>
      <SavingError />
    </>
  );
}

// Whether this browser asks who's watching. Asking acts at once; going straight asks first.
function AccountSettings() {
  const who = useWho();
  const viewer = useViewer();
  const goStraightChoice = useRef<HTMLInputElement>(null);
  const [confirming, setConfirming] = useState(false);
  const [only] = who.people;
  if (!only || !who.chosen) return null;
  const name = isolate(only.name);

  if (who.people.length > 1) {
    return (
      <ul className="settings__list">
        <li className="setting">
          <div className="setting__words">
            <span className="setting__label">{words["settings.whosWatching"]()}</span>
            <p className="setting__help">{words["settings.alwaysAsks"]()}</p>
          </div>
          <span className="setting__value">{words["settings.askEachTime"]()}</span>
        </li>
      </ul>
    );
  }

  function finishGoingStraight(confirmed: boolean) {
    setConfirming(false);
    goStraightChoice.current?.focus();
    if (!confirmed || !only) return;
    if (goStraight(only.id)) viewer.notify(words["toast.goingStraight"]({ name }));
    else viewer.notify(`${words["reason.octave.octave-failed.title"]()} ${words["reason.octave.octave-failed.body"]()}`);
  }

  return (
    <>
      <fieldset className="setting setting--choice" aria-describedby="whos-watching-help">
        <legend className="setting__label">{words["settings.whosWatching"]()}</legend>
        <label className="tick">
          <input
            type="radio"
            name="whos-watching"
            checked={!who.straight}
            onChange={() => {
              if (askEachTime()) viewer.notify(words["toast.askingEachTime"]());
            }}
          />
          <span>{words["settings.askEachTime"]()}</span>
        </label>
        <label className="tick">
          <input type="radio" name="whos-watching" ref={goStraightChoice} checked={who.straight} onChange={() => setConfirming(true)} />
          <span>{words["settings.goStraight"]({ name })}</span>
        </label>
        <p className="setting__help" id="whos-watching-help">{words["settings.whosWatchingHelp"]({ name })}</p>
      </fieldset>
      {confirming && (
        <GoStraightConfirm person={only} onCancel={() => finishGoingStraight(false)} onConfirm={() => finishGoingStraight(true)} />
      )}
    </>
  );
}

const groupPanels = { keyboard: KeyboardSettings, playback: PlaybackSettings, account: AccountSettings };

export function Settings() {
  const heading = useFocusOnNavigate();
  const signedIn = useWho().people.length > 0;
  // The account group appears once someone is signed in here.
  const groups = signedIn ? allGroups : allGroups.filter((item) => item !== "account");
  const { group = "keyboard" } = useParams();
  const selected = groups.find((item) => item === group);
  if (!selected) return <Navigate to="/settings/keyboard" replace />;
  const Panel = groupPanels[selected];
  return (
    <div className="settings">
      <h1 className="settings__heading" tabIndex={-1} ref={heading}>{words["heading.settings"]()}</h1>
      <nav className="settings__groups" aria-label={words["heading.settings"]()}>
        <ul className="settings__group-list">
          {groups.map((item) => (
            <li key={item}>
              <NavLink className="settings__group" to={`/settings/${item}`} aria-current={selected === item ? "page" : undefined}>
                {words[groupWords[item]]()}
              </NavLink>
            </li>
          ))}
        </ul>
      </nav>
      <section className="settings__panel" aria-labelledby={`${selected}-heading`}>
        <h2 className="settings__panel-heading" id={`${selected}-heading`}>{words[groupWords[selected]]()}</h2>
        <Panel />
      </section>
    </div>
  );
}
