import type { CSSProperties } from "react";
import { words } from "../words.ts";
import { clock, spokenPlace } from "./time.ts";

function share(part: number, whole: number): string {
  if (whole <= 0) return "0%";
  return `${Math.min(100, (part / whole) * 100)}%`;
}

// A slider read as time. Left and Right skip by the stored step through the player's keys; dragging scrubs.
export function Timeline({ time, duration, buffered, onSeek }: {
  time: number;
  duration: number;
  buffered: number;
  onSeek: (time: number) => void;
}) {
  const style = { "--place": share(time, duration), "--buffered": share(buffered, duration) } as CSSProperties;
  return (
    <div className="timeline">
      <span className="timeline__time">{clock(time)}</span>
      <input
        className="timeline__slider"
        type="range"
        min={0}
        max={duration || 0}
        step="any"
        value={time}
        style={style}
        aria-label={words["player.timeline"]()}
        aria-valuetext={spokenPlace(time, duration)}
        onChange={(event) => onSeek(Number(event.target.value))}
      />
      <span className="timeline__time">{words["player.remaining"]({ time: clock(Math.max(0, duration - time)) })}</span>
    </div>
  );
}
