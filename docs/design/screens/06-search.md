# 06 Search

**What it is for.** Finding a title the viewer has in mind, with as few presses as a remote allows. Until jellyscale searches, Octave matches titles on the device (B12); the screen is the same either way.

## Commonest tasks

On the TV, from Search's opening focus on the letter "a". Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Find a title in a few hundred titles | About 13, modelled | Letters until it shows, then Right to it, Select |
| Repeat a recent search | 7 to 9 | Right past the letters to the list, Down to it, Select |
| Show only what you haven't watched, from the first result | 3 | Up, Right, Select |
| Reach Search from Home | 5 | Up, Right three times, Select |

## Layout

- **TV: the letters on the left, the results on the right.**
  - The field shows what is typed, in the display serif, with a caret.
  - Beneath it, Octave's own letter grid: six columns of a to z and 0 to 9, then Space, Delete and Voice.
  - The results: the count ("4 titles") and the quick filters All and Not watched yet, then two rows of five posters.
  - Before the first letter, the results' place holds Recent searches.
- **Keys that would find nothing more lose their fill.** They keep their letter in the readable text colour, can still be typed, and focus never skips them, so the grid never changes shape. A line under the grid says so: "Keys without a fill find nothing more."
- **Phone:** the field at the top with the phone's own keyboard; the quick filters, then the results as a grid.
- **Web:** the field at the top of the Search page. As it is typed into, it suggests titles in a list under it (WAI-ARIA's combobox pattern), ending with "All 4 results"; the full results sit beside it, with the same quick filters.

## States

| State | Shows |
|---|---|
| `before` | Recent searches beside the letters; focus on "a" |
| `typed` | One letter typed; results best first; keys without a fill |
| `not-watched` | Not watched yet chosen above the results |
| Nothing found | "No titles match “zq”." and what to try, in the results' place; focus stays on the letters (pattern: Message, in place) |
| Loading | Typing works at once. Until the lists arrive (B12), or the server's first answer, the results' place shows placeholders after `duration.patience`; later answers replace the results as they come (pattern: [components.md](../components.md), Loading) |
| Error | The reason's words in the results' place, with Try again (pattern: Message, in place) |
| Long text, no artwork, right to left | Captions stop at two lines; type cards; the grid and results mirror, the letters stay in the language's order (pattern: Card, Type card) |

## Behaviours

| # | What happens | TV remote | Touch | Keyboard | Pointer |
|---|---|---|---|---|---|
| B1 | Search opens with focus on "a", or on the field elsewhere. Before the first letter, the viewer's recent searches show | Focus on "a" | The field, with the keyboard up | The field has focus | — |
| B2 | **Typing.** Each letter narrows the results at once. Space and Delete edit; Voice opens the platform's own voice input | Select on a key | The keyboard | Typing | — |
| B3 | **Keys without a fill** would find nothing more. They stay typeable and focusable; nothing moves focus by itself | — | — | — | — |
| B4 | **Results come best first:** titles that start with what was typed, then titles with a word that does, then by title. Once jellyscale searches, it gives the order, titles that start with what was typed first, and why each matched | — | — | — | — |
| B5 | **Reaching the results.** Right from the grid's last column reaches the first result; Up from the first row of results reaches the quick filters; Left from the first column of results returns to the letters | D-pad | Scroll | Tab, then the arrow keys | — |
| B6 | **Not watched yet** is the same quick filter as Films and Shows. It applies at once and stays on for the next search | Select | Tap | Enter | Click |
| B7 | **Select on a result** opens the title's page (screens 03 and 04). Back returns here with the letters, results and focus kept | Select | Tap | Enter | Click |
| B8 | **Recent searches** belong to the signed-in viewer on this device and are cleared at sign-out. Choosing one runs it again | Right from the letters, then Select | Tap | Arrow keys in the list | Click |
| B9 | **Back steps out a part at a time:** from the results to the letters (the key last used); from the letters to the top bar; then out of Octave, as on Home. What was typed stays while Octave is open | Back | System Back | Escape clears the field; the browser's Back leaves | — |
| B10 | **The web's suggestions** follow the combobox pattern: Down enters the list, Enter opens the title, Escape closes the list, and the field keeps focus while typing | — | — | Arrow keys, Enter, Escape | Click a suggestion |
| B11 | **Nothing found** keeps focus on the letters and says what to try. An error keeps what was typed and offers Try again | Focus stays | — | — | — |
| B12 | **Until jellyscale searches,** Octave fetches the Films and Shows lists when Search opens and matches titles on the device, by their letters only: no people, other titles or misspellings. Not watched yet filters the same lists; it appears only once they say what the viewer has watched. A collection whose lists would break a memory limit, measured with 50,000 titles on a low-memory TV, has no Search until jellyscale searches | — | — | — | — |

## Words

| Group | Keys |
|---|---|
| Labels | `nav.search`, `heading.recentSearches`, `search.fieldLabel`, `search.prompt`, `search.keysHint`, `search.recentHint`, `search.filterStays`, `search.suggestions`, `search.allResults` |
| Keys and filters | `action.space`, `action.delete`, `action.voice`, `filter.all`, `filter.notWatched`, `filter.titleCount` |
| Messages | `search.nothingFound`, `search.nothingFoundBody`, `action.tryAgain` |
| Reasons | `server-failure`, `no-answer` ([reasons.en.json](../../../shared/words/reasons.en.json)): working names until jellyscale's new contract publishes its own |

## What jellyscale must give

- For searching on the device (B12): the whole Films and Shows lists, and whether each title is played or part-way through.
- Search from a title's first letters, in its own or another title, fast at one, two and three letters, saying plainly when the collection hasn't got it.
- Results best first: titles that start with what was typed first, and why each result matched.
- The same Not watched yet filter as Films and Shows.
- Which next letters would still find something, so the keys can lose their fill without a request per key; without it, Octave works it out from the lists or results it has.

## Accessibility

- The letter grid is a grid of buttons, each named by its letter; a key without a fill reads "n, finds nothing more".
- The result count is announced when it changes, at most once a second while typing.
- On the web the field is a WAI-ARIA combobox with its listbox of suggestions; every suggestion has the title and year as its name.
- At 200% text on phones and the web, results drop to fewer columns; nothing is cut.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): the keys keep their place and grow with their letters, the line under them moves above the results, and the results are large cards, one per row, their posters beside their whole titles. Right from the letters' last column reaches the first result, Up from it the quick filters, Left the letters. Reaching a later result takes Down where the grid took Right.
- Voice input is the platform's own; Octave adds no listening of its own.
