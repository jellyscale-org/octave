// The media link and every address the player loads, by the rules in shared/cases/README.md (Media links).
// A link is secret: nothing here logs, stores or returns it in a message.

export interface MediaScope {
  readonly link: string;
  readonly origin: string;
  readonly folder: string;
}

const escapedSeparator = /%(2f|5c)/i;

function parse(address: string, base?: string): URL | undefined {
  try {
    return new URL(address, base);
  } catch {
    return undefined;
  }
}

function isPlainHttp(url: URL): boolean {
  if (url.protocol !== "http:" && url.protocol !== "https:") return false;
  return url.username === "" && url.password === "";
}

export function mediaScope(link: string): MediaScope | undefined {
  const url = parse(link);
  if (!url || !isPlainHttp(url)) return undefined;
  if (link.includes("#")) return undefined;
  const folder = url.pathname.slice(0, url.pathname.lastIndexOf("/") + 1);
  return { link: url.href, origin: url.origin, folder };
}

export function isInScope(scope: MediaScope, address: string): boolean {
  const url = parse(address, scope.link);
  if (!url || !isPlainHttp(url)) return false;
  if (url.origin !== scope.origin) return false;
  if (!url.pathname.startsWith(scope.folder)) return false;
  return !escapedSeparator.test(url.pathname.slice(scope.folder.length));
}

// The policy bounds where the page loads from, not where it navigates: while a link is held, no window
// opens on it and no navigation goes to it. Returns the function that lifts the guard.
export function guardNavigation(scope: MediaScope): () => void {
  const isSecret = (address: string | URL | undefined) => {
    if (address === undefined || String(address) === "") return false;
    const url = parse(String(address), document.baseURI);
    if (!url) return true;
    return url.protocol === "blob:" || isInScope(scope, url.href);
  };

  const open = window.open;
  window.open = (address, ...rest) => (isSecret(address) ? null : open.call(window, address, ...rest));

  const navigation = "navigation" in window ? window.navigation : undefined;
  const onNavigate = (event: NavigateEvent) => {
    if (event.cancelable && isSecret(event.destination.url)) event.preventDefault();
  };
  navigation?.addEventListener("navigate", onNavigate);

  // A link with target, download or a modifier opens elsewhere, where this page's navigate event never fires:
  // every activation of one is stopped before it starts. Enter on a link arrives here as a click.
  const onActivate = (event: Event) => {
    if (!(event.target instanceof Element)) return;
    const anchor = event.target.closest("a[href], area[href]");
    if (!anchor || !isSecret(anchor.getAttribute("href") ?? "")) return;
    event.preventDefault();
    event.stopPropagation();
  };
  const activations = ["click", "auxclick", "mousedown", "dragstart"];
  activations.forEach((name) => document.addEventListener(name, onActivate, true));

  return () => {
    window.open = open;
    navigation?.removeEventListener("navigate", onNavigate);
    activations.forEach((name) => document.removeEventListener(name, onActivate, true));
  };
}
