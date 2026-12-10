import { useLayoutEffect, useRef } from "react";
import { noticeWords } from "../signIn/noticeWords.ts";
import { startSignIn, type SessionState } from "../signIn/session.ts";
import { words } from "../words.ts";
import { Icon } from "./Icons.tsx";

// Who's watching? with nobody signed in: what happened last, then Add a person alone, which goes straight to the
// sign-in page. Only a press leaves.
export function NobodyWatching({ session }: { session: SessionState }) {
  const addPerson = useRef<HTMLButtonElement>(null);
  const busy = session.status === "leaving" || session.status === "finishing";
  const notice = session.notice ? noticeWords(session.notice) : null;
  // What happened last and any warning are read with Add a person too: on a page that opens with them, focus lands
  // on it before a live region would speak.
  const describedBy = [notice && "who-notice", !window.isSecureContext && "who-plain-http", "who-nobody"].filter(Boolean).join(" ");

  // The one page that focuses a control as it opens, so Enter is enough: a stray press only starts signing in.
  useLayoutEffect(() => {
    window.scrollTo({ top: 0, behavior: "instant" });
    addPerson.current?.focus({ preventScroll: true });
  }, []);

  return (
    <div className="who">
      <span className="who__brand" role="img" aria-label="Octave" />
      <main className="who__main" id="content">
        <h1 className="who__title" id="who-title">{words["who.title"]()}</h1>
        <div className="sign-in__notes" role="status">
          {notice && (
            <div className="sign-in__message" id="who-notice">
              <h2 className="sign-in__message-title">{notice.title}</h2>
              <p>{notice.body}</p>
            </div>
          )}
          {session.otherTab && !busy && <p className="sign-in__message">{words["signIn.otherTab"]()}</p>}
        </div>
        {!window.isSecureContext && (
          <div className="sign-in__message sign-in__message--warning" id="who-plain-http">
            <h2 className="sign-in__message-title">{words["signIn.plainHttpTitle"]()}</h2>
            <p>{words["signIn.plainHttpBody"]()}</p>
          </div>
        )}
        <ul className="who__people" aria-labelledby="who-title">
          <li className="who-person who-person--add">
            <button
              className="who-person__choose"
              type="button"
              ref={addPerson}
              aria-disabled={busy}
              aria-describedby={describedBy}
              onClick={() => {
                if (!busy) void startSignIn();
              }}
            >
              <span className="who-person__initial" aria-hidden="true"><Icon name="add" /></span>
              <span className="who-person__name">{busy ? words["state.signingIn"]() : words["who.addPerson"]()}</span>
            </button>
          </li>
        </ul>
        <div className="who__notes" id="who-nobody">
          <p>{words["who.nobody"]()}</p>
          <p>{words["who.nobodyNextUnnamed"]()}</p>
          <p className="who__address" dir="ltr">{window.location.host}</p>
        </div>
      </main>
    </div>
  );
}
