import { useEffect, useLayoutEffect, useRef, useState, type FormEvent, type ReactNode } from "react";
import { useNavigate } from "react-router";
import { refusalWords } from "../components/ListStates.tsx";
import { Frame } from "../components/SignIn.tsx";
import { isolate, shortName } from "../data/untrusted.ts";
import { signInAfresh, useSession } from "../signIn/session.ts";
import { normalizeTvCode } from "../signIn/tvCode.ts";
import {
  backFromProof,
  findApproval,
  finishProof,
  forgetTvCode,
  forgetTvOutcome,
  keepOutcome,
  keepTvCode,
  keptOutcome,
  readTvCode,
  startProof,
  type Found,
  type Outcome,
  type TvDevice,
} from "../signIn/tvApproval.ts";
import { words } from "../words.ts";

// Approving a TV from a phone or computer (screen 01, B9, B13 and B14): one narrow column under the wordmark.
// What the TV says of itself is untrusted text: cleaned, shortened, isolated and shown only as text.

type View =
  // Tries counts codes refused here, so each one is read out again.
  | { kind: "type-code"; tries: number }
  | { kind: "busy"; code: string | null }
  | { kind: "question"; device: TvDevice; leaving: boolean }
  | { kind: "outcome"; outcome: Outcome; device: TvDevice }
  | { kind: "problem"; code: string; title: string; body: string };

// The server's name and the account's aren't known on the web yet, so sentences use their general forms.
const unnamed = { serverNamed: "other", serverName: "" };

function firstView(): View {
  if (backFromProof()) return { kind: "busy", code: null };
  const kept = keptOutcome();
  if (kept) return { kind: "outcome", ...kept };
  const code = readTvCode();
  return code === null ? { kind: "type-code", tries: 0 } : { kind: "busy", code };
}

function viewOf(found: Found, code: string): View {
  if (found.kind === "found") return { kind: "question", device: found.device, leaving: false };
  if (found.kind === "code-ended") return { kind: "outcome", outcome: "code-ran-out", device: { code, app: "", name: null } };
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

// The name the TV gave, or its kind when it gave none worth showing.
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

function Question({ device, leaving, onApprove, onDecline }: { device: TvDevice; leaving: boolean; onApprove: () => void; onDecline: () => void }) {
  const name = shortName(device.name);
  return (
    <Page heading={words["approve.title"]()} viewKey="question">
      <p className="sign-in__address" dir="ltr">{window.location.host}</p>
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
      <div className="approve__choices">
        <button className="button button--secondary" type="button" aria-disabled={leaving} onClick={() => !leaving && onApprove()}>
          {words["action.approve"]()}
        </button>
        <button className="button button--secondary" type="button" aria-disabled={leaving} onClick={() => !leaving && onDecline()}>
          {words["action.decline"]()}
        </button>
      </div>
      <p className="sign-in__hint">{words["approve.proofNext"]()}</p>
    </Page>
  );
}

interface OutcomeWords {
  heading: string;
  body: string;
  // The words of a refusal of the person, under "Nothing was approved."
  refusal?: { title: string; body: string };
  action: "done" | "try-again" | "sign-in" | "continue";
}

function outcomeWords(outcome: Outcome, device: TvDevice): OutcomeWords {
  const named = { device: isolate(deviceName(device)) };
  switch (outcome) {
    case "done":
      return { heading: words["approve.doneTitle"](named), body: words["approve.doneBody"](), action: "done" };
    case "declined":
      return { heading: words["approve.notDoneTitle"](named), body: words["approve.declinedBody"](), action: "done" };
    case "provider-down":
      return { heading: words["approve.notDoneTitle"](named), body: words["approve.providerDownBody"](), action: "try-again" };
    case "code-ran-out":
      return { heading: words["approve.codeRanOutTitle"](), body: words["approve.codeRanOutBody"](), action: "continue" };
    case "not-let-in":
      return {
        heading: words["approve.nothingApproved"](),
        body: "",
        refusal: { title: words["signIn.notLetInTitle"](unnamed), body: words["signIn.notLetInBody"](unnamed) },
        action: "sign-in",
      };
    case "account-off":
      return {
        heading: words["approve.nothingApproved"](),
        body: "",
        refusal: { title: words["reason.server.account-off.title"](unnamed), body: words["reason.server.account-off.body"](unnamed) },
        action: "sign-in",
      };
    case "not-approved":
      return { heading: words["approve.notDoneTitle"](named), body: words["approve.notDoneBodyThisAccount"](unnamed), action: "try-again" };
  }
}

const actionLabels = {
  done: () => words["action.done"](),
  "try-again": () => words["action.tryAgain"](),
  "sign-in": () => words["action.signIn"](),
  continue: () => words["action.continue"](),
};

function OutcomePage({ outcome, device, onAction }: { outcome: Outcome; device: TvDevice; onAction: (action: OutcomeWords["action"]) => void }) {
  const said = outcomeWords(outcome, device);
  return (
    <Page heading={said.heading} viewKey={`outcome-${outcome}`}>
      {said.body !== "" && <p className="sign-in__address">{said.body}</p>}
      {said.refusal && (
        <div className="sign-in__message">
          <h2 className="sign-in__message-title">{said.refusal.title}</h2>
          <p>{said.refusal.body}</p>
        </div>
      )}
      <button className="button button--primary sign-in__button" type="button" onClick={() => onAction(said.action)}>
        {actionLabels[said.action]()}
      </button>
    </Page>
  );
}

export function ApproveTv() {
  const [view, setView] = useState<View>(firstView);
  const askDevice = useSession().askDevice;
  const navigate = useNavigate();

  // Back from proving who the person is: the proof is sent once, and its outcome kept for a reload.
  useEffect(() => {
    void finishProof()?.then((approved) => setView({ kind: "outcome", ...approved }));
  }, []);

  // A code to look up: what the TV says it is, before anything is approved.
  useEffect(() => {
    if (view.kind !== "busy" || view.code === null) return;
    const code = view.code;
    let current = true;
    void findApproval(code).then((found) => {
      if (current) setView(viewOf(found, code));
    });
    return () => {
      current = false;
    };
  }, [view]);

  function settle(outcome: Outcome, device: TvDevice) {
    keepOutcome({ outcome, device });
    setView({ kind: "outcome", outcome, device });
  }

  function typed(text: string) {
    const code = normalizeTvCode(text);
    if (code === null) {
      setView({ kind: "type-code", tries: view.kind === "type-code" ? view.tries + 1 : 1 });
      return;
    }
    keepTvCode(code);
    setView({ kind: "busy", code });
  }

  async function approve(device: TvDevice) {
    setView({ kind: "question", device, leaving: true });
    const started = await startProof(device, askDevice);
    if (started === "done") settle("done", device);
    if (started === "failed") settle("not-approved", device);
  }

  function act(action: OutcomeWords["action"], device: TvDevice) {
    if (action === "done") {
      forgetTvCode();
      navigate("/");
      return;
    }
    if (action === "continue") {
      forgetTvCode();
      setView({ kind: "type-code", tries: 0 });
      return;
    }
    forgetTvOutcome();
    if (action === "sign-in") {
      void signInAfresh();
      return;
    }
    // Try again returns to the question, or to the code having run out.
    setView({ kind: "busy", code: device.code });
  }

  switch (view.kind) {
    case "type-code":
      return <TypeCode tries={view.tries} onCode={typed} />;
    case "busy":
      return <Page viewKey="busy" />;
    case "question":
      return (
        <Question
          device={view.device}
          leaving={view.leaving}
          onApprove={() => void approve(view.device)}
          onDecline={() => settle("declined", view.device)}
        />
      );
    case "outcome":
      return <OutcomePage outcome={view.outcome} device={view.device} onAction={(action) => act(action, view.device)} />;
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
