import { useEffect, useRef, useState, type ReactNode } from "react";
import { canRetry, ListProblem, refusalWords } from "../components/ListStates.tsx";
import { StraightLine } from "../components/StraightLine.tsx";
import { TitleRow } from "../components/TitleRow.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { stateSearch, type BrowseKind } from "../data/browse.ts";
import type { PlainWordKey } from "../data/display.ts";
import { useNewest, type NewestShelf } from "../data/serverHome.ts";
import type { ListProblem as Problem } from "../data/serverLists.ts";
import { words } from "../words.ts";

const patience = 500;
const placeholderCount = 8;
const newestFirst = stateSearch({ sort: "newest", filters: [] });

interface Row {
  kind: BrowseKind;
  shelf: NewestShelf;
  heading: PlainWordKey;
  onRetry: () => void;
}

function isProblem(shelf: NewestShelf): shelf is Problem {
  return shelf.status === "refused" || shelf.status === "failed";
}

// Nothing shows for a moment, then a row of placeholders in the row's shape, which never shimmer.
function RowPlaceholder() {
  const [shown, setShown] = useState(false);

  useEffect(() => {
    const timer = window.setTimeout(() => setShown(true), patience);
    return () => window.clearTimeout(timer);
  }, []);

  if (!shown) return null;
  return (
    <div className="shelf shelf--poster" aria-hidden="true" data-placeholders="">
      <ul className="shelf__track">
        {Array.from({ length: placeholderCount }, (_, index) => (
          <li className="shelf__item" key={index}>
            <span className="picture picture--poster" />
          </li>
        ))}
      </ul>
    </div>
  );
}

// A row that isn't showing its cards yet: its heading, with what stands in their place.
function RowWithHeading({ id, heading, children }: { id: string; heading: PlainWordKey; children: ReactNode }) {
  return (
    <section className="shelf" aria-labelledby={`row-${id}`}>
      <div className="shelf__head">
        <h2 className="shelf__heading" id={`row-${id}`} tabIndex={-1}>{words[heading]()}</h2>
      </div>
      {children}
    </section>
  );
}

// A row that fails keeps its heading and holds its error and Try again; the other rows work.
function NewestRow({ kind, shelf, heading, onRetry }: Row) {
  const id = `${kind}-newest`;
  const [retried, setRetried] = useState(false);

  // Try again goes as the row asks again, so focus waits on the row's heading, and moves to the new one when the
  // answer comes. A row that comes back empty hides, and focus goes to Home's heading.
  useEffect(() => {
    if (!retried) return;
    const rowHeading = document.getElementById(`row-${id}`) ?? document.querySelector<HTMLElement>(".home h1");
    rowHeading?.focus();
  }, [retried, id, shelf.status]);

  function retry() {
    setRetried(true);
    onRetry();
  }

  if (shelf.status === "loading" && !retried) return <RowPlaceholder />;
  if (shelf.status === "loading") return <RowWithHeading id={id} heading={heading}><RowPlaceholder /></RowWithHeading>;
  if (isProblem(shelf)) {
    return (
      <RowWithHeading id={id} heading={heading}>
        <div className="home__problem">
          <ListProblem problem={shelf} kind={kind} onRetry={retry} placement="end" />
        </div>
      </RowWithHeading>
    );
  }
  if (shelf.titles.length === 0) return null;
  return (
    <TitleRow
      row={{ id, heading, layout: "poster", titles: shelf.titles }}
      note={words["home.newestFirst"]()}
      seeAll={{ pathname: `/${kind}`, search: newestFirst }}
      countKnown={!shelf.more}
    />
  );
}

// Every row failed: the reason's words as a screen, with Try again, which takes focus.
function HomeProblem({ problems, onRetry }: { problems: readonly Problem[]; onRetry: () => void }) {
  const button = useRef<HTMLButtonElement>(null);
  const message = useRef<HTMLDivElement>(null);
  const refused = problems.find((problem) => problem.status === "refused");
  const shown = refused ?? { status: "failed" as const };
  const { title, body } = refused ? refusalWords(refused.reason, refused.action) : refusalWords("failed", "retry");
  const retry = canRetry(shown);

  useEffect(() => {
    (button.current ?? message.current)?.focus();
  }, []);

  return (
    <div className="home__empty" role="alert" tabIndex={-1} ref={message}>
      <h2 className="home__empty-title">{title}</h2>
      <p className="home__empty-body">{body}</p>
      {retry && (
        <button className="button button--secondary home__retry" type="button" ref={button} onClick={onRetry}>
          {words["action.tryAgain"]()}
        </button>
      )}
    </div>
  );
}

function EmptyLibrary() {
  return (
    <div className="home__empty">
      <h2 className="home__empty-title">{words["empty.libraryTitle"]()}</h2>
      <p className="home__empty-body">{words["empty.libraryBody"]()}</p>
    </div>
  );
}

function Rows({ rows }: { rows: readonly Row[] }) {
  const shelves = rows.map((row) => row.shelf);
  const problems = shelves.filter(isProblem);
  if (problems.length === rows.length) {
    return <HomeProblem problems={problems} onRetry={() => rows.forEach((row) => row.onRetry())} />;
  }
  const empty = shelves.every((shelf) => shelf.status === "ready" && shelf.titles.length === 0);
  if (empty) return <EmptyLibrary />;
  const loading = shelves.every((shelf) => shelf.status === "loading");
  return (
    <div className="home__rows">
      {loading && <p className="visually-hidden" role="status">{words["state.loading"]()}</p>}
      {rows.map((row) => <NewestRow key={row.kind} {...row} />)}
    </div>
  );
}

// Home for a signed-in server: only what the server can answer, never a sample. With no watch history yet,
// there is no lead and no Continue watching.
export function ServerHome() {
  const heading = useFocusOnNavigate();
  const [filmAttempt, setFilmAttempt] = useState(0);
  const [showAttempt, setShowAttempt] = useState(0);
  const rows: Row[] = [
    { kind: "films", shelf: useNewest("films", filmAttempt), heading: "heading.films", onRetry: () => setFilmAttempt((count) => count + 1) },
    { kind: "shows", shelf: useNewest("shows", showAttempt), heading: "heading.shows", onRetry: () => setShowAttempt((count) => count + 1) },
  ];

  return (
    <div className="home">
      <h1 className="visually-hidden" tabIndex={-1} ref={heading}>{words["heading.home"]()}</h1>
      <StraightLine onClose={() => heading.current?.focus({ preventScroll: true })} />
      <Rows rows={rows} />
    </div>
  );
}
