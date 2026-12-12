import {
  useLayoutEffect,
  useRef,
  useState,
  type KeyboardEvent as ReactKeyboardEvent,
  type ReactNode,
  type RefObject,
} from "react";
import { Link, NavLink, useLocation } from "react-router";
import { stateSearch, type BrowseKind } from "../data/browse.ts";
import { searchOffered } from "../data/search.ts";
import type { Preferences } from "../data/preferences.ts";
import { useViewer } from "../data/viewer.tsx";
import { useWho } from "../data/who.ts";
import { AccountButton, useAccountMenu, WithOthersLine } from "./AccountMenu.tsx";
import { askAheadEvents } from "./askAheadEvents.ts";
import { focusControl } from "./browseLayout.ts";
import { words } from "../words.ts";
import { Icon } from "./Icons.tsx";
import { SearchBox } from "./SearchBox.tsx";
import { ShortcutList } from "./Shortcuts.tsx";
import { isPlainSingleKey } from "./singleKey.ts";

interface ShellProps {
  children: ReactNode;
  mainRef: RefObject<HTMLElement | null>;
}

// The page keeps what has focus clear of the header, whose height changes as it wraps. It is measured as the header
// is attached, which comes before the page's own layout effects, so a page that sizes itself by it, such as the
// letter index, is right in its first frame.
function measureHeader(element: HTMLElement | null) {
  if (!element) return;
  const root = document.documentElement;
  const measure = () => root.style.setProperty("--header-block-size", `${element.getBoundingClientRect().height}px`);
  measure();
  const observer = new ResizeObserver(measure);
  observer.observe(element);
  return () => {
    observer.disconnect();
    root.style.removeProperty("--header-block-size");
  };
}

function browseAddress(kind: BrowseKind, preferences: Readonly<Preferences>) {
  return { pathname: `/${kind}`, search: stateSearch({ sort: preferences[`${kind}Sort`], filters: [] }) };
}

export function Shell({ children, mainRef }: ShellProps) {
  const viewer = useViewer();
  const account = useAccountMenu(useWho().chosen);
  const { pathname } = useLocation();
  const [shortcutsOpen, setShortcutsOpen] = useState(false);
  const shortcutOpener = useRef<HTMLElement | null>(null);
  const shortcutDone = useRef<HTMLButtonElement>(null);
  let skipWord: "nav.skipToFilms" | "nav.skipToShows" | null = null;
  if (pathname.startsWith("/films")) skipWord = "nav.skipToFilms";
  if (pathname.startsWith("/shows")) skipWord = "nav.skipToShows";

  // The player fills the window and answers its own single keys.
  const onPlayer = pathname.startsWith("/watch/");
  // Home's lead and a title page open on a stage: the bar rides over it there, in flow everywhere else.
  const overStage = pathname === "/" || pathname.startsWith("/title/");

  useLayoutEffect(() => {
    if (!viewer.preferences.singleKeys || onPlayer) return;
    function showShortcuts(event: KeyboardEvent) {
      if (!isPlainSingleKey(event, "?")) return;
      event.preventDefault();
      shortcutOpener.current = document.activeElement instanceof HTMLElement ? document.activeElement : null;
      setShortcutsOpen(true);
    }
    document.addEventListener("keydown", showShortcuts);
    return () => document.removeEventListener("keydown", showShortcuts);
  }, [viewer.preferences.singleKeys, onPlayer]);

  useLayoutEffect(() => {
    if (shortcutsOpen) shortcutDone.current?.focus();
  }, [shortcutsOpen]);

  function closeShortcuts() {
    setShortcutsOpen(false);
    shortcutOpener.current?.focus({ preventScroll: true });
  }

  function onShortcutSheetKeyDown(event: ReactKeyboardEvent<HTMLDivElement>) {
    if (event.key === "Escape") {
      event.preventDefault();
      closeShortcuts();
      return;
    }
    if (event.key !== "Tab") return;
    event.preventDefault();
    shortcutDone.current?.focus();
  }

  // The player fills the window with its own Back; a header behind it would only take focus out of sight.
  if (onPlayer) {
    return <main className="main" id="content" tabIndex={-1} ref={mainRef}>{children}</main>;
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
      {/* The grid keeps loading as it scrolls, so nothing after it is reliably reached by tabbing past it. */}
      {skipWord && (
        <a
          className="skip-link"
          href="#browse-letters"
          onClick={(event) => {
            event.preventDefault();
            focusControl("jump");
          }}
        >
          {words["nav.skipToLetters"]()}
        </a>
      )}
      <header className={overStage ? "header header--over-stage" : "header"} ref={measureHeader}>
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
          {(searchOffered || pathname.startsWith("/search")) && <SearchBox />}
          {account && <AccountButton account={account} />}
          {!account && (
            <Link className="icon-button header__account" to="/settings/keyboard" aria-label={words["nav.account"]()} title={words["nav.account"]()}>
              <Icon name="account" />
            </Link>
          )}
        </div>
        {account && <WithOthersLine account={account} />}
      </header>
      <main className="main" id="content" tabIndex={-1} ref={mainRef} {...askAheadEvents}>
        {children}
      </main>
      {account?.layer}
      {shortcutsOpen && (
        <div
          className="sheet-scrim"
          onClick={(event) => {
            if (event.target === event.currentTarget) closeShortcuts();
          }}
        >
          <div
            className="sheet sheet--shortcuts"
            role="dialog"
            aria-modal="true"
            aria-labelledby="shortcut-sheet-title"
            onKeyDown={onShortcutSheetKeyDown}
          >
            <h2 className="sheet__title" id="shortcut-sheet-title">{words["heading.shortcuts"]()}</h2>
            <ShortcutList />
            <div className="sheet__actions">
              <button className="button button--primary" type="button" ref={shortcutDone} onClick={closeShortcuts}>
                {words["action.done"]()}
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
