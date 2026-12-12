import { useRef, type Ref, type RefObject } from "react";
import { Link } from "react-router";
import { keepInside } from "./keepInside.ts";

function Face({ icon, label, tip }: { icon: string; label: string; tip: RefObject<HTMLSpanElement | null> }) {
  return (
    <>
      <span className={`player-icon__glyph player-icon__glyph--${icon}`} aria-hidden="true" />
      <span className="player-tip" aria-hidden="true" ref={tip}>{label}</span>
    </>
  );
}

// The tooltip moves inside the window as it shows, so one at the window's edge is never cut.
function useTip() {
  const tip = useRef<HTMLSpanElement>(null);
  const place = () => keepInside(tip.current);
  return { tip, handlers: { onPointerEnter: place, onFocus: place } };
}

// An icon alone, named, with its name in a tooltip for the pointer and the keyboard.
// size sets the glyph: an ordinary icon, the transport's skips, or the larger Pause. menu marks a button that opens a
// sheet, whose open state draws the ring round its icon.
export function IconButton({ icon, label, onPress, pressed, expanded, menu = false, size = "icon", ref }: {
  icon: string;
  label: string;
  onPress: () => void;
  pressed?: boolean;
  expanded?: boolean;
  menu?: boolean;
  size?: "icon" | "skip" | "large";
  ref?: Ref<HTMLButtonElement>;
}) {
  const { tip, handlers } = useTip();
  const classes = ["player-icon", `player-icon--${size}`, menu ? "player-icon--menu" : ""].filter(Boolean).join(" ");
  return (
    <button
      ref={ref}
      className={classes}
      type="button"
      aria-label={label}
      aria-pressed={pressed}
      aria-expanded={expanded}
      onClick={onPress}
      {...handlers}
    >
      <Face icon={icon} label={label} tip={tip} />
    </button>
  );
}

export function IconLink({ icon, label, caption, to }: { icon: string; label: string; caption?: string; to: string }) {
  const { tip, handlers } = useTip();
  return (
    <Link className="player-icon player-icon--icon" to={to} aria-label={label} {...handlers}>
      <Face icon={icon} label={caption ?? label} tip={tip} />
    </Link>
  );
}
