import { Lead } from "../components/Lead.tsx";
import { TitleRow } from "../components/TitleRow.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { stateSearch } from "../data/browse.ts";
import type { HomeRow } from "../data/display.ts";
import { homeRows } from "../data/home.ts";
import { listsFromServer } from "../data/serverLists.ts";
import { useViewer } from "../data/viewer.tsx";
import { ServerHome } from "./ServerHome.tsx";
import { StraightLine } from "../components/StraightLine.tsx";
import { words } from "../words.ts";

const recentlyAddedGrid = { pathname: "/films", search: stateSearch({ sort: "newest", filters: [] }) };

function Rows({ rows }: { rows: readonly HomeRow[] }) {
  return rows.map((row) => {
    if (row.titles.length === 0) return null;
    if (row.id === "continue-watching") {
      return <TitleRow key={row.id} row={row} note={words["home.moreCount"]({ count: row.titles.length })} />;
    }
    if (row.id === "recently-added") {
      return <TitleRow key={row.id} row={row} note={words["home.newestFirst"]()} seeAll={recentlyAddedGrid} />;
    }
    return <TitleRow key={row.id} row={row} />;
  });
}

// A release build asks the server; a sample build keeps its invented Home.
export function Home() {
  if (listsFromServer) return <ServerHome />;
  return <SampleHome />;
}

function SampleHome() {
  const heading = useFocusOnNavigate();
  const viewer = useViewer();
  const rows = homeRows(viewer.historyOf).map((row) => {
    if (row.id !== "continue-watching") return row;
    return { ...row, titles: row.titles.filter((title) => viewer.isOnContinue(title.id, true)) };
  });
  // The lead is Continue watching's first title; the row holds the titles after it.
  const lead = rows.find((row) => row.id === "continue-watching")?.titles[0];
  const shelves = rows.map((row) => (row.id === "continue-watching" ? { ...row, titles: row.titles.slice(1) } : row));

  return (
    <div className="home">
      <h1 className="visually-hidden" tabIndex={-1} ref={heading}>{words["heading.home"]()}</h1>
      <StraightLine onClose={() => heading.current?.focus({ preventScroll: true })} />
      {lead && <Lead title={lead} />}
      {!lead && (
        <div className="home__empty">
          <h2 className="home__empty-title">{words["empty.continueTitle"]()}</h2>
          <p className="home__empty-body">{words["empty.continueBody"]()}</p>
        </div>
      )}
      <div className="home__rows">
        <Rows rows={shelves} />
      </div>
    </div>
  );
}
