# 09 Who's watching?

**What it is for.** More than one person watching on one TV, each with their own account, place and history on the same server. Android TV only. This page is the one source for the screen's look and words; the TV's design supplement covers its keys and focus, and where the two differ, the supplement's keys and focus apply.

**The layout is pending the owner's choice:** **A**, tiles in a row (recommended), or **B**, a list. Neither is decided. Everything below holds for both unless it says otherwise.

**Depends on jellyscale** letting one TV hold several sign-ins; jellyscale hasn't said yet whether it can.

## The viewer's situations

| Situation | They press | They see | Must never happen |
|---|---|---|---|
| The person who watched last sits down | Select | Their Home | Someone else's Home opening unasked when two or more are on the TV |
| Another person takes over at start | One arrow, Select | That person's Home | Their watching landing in someone else's history unasked |
| Someone else takes over mid-session | The account button, then their name | Their Home | The first person's place moving |
| Someone new joins | Add a person, then approves on their own phone | Their Home | A person added without approving on their own device |
| Someone leaves the household | Hold Select on their name, Sign out | The others, unchanged | One press signing anyone out, or the others being signed out |

## Commonest tasks

Counted on a TV with three people signed in, the first watching last. Every count includes the final Select.

| Task | A, tiles | B, list | How |
|---|---|---|---|
| Start as the person who watched last | 1 | 1 | Select |
| Start as the next person | 2 | 2 | Right (A) or Down (B), Select |
| Switch to the next person from Home | 8 | 8 | Up, Right four times to the account button, Select, Right or Down, Select |
| Add a person, from start | 4 | 4 | Three times to Add a person, Select; then approve on their phone |
| Sign the next person out, from start | 5 | 5 | Right or Down, hold Select, Select, Right, Select |
| Open Settings from Home | 8 | 11 | Up, Right four times, Select, then Down, Select (A) or Down four times, Select (B) |

In B each further person adds a press to Settings; A's count doesn't change. With one person on the TV there is no screen to pass, and Settings is 6 presses away (screen 08).

## Layout

- The wordmark at the top left, and the question as the page's heading.
- **A, tiles:** one row of square tiles, each a person's initial in the display serif with their name beneath (two lines at most), in the order they were added, then "Add a person". Five tiles fit; more scroll, and a tile the screen's edge cuts shows its plain plate, with no initial or words.
- **B, a list:** one row per person in the same order, a small plate with the initial beside the name at the tiles' size, then "Add a person". Five rows fit; more scroll by whole rows, with a chevron.
- A person whose sign-in has ended has "Sign in again" under their name (A) or beside it (B).
- Under the people, "Hold Select on a name to sign that person out."
- From the account button, the person watching has a pink bar and "Watching now", and Settings is offered: a button below the hint (A), the last row (B).
- Names are cleaned and isolated like any untrusted name, and align with the interface ([voice.md](../voice.md)); a name in another script uses its Noto face; a word too long for its line is hyphenated.

## States

| State | Shows |
|---|---|
| `launch` | Starting with three people: the one who watched last focused |
| `account` | From the account button: the person watching marked and focused, Settings offered |
| `add-focused` | Focus on Add a person |
| `menu` | Holding Select on a name: Sign out |
| `confirm` | "Sign out Wren?", Cancel focused |
| `add` | The code screen for one more person |
| `already` | Approved by someone already signed in on the TV |
| `ended` | A sign-in that ended: "Sign in again" with that name |
| `again` | The code screen to sign that person in again, or remove them |
| `crowded` | Seven people, a long name and a right-to-left one |
| Removing an ended sign-in | "Remove Wren from this TV?", Cancel focused (pattern: Sheet, centred, as `confirm`) |
| Approved by someone else | "That approval wasn’t from Wren", Get a new code focused (pattern: as `already`) |
| Loading | The chosen person's Home loads as Home does (pattern: Loading) |
| No answer from the server | The screen shows the names it holds; the chosen person's Home says it can't reach the server (pattern: Message, in place) |

## Behaviours

| # | What happens | TV remote |
|---|---|---|
| B1 | **Starting.** Octave counts the people on the TV, a person whose sign-in has ended included. With one, it never asks: their Home opens, or their code screen if their sign-in ended (B9). With two or more, it asks each time Octave opens, however many sign-ins are live, focused on whoever watched last, ended or not, so their Select reaches their own code screen, never another person's Home | — |
| B2 | **The account button.** With two or more people on the TV it opens Who's watching, focused on the person watching, marked; no small menu comes between. With one, it opens Settings, which offers Add a person | Select |
| B3 | **Choosing a person** opens their Home. Choosing the person already watching returns to where the viewer was | Select |
| B4 | **Moving.** A: Left and Right move along the row and stop at its ends; it scrolls to keep focus whole; Down reaches Settings, when it shows, and Up returns. B: Up and Down move along the list and stop at its ends; it scrolls by whole rows, Settings last | D-pad |
| B5 | **Add a person** opens screen 01's code screen for one more account: its own heading, "Anyone at this TV can then watch as them", and Cancel in place of Use another server. Once approved, their Home opens. An approval by someone the TV holds whose sign-in had ended renews it and opens their Home. An approval by someone already signed in adds no second sign-in: the TV discards it, ends it on the server and says they're already on this TV. Cancel or Back returns, focus on Add a person | Select |
| B6 | **Holding Select on a name** opens a side sheet with "Sign out {name}" | Hold Select; Back closes it |
| B7 | **Signing out** asks first, with Cancel focused. It forgets that person's sign-in, recent searches and choices on this TV, and leaves the others as they are; focus moves to whoever took their place. If they were watching, Back no longer returns to their screens. From Settings it is the same, then what B1 does for the people left; with nobody left, sign-in (screen 01) | Select; Back is Cancel, focus back on that person |
| B8 | **Settings** opens the watching person's Settings (screen 08) | Select |
| B9 | **A sign-in that ended** (signed out elsewhere, the account off, the password changed): choosing that person opens their code screen, "Sign in again as {name}", with New code focused, Remove from this TV and Cancel. Their approval opens their Home. Anyone else's changes nothing: the TV discards it, ends it on the server and says it wasn't from them, with Get a new code and Cancel. Remove from this TV asks first, with Cancel focused, then forgets their recent searches and choices; with nobody left, sign-in (screen 01). With one person on the TV, neither the code screen nor the one after another's approval shows Cancel | Select; Back returns to them, or with one person on the TV leaves Octave; on the remove question, Back is Cancel |
| B10 | **Back.** From the account button, back to where the viewer was, focus on the account button. At start, out of Octave. On "already on this TV", Back is Choose who's watching, focus on that person. The screen is never left behind on the way: Back from Home goes to the top bar, then out | Back |
| B11 | **No PIN and no privacy promise:** anyone at the TV can choose anyone | — |
| B12 | **Coming back** to an Octave still running: whether it asks again is open until it is tried on a TV | — |

**Each person's own on this TV:** recent searches, the quick filter, subtitle size and style, and "Play the next episode by itself". Sort order, the skip step and trailers are the TV's.

## Words

| Group | Keys |
|---|---|
| The screen | `who.title`, `who.watchingNow`, `who.addPerson`, `who.signOutHint`, `nav.settings` |
| Signing out | `who.signOutAction`, `who.signOutTitle`, `who.signOutBody`, `who.signOutBodyUnnamed`, `action.cancel` |
| Adding | `who.addTitle`, `who.addTitleUnnamed`, `who.addBody`, `who.alreadyTitle`, `who.alreadyBody`, `who.chooseWatcher`, `action.getNewCode`, and screen 01's code words |
| A sign-in that ended | `who.signInAgain`, `who.signInAgainTitle`, `who.removeFromTv`, `who.removeTitle`, `who.removeBody`, `who.notThemTitle`, `who.notThemBody`, `action.newCode`, `action.getNewCode`, `action.cancel` |

## What jellyscale must give

- One TV holding several sign-ins, each from its own approval and each ending on its own. This screen depends on it.
- Each account's name, and a stable identifier, so the TV can tell an account it already holds.
- Ending a sign-in the TV doesn't keep, so a discarded approval doesn't linger among the account's devices.

Each person's sign-in is kept separately in the TV's protected store.

## Accessibility

- The people are a list named by the question. Each is read by name, the one watching as "watching now"; the initial is decoration.
- Signing out is also offered as a named action on each person, so a screen reader needn't hold Select.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): A shows four tiles a view, wider and lower (pictures give way before words), every name whole, a long word hyphenated; B's rows grow and the list scrolls by whole rows. The code screen follows screen 01's large layout.
