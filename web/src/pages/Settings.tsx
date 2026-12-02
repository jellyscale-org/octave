import { NavLink, Navigate, useParams } from "react-router";
import { Icon } from "../components/Icons.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { ShortcutList } from "../components/Shortcuts.tsx";
import type { SkipStep } from "../data/preferences.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";

const groups = ["keyboard", "playback"] as const;
const skipSteps: readonly SkipStep[] = [5, 10, 30];
const groupWords = { keyboard: "heading.keyboard", playback: "heading.playback" } as const;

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

export function Settings() {
  const heading = useFocusOnNavigate();
  const { group = "keyboard" } = useParams();
  const selected = groups.find((item) => item === group);
  if (!selected) return <Navigate to="/settings/keyboard" replace />;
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
        {selected === "keyboard" ? <KeyboardSettings /> : <PlaybackSettings />}
      </section>
    </div>
  );
}
