import type { Person } from "../data/display.ts";
import { words } from "../words.ts";

// "Ines Halvorsen" is "IH": the first letters of the first and last names.
export function initials(name: string): string {
  const parts = name.split(/\s+/).filter(Boolean);
  const first = Array.from(parts[0] ?? "")[0] ?? "";
  const last = parts.length > 1 ? (Array.from(parts[parts.length - 1] ?? "")[0] ?? "") : "";
  return `${first}${last}`.toUpperCase();
}

// Below a film's card: its people in the server's order, each a round photo or initials, with name and role. Not links.
export function CastRow({ people }: { people: readonly Person[] }) {
  return (
    <section className="title-section" aria-labelledby="cast-heading">
      <h2 className="title-section__heading" id="cast-heading">{words["heading.castAndCrew"]()}</h2>
      <ul className="cast">
        {people.map((person) => (
          <li className="cast__person" key={person.name}>
            <div className="cast__face" aria-hidden="true">
              {person.hasPhoto ? (
                // Sample data names no real person and carries no borrowed picture, so its photos are drawn.
                <svg viewBox="0 0 120 120" focusable="false" className={`art art--${person.seed % 6} cast__photo`}>
                  <rect className="art__ground" width="120" height="120" />
                  <circle className="person__head" cx="60" cy="45" r="24" />
                  <path className="person__shoulders" d="M14 120 Q60 62 106 120 Z" />
                </svg>
              ) : initials(person.name)}
            </div>
            <p className="cast__name">{person.name}</p>
            <p className="cast__role">{person.role}</p>
          </li>
        ))}
      </ul>
    </section>
  );
}
