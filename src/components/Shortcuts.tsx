import { searchOffered } from "../data/search.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";

export function ShortcutList() {
  const viewer = useViewer();
  return (
    <dl className="shortcuts__list">
      {viewer.preferences.singleKeys && (
        <>
          {searchOffered && <div><dt><kbd>/</kbd></dt><dd>{words["search.fieldLabel"]()}</dd></div>}
          <div><dt><kbd>?</kbd></dt><dd>{words["shortcut.list"]()}</dd></div>
          <div><dt><kbd>Shift+N</kbd></dt><dd>{words["action.nextEpisode"]()}</dd></div>
          <div><dt><kbd>C</kbd></dt><dd>{words["shortcut.subtitles"]()}</dd></div>
        </>
      )}
      <div><dt><kbd>{words["action.space"]()}</kbd></dt><dd>{words["shortcut.playPause"]()}</dd></div>
      <div><dt><kbd>← →</kbd></dt><dd>{words["shortcut.skip"]({ count: viewer.preferences.skipStep })}</dd></div>
      <div><dt><kbd>Escape</kbd></dt><dd>{words["shortcut.escape"]()}</dd></div>
    </dl>
  );
}
