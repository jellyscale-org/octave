import type { ReactNode, RefObject } from "react";
import { Link, NavLink, useLocation } from "react-router";
import { stateSearch, type BrowseKind } from "../data/browse.ts";
import type { Preferences } from "../data/preferences.ts";
import { useViewer } from "../data/viewer.tsx";
import { words } from "../words.ts";
import { Icon } from "./Icons.tsx";
import { SearchBox } from "./SearchBox.tsx";

interface ShellProps {
  children: ReactNode;
  mainRef: RefObject<HTMLElement | null>;
}

function browseAddress(kind: BrowseKind, preferences: Readonly<Preferences>) {
  return { pathname: `/${kind}`, search: stateSearch({ sort: preferences[`${kind}Sort`], filters: [] }) };
}

export function Shell({ children, mainRef }: ShellProps) {
  const viewer = useViewer();
  const { pathname } = useLocation();
  let skipWord: "nav.skipToFilms" | "nav.skipToShows" | null = null;
  if (pathname.startsWith("/films")) skipWord = "nav.skipToFilms";
  if (pathname.startsWith("/shows")) skipWord = "nav.skipToShows";

  return (
    <>
      <a
        className="skip-link"
        href="#content"
        onClick={(event) => {
          event.preventDefault();
          mainRef.current?.focus();
        }}
      >
        {words["nav.skipToContent"]()}
      </a>
      {skipWord && (
        <a
          className="skip-link"
          href="#browse-grid"
          onClick={(event) => {
            event.preventDefault();
            document.getElementById("browse-grid")?.focus();
          }}
        >
          {words[skipWord]()}
        </a>
      )}
      <header className="header">
        <Link className="header__brand" to="/" aria-label="Octave" />
        <nav className="header__nav" aria-label={words["nav.main"]()}>
          <NavLink className={({ isActive }) => (isActive ? "nav__link nav__link--current" : "nav__link")} to="/" end>
            {words["nav.home"]()}
          </NavLink>
          <NavLink className={({ isActive }) => (isActive ? "nav__link nav__link--current" : "nav__link")} to={browseAddress("films", viewer.preferences)}>
            {words["nav.films"]()}
          </NavLink>
          <NavLink className={({ isActive }) => (isActive ? "nav__link nav__link--current" : "nav__link")} to={browseAddress("shows", viewer.preferences)}>
            {words["nav.shows"]()}
          </NavLink>
        </nav>
        <div className="header__end">
          {!pathname.startsWith("/watch/") && <SearchBox />}
          <Link className="icon-button header__account" to="/settings/keyboard" aria-label={words["nav.account"]()} title={words["nav.account"]()}>
            <Icon name="account" />
          </Link>
        </div>
      </header>
      <main className="main" id="content" tabIndex={-1} ref={mainRef}>
        {children}
      </main>
    </>
  );
}
