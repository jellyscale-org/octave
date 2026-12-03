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

`pnpm e2e` and `pnpm budgets` serve on ports 4173–4176 of this machine. Most specs run as a browser that goes straight to its one sample person; the Who's watching? specs start from an empty, shared browser.

## The build

- `dist/` uses relative asset addresses, so one build serves `/` or a prefix; file names are hashed. There is no service worker.
- Relative addresses resolve only from the app's own folder. Routes use the URL hash, so one build serves `/` or a prefix without server routing.
- The tests' probe page is built apart, into `dist-probe/`; a release holds no debug page.
- Sample titles and written art live in `src/data/sample.ts`. They ship only in the dev server or a build made with `VITE_SAMPLE_DATA=true`; `pnpm e2e` and `pnpm budgets` make such a build. A plain `pnpm build` removes the module, checked against `dist/` after building.
- No React Aria component that announces is used: its `innerHTML` assignment is refused by Trusted Types, and no default policy is created. Search uses a native combobox and a plain throttled status element.
- Recent searches last for this open app only, each person's apart. `src/data/preferences.ts` is the one storage boundary: it validates and persists only single-key shortcuts, autoplay, the skip step, the separate Films and Shows sorts, filters and Finish by, and for Who's watching? the account id this browser goes straight to and whether that person's history was last hidden. Nothing else of anyone's is stored. `/` focuses Search while single-key shortcuts are on.
- Who's watching? (`src/data/who.ts`) is shown only to someone signed in. Until sign-in is built, a release build has nobody signed in, so it shows no question, names or account menu. A sample build signs in one invented person; `?people=3` before the # signs in three. Each history entry carries a random id for the choice it was made under (`src/data/entries.ts`): stamped as Octave writes it, or, for an address typed in the page, noted from the browser's Navigation API as it arrives. An entry with no id, or another choice's, draws Home; with nobody signed in, nothing is checked.
- `pnpm budgets` does not measure Interaction to Next Paint yet.

## Security rules

- `security-policy.ts` is the Content-Security-Policy. Whatever serves a release must send it as a header; `pnpm preview` does.
- Lint (`eslint.boundary.js`) forbids network calls, workers, storage, messages to other tabs and HTML injection in app code, and `eslint-disable` comments are ignored. The one storage exception is bare `localStorage` in `src/data/preferences.ts`; even there, member access such as `window.localStorage` stays refused. The one tab-message exception is `BroadcastChannel` in `src/data/otherTabs.ts`, which sends only "hide" or "ask". It catches mistakes; the policy is what the browser enforces.
- The one network client is not written yet. It brings the only exception to the network rule, with same origin and `redirect: "error"`.

## What the policy meets, tried 2026-11-28

Installed Chrome 157 and Playwright 1.65.1's Firefox.

- **React Aria 1.22.1:** a select with a popover works. Its press handling injects one stylesheet, allowed by hash. Its source injects a second one on iOS to lock scrolling, which is not allowed here (untried). Its announcer clears itself with `innerHTML = ""`; Trusted Types refuses that assignment (tried on its own), and the source shows the spin button calling it (not tried in a component).
- **hls.js 1.7.4**, in the player: `media-src 'self' blob:` carries its MediaSource; it runs with `enableWorker: false`, so no `worker-src` and no Trusted Types policy. Its own subtitle `<track>` loads `data:,WEBVTT`, which the policy refuses, so the player draws cues on tracks it makes itself. `e2e/player.spec.ts` plays, seeks and switches tracks in both browsers with no policy violation.

## The player

- `src/player/` loads only when a title is opened; hls.js is a further chunk, fetched only for a stream. `pnpm budgets` counts what `index.html` names as the first load and lists later chunks apart.
- `src/player/linkGuard.ts` follows `shared/cases/media-links.json`; `pnpm test` runs those cases.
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
- Of these, only react, react-dom, react-aria-components and hls.js can ship; hls.js only in the player's stream chunk. All 16 production packages are MIT, Apache-2.0 or 0BSD (`pnpm licenses list --prod`); licences of development tools' own dependencies have not been checked.
- react-router 8.5.3 was checked at adoption on 2026-11-28 against the npm registry (MIT, published 2026-11-24) and the GitHub API (`remix-run/react-router`, not archived, pushed 2026-11-27); its declarative `HashRouter`, `Routes`, `Link` and `NavLink` come from `react-router`.
- Not added: Vitest and Testing Library (nothing to unit test).
