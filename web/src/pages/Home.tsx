import { Featured } from "../components/Featured.tsx";
import { TitleRow } from "../components/TitleRow.tsx";
import { useFocusOnNavigate } from "../components/focus.ts";
import { homeRows } from "../data/home.ts";
import { words } from "../words.ts";

export function Home() {
  const heading = useFocusOnNavigate();
  const rows = homeRows();
  const lead = rows.find((row) => row.layout === "wide")?.titles[0];

  return (
    <>
      <h1 className="page-title" tabIndex={-1} ref={heading}>{words["heading.home"]()}</h1>
      {lead ? <Featured title={lead} /> : <p className="empty">{words["empty.continueTitle"]()}</p>}
      <div className="home__rows">
        {rows.map((row) => <TitleRow key={row.id} row={row} />)}
      </div>
    </>
  );
}
