import { clearOwnMark, isRoute, takePending, type PendingSignIn } from "./pageKey.ts";

// Imported first by main.tsx, so it runs before the router or anything else reads the address.
// The server returns from sign-in with `#state=…&code=…` or `#state=…&reason=…&action=…`; those leave the
// address at once. Only a state this tab is waiting for is acted on, and its code is used once.

export type Arrival =
  | { kind: "none" }
  | { kind: "code"; code: string; pending: PendingSignIn }
  | { kind: "refused"; reason: string; action: string }
  | { kind: "failed" };

const returnNames = ["state", "code", "reason", "action"];
const codePattern = /^[A-Za-z0-9_-]{43}$/;
// A reason in the query, without a state, is shown only for these, and never starts a sign-in.
const queryReasons = ["invalid-request", "wrong-origin"];

// One value, or nothing when it is missing or repeated.
function single(params: URLSearchParams, name: string): string | null {
  const values = params.getAll(name);
  return values.length === 1 ? values[0] ?? null : null;
}

function returnFragment(): URLSearchParams | null {
  const fragment = window.location.hash.slice(1);
  if (fragment === "" || fragment.startsWith("/")) return null;
  const params = new URLSearchParams(fragment);
  return returnNames.some((name) => params.has(name)) ? params : null;
}

function fromFragment(params: URLSearchParams): { arrival: Arrival; route: string } {
  const state = single(params, "state");
  const pending = state === null ? null : takePending(state);
  if (!pending) return { arrival: { kind: "none" }, route: "/" };
  const route = isRoute(pending.route) ? pending.route : "/";
  const reason = single(params, "reason");
  if (reason !== null) return { arrival: { kind: "refused", reason, action: single(params, "action") ?? "retry" }, route };
  const code = single(params, "code");
  if (code === null || !codePattern.test(code)) return { arrival: { kind: "failed" }, route };
  return { arrival: { kind: "code", code, pending }, route };
}

function fromQuery(query: URLSearchParams): Arrival {
  if (query.has("state")) return { kind: "none" };
  const reason = single(query, "reason");
  if (reason === null || !queryReasons.includes(reason)) return { kind: "none" };
  // The server refused to start this tab's sign-in.
  clearOwnMark();
  return { kind: "refused", reason, action: single(query, "action") ?? "retry" };
}

function arrive(): Arrival {
  const query = new URLSearchParams(window.location.search);
  const fragment = returnFragment();
  const hadQueryReason = query.has("reason") || query.has("action");
  if (!fragment && !hadQueryReason) return { kind: "none" };

  const { arrival, route } = fragment
    ? fromFragment(fragment)
    : { arrival: fromQuery(query), route: window.location.hash.slice(1) || "/" };
  query.delete("reason");
  query.delete("action");
  const search = query.size > 0 ? `?${query}` : "";
  window.history.replaceState(null, "", `${window.location.pathname}${search}#${route}`);
  return arrival;
}

export const arrival: Arrival = arrive();
