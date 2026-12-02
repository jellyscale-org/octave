import { Link } from "react-router";

// Where the tooltip lines up, so one at the band's edge stays on screen.
export type TipAlign = "start" | "center" | "end";

function Face({ icon, label }: { icon: string; label: string }) {
  return (
    <>
      <span className={`player-icon__glyph player-icon__glyph--${icon}`} aria-hidden="true" />
      <span className="player-tip" aria-hidden="true">{label}</span>
    </>
  );
}

// An icon alone, named, with its name in a tooltip for the pointer and the keyboard (foundations §7).
export function IconButton({ icon, label, onPress, pressed, tip = "center", large = false }: {
  icon: string;
  label: string;
  onPress: () => void;
  pressed?: boolean;
  tip?: TipAlign;
  large?: boolean;
}) {
  return (
    <button
      className={large ? "player-icon player-icon--large" : "player-icon"}
      type="button"
      aria-label={label}
      aria-pressed={pressed}
      data-tip={tip}
      onClick={onPress}
    >
      <Face icon={icon} label={label} />
    </button>
  );
}

export function IconLink({ icon, label, to, tip = "center" }: { icon: string; label: string; to: string; tip?: TipAlign }) {
  return (
    <Link className="player-icon" to={to} aria-label={label} data-tip={tip}>
      <Face icon={icon} label={label} />
    </Link>
  );
}
