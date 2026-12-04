# Proposal: design change H, the top bar, Collections and "your library"

**Platform: Android TV** for the top bar and the Collections tab; **shared** for "your library", which every client's words use. Phones and the web decide their own header and bottom bar.

**Status:** awaiting a fresh-context review and the owner's approval; it changes nothing until it merges. The TV's own rules are in `docs/design/tv/README.md`, "Top bar" and "Collections".

## What is wrong or missing

- **Collections have no place.** jellyscale plans collections made by whoever runs the server, and a tab for each would soon fill the top bar.
- **The top bar has no room to grow.** The plates' picture now rises beside the tabs (design change G). Measured to the right edge of the last tab's words, against the picture at x 914:

  | Top bar | 100% | 115% |
  |---|---|---|
  | Four tabs with the wordmark (today) | x 779 | x 829 |
  | Five tabs with the wordmark | x 982, over the picture | x 1055 |
  | Five tabs, no wordmark | x 804, 111 px before it | x 876, 38 px before it |

- **Two meanings of one word.** Octave says "the collection" for everything on the server ("added to the collection"), next to a tab named "Collections" for the operator's own sets.

## What is decided, and what this adds

Decided (octave#545):

- collections, once served, behind one tab named "Collections" that lists them all, never one tab per collection;
- no wordmark in the top bar on Home, Films and Shows;
- wording that calls everything on the server "the collection" says "your library" instead.

Added here for approval:

- no wordmark on Search and Settings either, so the tabs never move between screens;
- until collections are served, four tabs without the wordmark;
- when the tab shows, and the list as a side sheet;
- the new words;
- principle 6 worded as rows, not collections, since Collections is now a tab.

The Tabs component already limits a set to five, with a list past that, and screen 02 already rules out a menu entry per library.

## The exact new text

Links in the quoted text are written from this proposal; in place, they point to the same files from the edited document.

### Components, `components.md`

**Top bar.** Replace Parts and the large-text line with:

> - **Parts:**
>   - on the TV: tabs for Home, Films, Shows, Collections and Search ([Search](../design/screens/06-search.md) matches on the device until jellyscale searches), then the account button at the right, which opens the [account menu](../design/profile-menu.md). The bar carries no wordmark, so the tabs end before a plate's picture beside them;
>   - Collections opens one list of every collection, never a tab each. It shows only while jellyscale serves at least one collection; without it the bar holds the other four, and Search takes its place;
>   - while watching with others, the [line](../design/screens/09-whos-watching.md#while-watching-with-others) under the bar.
> - **Large text on the TV:** `sys.large-text.nav-height` and `sys.large-text.avatar`.

Replace "Used on: Home, Films and Shows, Search and Settings on the TV, which reaches it with Up from the first row; Back from a top-level screen focuses it first." with:

> - **Used on:** Home, Films and Shows, Search and Settings on the TV, the same on each, so the tabs never move; Up from the first row reaches it, and Back from a top-level screen focuses it first.

**Wordmark.** Replace "At the top left inside the safe area." with:

> At the top left inside the safe area on signing in and Who's watching?, and on the TV's launcher banner. The TV's top bar doesn't carry it.

**Sheet and scrim.** In Used on, add "the Collections list (TV)".

**Section heading.** Rename "## Collections" (Row, Grid, List row) to "## Rows and lists".

### Principles, `principles.md`

Replace item 6, "**Shelves.** Collections are rows that scroll sideways, with no scrollbar.", with:

> 6. **Shelves.** Rows scroll sideways, with no scrollbar.

and keep the rest of the item.

### Foundations, `foundations.md`

**Larger text on the TV.** Replace "The wordmark keeps its size; it is a logo, not text." with:

> - **The wordmark keeps its size** where it shows; it is a logo, not text.

### Screen 02, `screens/02-films-and-shows.md`

**What it is for.** Replace "Films and Shows are the two ways into the whole collection: everything the viewer may see, however the operator keeps the files, with no menu entry per library." with:

> Films and Shows are the two ways into your whole library: everything the viewer may see, however the operator keeps the files, with no menu entry per folder. On the TV, once jellyscale serves them, Collections is a third: one list of the collections whoever runs the server makes, each opening its titles as a grid like these, with its name as the heading.

**Commonest tasks.** In the first "Jump to the films under M" row, replace "Counted for a collection" with "Counted for a library" (design change G's new row already says so).

**What jellyscale must give.** Replace "and saved filters as collections that keep themselves up to date" with "and saved filters that keep themselves up to date". Add:

> - For the TV's Collections: each collection with its name, its place in their order and how many films and shows it holds, and each one's titles in pages, sorted as Films and Shows are. Until jellyscale serves them, no Collections tab shows.

### Screen 05, `screens/05-home.md`

- Replace "which jellyscale keeps as collections" with "which jellyscale keeps for the viewer".
- In States, replace "An empty collection" with "An empty library".
- In B18, replace "a test on a real collection" with "a test on a real library".

### Screen 06, `screens/06-search.md`

- In B12, replace "A collection whose lists" with "A library whose lists".
- Replace "saying plainly when the collection hasn't got it" with "saying plainly when your library hasn't got it".

### Voice, `voice.md`

- Replace "Everything else talks about the film, the show or the collection, and never names the server." with "Everything else talks about the film, the show or your library, and never names the server."
- Replace "About a title or the collection" with "About a title or your library".

### The web's Home, `web/home.md`

Replace "which opens the collection as a filtered grid" with "which opens your library as a filtered grid". This is the web session's page; the change is the same word.

### Words, `shared/words/vocabulary.en.json`

**Change:**

| Key | New text |
|---|---|
| `home.cantShow` | "This filter names {what}, which your library no longer has, so it can’t show on Home. Change it on the web or a phone." |
| `home.pickWhyNotWatched` | "Picked for today: you haven’t watched it yet. In your library since {year}." |
| `empty.filmsBody` | "Films appear here as soon as they’re added to your library." |
| `empty.showsBody` | "Shows appear here as soon as they’re added to your library." |
| `empty.libraryBody` | "Films and shows appear here as soon as they’re added to your library." |
| `empty.seasonBody` | "Episodes appear here as soon as they’re added to your library." |

**Add:**

| Key | Text |
|---|---|
| `nav.collections` | "Collections" |
| `heading.collections` | "Collections" |
| `format.collectionCount` | "{count, plural, one {# collection} other {# collections}}" |
| `format.titleCount` | "{count, plural, one {# film or show} other {# films and shows}}", where a collection holds both kinds; `format.filmCount` or `format.showCount` where it holds one |
| `empty.collectionsTitle` | "No collections yet" |

A collection's name is the server's words, shown as untrusted text ([voice.md](../design/voice.md#other-untrusted-words)).

**Not changed:** `PRODUCT.md` says jellyscale "describes itself as a private collection of films and shows". That quotes jellyscale's own wording, so it stays.

## Until jellyscale serves collections

Collections is **Sample**: jellyscale's contract serves no collections (`shared/contract/contract.json`). A release build shows no Collections tab until it does. Until then:

- the TV's top bar holds Home, Films, Shows and Search, then the account button;
- there is no wordmark, so Home, Films and Shows are already in the places they keep;
- when Collections arrives, Search moves one place right, and nothing else moves.

This is the simplest choice: one bar, built once. Bringing the wordmark back until collections arrive would change the bar twice.

## When the tab shows

Octave asks jellyscale for the collections when it starts and when a person is chosen, and shows the tab only when the answer holds at least one. The bar never changes while a screen shows. An answer that fails, or hasn't come, leaves the tab out, and nothing says so.

## How it degrades

- **Longer words:** five tabs in German, French and Spanish end at x 865, 869 and 857 at 100%, 45 to 57 px before the picture. At 115% they pass it.
- **What happens then:** where the last tab would end within 32 px of the picture, a plate's picture starts under the top bar on that device, and the rows move down by the difference (`tv/browse.md`, PL2).
- **Not proposed:** a tab that becomes "More" hides what it holds; an icon without a word breaks foundations §7.

## Presses

From Home's opening focus: Up, Right three times, Select, then Down to the collection and Select.

| Collection | Presses |
|---|---|
| The first | 6 |
| The sixth | 11 |
| The twelfth | 17 |

From the first title on Films the counts are the same: Up brings back the filter line, Up reaches the tab, Right twice, Select, then Down to the collection and Select.

## What it affects

- **The TV:** the top bar on Home, Films, Shows, Search and Settings, and the Collections list (`tv/README.md`, N7, N8, CO1 to CO7). A collection's own page is not designed; until it is, it opens as a grid like Films.
- **Every client's words:** the six changed sentences. `android/design/src/main/res/values/strings.xml`, `web/src/words.ts`, `android/app-tv/src/main/kotlin/dev/octave/tv/grid/GridState.kt` and the web's tests in `web/e2e/` (`search.spec.ts`, `titles.spec.ts`) carry "the collection" today and follow the words.
- **Phones and the web:** no tab until the web session decides its header and bottom bar.
- **jellyscale:** file a request on its board for collections once this is approved.
