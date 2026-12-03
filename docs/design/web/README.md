# Octave Web

How the web client is designed: for a mouse, a keyboard and phone browsers. It shares [the family](../platforms.md) with every client.

Each screen's purpose, states, words, server needs and the behaviour that does not depend on input are in [screens/](../screens/). These files say what the web does instead of the TV's and phones' layout and controls.

| Document | Screens |
|---|---|
| [home.md](home.md) | Home |
| [films-and-shows.md](films-and-shows.md) | Films and Shows |
| [titles.md](titles.md) | A film's page and a show's page |
| [search.md](search.md) | Search |
| [player.md](player.md) | The player and its keys |
| [account.md](account.md) | Signing in, approving a TV, the account menu and Settings |

## Every page

- **Header:** the wordmark; Home, Films and Shows; the search box; the account button. A narrow window puts the wordmark and links on one line, then search and the account button.
- **Skip links** come first: "Skip to content", and on Films and Shows "Skip to films" or "Skip to shows", then "Skip to letters".
- **Colour** is dark on every device, whatever its light or dark setting ([foundations.md](../foundations.md) §2). Where the window is tall enough, the header stays in view as the page scrolls, on the ground colour; in a short or zoomed window it scrolls away with the page.
- **The primary action** is tinted rose, never filled.
- **Nothing needs hover,** and nothing plays, opens or moves because the pointer is over it.

## Addresses and Back

- **Every view has an address:** each page, a title, a show's season, Films and Shows with their filters and sort, a search with its kind and filter, a Settings group, the player and approving a TV. No address ever holds a media link, a token or anything that signs someone in.
- **After sign-in** the viewer lands on the page they asked for, after the questions of [account.md](account.md#is-this-your-own-device) where they apply. Only a path on this server is followed.
- **Back:** moving to a page adds a history entry. Changing a filter or sort replaces it, so one Back leaves the list. A full-screen sheet adds an entry, so Back closes it.
- Returning to a list restores the scroll position and the focused title. Refresh, bookmarks and opening a link in a new tab work.
- **On a shared browser** ([screen 09](../screens/09-whos-watching.md)), every history entry belongs to the choice of who's watching it was made under, and each new choice (a person chosen, watching with others turned on or off, the question coming back) starts a new one. Back or Forward to an entry from an earlier choice draws the question, or Home if a choice has been made since, never that page, and the entry then belongs to the current choice. A link opened there shows the question, then Home ([account.md](account.md#whos-watching-on-the-web)).

## Keyboard

- **Focus** is the rose ring, shown for the keyboard only. Sticky parts never cover what has focus, and focusing something in the header never scrolls the page.
- **When Octave loads,** no content button is focused, and the first Tab reaches the skip links. The exception is sign-in, which opens with Sign in focused ([account.md](account.md#signing-in-and-approving-a-tv)).
- **Moving to a page inside Octave** puts focus on the page's heading; on a title's or a show's page, Tab then reaches the primary action first. Going back restores the focused title.
- **Page Up and Page Down** stay the browser's own.
- **A set of titles** (a grid, a Home row, an episode list): Tab visits only the current title and its own targets (in Continue watching its picture, then its title; on an episode its link, then More), then leaves the set. Left and Right move by one title; Up and Down to the nearest in the next row; Home and End to the first and last. Enter does what a click does.
- **The letter index** is one Tab stop, with arrows inside. Filters, links and season tabs follow ordinary Tab order.
- **Menus and dialogs** take focus when they open and keep it; Escape closes them, with focus back on what opened them. [The title menu](../title-menu.md) also closes on Tab.
- **Source order is screen order,** at every width.
- **Single-key shortcuts** can be turned off in Settings ([account.md](account.md)). Off turns off every key that types a character, `/`, `?` and Shift+N included, and hides their hints. Arrows, Space, Enter and Escape always work. `/` focuses search; `?` shows the list.

## Pointer, touch and size

- A poster or an episode row is a real link: middle-click and Ctrl-click open it in a new tab.
- Targets are at least 24 by 24 CSS px, and without hover at least 48. The one exception is the letter strip of the narrow layout: touch and pointer act on it as a whole, choosing the letter at the spot, so it is one target of at least 48 px wide, as WCAG counts a slider ([Understanding 2.5.8](https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html), note 1); its letters are buttons only for screen readers and the keyboard.
- A title that is cut shows whole in a tooltip.
- **A narrow or zoomed window keeps every function.** At 200% zoom and at 320 px wide nothing is lost and the page never scrolls sideways; a row scrolls inside itself. What a narrow layout puts away stays one step off: filters behind Filters; the letters stay in the strip.
- A function leaves only where the device itself provides it: the volume slider, without hover.

## Words

`nav.skipToContent`, `nav.skipToFilms`, `nav.skipToShows`, `settings.singleKey`, `settings.singleKeyHelp`.
