import type { Person } from "../data/display.ts";
import { words } from "../words.ts";
import { initials } from "./CastRow.tsx";

// Photos are drawn here: sample data names no real person and carries no borrowed picture.
export function People({ people }: { people: readonly Person[] }) {
  return (
    <div className="people">
      <ul className="people__list">
        {people.map((person) => (
          <li className="person" key={person.name}>
            <div
              className="person__picture"
              role="img"
              aria-label={person.hasPhoto
                ? words["person.role"]({ name: person.name, role: person.role })
                : words["a11y.personNoPhoto"]({ name: person.name })}
            >
              <svg viewBox="0 0 120 120" aria-hidden="true" focusable="false" className={`art art--${person.seed % 6} person__art`}>
                <rect className="art__ground" width="120" height="120" />
                {person.hasPhoto ? (
                  <>
                    <circle className="person__head" cx="60" cy="45" r="24" />
                    <path className="person__shoulders" d="M14 120 Q60 62 106 120 Z" />
                  </>
                ) : (
                  <text className="person__initial" x="60" y="86" textAnchor="middle">{initials(person.name)}</text>
                )}
              </svg>
            </div>
            <p className="person__name">{person.name}</p>
            <p className="person__role">{person.role}</p>
          </li>
        ))}
      </ul>
    </div>
  );
}
