import { useEffect, useLayoutEffect, useRef, type ReactNode } from "react";
import { flushSync } from "react-dom";
import { useLocation } from "react-router";
import { approvalRoute } from "../signIn/arrival.ts";
import { noticeWords } from "../signIn/noticeWords.ts";
import { checkAfterRestore, hideForCache, startSignIn, tryAgain, useSession, type SessionState } from "../signIn/session.ts";
import { words } from "../words.ts";
import { DeviceQuestion } from "./DeviceQuestion.tsx";

// The browser's back-forward cache keeps a picture of the page: it is cleared before, and checked with the server after.
function useCheckOnRestore() {
  useEffect(() => {
    const onPageHide = () => flushSync(hideForCache);
    const onPageShow = (event: PageTransitionEvent) => {
      if (event.persisted) flushSync(checkAfterRestore);
    };
    window.addEventListener("pagehide", onPageHide);
    window.addEventListener("pageshow", onPageShow);
    return () => {
      window.removeEventListener("pagehide", onPageHide);
      window.removeEventListener("pageshow", onPageShow);
    };
  }, []);
}

export function Frame({ children }: { children?: ReactNode }) {
  return (
    <div className="who sign-in">
      <span className="who__brand" role="img" aria-label="Octave" />
      {children}
    </div>
  );
}

// "Sign in", the address the page came from, what happened last, and the one button. Only a press leaves.
// Opened to approve a TV, it says so, and comes back to the approval.
function SignInScreen({ session, approving }: { session: SessionState; approving: boolean }) {
  const button = useRef<HTMLButtonElement>(null);
  const busy = session.status === "leaving" || session.status === "finishing";
  const notice = session.notice ? noticeWords(session.notice) : null;

  // The one page that focuses a control as it opens, so Enter is enough.
  useLayoutEffect(() => {
    window.scrollTo({ top: 0, behavior: "instant" });
    button.current?.focus({ preventScroll: true });
  }, []);

  return (
    <Frame>
      <main className="sign-in__main" id="content">
        <h1 className="who__title">{approving ? words["approve.signInFirst"]() : words["signIn.headingUnnamed"]()}</h1>
        <p className="sign-in__address" dir="ltr">{window.location.host}</p>
        <div className="sign-in__notes" role="status">
          {notice && (
            <div className="sign-in__message">
              <h2 className="sign-in__message-title">{notice.title}</h2>
              <p>{notice.body}</p>
            </div>
          )}
          {session.otherTab && !busy && <p className="sign-in__message">{words["signIn.otherTab"]()}</p>}
        </div>
        {!window.isSecureContext && (
          <div className="sign-in__message sign-in__message--warning">
            <h2 className="sign-in__message-title">{words["signIn.plainHttpTitle"]()}</h2>
            <p>{words["signIn.plainHttpBody"]()}</p>
          </div>
        )}
        <button
          className="button button--primary sign-in__button"
          type="button"
          ref={button}
          aria-disabled={busy}
          onClick={() => {
            if (!busy) void startSignIn();
          }}
        >
          {busy ? words["state.signingIn"]() : words["action.signIn"]()}
        </button>
        <p className="sign-in__hint">{words["signIn.onSignInPage"]()}</p>
        {approving && <p className="sign-in__hint">{words["approve.comeBack"]()}</p>}
      </main>
    </Frame>
  );
}

// Signed in here, but the server didn't answer as it should: nothing of the person shows until it does.
function CantCheck({ session }: { session: SessionState }) {
  const button = useRef<HTMLButtonElement>(null);
  const notice = noticeWords(session.notice ?? { kind: "no-answer" });

  useLayoutEffect(() => {
    button.current?.focus({ preventScroll: true });
  }, []);

  return (
    <Frame>
      <main className="sign-in__main" id="content">
        <h1 className="who__title">{notice.title}</h1>
        <p className="sign-in__address">{notice.body}</p>
        <button className="button button--primary sign-in__button" type="button" ref={button} onClick={tryAgain}>
          {words["action.tryAgain"]()}
        </button>
      </main>
    </Frame>
  );
}

// Nothing of anyone's shows until this browser is signed in, and asked whose device it is right after.
// Approving a TV shows nothing of the person, and asks whose device this is after its outcome.
export function SignInGate({ children }: { children: ReactNode }) {
  const session = useSession();
  const approving = useLocation().pathname === approvalRoute;
  useCheckOnRestore();

  if (session.status === "sample") return children;
  if (session.status === "signed-in") return session.askDevice && !approving ? <DeviceQuestion /> : children;
  if (session.status === "checking") return <Frame />;
  if (session.status === "unreachable") return <CantCheck session={session} />;
  return <SignInScreen session={session} approving={approving} />;
}
