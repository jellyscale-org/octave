# Proposal: design change D, Jump to a letter on phones only

**Platform: shared** (every client). Status: reviewed and approved on 2026-12-03. It changes nothing until it merges. Tracked in octave#525.

## What is wrong or missing

- Change C put a Jump to a letter button on every client. Tried on a TV, it adds a layer: from inside the grid the viewer must go back up to the top to reach it, while Right reaches the letters in one to six presses from anywhere (counted, not measured).
- Decided on octave#525: a visible Jump to a letter exists only on phones, and in the web's narrow layout. On tablets, the wider web and the TV, letters are chosen from the side index; a screen-reader route may stay, visually hidden. Sort stays beside the page title.
- The design text doesn't yet say how, without the button, the TV enters the letters in other orders, a short web window keeps them, and tablets and the web keep each letter a large enough target and reachable by keyboard and screen reader.

## Where the exact new text is

On branch `design/letter-button`, two commits touching only `docs/design/`:

1. `docs(shared): keep Jump to a letter on phones only and choose letters from the index elsewhere` — `screens/02-films-and-shows.md`, `web/films-and-shows.md`, `web/README.md`.
2. `docs(shared): size and fold the letter index so every letter stays a whole target` — `components.md` (Letter index).

## What is settled

- **Sort beside the title, apart from the filters,** because sorting reorders the list while filtering narrows it, and the filter row can grow to about nine controls.
- **TV:** no button. Right from the grid's last column enters the letters: at the focused title's letter in title order, and at the first letter with titles in any other order. In another order the grid stays put while Up and Down move; Select switches to title order and focuses that letter's first title; Left goes back to the card it came from with nothing changed. From the first title, M takes 19 presses in either order, counted for a collection with no titles under `#` (one more when there are); it was 15 and 18 with the button. From deep in the grid it takes fewer, as no trip to the top is needed. At large text, two cards across, Right reaches the letters in one or two presses, and M takes 15. At large text the index folds into three columns, as before, and the extra Up the button cost is gone.
- **Phones and the narrow web layout** (no wider than `ref.breakpoint.width.content-narrow-max`, 700 px) keep change C: the index is one drag target at least 48 dp (44 pt) wide, and Jump to a letter opens a grid of whole letters.
- **Tablets and the wider web: every letter is a whole target,** at least 48 dp on Android, 44 pt on Apple, and on the web 24 by 24 px with a pointer that can hover and 48 by 48 px without.
- **Where one column of whole letters doesn't fit** (a short window, a tablet held sideways, larger text, 200% zoom), the index folds into two columns, then three, read down each in turn; if three don't fit, it scrolls inside itself beside the grid. It never becomes a button or a menu. Three columns of nine need 432 dp at 48 dp, or 216 px at the web's 24 px.
- **Keyboard and screen readers without a visible button:** a grid that keeps loading leaves anything after it out of reach, so the index, a group named "Letters" of buttons named "Jump to M", comes before the grid in reading and accessibility order in the apps, while it shows at the right. On the web, where source order is screen order, a "Skip to letters" link at the top of the page, shown only while it has keyboard focus like the other skip links, is that route; the index is one Tab stop with arrows inside. A tablet's keyboard or switch reaches the letters as it reaches any button.
- **Moving in a folded index:** Up and Down go through every letter in reading order, column after column; Left and Right move between columns at the same row. On the TV, Left from the first column and Back return to the grid; Right from the last card of any row, a short last row's included, enters the index.

## Gates

Every touch target stays at 48 dp (44 pt) or more, and every web target meets WCAG 2.2's 24 px (48 px without hover), by folding rather than shrinking. Dragging always has a tap alternative: on phones the grid, elsewhere the letters themselves. So no gate needs an exception, and there is no owner question.

## Unproven

- Whether people notice the index without a button, and how switch-access users get on with it; only testing can say (octave#525's research).
- Whether a folded, two- or three-column index reads clearly on a tablet and in a short web window.
- The TV counts are modelled from the first title of a collection with films under every letter.

## What it affects

- **The TV supplement** (`docs/design/tv/`, the TV session's): F3 holds Sort alone; F6 becomes Right from the last column, with the entry letter and the grid staying put in other orders (above); the large-text and status rows that name Jump to a letter.
- **The web's Films and Shows page,** as built: no Jump to a letter outside the narrow layout; whole-letter targets; the folded index in short windows instead of the Jump to a letter menu; "Skip to letters".
- **Words:** `nav.skipToLetters` ("Skip to letters"); `action.jumpToLetter` stays for phones.
- **Apple and Android tablet apps,** when designed: the folded index.
