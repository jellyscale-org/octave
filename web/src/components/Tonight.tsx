import { useState } from "react";
import type { EpisodeAt } from "../data/display.ts";
import { words } from "../words.ts";
import { Icon } from "./Icons.tsx";
import { endsAt } from "./useClock.ts";

const counts = [1, 2, 3];

interface TonightProps {
  // The episode the action plays, then the ones after it in playing order.
  upcoming: readonly EpisodeAt[];
  // What is left of the first: from the viewer's place, or all of it.
  firstMinutes: number;
  now: number;
}

function shortName({ season, episode }: EpisodeAt): string {
  return words["format.episodeShort"]({ season: season.number ?? words["format.specials"](), episode: episode.number });
}

// Which episodes tonight's choice covers, and the minutes they take from now.
function tonightPlan(upcoming: readonly EpisodeAt[], firstMinutes: number, count: number) {
  const chosen = upcoming.slice(0, count);
  const minutes = chosen.reduce((sum, entry, index) => sum + (index === 0 ? firstMinutes : entry.episode.minutes), 0);
  const names = chosen.map(shortName);
  const list = words["format.episodeList"]({
    count: names.length,
    first: names[0] ?? "",
    middle: names.slice(1, -1).join(", "),
    last: names.at(-1) ?? "",
  });
  return { list, minutes };
}

// 1, 2 or 3 episodes, as many as are left, and when they will be finished.
export function Tonight({ upcoming, firstMinutes, now }: TonightProps) {
  const [count, setCount] = useState(1);
  const choices = counts.filter((choice) => choice <= upcoming.length);
  if (choices.length === 0) return null;
  const chosen = Math.min(count, choices.length);
  const plan = tonightPlan(upcoming, firstMinutes, chosen);

  return (
    <fieldset className="tonight">
      <legend className="tonight__heading">{words["heading.tonight"]()}</legend>
      <div className="tonight__choices">
        {choices.map((choice) => (
          <label className={choice === chosen ? "chip chip--selected tonight__choice" : "chip tonight__choice"} key={choice}>
            <input
              className="visually-hidden"
              type="radio"
              name="tonight"
              value={choice}
              checked={choice === chosen}
              onChange={() => setCount(choice)}
            />
            {choice === chosen && <Icon name="check" />}
            <span>{words["tonight.episodeCount"]({ count: choice })}</span>
          </label>
        ))}
      </div>
      <p className="tonight__result" aria-live="polite">
        {words["tonight.finishedBy"]({ episodes: plan.list, time: endsAt(now, plan.minutes) })}
      </p>
    </fieldset>
  );
}
