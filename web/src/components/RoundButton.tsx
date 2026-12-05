import { useEffect, useRef, useState, type ButtonHTMLAttributes } from "react";
import { Icon, type IconName } from "./Icons.tsx";

interface RoundButtonProps extends Omit<ButtonHTMLAttributes<HTMLButtonElement>, "children"> {
  icon: IconName;
  // Its accessible name, always; shown on hover and keyboard focus, and always where nothing hovers.
  label: string;
  // Which way it opens, into the space it keeps for its words.
  opens: "left" | "right";
}

// A circle holding an icon that opens to show its words. Escape hides them, without moving the pointer or focus,
// until the next hover or focus.
export function RoundButton({ icon, label, opens, className, ...rest }: RoundButtonProps) {
  const button = useRef<HTMLButtonElement>(null);
  const [hushed, setHushed] = useState(false);

  useEffect(() => {
    function onKeyDown(event: KeyboardEvent) {
      const element = button.current;
      if (event.key !== "Escape" || event.defaultPrevented || !element) return;
      if (element.matches(":hover") || element === document.activeElement) setHushed(true);
    }
    document.addEventListener("keydown", onKeyDown);
    return () => document.removeEventListener("keydown", onKeyDown);
  }, []);

  const words = <span className="round__words">{label}</span>;
  const glyph = <Icon name={icon} />;
  return (
    <button
      {...rest}
      ref={button}
      className={`round round--${opens}${className ? ` ${className}` : ""}`}
      type="button"
      data-hushed={hushed || undefined}
      onPointerEnter={() => setHushed(false)}
      onFocus={() => setHushed(false)}
    >
      {opens === "left" ? words : glyph}
      {opens === "left" ? glyph : words}
    </button>
  );
}
