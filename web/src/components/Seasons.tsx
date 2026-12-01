import type { KeyboardEvent } from "react";
import type { Season } from "../data/display.ts";
import { seasonName } from "../data/display.ts";
import { words } from "../words.ts";
import { ChoiceMenu } from "./ChoiceMenu.tsx";
import { Icon } from "./Icons.tsx";

// More than this many seasons use a Season menu instead of tabs.
const mostTabs = 5;

// Whether the seasons show as tabs, each tab labelling the episodes beneath it.
export function seasonsAsTabs(seasons: readonly Season[]): boolean {
  return seasons.length > 1 && seasons.length <= mostTabs;
}

export function seasonKey(season: Season): string {
  return String(season.number ?? "specials");
}

export function seasonTabId(season: Season): string {
  return `season-tab-${seasonKey(season)}`;
}

// What the Season menu says beside each season: watched, in progress, or how many episodes.
function seasonState(season: Season): string {
  const { episodes } = season;
  if (episodes.length > 0 && episodes.every((episode) => episode.watched)) return words["state.watched"]();
  if (episodes.some((episode) => episode.watched || episode.place)) return words["state.inProgress"]();
  return words["format.episodeCount"]({ count: episodes.length });
}

interface SeasonsProps {
  seasons: readonly Season[];
  selected: Season;
  panelId: string;
  onChoose: (season: Season) => void;
}

// Up to five seasons are tabs; more open a menu at the selected one; a single season needs neither.
export function Seasons({ seasons, selected, panelId, onChoose }: SeasonsProps) {
  if (seasons.length < 2) return null;

  if (seasons.length > mostTabs) {
    return (
      <div className="seasons seasons--many">
        <ChoiceMenu
          name={words["heading.seasons"]()}
          buttonName={`${seasonName(selected)}, ${words["format.seasonCount"]({ count: seasons.length })}`}
          className="button button--secondary"
          button={<><span>{seasonName(selected)}</span><Icon name="down" /></>}
          choices={seasons.map((season) => ({
            id: seasonKey(season),
            label: seasonName(season),
            detail: seasonState(season),
            selected: season === selected,
          }))}
          onPick={(id) => {
            const season = seasons.find((item) => seasonKey(item) === id);
            if (season) onChoose(season);
          }}
        />
      </div>
    );
  }

  function onKeyDown(event: KeyboardEvent<HTMLButtonElement>, index: number) {
    if (event.key !== "ArrowRight" && event.key !== "ArrowLeft") return;
    event.preventDefault();
    const next = seasons[index + (event.key === "ArrowRight" ? 1 : -1)];
    if (next) onChoose(next);
  }

  return (
    <div className="seasons" role="tablist" aria-label={words["heading.seasons"]()}>
      {seasons.map((season, index) => {
        const isSelected = season === selected;
        return (
          <button
            className="seasons__tab"
            role="tab"
            type="button"
            key={seasonKey(season)}
            id={seasonTabId(season)}
            data-season-key={seasonKey(season)}
            aria-selected={isSelected}
            aria-controls={isSelected ? panelId : undefined}
            onClick={() => onChoose(season)}
            onKeyDown={(event) => onKeyDown(event, index)}
          >
            {seasonName(season)}
          </button>
        );
      })}
    </div>
  );
}
