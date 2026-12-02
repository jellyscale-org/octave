# 09 Who's watching?

**What it is for.** On a screen several people use, nobody's history shows until someone chooses who is watching, and anyone can watch with others in the room without showing their own history. Every client. This page is the one source for the screen's rules, look and words. Each person's menu and the account menu are [profile-menu.md](../profile-menu.md); the web's layout and keys are [the web's account page](../web/account.md#whos-watching-on-the-web); the TV's design supplement covers its keys and focus, and where the two differ, the supplement's keys and focus apply.

**Depends on jellyscale** only for several sign-ins on one TV (jellyscale#329: yes, for the TV). A phone or a browser holds one sign-in until jellyscale and Octave's sign-in say it can hold more; until then only the TV has Add a person. Hiding history needs nothing from the server: it is done on the device.

## Shared and personal screens

| Device | Starts as | Changed by |
|---|---|---|
| TV | Shared: asks who's watching each time | Go straight, in a name's menu or Settings (B8) |
| Phone | Personal: opens straight to its one person's library | "Others use this phone too: ask who's watching" in the account menu, or Settings (B9) |
| Tablet | Shared, unless the person answers "Only I use it" to "Is this your own device?", asked only right after their sign-in completes ([below](#is-this-your-own-device)) | The account menu or Settings (B8, B9); once it goes straight, "Others use this tablet too: ask who's watching" |
| Web | Shared, unless the person answers "Only I use it" to "Is this your own device?", asked only in the page load right after their sign-in completes ([below](#is-this-your-own-device); [web](../web/account.md#is-this-your-own-device)) | The account menu or Settings (B8, B9) |

- **A tablet** is an iPad, or an Android device whose smallest width is 600 dp or more. Anything Octave can't tell is treated as a tablet.

- **A screen is personal only while exactly one person is signed in on it** and it goes straight to their library, by its default or their choice. Everything else is shared, including a tablet's or browser's answer not given yet, and any choice Octave can't read back.
- **A second sign-in makes any screen shared at once,** and it stays shared after either person signs out. Going straight again needs the person left to choose it again, which asks first (B10).
- **Signing out the last person** forgets the choice; the next sign-in starts from the device's default.
- **A personal screen never asks:** none of B7's moments brings the question back. Watching with others stays in the account menu.

### Is this your own device?

A tablet's and the web's one question about the device. The web's layout and keys: [the web's account page](../web/account.md#is-this-your-own-device).

- **When.** Only right after a sign-in completes, back in Octave (on a tablet, returning from the system browser; on the web, in that page load), before the first page that can show anything of the person. Never before sign-in or on the sign-in service's page: the answer is about this person's history, and Octave adds nothing to that page.
- **What shows before answering:** the wordmark, "Is this your own device?", "If others use it, Octave asks who's watching each time it opens, so nothing of yours shows until you choose. You can change this in Settings.", and three answers. No tabs, account button, history, title or picture.
- **The answers,** each a button with its effect beneath:
  - **Only I use it:** "Opens straight to {name}'s library, with {name}'s history showing at once." Their Home, or the page asked for, opens with their history.
  - **Others use it too:** "Asks who's watching each time." Who's watching? comes next.
  - **Decide later** (a quiet button): "Treated as shared until you decide in Settings." As Others use it too.
- **Back (Escape on the web) is Decide later.**
- **Unanswered or unreadable means shared.** Any later start with no answer (Octave closed or reloaded before answering, a link, a restored tab) shows Who's watching?, never this question, so a later visitor can't make the device personal with one press. From there it becomes personal only through Go straight, which asks first (B8).
- **A device that can't keep the answer** isn't asked: it is shared.
- **The answer belongs to the person who gave it.** Signing them out forgets it, so the next person to sign in there is asked again; they never inherit "Only I use it".
- **Focus** starts on the heading; the first move or Tab reaches Only I use it. Nothing is focused that one press would answer.

## What a shared screen protects, and what it can't

It protects:
- **Nothing personal shows until someone chooses:** no history, place, watched mark, pick or reason drawn from viewing, recent search, or title in the tab's or window's name.
- **The question comes back whenever the person in front of the screen may have changed** (B7), and nothing from before it can be reached by Back or Forward.
- **Watching with others** shows a person's library with their history hidden.

It can't, and Octave says so where the choice is made:
- **Anyone at the screen can do anything there.** They can choose any name and see that person's history, sign anyone out, or go straight to someone's library. There is no PIN and no lock. A child can sign a parent out; the parent then needs their own sign-in to watch there again.
- **Watching with others hides history only on this screen.** What is watched is saved to that person as usual: it shows on their other devices at once, and here once their history is shown again.
- **The browser keeps its own records,** outside Octave: its History page and address suggestions list the addresses visited, a title's included; its Back list keeps entries, all named "Octave".
- **Pictures the system takes of the screen:** a phone's or tablet's app switcher, a browser's tab grid on a phone, its tab previews on hover, and the TV's recent apps may keep a picture of the last page. On a shared screen Octave covers what it shows before the system takes that picture, where the platform allows; where it doesn't, the picture may show history.
- **A screen that goes straight, then becomes shared,** keeps the Back entries made before, named by the pages they were (a title's name included) in the browser's Back list. Opening one draws the question or Home, never that page.

A PIN or lock per person needs jellyscale to keep each person's PIN hashed, check it on the server with limited attempts and a lockout, say which people need one, let whoever runs the server reset it, and give an unlock that runs out. A guest with no history needs a guest identity on the server. Neither is designed.

## The viewer's situations

| Situation | They press | They see | Must never happen |
|---|---|---|---|
| The person who chose last sits down | Select | Their Home | Anyone's history before a choice; someone else's Home opening unasked on a shared screen |
| Another person takes over at start | One arrow, Select | That person's Home | Their watching landing in someone else's history unasked |
| Friends are over | Their name's menu, Watch with others | Their library, with nothing they have started or finished | One press, or the press that opens a menu, showing that history |
| The friends leave | The account menu, Stop watching with others | Their history, on the same page | Back or Forward returning to a page from before |
| Someone else takes over mid-session | The account menu, Switch profile, their name | Their Home | The first person's place moving, or their pages reachable by Back |
| Someone new joins (TV) | Add a person, then approves on their own phone | Their Home | A person added without approving on their own device |
| The only person wants no question | Their name's menu, Go straight, then confirms | Their Home, and no question from then on | Going straight without a warning that history shows at once |
| Someone leaves the household | Their name's menu, Sign out, then confirms | The others, unchanged | One press signing anyone out, or the others being signed out |

## Commonest tasks

On a TV with three people signed in, the first having chosen last, history shown. Every count includes the final Select. A name's menu opens by holding Select (B14).

| Task | Presses | How |
|---|---|---|
| Start as the person who chose last | 1 | Select |
| Start as the next person | 2 | Right, Select |
| Start as the person who chose last, watching with others | 2 | Hold Select, Select |
| Watch with others from Home | 7 | Up, Right four times to the account button, Select, Select |
| Show the history again | 8 | Up, Right four times, Select, Down, Select |
| Switch to the next person from Home | 10 | Up, Right four times, Select, Down to Switch profile, Select, Right, Select |
| Add a person, from start | 4 | Right three times to Add a person, Select; then approve on their phone |
| Sign the next person out, from start | 6 | Right, hold Select, Down, Select, Down, Select |
| Go straight, with one person, from start | 5 | Hold Select, Down, Select, Down, Select |
| Open Settings from Home | 9 | Up, Right four times, Select, Down twice, Select |

More people add no presses to any of these but choosing a person further along the row.

## Layout

- The wordmark at the top left, and the question as the page's heading. No tabs, account button, search or anything else from the library.
- **The people:** square tiles, each a person's initial in the display weight with their name beneath (two lines at most), in the order they were added, then "Add a person" on the TV. On the TV, one row: five tiles fit; more scroll, and a tile the screen's edge cuts shows its plain plate, with no initial or words. On a phone or tablet, they wrap, as many across as fit at 120 dp or more each.
- **Each name has a visible Options control** (the "more" icon, ⋯, named "Options for {name}") that opens their menu. Holding, right-clicking and the menu key are shortcuts to the same menu, never the only way.
- A person whose sign-in has ended has "Sign in again" under their name (TV).
- **Under the people,** in secondary text:
  - the hint: "Watching with others? Open the menu on your name and choose Watch with others." On the TV, "Hold Select on a name, or choose Options, to watch with others or sign that person out."
  - "Anyone here can choose any name. There's no lock."
  - "Watching with others still saves what you watch. It's only hidden on this screen."
- **A notice** above the people, when there is one to give (B10).
- Names are cleaned and isolated like any untrusted name, and align with the interface ([voice.md](../voice.md)); a name in another script uses that script's face; a word too long for its line is hyphenated.

### While watching with others

- **A line stays in view** at the top of every page, under the top bar: "Watching with others as {name}. {name}'s history is hidden here, and what you watch is saved as usual." It is a control that opens the account menu.
- **The account button** shows the person's initial with a "hidden" mark and is named "Account: {name}, watching with others", so the mode shows in two places.

### While going straight

- After going straight begins, the next Home shows one line above its first row: "Octave opened straight to {name}'s library." with Watch with others, "Ask who's watching each time" and Close. Once closed or used, it doesn't come back; both actions stay in the account menu.

## States

| State | Shows |
|---|---|
| `launch` | Starting with three people: the one who chose last focused |
| `launch-with-others` | Starting, the person who chose last having watched with others: their Options focused |
| `one` | Starting on a shared screen with one person: their tile, its Options, and the hints |
| `menu` | A name's menu ([profile-menu.md](../profile-menu.md)) |
| `with-others` | A page while watching with others: the line in view, the account button marked |
| `go-straight` | "Go straight to {name}'s library?", Cancel focused (B8) |
| `confirm` | "Sign out {name}?", Cancel focused (B12) |
| `device-question` | "Is this your own device?" right after a sign-in on a tablet or the web, focus on the heading |
| `second-person` | The question after a second sign-in, with its notice (B10) |
| `still-here` | "Still here?" over the page, twenty seconds before the question comes back (B7) |
| `straight-line` | Home's line after going straight begins |
| `add` | The code screen for one more person (TV) |
| `already` | Approved by someone already signed in on the TV |
| `ended` | A sign-in that ended: "Sign in again" with that name (TV) |
| `again` | The code screen to sign that person in again, or remove them (TV) |
| `crowded` | Seven people, a long name and a right-to-left one |
| Removing an ended sign-in | "Remove Wren from this TV?", Cancel focused (pattern: Sheet, centred, as `confirm`) |
| Approved by someone else | "That approval wasn’t from Wren", Get a new code focused (pattern: as `already`) |
| Loading | The chosen person's Home loads as Home does (pattern: Loading) |
| No answer from the server | The screen shows the names it holds; the chosen person's Home says it can't reach the server (pattern: Message, in place) |

## Behaviours

| # | What happens | TV remote | Touch |
|---|---|---|---|
| B1 | **Starting.** A shared screen asks each time Octave starts, however many people are signed in, one included, and draws nothing else first. Focus starts on whoever chose last on this device (only their name is kept), ended or not, so their Select reaches their own Home or code screen, never another person's. If they last chose Watch with others, focus starts on their Options, so one Select can't show their history. On the web, focus starts on the heading instead ([web](../web/account.md#whos-watching-on-the-web)). A personal screen opens its person's Home, or their code screen if their sign-in ended (B13) | — | — |
| B2 | **Choosing a name** opens their Home with their history, focus on Home's opening place. After the question came back in a session (B7), choosing the same person, either way, returns them to the page and focus they were on | Select | Tap |
| B3 | **Watch with others,** first in a name's menu, opens that person's Home as if they had watched nothing. The account menu offers it too, and there it turns on in place: the same page, view and focus, with no confirmation | Select | Tap |
| B4 | **While watching with others,** every place, watched mark, Continue watching, pick or reason drawn from viewing, "Because you watched", recent search, history-based quick filter and sort, and the player's starting point reads as if the person had watched nothing. A film starts at the beginning. What they watch is saved to them as usual, their place included | — | — |
| B5 | **Stop watching with others** is in the account menu and the line's menu, never first ([profile-menu.md](../profile-menu.md)). It shows the history in place: the same page, view and focus, with no confirmation | Select | Tap |
| B6 | **Each change of who is watching, or of watching with others, is a new choice.** Pages opened before it can't be reached by Back or Forward; on the web, such a history entry draws Home or the question instead (web, Addresses and Back). **Several tabs on the web:** anything that hides applies to every open tab of Octave in that browser at once: Watch with others, Switch profile, Ask who's watching each time, Sign out and a second sign-in. Anything that shows applies only to its own tab: choosing a name, Stop watching with others, and going straight. A tab that was showing history when another hid it hides in place, as Watch with others does in the account menu (B3) | — | — |
| B7 | **When a shared screen asks again,** drawing nothing of the person first and keeping only which page they were on: Octave started; Octave coming back after being put away (the TV's Home, another input or the TV turned off; on a phone or tablet, another app or the screen locked; on the web, B7 in [account.md](../web/account.md#whos-watching-on-the-web)); Switch profile; a second sign-in (B10); and 30 minutes without a press while no film plays (a paused film counts as not playing). Twenty seconds before that last one, "Still here?" says "In 20 seconds, Octave hides this and asks who's watching.", with Keep going; any press keeps going, and that press does nothing else, Back included. **As it comes back,** in this order: a film playing pauses, and its place is reported to the server as on any pause; picture-in-picture closes and full screen ends; the title and its artwork leave the system's media controls and lock screen; then the question is drawn in place of the page. Choosing the same person again returns to the player, paused at that place (B2) | Any key | Any touch |
| B8 | **Go straight to {name}'s library,** in their menu, the account menu and Settings, is offered only while they are the only one signed in and the screen asks. It always asks first, with Cancel focused: "Go straight to {name}'s library?", "Octave will open here without asking who's watching. {name}'s history will show at once, to anyone looking at the screen.", then three points: to hide it, Watch with others in the account menu; to bring the question back, "Ask who's watching each time" there or in Settings; if anyone else signs in here, the question comes back by itself. From the question, confirming opens their Home. Elsewhere it changes only how Octave opens: it never ends watching with others | Select; Back is Cancel | Tap |
| B9 | **Ask who's watching each time** ("Others use this phone too: ask who's watching" on a phone, "this tablet" on a tablet) needs no confirmation, because it hides. The question comes at once, focus on the person, and a toast says "Octave will ask who's watching each time it opens here." | Select | Tap |
| B10 | **A second person signs in** on a screen that went straight: the screen is shared at once and asks at once, drawing nothing first, with the notice "{name} is signed in here too, so Octave asks who's watching again." | — | — |
| B11 | **Add a person** (TV) opens screen 01's code screen for one more account: its own heading, "Anyone at this TV can then watch as them", and Cancel in place of Use another server. Once approved, their Home opens. An approval by someone the TV holds whose sign-in had ended renews it and opens their Home. An approval by someone already signed in adds no second sign-in: the TV discards it, ends it on the server and says they're already on this TV. Cancel or Back returns, focus on Add a person | Select | — |
| B12 | **Sign out {name},** last in their menu and the account menu, asks first, with Cancel focused: "Sign out {name}?" On the TV, "{name}’s place stays on {server}. Signing in on this TV again needs their phone or computer."; on a phone or the web, "{name}’s place stays on {server}. To watch here again, {name} signs in with their own sign-in." It forgets that person's sign-in, recent searches and choices on this device, and leaves the others as they are; a toast says "{name} is signed out here." Focus moves to whoever took their place; with nobody left, sign-in (screen 01). If they were watching, Back no longer returns to their screens | Select; Back is Cancel, focus back on their Options | Tap |
| B13 | **A sign-in that ended** (TV: signed out elsewhere, the account off, the person no longer let in): choosing that person opens their code screen, "Sign in again as {name}", with New code focused, Remove from this TV and Cancel. Their approval opens their Home. Anyone else's changes nothing: the TV discards it, ends it on the server and says it wasn't from them, with Get a new code and Cancel. Remove from this TV asks first, with Cancel focused, then forgets their recent searches and choices; with nobody left, sign-in (screen 01). With one person on the TV, neither the code screen nor the one after another's approval shows Cancel | Select; Back returns to them, or with one person on the TV leaves Octave; on the remove question, Back is Cancel | — |
| B14 | **A name's menu** opens from its Options, by holding on the name, and on the web by right-click, the menu key or Shift+F10. It opens on its first item; the press, release or key that opens it chooses nothing ([profile-menu.md](../profile-menu.md)) | Hold Select, or Options | Press and hold, or ⋯ |
| B15 | **Back** on the question leaves Octave, at start and whenever it came back (B7): it never returns to a page without a choice. On "already on this TV", Back is Choose who's watching, focus on that person. The question is never left behind on the way: Back from Home goes to the top bar, then out | Back | System Back |

**Each person's own on this device:** history and everything drawn from it, recent searches, the quick filter, subtitle size and style, and "Play the next episode by itself". Nobody ever sees another's. Sort order, the skip step and trailers are the device's.

## Words

| Group | Keys |
|---|---|
| The screen | `who.title`, `who.options`, `who.addPerson`, `who.hint`, `who.hintTv`, `who.noLock`, `who.withOthersSaved` |
| Watching with others | `who.withOthers`, `who.withOthersHelp`, `who.withOthersHere`, `who.withOthersLine`, `who.accountWithOthers`, `who.stopWithOthers`, `who.stopWithOthersHelp`, `who.switchProfile` |
| Going straight | `who.goStraight`, `who.goStraightHelp`, `who.goStraightTitle`, `who.goStraightBody`, `who.goStraightHide`, `who.goStraightAsk`, `who.goStraightOthers`, `who.straightLine`, `who.askEachTime`, `who.othersUseThisPhone`, `who.othersUseThisTablet`, `toast.goingStraight`, `toast.askingEachTime`, `action.close` |
| The device question (tablet and web) | `device.question`, `device.questionHelp`, `device.onlyMe`, `device.onlyMeHelp`, `device.othersToo`, `device.othersTooHelp`, `device.decideLater`, `device.decideLaterHelp`; their words are in [the web's account page](../web/account.md#words) |
| Asking again | `who.secondPerson`, `who.stillHereTitle`, `who.stillHereBody`, `action.keepGoing` |
| Signing out | `who.signOutAction`, `who.signOutTitle`, `who.signOutBody`, `who.signOutBodyUnnamed`, `who.signOutBodyOwnSignIn`, `toast.signedOutPerson`, `action.cancel` |
| Adding (TV) | `who.addTitle`, `who.addTitleUnnamed`, `who.addBody`, `who.alreadyTitle`, `who.alreadyBody`, `who.chooseWatcher`, `action.getNewCode`, and screen 01's code words |
| A sign-in that ended (TV) | `who.signInAgain`, `who.signInAgainTitle`, `who.removeFromTv`, `who.removeTitle`, `who.removeBody`, `who.notThemTitle`, `who.notThemBody`, `action.newCode`, `action.getNewCode`, `action.cancel` |

The new words, in English:

| Key | Words |
|---|---|
| `who.options` | Options for {name} |
| `who.hint` | Watching with others? Open the menu on your name and choose Watch with others. |
| `who.hintTv` | Hold Select on a name, or choose Options, to watch with others or sign that person out. |
| `who.noLock` | Anyone here can choose any name. There's no lock. |
| `who.withOthersSaved` | Watching with others still saves what you watch. It's only hidden on this screen. |
| `who.withOthers` | Watch with others |
| `who.withOthersHelp` | {name}'s library, without anything {name} has started or finished. What you watch is saved to {name} as usual. |
| `who.withOthersHere` | Hides {name}'s history here. What you watch is saved as usual. |
| `who.withOthersLine` | Watching with others as {name}. {name}'s history is hidden here, and what you watch is saved as usual. |
| `who.accountWithOthers` | Account: {name}, watching with others |
| `who.stopWithOthers` | Stop watching with others |
| `who.stopWithOthersHelp` | Shows {name}'s history on this screen now. |
| `who.switchProfile` | Switch profile |
| `who.goStraight` | Go straight to {name}'s library |
| `who.goStraightHelp` | Skip this question while {name} is the only one signed in here. Asks first. |
| `who.goStraightTitle` | Go straight to {name}'s library? |
| `who.goStraightBody` | Octave will open here without asking who's watching. {name}'s history will show at once, to anyone looking at the screen. |
| `who.goStraightHide` | To hide it when others are watching, choose Watch with others in the account menu. |
| `who.goStraightAsk` | To bring the question back, choose Ask who's watching each time there or in Settings. |
| `who.goStraightOthers` | If anyone else signs in here, the question comes back by itself. |
| `who.straightLine` | Octave opened straight to {name}'s library. |
| `who.askEachTime` | Ask who's watching each time |
| `who.othersUseThisPhone` | Others use this phone too: ask who's watching |
| `who.othersUseThisTablet` | Others use this tablet too: ask who's watching |
| `who.secondPerson` | {name} is signed in here too, so Octave asks who's watching again. |
| `who.stillHereTitle` | Still here? |
| `who.stillHereBody` | In 20 seconds, Octave hides this and asks who's watching. |
| `who.signOutBodyOwnSignIn` | {name}’s place stays on {serverName}. To watch here again, {name} signs in with their own sign-in. |
| `toast.goingStraight` | Octave will open straight to {name}'s library here. |
| `toast.askingEachTime` | Octave will ask who's watching each time it opens here. |
| `toast.signedOutPerson` | {name} is signed out here. |
| `action.keepGoing` | Keep going |

`who.watchingNow` and `who.signOutHint` are no longer used.

## What jellyscale must give

- One TV holding several sign-ins, each from its own approval and each ending on its own. The TV's Add a person depends on it.
- Each account's name, and a stable identifier, so a device can tell an account it already holds.
- Ending a sign-in the TV doesn't keep, so a discarded approval doesn't linger among the account's devices.
- Nothing for watching with others, going straight or asking again: they are done on the device.

Each person's sign-in is kept separately in the device's protected store. Only the name of whoever chose last is kept beside it, never what they watched.

## Accessibility

- The people are a list named by the question. Each is read by name; the initial is decoration. Each Options control is named "Options for {name}" and says it opens a menu.
- Every action in a name's menu is reachable without holding: by Options, the menu key and Shift+F10, and as named actions for a screen reader.
- The "Watching with others" line is announced when it appears, and read before the page's content.
- "Still here?" is announced at once, and Keep going takes no more than one press.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): four tiles a view, wider and lower (pictures give way before words), every name whole, a long word hyphenated. The code screen follows screen 01's large layout.
- At 200% text on phones and the web, tiles take the whole width, one a row; the hints and every menu item stay whole.
