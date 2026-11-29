import type { FormEvent, ReactNode, RefObject } from "react";
import { Link, NavLink, useLocation, useNavigate } from "react-router";
import { lastSort, stateSearch, type BrowseKind } from "../data/browse.ts";
import { words } from "../words.ts";
import { Icon } from "./Icons.tsx";

interface ShellProps {
  children: ReactNode;
  mainRef: RefObject<HTMLElement | null>;
}

function browseAddress(kind: BrowseKind) {
  return { pathname: `/${kind}`, search: stateSearch({ sort: lastSort(kind), filters: [] }) };
}

export function Shell({ children, mainRef }: ShellProps) {
  const navigate = useNavigate();
  const { pathname } = useLocation();
  let skipWord: "nav.skipToFilms" | "nav.skipToShows" | null = null;
  if (pathname.startsWith("/films")) skipWord = "nav.skipToFilms";
  if (pathname.startsWith("/shows")) skipWord = "nav.skipToShows";

  function search(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const query = String(new FormData(event.currentTarget).get("q") ?? "").trim();
    navigate({ pathname: "/search", search: query ? `?q=${encodeURIComponent(query)}` : "" });
  }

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
          <NavLink className={({ isActive }) => (isActive ? "nav__link nav__link--current" : "nav__link")} to={browseAddress("films")}>
            {words["nav.films"]()}
          </NavLink>
          <NavLink className={({ isActive }) => (isActive ? "nav__link nav__link--current" : "nav__link")} to={browseAddress("shows")}>
            {words["nav.shows"]()}
          </NavLink>
        </nav>
        <div className="header__end">
          <form className="header__search" role="search" onSubmit={search}>
            <label className="visually-hidden" htmlFor="search-field">{words["search.fieldLabel"]()}</label>
            <input id="search-field" type="search" name="q" placeholder={words["search.fieldLabel"]()} />
            <button className="icon-button" type="submit" aria-label={words["nav.search"]()} title={words["nav.search"]()}>
              <Icon name="search" />
            </button>
          </form>
          <Link className="icon-button header__account" to="/settings" aria-label={words["nav.account"]()} title={words["nav.account"]()}>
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
