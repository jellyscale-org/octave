import { NavLink, Navigate, useParams } from "react-router";
import { useFocusOnNavigate } from "../components/focus.ts";
import { ShortcutList } from "../components/Shortcuts.tsx";
import type { SkipStep } from "../data/preferences.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";

const groups = ["keyboard", "playback"] as const;
type SettingsGroup = (typeof groups)[number];
const skipSteps: readonly SkipStep[] = [5, 10, 30];

interface SwitchSettingProps {
  label: string;
  help: string;
  checked: boolean;
  onChange: () => void;
}

function SwitchSetting({ label, help, checked, onChange }: SwitchSettingProps) {
  const id = label === words["settings.singleKey"]() ? "single-key" : "autoplay";
  return (
    <li className="setting">
      <div className="setting__words">
        <span className="setting__label" id={`${id}-label`}>{label}</span>
        <p className="setting__help" id={`${id}-help`}>{help}</p>
      </div>
      <button
        className="settings-switch"
        type="button"
        role="switch"
        aria-checked={checked}
        aria-labelledby={`${id}-label`}
        aria-describedby={`${id}-help`}
        onClick={onChange}
      >
        {checked ? words["state.on"]() : words["state.off"]()}
      </button>
    </li>
  );
}

function KeyboardSettings() {
  const viewer = useViewer();
  return (
    <>
      <ul className="settings__list">
        <SwitchSetting
          label={words["settings.singleKey"]()}
          help={words["settings.singleKeyHelp"]()}
          checked={viewer.preferences.singleKeys}
          onChange={() => viewer.setPreference("singleKeys", !viewer.preferences.singleKeys)}
        />
      </ul>
      {viewer.preferenceError && <p className="settings__message" role="alert">{viewer.preferenceError}</p>}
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
      <p className="settings__help">{words["settings.playbackHelp"]()}</p>
      <ul className="settings__list">
        <SwitchSetting
          label={words["settings.autoplay"]()}
          help={words["settings.autoplayHelp"]()}
          checked={viewer.preferences.autoplay}
          onChange={() => viewer.setPreference("autoplay", !viewer.preferences.autoplay)}
        />
        <li className="setting">
          <div className="setting__words">
            <label className="setting__label" htmlFor="skip-step">{words["settings.skipStep"]()}</label>
          </div>
          <select
            className="settings-select"
            id="skip-step"
            value={viewer.preferences.skipStep}
            onChange={(event) => viewer.setPreference("skipStep", Number(event.target.value) as SkipStep)}
          >
            {skipSteps.map((seconds) => (
              <option value={seconds} key={seconds}>{words["format.waitSeconds"]({ count: seconds })}</option>
            ))}
          </select>
        </li>
      </ul>
      {viewer.preferenceError && <p className="settings__message" role="alert">{viewer.preferenceError}</p>}
    </>
  );
}

export function Settings() {
  const heading = useFocusOnNavigate();
  const { group = "keyboard" } = useParams();
  if (!groups.includes(group as SettingsGroup)) return <Navigate to="/settings/keyboard" replace />;
  const selected = group as SettingsGroup;
  return (
    <>
      <h1 className="page-title" tabIndex={-1} ref={heading}>{words["heading.settings"]()}</h1>
      <div className="settings-layout">
        <nav className="settings-groups" aria-label={words["heading.settings"]()}>
          {groups.map((item) => (
            <NavLink
              className="settings-group"
              to={`/settings/${item}`}
              aria-current={selected === item ? "page" : undefined}
              key={item}
            >
              {words[item === "keyboard" ? "heading.keyboard" : "heading.playback"]()}
            </NavLink>
          ))}
        </nav>
        <section className="settings-panel" aria-labelledby={`${selected}-heading`}>
          <h2 className="settings-panel__heading" id={`${selected}-heading`}>
            {words[selected === "keyboard" ? "heading.keyboard" : "heading.playback"]()}
          </h2>
          {selected === "keyboard" ? <KeyboardSettings /> : <PlaybackSettings />}
        </section>
      </div>
    </>
  );
}
