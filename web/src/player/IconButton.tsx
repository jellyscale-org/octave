// An icon alone, named, with its name as a tooltip (foundations §7).
export function IconButton({ icon, label, onPress, pressed }: {
  icon: string;
  label: string;
  onPress: () => void;
  pressed?: boolean;
}) {
  return (
    <button className="player-icon" type="button" aria-label={label} title={label} aria-pressed={pressed} onClick={onPress}>
      <span className={`player-icon__glyph player-icon__glyph--${icon}`} aria-hidden="true" />
    </button>
  );
}
