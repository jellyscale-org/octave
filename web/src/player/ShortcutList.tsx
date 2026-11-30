import { useEffect, useRef } from "react";
import { words } from "../words.ts";

const rows: { keys: string[]; word: string; singleKey: boolean }[] = [
  { keys: [words["action.space"](), "K"], word: words["shortcut.playPause"](), singleKey: false },
  { keys: ["←", "→", "J", "L"], word: words["shortcut.skip"](), singleKey: false },
  { keys: ["↑", "↓"], word: words["shortcut.volume"](), singleKey: false },
  { keys: ["M"], word: words["shortcut.mute"](), singleKey: true },
  { keys: ["F"], word: words["shortcut.fullScreen"](), singleKey: true },
  { keys: ["C"], word: words["shortcut.subtitles"](), singleKey: true },
  { keys: ["?"], word: words["shortcut.list"](), singleKey: true },
  { keys: ["Esc"], word: words["shortcut.escape"](), singleKey: false },
];

// Letter keys and their hints go when single-key shortcuts are off.
function shownKeys(keys: string[], singleKeysOn: boolean): string[] {
  if (singleKeysOn) return keys;
  return keys.filter((key) => key.length !== 1 || !/[a-z?]/i.test(key));
}

export function ShortcutList({ singleKeysOn, onClose }: { singleKeysOn: boolean; onClose: () => void }) {
  const dialog = useRef<HTMLDialogElement>(null);
  useEffect(() => {
    dialog.current?.showModal();
  }, []);

  return (
    <dialog ref={dialog} className="player-shortcuts" aria-labelledby="player-shortcuts-heading" onClose={onClose}>
      <h2 id="player-shortcuts-heading">{words["heading.shortcuts"]()}</h2>
      <dl>
        {rows
          .filter((row) => singleKeysOn || !row.singleKey)
          .map((row) => (
            <div key={row.word} className="player-shortcuts__row">
              <dt>{shownKeys(row.keys, singleKeysOn).map((key) => <kbd key={key}>{key}</kbd>)}</dt>
              <dd>{row.word}</dd>
            </div>
          ))}
      </dl>
      <button className="button button--secondary" type="button" onClick={() => dialog.current?.close()}>
        {words["action.done"]()}
      </button>
    </dialog>
  );
}
