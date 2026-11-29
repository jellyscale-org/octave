import type { DisplayTitle, Place } from "../data/display.ts";
import { timeLeft } from "../data/display.ts";
import { words } from "../words.ts";

interface PlaceLineProps {
  title: DisplayTitle;
  place: Place;
}

export function PlaceLine({ title, place }: PlaceLineProps) {
  const remaining = timeLeft(place);
  const played = place.durationMinutes - place.leftMinutes;
  return (
    <div className="place">
      <progress
        className="place__bar"
        max={place.durationMinutes}
        value={played}
        aria-label={words["a11y.progress"]({ title: title.name, timeLeft: remaining })}
        aria-valuetext={remaining}
      />
      <span className="place__time">{remaining}</span>
    </div>
  );
}
