# Search on the web

What it is for, matching, states and server needs: [screen 06](../screens/06-search.md), B4, B6 to B8, B11 and B12.

- **A search box in the header** of every page but the player. `/` focuses it. There is no Search tab, letter keyboard, faded keys or Voice button.
- **Recent searches** show under the focused, empty box.
- **Typing suggests titles** under the box, each with its picture, title, kind and year, ending with "All {count} results" (WAI-ARIA's [combobox pattern](https://www.w3.org/WAI/ARIA/apg/patterns/combobox/)).
- **Nothing is chosen until Down.** Enter in the box opens the results page; Down then Enter, or a click, opens a suggestion. Escape closes the suggestions, and a second Escape empties the box. Leaving the box closes them too.
- **The results page** updates as the viewer types, with Films and shows, Films, Shows and Not watched yet.

## Commonest tasks

| Task | Clicks and keys |
|---|---|
| Open a known title | 2 clicks and the letters; or `/`, the letters, Down, Enter |
| See every match | `/`, the letters, Enter |
| Repeat a recent search | 2 clicks |
