import { useEffect, useRef } from "react";
import { words } from "../words.ts";

interface Row {
  keys: string[];
  word: string;
  singleKey: boolean;
}

const rowsAfterSkip: Row[] = [
  { keys: ["↑", "↓"], word: words["shortcut.volume"](), singleKey: false },
  { keys: ["M"], word: words["shortcut.mute"](), singleKey: true },
  { keys: ["F"], word: words["shortcut.fullScreen"](), singleKey: true },
  { keys: ["C"], word: words["shortcut.subtitles"](), singleKey: true },
  { keys: ["?"], word: words["shortcut.list"](), singleKey: true },
  { keys: ["Esc"], word: words["shortcut.escape"](), singleKey: false },
];

function rowsFor(skipSeconds: number): Row[] {
  return [
    { keys: [words["action.space"](), "K"], word: words["shortcut.playPause"](), singleKey: false },
    { keys: ["←", "→", "J", "L"], word: words["shortcut.skip"]({ count: skipSeconds }), singleKey: false },
    ...rowsAfterSkip,
  ];
}

// Letter keys and their hints go when single-key shortcuts are off.
function shownKeys(keys: string[], singleKeysOn: boolean): string[] {
  if (singleKeysOn) return keys;
  return keys.filter((key) => key.length !== 1 || !/[a-z?]/i.test(key));
}

interface ShortcutListProps {
  singleKeysOn: boolean;
  skipSeconds: number;
  onClose: () => void;
}

export function ShortcutList({ singleKeysOn, skipSeconds, onClose }: ShortcutListProps) {
  const dialog = useRef<HTMLDialogElement>(null);
  useEffect(() => {
    dialog.current?.showModal();
  }, []);

  return (
    // A click on the dialog itself can only be on its backdrop: everything inside sits on the inner box.
    <dialog
      ref={dialog}
      className="player-shortcuts"
      aria-labelledby="player-shortcuts-heading"
      onClose={onClose}
      onClick={(event) => {
        if (event.target === event.currentTarget) dialog.current?.close();
      }}
    >
      <div className="player-shortcuts__box">
        <h2 id="player-shortcuts-heading">{words["heading.shortcuts"]()}</h2>
        <dl>
          {rowsFor(skipSeconds)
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
      </div>
    </dialog>
  );
}
