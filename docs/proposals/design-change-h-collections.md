# Proposal: design change H, the top bar and Collections

**Platform: shared** (components, screen 02, words and brand use). The top bar change is **TV only**: the web's header and the phones' bottom bar are the web session's to decide.

**Status:** decided (octave#545): one Collections tab, and no wordmark in the TV's top bar on Home, Films and Shows. This text awaits a fresh-context review and the owner's approval, and changes nothing until it merges. The TV's own rules are in `docs/design/tv/README.md` (N7, N8, CO1 to CO6).

## What is wrong or missing

- jellyscale plans collections made by whoever runs the server. The design has nowhere to put them, and a tab for each would soon fill the top bar.
- Home's and the lists' plate picture now rises beside the tabs (design change G), so the bar has no room to grow. Measured to the right edge of the last tab's words, against the picture at x 914:

  | Top bar | 100% | 115% |
  |---|---|---|
  | Four tabs with the wordmark (today) | x 779 | x 829 |
  | Five tabs with the wordmark | x 982, over the picture | x 1055 |
  | Five tabs, no wordmark | x 804, 111 px before it | x 876, 38 px before it |
- The Tabs component already limits a set to five, with a list past that ("past five, a button opens the list instead").
- Screen 02 makes Films and Shows "the two ways into the whole collection… with no menu entry per library". One tab for all collections keeps to that.

## The exact new text

Links in the quoted text are written from this proposal; in place, they point to the same files from the edited document.

### Components, `components.md`

**Top bar.** Replace "Parts" and the large-text line with:

> - **Parts:**
>   - on the TV: tabs for Home, Films, Shows, Collections and Search ([Search](../design/screens/06-search.md) matches on the device until jellyscale searches), then the account button at the right, which opens the [account menu](../design/profile-menu.md). The TV's bar carries no wordmark, so the tabs end before a plate's picture beside them.
>   - Collections opens one list of every collection, never a tab each. It shows only once jellyscale serves collections; until then the bar holds the other four in the same places.
>   - While watching with others, the [line](../design/screens/09-whos-watching.md#while-watching-with-others) under the bar.
> - **Large text on the TV:** `sys.large-text.nav-height` and `sys.large-text.avatar`.

Replace "Used on: Home, Films and Shows, Search and Settings on the TV, which reaches it with Up from the first row; Back from a top-level screen focuses it first." with:

> - **Used on:** Home, Films and Shows, Search and Settings on the TV, the same on each, so the tabs never move; Up from the first row reaches it, and Back from a top-level screen focuses it first. The web has its own [header](../design/web/README.md#every-page); phones their bottom bar.

**Wordmark.** Replace "At the top left inside the safe area." with:

> At the top left inside the safe area on signing in, Who's watching? and the TV's launcher banner. The TV's top bar doesn't carry it.

**Sheet and scrim, Used on.** Add "the Collections list (TV)".

### Screen 02, `screens/02-films-and-shows.md`

**What it is for.** Add at the end:

> Collections, once jellyscale serves them, are a third way in: one list of the collections whoever runs the server makes, each opening its titles as a grid like these, with its name as the heading.

**What jellyscale must give.** Add:

> - Collections: each with its name, its place in their order and how many films and shows it holds, and each one's titles in pages, sorted as Films and Shows are. Until jellyscale serves them, no Collections tab shows.

### Words, `shared/words/vocabulary.en.json`

| Key | Text |
|---|---|
| `nav.collections` | "Collections" |
| `heading.collections` | "Collections" |
| `format.collectionCount` | "{count, plural, one {# collection} other {# collections}}" |
| `format.titleCount` | "{count, plural, one {# film or show} other {# films and shows}}", used where a collection holds both; `format.filmCount` or `format.showCount` where it holds one kind |

A collection's name is the server's words, shown as untrusted text ([voice.md](../design/voice.md#other-untrusted-words)).

## Until jellyscale serves collections

Collections is **Sample**. A release build shows no Collections tab until jellyscale serves collections. Until then:

- the TV's top bar holds Home, Films, Shows and Search, then the account button;
- there is no wordmark, and the tabs sit in the places they will keep;
- so nothing moves when Collections arrives, and the bar is the same on every screen that has it.

This is the simplest choice: one top bar, built once. Bringing the wordmark back until collections arrive would make the bar change twice.

## Decisions this asks for

- **The wordmark on Search and Settings.** The decision names Home, Films and Shows. This text also takes the wordmark off Search and Settings, so the tabs never move when switching screens.
- **The word.** Octave already says "the collection" for everything on the server ("added to the collection", `empty.*Body`), so a tab named "Collections" sits next to that meaning. The web session's check of the words decides whether those sentences or the tab's name change.

## What it affects

- **The TV:** the top bar on Home, Films, Shows, Search and Settings, and the Collections list (`tv/README.md`, N7, N8, CO1 to CO6). A collection's own page is not designed; until it is, it opens as a grid like Films.
- **The web and phones:** nothing until the web session decides its header and bottom bar.
- **jellyscale:** collections are not in its contract (`shared/contract/contract.json` has none). File a request on jellyscale's board when this is approved.

## How it degrades

- **Longer words:** five tabs measured in German, French and Spanish end at x 865, 869 and 857 at 100%: 45 to 57 px before the picture. At 115% they pass it.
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
