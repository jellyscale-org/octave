# Octave Web

A single-page app: React, React Aria Components, Vite and TypeScript. It has Home, browsing, title pages, on-device search and local Settings on invented sample data, with the app shell, hash routes and the security and speed checks.

## Commands

You need Node 24, the pnpm version `package.json` pins (`corepack enable` provides it), installed Google Chrome, and Playwright's Firefox (`pnpm exec playwright install firefox`; set `PLAYWRIGHT_SKIP_BROWSER_GC=1` to keep other projects' browsers).

| Command | What it does |
|---|---|
| `pnpm install` | install what the lockfile pins |
| `pnpm dev` | development server; the policy is **not** applied |
| `pnpm check` | type check, lint, the link-guard cases, release build |
| `pnpm films` | make the player's test films (needs ffmpeg) |
| `pnpm e2e` | the app and the policy in Chrome and Firefox |
| `pnpm budgets` | first-load size; lab Core Web Vitals in Chrome |
| `pnpm build && pnpm preview` | the release build under the policy |

`pnpm e2e` and `pnpm budgets` serve on ports 4173–4177 of this machine; 4177 is `e2e/fake/server.ts`, a local fake of the contract's web sign-in that serves the release build, since no test server exists yet. Most specs run as a browser that goes straight to its one sample person; the Who's watching? specs start from an empty, shared browser.

## The build

- `dist/` uses relative asset addresses, so one build serves `/` or a prefix; file names are hashed. There is no service worker.
- Relative addresses resolve only from the app's own folder. Routes use the URL hash, so one build serves `/` or a prefix without server routing, with one exception: a TV names `{the server's address}/tv` as the page to approve it, so whatever serves Octave Web must answer `/tv` (beside `index.html`) with `index.html` and the same headers. `pnpm preview` and the fake server do. The page opens at the `#/tv` route.
- The tests' probe page is built apart, into `dist-probe/`; a release holds no debug page.
- Sample titles and written art live in `src/data/sample.ts`. They ship only in the dev server or a build made with `VITE_SAMPLE_DATA=true`; `pnpm e2e` and `pnpm budgets` make such a build. A plain `pnpm build` removes the module, checked against `dist/` after building.
- No React Aria component that announces is used: its `innerHTML` assignment is refused by Trusted Types, and no default policy is created. Search uses a native combobox and a plain throttled status element.
- Recent searches last for this open app only, each person's apart. `src/data/preferences.ts` is the one storage boundary: it validates and persists only single-key shortcuts, autoplay, the skip step, the separate Films and Shows sorts, filters and Finish by, and for Who's watching? the account id this browser goes straight to and whether that person's history was last hidden. Nothing else of anyone's is stored. `/` focuses Search while single-key shortcuts are on.
- Who's watching? (`src/data/who.ts`) is shown only to someone signed in. A release build signs in only through the server's web sign-in (`src/signIn/`); without a server it shows the sign-in screen at every address, and pressing Sign in says the server couldn't do it. The contract gives no account name yet, so the one sign-in is unnamed and its words speak of "this account" (`src/data/personWords.ts`; listed under `designReview` in `shared/words/vocabulary.en.json`). A sample build signs in one invented person without a server; `?people=3` before the # signs in three. Each history entry carries a random id for the choice it was made under (`src/data/entries.ts`): stamped as Octave writes it, or, for an address typed in the page, noted from the browser's Navigation API as it arrives. An entry with no id, or another choice's, draws Home; with nobody signed in, nothing is checked.
- `pnpm budgets` does not measure Interaction to Next Paint yet.

## A release

`release/build.sh TAG OUT_DIR` builds the tag's committed files, with no sample data, test films or probe page, into `octave-web-TAG.tar.gz` and its `.sha256`. Building the same tag again gives the same digest. Pushing a `web-v*` tag runs it in `.github/workflows/web-release.yml`, attaches both to the tag's release, and publishes `ghcr.io/jellyscale-org/octave-web:VERSION` for linux/amd64 and linux/arm64, built by `release/Dockerfile` from that same archive; `web-v0.1.0` gives `ghcr.io/jellyscale-org/octave-web:0.1.0`. There is no `latest`: name the version you deploy. A pull request that changes the release builds the archive and the image and publishes nothing. The archive holds `octave-web/site/`, the files to serve, and `octave-web/headers`, the `Name: value` headers to send with every reply outside `/api`.

To serve it on jellyscale's host name, as jellyscale's operating notes allow until jellyscale ships Octave Web itself:

- Serve `site/` at every path outside `/api`, with every header in `headers`. Answer `/tv` and any other address that is not a file with `site/index.html`, with the same headers.
- Pass everything under `/api` to jellyscale unchanged: its path, query and headers, including `Cookie`, `Origin`, `Referer`, `Sec-Fetch-Site`, `Jellyscale-Page-Key`, `Range` and `If-Range`, and its replies' `Set-Cookie`. Don't cache `/api`, don't add `Access-Control-*` headers, and don't put Octave Web's headers on `/api` replies. The proxy may end HTTPS and rewrite `Host`.
- Serve nothing else on that host name.

`release/Dockerfile` is a pinned nginx that serves `site/` this way on port 8080, as any non-root user, with a read-only root filesystem and no setting; `/api` answers 404. Put HTTPS and the `/api` routing in front of it, such as a Kubernetes ingress that sends `/api` to jellyscale. The image's timestamps come from the tag's commit, so rebuilding a tag gives the same image digest.

```sh
cp octave-web-TAG.tar.gz web/release/
docker build --build-arg ARCHIVE=octave-web-TAG.tar.gz -t octave-web web/release
docker run -p 8080:8080 --read-only --user 10001 octave-web
```

Without such a proxy, set `JELLYSCALE_ADDRESS` (a scheme, host and optional port, such as `http://jellyscale:8420`) and the image passes `/api` to it itself. That writes one file to `/tmp`, so with a read-only root also mount one there:

```sh
docker run -p 8080:8080 --read-only --tmpfs /tmp -e JELLYSCALE_ADDRESS=http://jellyscale:8420 octave-web
```

## Security rules

- `security-policy.ts` is the Content-Security-Policy. Whatever serves a release must send it as a header; `pnpm preview` does.
- Lint (`eslint.boundary.js`) forbids network calls, workers, storage, messages to other tabs and HTML injection in app code, and `eslint-disable` comments are ignored. The storage exceptions are bare `localStorage` in `src/data/preferences.ts`, and bare `localStorage` and `sessionStorage` in `src/signIn/pageKey.ts`, the only module that keeps the sign-in's page key; even there, member access such as `window.localStorage` stays refused. Only that module may name the `octave.web.sign-in` storage entries, and only the sign-in's client, arrival, session and TV approval modules may import it. The one tab-message exception is `BroadcastChannel` in `src/data/otherTabs.ts`, which sends only "hide" or "ask". It catches mistakes; the policy is what the browser enforces.
- `src/signIn/client.ts` is the one network client for the server: same origin only (`mode: "same-origin"`), `redirect: "error"`, a 3xx or status 0 read as no answer, the page key read from storage for each request and sent only as `Jellyscale-Page-Key`, and nothing logged. The player's media client (`src/player/mediaFetch.ts`) is the other exception and never sends the key or the cookie.
- Signing in follows jellyscale's twelve web steps: a new page key and state per sign-in in the tab's `sessionStorage`, a same-tab navigation to `/api/v1/sign-in/web`, the returned fragment read and removed by `src/signIn/arrival.ts` before anything else runs, the code sent once and only for this tab's own state, a two-tab mark, sign-out and an ended sign-in that clear everything and reload the page, and `me` before drawing a page restored from the back-forward cache. The page asked for is kept beside the pending sign-in, because the return address can't carry the app's hash route; the return address itself follows jellyscale's `validReturnAddress` rule (`src/signIn/returnAddress.ts`), leaving out a query it would refuse. A signed-out message never says why a sign-in ended. Lint also refuses `import()` of the page-key module and any `import()` whose module isn't a plain string.
- Approving a TV (`src/signIn/tvApproval.ts`, `src/pages/ApproveTv.tsx`): the code comes from `/tv#code=`, `/tv?code=` or typing. `src/signIn/arrival.ts` keeps it in the tab's `sessionStorage` for ten minutes at most and takes it out of the address before anything else runs; it is never logged. Approve is a trip to `/api/v1/sign-in/web?approve=CODE` whose challenge is the signed-in page key's, kept by state as a sign-in's is; the return's `#proof=` is read and removed the same way and sent once, in `approveTvSignIn`'s body, never stored. How the approval ended is kept in the tab, so a reload shows it again without sending anything. Decline sends nothing.
- `index.html` sets `no-referrer`; whatever serves a release must also send `Referrer-Policy: no-referrer`, as `pnpm preview` does. Server requests send only the origin as their referrer, so the server's origin check holds.

## What the policy meets, tried 2026-11-28

Installed Chrome 157 and Playwright 1.65.1's Firefox.

- **React Aria 1.22.1:** a select with a popover works. Its press handling injects one stylesheet, allowed by hash. Its source injects a second one on iOS to lock scrolling, which is not allowed here (untried). Its announcer clears itself with `innerHTML = ""`; Trusted Types refuses that assignment (tried on its own), and the source shows the spin button calling it (not tried in a component).
- **hls.js 1.7.4**, in the player: `media-src 'self' blob:` carries its MediaSource; it runs with `enableWorker: false`, so no `worker-src` and no Trusted Types policy. Its own subtitle `<track>` loads `data:,WEBVTT`, which the policy refuses, so the player draws cues on tracks it makes itself. `e2e/player.spec.ts` plays, seeks and switches tracks in both browsers with no policy violation.

## The player

- `src/player/` loads only when a title is opened; hls.js is a further chunk, fetched only for a stream. `pnpm budgets` counts what `index.html` names as the first load and lists later chunks apart.
- `src/player/linkGuard.ts` follows `shared/cases/media-links.json`; `pnpm test` runs those cases.
- A release build plays a server's film or episode as it is (`src/player/playbackSession.ts`): Play with a statement of only what this browser says it decodes (`src/player/deviceStatement.ts`), `choosesAudio` false; reports every 10 s playing (sooner if the server asks) and every 30 s paused; Play again from the last position after any end; the end when the viewer leaves. A version the browser fails on while its link still answers is named in `cannotPlay`, kept for the open app only. The fake server in `e2e/fake/server.ts` serves the same operations and an MP4 test film.
- Test films come from `pnpm films` (ffmpeg, VP9 and Opus) into `e2e/films/out/`, which is not committed; a sample build copies them to `dist/films/`.

## Dependency record, checked 2026-11-28

Versions, dates and licences are from the npm registry; repository state is from the GitHub API (none archived).

| Dependency | Version (published) | Repository last pushed | Licence |
|---|---|---|---|
| react, react-dom | 19.3.1 (2026-10-14) | 2026-11-26 | MIT |
| react-aria-components | 1.22.1 (2026-10-09) | 2026-11-27 | Apache-2.0 |
| vite | 8.4.0 (2026-11-26) | 2026-11-27 | MIT |
| @vitejs/plugin-react | 6.3.0 (2026-11-09) | 2026-11-27 | MIT |
| typescript | 6.0.3 (2026-04-16) | 2026-11-28 | Apache-2.0 |
| eslint; @eslint/js | 10.16.0 (2026-11-27); 10.0.1 (2026-02-06) | 2026-11-28 | MIT |
| typescript-eslint | 8.74.0 (2026-11-23) | 2026-11-27 | MIT |
| @playwright/test, tests only | 1.65.1 (2026-11-13) | 2026-11-27 | Apache-2.0 |
| @axe-core/playwright, tests only | 4.14.1 (2026-11-24) | 2026-11-24 | MPL-2.0 |
| @types/react; @types/react-dom; @types/node | 19.3.3 (2026-11-25); 19.3.0 (2026-09-09); 24.19.4 (2026-11-25) | 2026-11-28 | MIT |
| react-router | 8.5.3 (2026-11-24) | 2026-11-27 | MIT |
| hls.js, checked 2026-11-29 | 1.7.4 (2026-10-28) | 2026-11-23 | Apache-2.0 |
| pnpm | 12.23.0 (2026-11-22) | 2026-11-28 | MIT |
| `actions/setup-node`, CI only | v7.1.0 (2026-10-08) | 2026-11-19 | MIT |

- TypeScript stays on 6.0: typescript-eslint 8.74.0 requires `typescript <6.1.0`.
- Playwright 1.65.1 reads `ariaLabelledByElements` in its own script, and its Firefox 159 then crashes the page when the page reads it too, as axe does ([Mozilla bug 2090055](https://bugzilla.mozilla.org/show_bug.cgi?id=2090055), fixed in Firefox 163; [microsoft/playwright#43967](https://github.com/microsoft/playwright/issues/43967)). 1.65.2 has the same Firefox, and under 1.64.1 three wheel-scrolling specs fail in Firefox. `patches/playwright-core@1.65.1.patch` makes Playwright read the `aria-labelledby` attribute first, as that issue proposes; drop it with the first Playwright whose Firefox is 163 or later.
- Of these, only react, react-dom, react-aria-components and hls.js can ship; hls.js only in the player's stream chunk. All 16 production packages are MIT, Apache-2.0 or 0BSD (`pnpm licenses list --prod`); licences of development tools' own dependencies have not been checked.
- react-router 8.5.3 was checked at adoption on 2026-11-28 against the npm registry (MIT, published 2026-11-24) and the GitHub API (`remix-run/react-router`, not archived, pushed 2026-11-27); its declarative `HashRouter`, `Routes`, `Link` and `NavLink` come from `react-router`.
- Not added: Vitest and Testing Library (nothing to unit test).
