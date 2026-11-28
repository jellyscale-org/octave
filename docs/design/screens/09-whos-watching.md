# 09 Who's watching?

**What it is for.** More than one person watching on one TV, each with their own account, place and history on the same server. Android TV only. This page is the one source for the screen's look and words; the TV's design supplement covers its keys and focus, and where the two differ, the supplement's keys and focus apply.

## The viewer's situations

| Situation | They press | They see | Must never happen |
|---|---|---|---|
| The person who watched last sits down | Select | Their Home | Someone else's Home opening unasked when two or more are signed in |
| Another person takes over at start | Right, Select | That person's Home | Their watching landing in someone else's history unasked |
| Someone else takes over mid-session | The account button, then their name | Their Home | The first person's place moving |
| Someone new joins | Add a person, then approves on their own phone | Their Home | A person added without approving on their own device |
| Someone leaves the household | Hold Select on their name, Sign out | The others, unchanged | One press signing anyone out, or the others being signed out |

## Commonest tasks

Counted on a TV with three people, the first of them watching last. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Start as the person who watched last | 1 | Select |
| Start as the next person | 2 | Right, Select |
| Switch to the next person from Home | 8 | Up, Right four times to the account button, Select, Right, Select |
| Add a person, from start | 4 | Right three times to Add a person, Select; then approve on their phone |
| Sign the next person out, from start | 5 | Right, hold Select, Select, Right, Select |
| Open Settings from Home | 8 | Up, Right four times, Select, Down, Select |

With one person signed in there is no screen to pass, and Settings is 6 presses away (screen 08).

## Layout

- The wordmark at the top left, and the question as the page's heading.
- One row of square plates, each a person's initial in the display serif with their name beneath (two lines at most; whole at large text), in the order they were added, then "Add a person".
- A person whose sign-in has ended has "Sign in again" under their name.
- Under the row, "Hold Select on a name to sign that person out."
- From the account button, the person watching has a pink bar and "Watching now", and a Settings button sits below.
- Five plates fit; more scroll, and a plate the screen's edge cuts shows no words.
- Names are cleaned, isolated and shown in their own direction like any untrusted name ([voice.md](../voice.md)); a name in another script uses its Noto face.

## States

| State | Shows |
|---|---|
| `launch` | Starting with three people: the one who watched last focused |
| `account` | From the account button: the person watching marked and focused, Settings below |
| `add-focused` | Focus on Add a person |
| `menu` | Holding Select on a name: Sign out |
| `confirm` | "Sign out Wren?", Cancel focused |
| `add` | The code screen for one more person |
| `already` | Approved with an account the TV already holds |
| `ended` | A sign-in that ended: "Sign in again" under that name |
| `again` | The code screen to sign that person in again, or remove them |
| `crowded` | Seven people, a long name and a right-to-left one |
| Loading | The chosen person's Home loads as Home does (pattern: Loading) |
| No answer from the server | The picker shows the names it holds; the chosen person's Home says it can't reach the server (pattern: Message, in place) |

## Behaviours

| # | What happens | TV remote |
|---|---|---|
| B1 | **Starting.** With one person signed in, Octave opens their Home. With two or more, it asks each time Octave opens, unless Ask who's watching is off (B13): Who's watching, focused on the person who watched last. A person whose sign-in has ended doesn't count | — |
| B2 | **The account button.** With two or more people on the TV, ended sign-ins included, it opens Who's watching, focused on the person watching, marked. With one, it opens Settings, which offers Add a person | Select |
| B3 | **Choosing a person** opens their Home. Choosing the person already watching returns to where the viewer was | Select |
| B4 | **Moving.** Left and Right move along the row and stop at its ends; it scrolls to keep focus whole. Down reaches Settings, when it shows; Up returns to the plate it came from | D-pad |
| B5 | **Add a person** opens screen 01's code screen for one more account: its own heading, the words "Anyone at this TV can then watch as them", and Cancel in place of Use another server. Once approved, their Home opens. Approving with an account already on the TV adds nothing and says so. Cancel or Back returns, focus on Add a person | Select |
| B6 | **Holding Select on a name** opens a side sheet with "Sign out {name}" | Hold Select; Back closes it |
| B7 | **Signing out** asks first, with Cancel focused. It forgets that person's sign-in, recent searches and choices on this TV, and leaves everyone else signed in; focus moves to the plate that took its place. If they were watching, Back no longer returns to their screens. Signing out from Settings is the same, then Who's watching with two or more left, the Home of the one left, or sign-in (screen 01) with nobody | Select |
| B8 | **Settings** opens the watching person's Settings (screen 08) | Select |
| B9 | **A sign-in that ended** (signed out elsewhere, the account off, the password changed): choosing that person opens their code screen, "Sign in again as {name}", with New code focused, Remove from this TV and Cancel | Select; Back returns to their plate |
| B10 | **Back.** From the account button, back to where the viewer was, focus on the account button. At start, out of Octave. The picker is never left behind on the way: Back from Home goes to the top bar, then out | Back |
| B11 | **No PIN and no privacy promise:** anyone at the TV can choose anyone | — |
| B12 | **Coming back** to an Octave still running: whether it asks again is open until it is tried on a TV | — |
| B13 | **Ask who's watching** (Settings, on) can be turned off. Off, Octave opens as whoever watched last, and the account button shows their name beside the initial; if their sign-in has ended, Who's watching shows | — |

**Each person's own on this TV:** recent searches, the quick filter, subtitle size and style, and "Play the next episode by itself". Sort order, the skip step and trailers are the TV's.

## Words

| Group | Keys |
|---|---|
| The picker | `who.title`, `who.watchingNow`, `who.addPerson`, `who.signOutHint`, `nav.settings` |
| Signing out | `who.signOutAction`, `who.signOutTitle`, `who.signOutBody`, `who.signOutBodyUnnamed`, `action.cancel` |
| Adding | `who.addTitle`, `who.addTitleUnnamed`, `who.addBody`, `who.alreadyTitle`, `who.alreadyBody`, `who.chooseWatcher`, `action.getNewCode`, and screen 01's code words |
| A sign-in that ended | `who.signInAgain`, `who.signInAgainTitle`, `who.removeFromTv`, `action.newCode`, `action.cancel` |
| Settings | `settings.askWhosWatching` |

## What jellyscale must give

- One TV holding several sign-ins, each from its own approval and each ending on its own. This screen depends on it.
- Each account's name for its plate, and a stable identifier, so the TV can tell an account it already holds.

Each person's sign-in is kept separately in the TV's protected store.

## Accessibility

- The row is a list named by the question. Each plate is read by its name, the watching one as "watching now"; the initial is decoration.
- Signing out is also offered as a named action on each plate, so a screen reader needn't hold Select.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): four plates a view, wider and lower (pictures give way before words), every name whole; the code screen follows screen 01's large layout.
