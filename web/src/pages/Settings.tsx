import { useLayoutEffect, useRef } from "react";
import { NavLink, Navigate, useParams } from "react-router";
import { useFocusOnNavigate } from "../components/focus.ts";
import { isPlainSingleKey } from "../components/singleKey.ts";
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

function ShortcutList() {
  const viewer = useViewer();
  const details = useRef<HTMLDetailsElement>(null);
  useLayoutEffect(() => {
    if (!viewer.preferences.singleKeys) return;
    function showList(event: KeyboardEvent) {
      if (!isPlainSingleKey(event, "?")) return;
      event.preventDefault();
      if (details.current) details.current.open = true;
      details.current?.querySelector("summary")?.focus();
    }
    document.addEventListener("keydown", showList);
    return () => document.removeEventListener("keydown", showList);
  }, [viewer.preferences.singleKeys]);
  return (
    <details className="shortcuts" ref={details}>
      <summary>
        <span>{words["settings.everyShortcut"]()}</span>
        <span className="shortcuts__action">{words["action.showShortcuts"]()}</span>
      </summary>
      <dl className="shortcuts__list">
        {viewer.preferences.singleKeys && (
          <>
            <div><dt><kbd>/</kbd></dt><dd>{words["search.fieldLabel"]()}</dd></div>
            <div><dt><kbd>?</kbd></dt><dd>{words["shortcut.list"]()}</dd></div>
            <div><dt><kbd>Shift+N</kbd></dt><dd>{words["action.nextEpisode"]()}</dd></div>
            <div><dt><kbd>C</kbd></dt><dd>{words["shortcut.subtitles"]()}</dd></div>
          </>
        )}
        <div><dt><kbd>{words["action.space"]()}</kbd></dt><dd>{words["shortcut.playPause"]()}</dd></div>
        <div><dt><kbd>← →</kbd></dt><dd>{words["shortcut.skip"]()}</dd></div>
        <div><dt><kbd>Escape</kbd></dt><dd>{words["shortcut.escape"]()}</dd></div>
      </dl>
    </details>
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
      <ShortcutList />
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
