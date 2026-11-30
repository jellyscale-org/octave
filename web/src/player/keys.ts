export type PlayerAction =
  | "playPause"
  | "back"
  | "forward"
  | "volumeUp"
  | "volumeDown"
  | "mute"
  | "fullScreen"
  | "subtitles"
  | "shortcuts"
  | "hideBand";

// Arrows, Space and Escape always work; keys that type a character obey the single-key setting.
const alwaysOn: Record<string, PlayerAction> = {
  " ": "playPause",
  ArrowLeft: "back",
  ArrowRight: "forward",
  ArrowUp: "volumeUp",
  ArrowDown: "volumeDown",
  Escape: "hideBand",
};

const singleKeys: Record<string, PlayerAction> = {
  k: "playPause",
  j: "back",
  l: "forward",
  m: "mute",
  f: "fullScreen",
  c: "subtitles",
  "?": "shortcuts",
};

interface KeyPress {
  readonly key: string;
  readonly ctrlKey: boolean;
  readonly metaKey: boolean;
  readonly altKey: boolean;
  readonly target: EventTarget | null;
}

function ownsKey(target: EventTarget | null, key: string): boolean {
  if (!(target instanceof HTMLElement)) return false;
  if (key === " " || key === "Enter") return target.matches("button, a, select, input, [role=menuitemradio]");
  if (key.startsWith("Arrow")) return target.closest("[data-own-arrows]") !== null;
  return target.matches("input:not([type=range]), select, textarea");
}

export function actionFor(press: KeyPress, singleKeysOn: boolean): PlayerAction | undefined {
  if (press.ctrlKey || press.metaKey || press.altKey) return undefined;
  if (ownsKey(press.target, press.key)) return undefined;
  const always = alwaysOn[press.key];
  if (always) return always;
  if (!singleKeysOn) return undefined;
  return singleKeys[press.key.length === 1 ? press.key.toLowerCase() : press.key];
}
