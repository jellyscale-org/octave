import { Link } from "react-router";
import { useFocusOnNavigate } from "../components/focus.ts";
import type { PlainWordKey } from "../data/display.ts";
import { words } from "../words.ts";

interface PlaceholderProps {
  heading: PlainWordKey;
  body?: PlainWordKey;
}

export function Placeholder({ heading, body }: PlaceholderProps) {
  const title = useFocusOnNavigate();
  return (
    <>
      <h1 className="page-title" tabIndex={-1} ref={title}>{words[heading]()}</h1>
      {body && <p className="featured__note">{words[body]()}</p>}
      <Link className="button button--quiet" to="/">{words["nav.home"]()}</Link>
    </>
  );
}
