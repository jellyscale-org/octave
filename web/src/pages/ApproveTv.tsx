import { useEffect, useLayoutEffect, useRef, useState, type FormEvent, type ReactNode } from "react";
import { useNavigate } from "react-router";
import { refusalWords } from "../components/ListStates.tsx";
import { Frame } from "../components/SignIn.tsx";
import { isolate, shortName } from "../data/untrusted.ts";
import { noticeWords } from "../signIn/noticeWords.ts";
import { sessionState, signInAfresh, useSession, type SessionNotice } from "../signIn/session.ts";
import { normalizeTvCode } from "../signIn/tvCode.ts";
import {
  approve,
  findApproval,
  firstShowing,
  forgetApproval,
  forgetProof,
  forgetTvOutcome,
  heldCode,
  keepOutcome,
  keepTvCode,
  keptOutcome,
  leaveToApprove,
  readTvCode,
  refusalAtSignIn,
  leavesOnce,
  takeLeaveOnce,
  type Approval,
  type Found,
  type TvDevice,
} from "../signIn/tvApproval.ts";
import { words } from "../words.ts";

// Approving a device from a phone or computer (screen 01, B9, B13 and B14; the web's account page, AP1 to AP22): the
// sign-in page first, then the question, then Approve approves at once. One narrow column under the wordmark.
// What the device says of itself is untrusted text: cleaned, shortened, isolated and shown only as text.

type Outcome = Exclude<Approval, { kind: "signed-out" }> | { kind: "declined" };

// What shows above a fallback's button: a lead line, then a message's title and body.
interface Message {
  lead?: string;
  title: string;
  body?: string;
}

type View =
  // Tries counts codes refused here, so each one is read out again.
  | { kind: "type-code"; tries: number }
  | { kind: "leaving"; code: string }
  | { kind: "busy"; code: string }
  // Back from the sign-in page without a proof: one button to go again. Expired after a sign-in that ended.
  | { kind: "fallback"; code: string; message: Message; expired: boolean; leaving: boolean }
  | { kind: "question"; device: TvDevice; again: boolean; approving: boolean; offline: boolean }
  | { kind: "outcome"; outcome: Outcome; device: TvDevice; leaving: boolean }
  | { kind: "problem"; code: string; title: string; body: string };

// The server's name and the account's aren't known on the web yet, so sentences use their general forms.
const unnamed = { serverNamed: "other", serverName: "" };

const notYet: Message = { title: words["approve.notYet"]() };
const expiredMessage: Message = { title: words["approve.expiredTitle"](), body: words["approve.expiredBody"]() };

// The proof trip refused at the sign-in page, for a browser signed in here (AP22). Nothing about the device shows.
function refusedProofMessage(reason: string): Message {
  switch (reason) {
    case "no-access":
      return { lead: words["approve.nothingApproved"](), title: words["signIn.notLetInTitle"](unnamed), body: words["signIn.notLetInBody"](unnamed) };
    case "account-off":
      return {
        lead: words["approve.nothingApproved"](),
        title: words["reason.server.account-off.title"](unnamed),
        body: words["reason.server.account-off.body"](unnamed),
      };
    case "provider-unavailable":
      return { title: words["signIn.providerDownTitle"](unnamed), body: words["approve.providerDownBody"]() };
    default:
      return { title: words["approve.nothingApproved"](), body: words["approve.notDoneBodyThisAccount"](unnamed) };
  }
}

// A sign-in that also proves who the person is, refused or not finished (AP22, signed out): screen 01's words.
function signedOutMessage(notice: SessionNotice | null): Message {
  if (notice === null || notice.kind === "no-answer") return notYet;
  // The trip found no account: the person isn't let in.
  const said = notice.kind === "refused" && notice.reason === "proof-other-person"
    ? noticeWords({ kind: "refused", reason: "no-access", action: notice.action })
    : noticeWords(notice);
  return { title: said.title, body: said.body };
}

function fallbackFor(code: string, refusal: string | null): View {
  const session = sessionState();
  const signedIn = session.status === "signed-in" || session.status === "sample";
  const expired = signedIn ? refusal === "sign-in-ended" : session.notice?.kind === "ended";
  const message = signedIn ? refusalMessage(refusal) : signedOutMessage(session.notice);
  return { kind: "fallback", code, message: expired ? expiredMessage : message, expired, leaving: false };
}

function refusalMessage(refusal: string | null): Message {
  return refusal === null ? notYet : refusedProofMessage(refusal);
}

function firstView(signedIn: boolean): View {
  const proofFor = heldCode();
  if (signedIn && proofFor !== null) return { kind: "busy", code: proofFor };
  // A proof is no use without the sign-in it belongs to.
  forgetProof();
  const kept = keptOutcome();
  if (kept) return { kind: "outcome", outcome: { kind: kept.outcome }, device: kept.device, leaving: false };
  const code = readTvCode();
  if (code === null) return { kind: "type-code", tries: 0 };
  return fallbackOrLeaving(code);
}

// Opening a TV's link leaves for the sign-in page by itself, once; anything else waits for a press.
function fallbackOrLeaving(code: string): View {
  if (leavesOnce()) return { kind: "leaving", code };
  return fallbackFor(code, refusalAtSignIn());
}

function viewOf(found: Found, code: string): View | null {
  if (found.kind === "found") return { kind: "question", device: found.device, again: !firstShowing(), approving: false, offline: false };
  if (found.kind === "code-ended") return { kind: "outcome", outcome: { kind: "code-ended" }, device: { code, app: "", name: null }, leaving: false };
  // This browser's sign-in ended: the page is being replaced.
  if (found.kind === "refused" && found.reason === "not-signed-in") return null;
  if (found.kind === "refused") return { kind: "problem", code, ...refusalWords(found.reason, found.action) };
  return {
    kind: "problem",
    code,
    title: words["reason.octave.no-answer.title"]({ ...unnamed, address: "" }),
    body: words["reason.octave.no-answer.body"](),
  };
}

function kindOf(app: string): string {
  if (app === "android-tv") return words["devices.kindAndroidTv"]();
  return shortName(app) ?? words["approve.device"]();
}

// The name the device gave, or its kind when it gave none worth showing.
function deviceName(device: TvDevice): string {
  return shortName(device.name) ?? kindOf(device.app);
}

function spelled(code: string): string {
  return Array.from(code.replace("-", "")).join(" ");
}

function PlainPageWarning() {
  if (window.isSecureContext) return null;
  return (
    <div className="sign-in__message sign-in__message--warning">
      <h2 className="sign-in__message-title">{words["signIn.plainHttpTitle"]()}</h2>
      <p>{words["signIn.plainHttpBody"]()}</p>
    </div>
  );
}

function MessageBox({ message }: { message: Message }) {
  return (
    <div className="sign-in__notes" role="status">
      <div className="sign-in__message">
        <h2 className="sign-in__message-title">{message.lead ?? message.title}</h2>
        {message.lead !== undefined && <p>{message.title}</p>}
        {message.body !== undefined && <p>{message.body}</p>}
      </div>
    </div>
  );
}

function Page({ heading, viewKey, children }: { heading?: string; viewKey: string; children?: ReactNode }) {
  const title = useRef<HTMLHeadingElement>(null);

  // Each step and outcome is read as it appears: focus moves to its heading, so no single press answers.
  useLayoutEffect(() => {
    window.scrollTo({ top: 0, behavior: "instant" });
    title.current?.focus({ preventScroll: true });
  }, [viewKey]);

  return (
    <Frame>
      <main className="sign-in__main" id="content" aria-busy={heading === undefined}>
        {heading !== undefined && <h1 className="who__title" tabIndex={-1} ref={title}>{heading}</h1>}
        {children}
      </main>
    </Frame>
  );
}

function OneButton({ label, busy, onPress }: { label: string; busy: boolean; onPress: () => void }) {
  return (
    <button className="button button--primary sign-in__button" type="button" aria-disabled={busy} onClick={() => !busy && onPress()}>
      {busy ? words["state.signingIn"]() : label}
    </button>
  );
}

function TypeCode({ tries, onCode }: { tries: number; onCode: (typed: string) => void }) {
  const field = useRef<HTMLInputElement>(null);
  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onCode(field.current?.value ?? "");
    field.current?.focus();
  }
  return (
    <Page heading={words["approve.typeCodeTitle"]()} viewKey="type-code">
      <p className="sign-in__address">{words["approve.typeCodeBody"]()}</p>
      <form className="approve__form" noValidate onSubmit={submit}>
        <label className="approve__label" htmlFor="tv-code">{words["approve.typeCodeLabel"]()}</label>
        <input
          className="approve__field"
          id="tv-code"
          ref={field}
          type="text"
          autoComplete="off"
          autoCapitalize="characters"
          autoCorrect="off"
          spellCheck={false}
          enterKeyHint="go"
          aria-invalid={tries > 0}
          aria-describedby="tv-code-hint"
        />
        {/* A code that isn't eight letters is refused here, and the hint is read again as its error. */}
        <p className="approve__hint" id="tv-code-hint" aria-live="polite">
          <span key={tries}>{words["approve.typeCodeHint"]()}</span>
        </p>
        <PlainPageWarning />
        <button className="button button--primary sign-in__button" type="submit">{words["action.continue"]()}</button>
      </form>
    </Page>
  );
}

function Leaving() {
  return (
    <Page viewKey="leaving">
      <p className="sign-in__hint" role="status">{words["approve.leaving"]()}</p>
    </Page>
  );
}

function Fallback({ view, signedIn, onSignIn }: { view: Extract<View, { kind: "fallback" }>; signedIn: boolean; onSignIn: () => void }) {
  const line = signedIn && !view.expired ? words["approve.signInNextSignedIn"]() : words["approve.signInNext"]();
  const label = view.expired ? words["action.signInAgain"]() : words["action.signIn"]();
  return (
    <Page heading={words["approve.signInFirst"]()} viewKey="fallback">
      <p className="sign-in__address" dir="ltr">{window.location.host}</p>
      <MessageBox message={view.message} />
      <PlainPageWarning />
      <OneButton label={label} busy={view.leaving} onPress={onSignIn} />
      <p className="sign-in__hint">{line}</p>
    </Page>
  );
}

interface QuestionProps {
  view: Extract<View, { kind: "question" }>;
  onApprove: () => void;
  onDecline: () => void;
}

function Question({ view, onApprove, onDecline }: QuestionProps) {
  const { device, approving } = view;
  const name = shortName(device.name);
  return (
    <Page heading={words["approve.title"]()} viewKey="question">
      <p className="sign-in__address" dir="ltr">{window.location.host}</p>
      {view.again && <MessageBox message={notYet} />}
      <dl className="approve__facts">
        <div className="approve__fact">
          <dt>{words["approve.code"]()}</dt>
          <dd>
            <span className="approve__code" aria-hidden="true">{device.code}</span>
            <span className="visually-hidden">{spelled(device.code)}</span>
          </dd>
        </div>
        <div className="approve__fact">
          <dt>{words["approve.device"]()}</dt>
          <dd>
            {name !== null && <bdi className="approve__name">{name}</bdi>}
            <span className="approve__kind">{kindOf(device.app)}</span>
          </dd>
        </div>
      </dl>
      <p className="sign-in__hint">{words["approve.check"]()}</p>
      <p className="approve__warn">{words["approve.warnThisAccount"]()}</p>
      <PlainPageWarning />
      {view.offline && <MessageBox message={{ title: words["approve.offlineTitle"](), body: words["approve.offlineBody"]() }} />}
      {/* Decline first and quieter, Approve last and filled: the same size, and Decline is never out of reach. */}
      <div className="approve__choices">
        <button className="button button--secondary" type="button" aria-disabled={approving} onClick={() => !approving && onDecline()}>
          {words["action.decline"]()}
        </button>
        <button className="button button--primary" type="button" aria-disabled={approving} onClick={() => !approving && onApprove()}>
          {approving ? words["state.approving"]() : words["action.approve"]()}
        </button>
      </div>
    </Page>
  );
}

type Action = "done" | "continue" | "sign-in" | "sign-in-again" | "sign-in-afresh" | "try-again";

interface OutcomeWords {
  heading: string;
  body?: string;
  // The words of a refusal, under the heading.
  refusal?: { title: string; body: string };
  action: Action;
}

function outcomeWords(outcome: Outcome, device: TvDevice): OutcomeWords {
  const named = { device: isolate(deviceName(device)) };
  switch (outcome.kind) {
    case "done":
      return { heading: words["approve.doneTitle"](named), body: words["approve.doneBody"](), action: "done" };
    case "declined":
      return { heading: words["approve.notDoneTitle"](named), body: words["approve.declinedBody"](), action: "done" };
    case "no-answer":
      return { heading: words["approve.noAnswerTitle"](), body: words["approve.noAnswerBody"](named), action: "done" };
    case "code-ended":
      return { heading: words["approve.noDeviceTitle"](), body: words["approve.noDeviceBody"](), action: "continue" };
    case "proof-ended":
      return { heading: words["approve.expiredTitle"](), body: words["approve.expiredBody"](), action: "sign-in-again" };
    case "not-approved":
      return { heading: words["approve.notDoneTitle"](named), body: words["approve.notDoneBodyThisAccount"](unnamed), action: "sign-in" };
    case "provider-down":
      return { heading: words["approve.notDoneTitle"](named), body: words["approve.providerDownBody"](), action: "try-again" };
    case "not-let-in":
      return {
        heading: words["approve.nothingApproved"](),
        refusal: { title: words["signIn.notLetInTitle"](unnamed), body: words["signIn.notLetInBody"](unnamed) },
        action: "sign-in-afresh",
      };
    case "account-off":
      return {
        heading: words["approve.nothingApproved"](),
        refusal: { title: words["reason.server.account-off.title"](unnamed), body: words["reason.server.account-off.body"](unnamed) },
        action: "sign-in-afresh",
      };
    case "retry": {
      const said = refusalWords(outcome.reason, outcome.action);
      return { heading: said.title, body: said.body, action: "try-again" };
    }
    case "refused":
      return { heading: words["approve.notDoneTitle"](named), refusal: refusalWords(outcome.reason, outcome.action), action: "done" };
  }
}

const actionLabels: Record<Action, () => string> = {
  done: () => words["action.done"](),
  continue: () => words["action.continue"](),
  "sign-in": () => words["action.signIn"](),
  "sign-in-again": () => words["action.signInAgain"](),
  "sign-in-afresh": () => words["action.signIn"](),
  "try-again": () => words["action.tryAgain"](),
};

function OutcomePage({ view, onAction }: { view: Extract<View, { kind: "outcome" }>; onAction: (action: Action) => void }) {
  const said = outcomeWords(view.outcome, view.device);
  return (
    <Page heading={said.heading} viewKey={`outcome-${view.outcome.kind}`}>
      {said.body !== undefined && <p className="sign-in__address">{said.body}</p>}
      {said.refusal && (
        <div className="sign-in__message">
          <h2 className="sign-in__message-title">{said.refusal.title}</h2>
          <p>{said.refusal.body}</p>
        </div>
      )}
      <OneButton label={actionLabels[said.action]()} busy={view.leaving} onPress={() => onAction(said.action)} />
    </Page>
  );
}

// Waits until the tab is in view, so a link opened in a background tab leaves only once it is first shown, and until
// the page has loaded: a browser may replace the history entry of a page that leaves while loading, and then Back
// from the sign-in page would skip this page and its fallback.
function whenReady(then: () => void): () => void {
  const ready = () => document.visibilityState === "visible" && document.readyState === "complete";
  if (ready()) {
    then();
    return () => {};
  }
  const onChange = () => {
    if (!ready()) return;
    stop();
    then();
  };
  function stop() {
    document.removeEventListener("visibilitychange", onChange);
    window.removeEventListener("load", onChange);
  }
  document.addEventListener("visibilitychange", onChange);
  window.addEventListener("load", onChange);
  return stop;
}

export function ApproveTv() {
  const session = useSession();
  const signedIn = session.status === "signed-in" || session.status === "sample";
  const [view, setView] = useState<View>(() => firstView(signedIn));
  const navigate = useNavigate();

  async function leave(code: string) {
    const left = await leaveToApprove(code, signedIn, session.askDevice);
    if (left === "held") setView({ kind: "busy", code });
    if (left === "failed") setView(fallbackFor(code, null));
  }

  // Opening a TV's link: straight to the sign-in page, once the tab is in view.
  useEffect(() => {
    if (view.kind !== "leaving") return;
    const code = view.code;
    return whenReady(() => {
      if (takeLeaveOnce()) void leave(code);
    });
  }, [view]);

  // Shown again from the back-forward cache while leaving: nothing leaves again by itself; a press is needed.
  useEffect(() => {
    const onPageShow = (event: PageTransitionEvent) => {
      if (!event.persisted) return;
      setView((shown) => {
        if (shown.kind === "leaving" || (shown.kind === "fallback" && shown.leaving)) return fallbackFor(shown.code, null);
        if (shown.kind === "outcome" && shown.leaving) return fallbackFor(shown.device.code, null);
        return shown;
      });
    };
    window.addEventListener("pageshow", onPageShow);
    return () => window.removeEventListener("pageshow", onPageShow);
  }, []);

  // A code to look up, with a proof held for it: what the device says it is, before anything is approved.
  useEffect(() => {
    if (view.kind !== "busy") return;
    const code = view.code;
    let current = true;
    void findApproval(code).then((found) => {
      const next = viewOf(found, code);
      if (current && next) setView(next);
    });
    return () => {
      current = false;
    };
  }, [view]);

  function typed(text: string) {
    const code = normalizeTvCode(text);
    if (code === null) {
      setView({ kind: "type-code", tries: view.kind === "type-code" ? view.tries + 1 : 1 });
      return;
    }
    keepTvCode(code);
    setView({ kind: "leaving", code });
    void leave(code);
  }

  function signInFromFallback(fallback: Extract<View, { kind: "fallback" }>) {
    setView({ ...fallback, leaving: true });
    void leave(fallback.code);
  }

  async function approveDevice(question: Extract<View, { kind: "question" }>) {
    const { device } = question;
    if (!navigator.onLine) {
      setView({ ...question, offline: true });
      return;
    }
    setView({ ...question, approving: true, offline: false });
    const result = await approve(device);
    if (result.kind === "signed-out") return;
    if (result.kind === "done" || result.kind === "no-answer") keepOutcome(result.kind, device);
    setView({ kind: "outcome", outcome: result, device, leaving: false });
  }

  function decline(device: TvDevice) {
    forgetProof();
    keepOutcome("declined", device);
    setView({ kind: "outcome", outcome: { kind: "declined" }, device, leaving: false });
  }

  function act(action: Action, outcome: Extract<View, { kind: "outcome" }>) {
    const { code } = outcome.device;
    if (action === "done") {
      forgetApproval();
      navigate("/");
      return;
    }
    if (action === "continue") {
      forgetApproval();
      setView({ kind: "type-code", tries: 0 });
      return;
    }
    forgetTvOutcome();
    if (action === "sign-in-afresh") {
      setView({ ...outcome, leaving: true });
      void signInAfresh(code);
      return;
    }
    if (action === "try-again") {
      // Try again looks the code up afresh while a proof is held; otherwise it waits for a press to sign in.
      setView(heldCode() === code ? { kind: "busy", code } : fallbackFor(code, null));
      return;
    }
    setView({ ...outcome, leaving: true });
    void leave(code);
  }

  switch (view.kind) {
    case "type-code":
      return <TypeCode tries={view.tries} onCode={typed} />;
    case "leaving":
      return <Leaving />;
    case "busy":
      return <Page viewKey="busy" />;
    case "fallback":
      return <Fallback view={view} signedIn={signedIn} onSignIn={() => signInFromFallback(view)} />;
    case "question":
      return <Question view={view} onApprove={() => void approveDevice(view)} onDecline={() => decline(view.device)} />;
    case "outcome":
      return <OutcomePage view={view} onAction={(action) => act(action, view)} />;
    case "problem":
      return (
        <Page heading={view.title} viewKey="problem">
          <p className="sign-in__address">{view.body}</p>
          <button className="button button--primary sign-in__button" type="button" onClick={() => setView({ kind: "busy", code: view.code })}>
            {words["action.tryAgain"]()}
          </button>
        </Page>
      );
  }
}
