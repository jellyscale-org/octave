import { words } from "../words.ts";
import type { SessionNotice } from "./session.ts";

// What the sign-in screen says about how the last sign-in went. The server's name isn't known on the web yet,
// so every sentence uses its general form.

export interface NoticeWords {
  title: string;
  body: string;
}

const unnamed = { serverNamed: "other", serverName: "" };

function failed(body = words["signIn.failedBody"](unnamed)): NoticeWords {
  return { title: words["signIn.failedTitle"](), body };
}

// A failure Octave can't tell apart is "Sign-in didn't finish".
function refusedWords(reason: string): NoticeWords {
  switch (reason) {
    case "account-off":
      return { title: words["reason.server.account-off.title"](unnamed), body: words["reason.server.account-off.body"](unnamed) };
    case "no-access":
      return { title: words["signIn.notLetInTitle"](unnamed), body: words["signIn.notLetInBody"](unnamed) };
    case "provider-unavailable":
      return { title: words["signIn.providerDownTitle"](unnamed), body: words["signIn.providerDownBody"]() };
    case "provider-refused":
    case "provider-cannot-renew":
    case "provider-did-not-ask":
      return failed(words["reason.action.ask-operator.sentence"](unnamed));
    case "wrong-origin":
    case "not-offered":
      return { title: words["reason.octave.unknown-reason.title"](unnamed), body: words["reason.action.ask-operator.sentence"](unnamed) };
    case "invalid-request":
      return { title: words["reason.server.invalid-request.title"](), body: words["reason.server.invalid-request.body"]() };
    default:
      return failed();
  }
}

function endedWords(hint: "unused" | "limit" | null): NoticeWords {
  const title = words["reason.server.not-signed-in.title"](unnamed);
  const again = words["reason.server.not-signed-in.body"]();
  if (hint === "unused") return { title, body: `${words["signIn.endedUnused"]()} ${again}` };
  if (hint === "limit") return { title, body: `${words["signIn.endedLimit"]()} ${again}` };
  return { title, body: again };
}

export function noticeWords(notice: SessionNotice): NoticeWords {
  switch (notice.kind) {
    case "signed-out":
      return { title: words["signIn.signedOutTitle"](), body: words["signIn.signedOutBody"]() };
    case "ended":
      return endedWords(notice.hint);
    case "refused":
      return refusedWords(notice.reason);
    case "no-answer":
      return { title: words["reason.octave.no-answer.title"]({ ...unnamed, address: "" }), body: words["signIn.failedBody"](unnamed) };
    case "foreign":
      return { title: words["reason.octave.unknown-reason.title"](unnamed), body: words["reason.action.check-address.sentence"](unnamed) };
    case "storage-blocked":
      return failed(words["signIn.storageBlocked"]());
    case "failed":
      return failed();
  }
}
