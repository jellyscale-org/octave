import { useEffect, useState } from "react";
import type { BrowseKind } from "./browse.ts";
import type { DisplayTitle } from "./display.ts";
import { listPage, problemOf, type ListProblem } from "./serverLists.ts";

// What Home can show from the server today: each kind's newest titles. Without watch history there is no
// Continue watching, and the lists carry no date added, so films and shows can't share one row.

export type NewestShelf =
  | { status: "loading" }
  // `more` says the server holds titles after these, so the row's count isn't the library's.
  | { status: "ready"; titles: readonly DisplayTitle[]; more: boolean }
  | ListProblem;

const rowSize = 20;

// `attempt` changes to ask again.
export function useNewest(kind: BrowseKind, attempt: number): NewestShelf {
  const key = `${kind} ${attempt}`;
  const [answer, setAnswer] = useState<{ key: string; shelf: NewestShelf }>();

  useEffect(() => {
    let current = true;
    void listPage(kind, { sort: "added", order: "desc", limit: rowSize }).then((result) => {
      if (!current) return;
      if (result.kind !== "ok") return setAnswer({ key, shelf: problemOf(result) });
      setAnswer({ key, shelf: { status: "ready", titles: result.value.titles, more: result.value.next !== null } });
    });
    return () => {
      current = false;
    };
  }, [kind, key]);

  if (answer?.key !== key) return { status: "loading" };
  return answer.shelf;
}
