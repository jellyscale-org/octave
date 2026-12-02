# Proposal: design change B, shared screens and privacy

**Platform: shared** (every client: Android TV, Android phones and tablets, iPhone and iPad, and the web; the web builds it first). Status: approved on 2026-12-02, with one decision: a tablet asks whether it is shared, as a browser does, instead of being assumed personal; unanswered or unreadable means shared. A phone stays personal by default. It changes nothing until it merges. Plan: `docs/plans/004-design-pivot.md`, step 7; tracked in octave#478.

## What is wrong or missing

- Screen 09, Who's watching?, is for the TV alone and asks only when two or more people are on it. The direction chosen on octave#401 asks on every shared screen, one person included, with "Go straight to my library" as that person's way out, sets a default for each kind of device, and puts watching with others in a menu on each name. The design documents say none of this, so none of it can be built.
- Nothing describes:
  - watching with others;
  - telling a shared screen from a personal one, or changing it later;
  - the web's question at first sign-in;
  - when the question comes back;
  - what Back and Forward may show on a shared browser.
- Critic round 3 found faults in the examples that the text must rule out (`docs/proposals/dark-room/checks/critic-round-3.md` on branch `design/dark-room`):
  - Back and Forward replayed an earlier person's pages (high);
  - "Personal device" showed the history with one click (medium);
  - there were two ways to watch with others (medium);
  - press and hold on touch left focus on the tile and swallowed the next tap (medium);
  - "Go straight to my library" didn't name the person;
  - the sign-out words were wrong for a browser.
- Settings has no place to change whether a device asks.

## Where the exact new text is

On branch `design/shared-screens`, three commits, each touching only `docs/design/`:

1. `docs(shared): make Who's watching? every client's, with shared and personal screens and each person's menu`: `screens/09-whos-watching.md`; a new `profile-menu.md`; `README.md` (the index); `components.md` (the top bar and the person plate); `voice.md` (the names).
2. `docs(shared): add the Who's watching? setting to Settings and reach Settings from the account menu`: `screens/08-settings.md`.
3. `docs(shared): ask the web's device question after sign-in and keep Back from replaying earlier choices`: `web/account.md` and `web/README.md`.

`docs/design/tv/` and `shared/` are unchanged. The neutral research is committed beside this proposal, at `docs/proposals/shared-screens/checks/research.md`.

## What it rests on, at its true strength

- **Chosen on octave#401 (2026-11-30):**
  - the profile menu on Who's watching? for watching with others, and a way for a single person to skip the question;
  - privacy before anything personal: no history shows on a shared screen until the viewer chooses;
  - viewing while watching with others is saved as usual;
  - a shared screen asks even with one person signed in, replacing the earlier default of asking only with two or more (#407);
  - TVs shared, phones personal, the web asking at first sign-in, and an unanswered or unreadable answer meaning shared;
  - at approval (2026-12-02): tablets ask, as the web does, rather than being personal.
- **Provisional, approved here or not:** sign out in the profile menu (plan 004).
- **The examples are evidence, not text:**
  - the dark-room examples and three critic rounds;
  - then an example of shared screens alone, in the current look (Geist faces), with round 3's findings fixed.

  It was checked in desktop Chromium and Firefox with scripts that read the screen and the tab title on every change and every frame:
  - 140 behaviour checks passed, several tabs included, touch emulated in Chromium only;
  - axe found no serious or critical issue on any of its 12 screens;
  - every control was reachable by keyboard, and whole, at 390 and 320 wide and at 200% zoom.

  The example is not in the repository.
- **Neutral research** (`checks/research.md`), at its strength:
  - **Asking with one person.** For: Apple skips its picker only when the system knows who is present, and Plex makes skipping a per-device setting, as Go straight is. Against: Apple advises not asking every time someone becomes the current user, and one forum thread (weak) dislikes a prompt with one profile. Netflix may always ask; that is undocumented (weak).
  - **Watching with others.** For: YouTube's incognito and Spotify's private session hide viewing for a while. Nielsen Norman Group advises at least two signs of an active mode; here, the line and the account button's mark. Against: those modes also stop recording and end by themselves (90 minutes idle; 6 hours), and these documents keep recording and keep the mode until it is changed. No study compares them.
  - **A shared-device question.** No current video app was found that asks whether a device is shared (unknown). A 2016 study found household sharing common, "personal" phones included.
  - **Asking again.** No comparable app documents when it asks again after idle time, the background or a reload. WCAG 2.2.1 may count asking again after idle time as a time limit; whether it does is an interpretation, so there is a warning 20 seconds before.
  - **Hidden menus.** Apple: context menus are hidden, so their items must also be in the main interface. WCAG 2.1.1: nothing may need timed key presses. Hence a visible Options control on every name.
  - **Confirmations.** Confirm uncommon, consequential actions with specific button names, and don't overuse them (Apple; Nielsen Norman Group). So only going straight and signing out ask first; hiding and showing act at once.

## What changes, in short

- **Who's watching? is every client's,** not the TV's alone. It states which devices are shared and which personal, and what a shared screen protects and can't.
- **Watch with others:** a person's library with their history hidden on this screen and still saved. It is in each name's menu and the account menu. A line stays in view while it is on, and the account button is marked.
- **Each name has a visible Options control (⋯)** for its menu: Watch with others; Go straight to {name}'s library (only one person signed in); Sign out {name}. Holding, right-click, the menu key and Shift+F10 are shortcuts. The menu opens on its first item and the press that opens it chooses nothing.
- **The account button opens the account menu on every client,** the TV included. While history is hidden, its first item is Switch profile and Stop watching with others is second, so no single press shows history.
- **Going straight** always asks first, Cancel focused, and says the history will show at once to anyone looking. It holds only while one person is signed in.
- **Ask who's watching each time** needs no confirmation, because it hides.
- **The question comes back:**
  - when Octave starts;
  - when Octave comes back after being put away;
  - on Switch profile;
  - on a second sign-in;
  - after 30 minutes without a press, warned 20 seconds before, never while a film plays.

  Choosing the same person again returns them to their page. A personal screen never asks again.
- **As it comes back:** a playing film pauses and reports its place; picture-in-picture and full screen end; the title and artwork leave the system's media controls and lock screen. On the web this happens as the tab is hidden, not on return. The press that dismisses "Still here?" does nothing else, Back included; a paused film counts as not playing.
- **Several tabs:** anything that hides (Watch with others, Switch profile, Ask who's watching each time, Sign out, a second sign-in) applies to every open tab; anything that shows applies only to its own tab.
- **Back and Forward** never draw a page from an earlier choice. On a shared browser the tab is always named "Octave", and a link opened there shows the question, then Home.
- **The tablet's and the web's question, "Is this your own device?",** is asked only in the page load right after a sign-in completes, before anything personal. Escape is Decide later. Any later start with no answer is shared and shows Who's watching?, so a later visitor can't make the device personal with one press; from there only the confirmed Go straight makes it personal. The answer is forgotten when its person signs out. A browser that can't keep it isn't asked.
- **Settings** gains "Who's watching?": Ask each time, or Go straight to {name}'s library. With two or more people signed in it is fixed at asking. On a shared screen, Settings' Sign out asks with Cancel focused.
- **Words:** new names in `voice.md`. The words themselves are in screens 08 and 09 and `web/account.md`.

## Round 3's findings, and where each is fixed

| Finding | Fixed by |
|---|---|
| Back and Forward replay the last person's pages | 09 B6 and B7; `web/README.md`, Addresses and Back; `web/account.md` (the address becomes `/who`, links open Home) |
| "Personal device" is one click for anyone and shows history at once | Going straight asks first, with a warning, only while one person is signed in, and never ends watching with others (09 B8, 08 B15). A second sign-in turns it off for good (B10) |
| Two ways to watch with others | One: each name's menu and the account menu. The top bar has no history button (`profile-menu.md`) |
| Press and hold on touch | `profile-menu.md`, Behaviour: focus on the first item, and a hold that slides off never swallows the next tap |
| "Go straight to my library" | Always "Go straight to {name}'s library" (`voice.md`) |
| Sign-out words for a browser | 09 B12: "To watch here again, {name} signs in with their own sign-in" on phones and the web |
| A child can sign a parent out | Said plainly in 09, "What a shared screen protects, and what it can't" |

## Still to design (plan 004), now decided

| Item | Decided in |
|---|---|
| How the web's question meets sign-in on the provider's page | `web/account.md`, Is this your own device?: only in the page load right after sign-in completes, on Octave's page, before anything personal; after a TV approval's outcome when sign-in was for approving; never on the provider's page; never again without a new sign-in |
| A second person signing in on a personal device | 09 B10: shared at once, asks at once with the reason, stays shared after either signs out |
| A family tablet | A tablet asks "Is this your own device?" right after its sign-in completes, as the web does; unanswered or unreadable means shared; once it goes straight, the account menu offers "Others use this tablet too: ask who's watching" (09, Is this your own device?) |
| Changing the answer later | Settings (08 B15) and the account menu, on every client. To shared: at once, no confirmation. To personal: asks first, with the warning |
| Go straight, the defaults and asking again, on each platform | 09, Shared and personal screens, and B7: a personal screen never asks again; a shared one asks again at the moments listed for each platform |

## Changes to what was approved

Behaviour numbers here are those of the approved screen 09 on `main`; the new screen 09 numbers its behaviours afresh.

- **Approved B1:** a shared TV asks even with one person signed in. This replaces the #407 default, as octave#401 decided. Now B1.
- **Approved B2:** the account button opens the account menu, not Who's watching? directly, so a small menu now comes first (`profile-menu.md`).
  - On the TV: Settings takes 9 presses from Home (8 on a TV that goes straight), not 6 or 8.
  - Switching to the next person takes 10, not 8.
  - Signing someone out from the question takes 6, not 5.
- **Approved B3 and the `account` state:** "Watching now" and the Settings button under the people are gone. Switch profile asks again; it doesn't return to the page.
- **Approved B12** ("whether it asks again on coming back is open") is decided by the new B7, to be confirmed on a TV.
- **Screen 08 B9:** on a shared screen, Sign out asks with Cancel focused.
- **The hint** changes from "Hold Select on a name to sign that person out." to the words in 09.

## What a shared screen can't protect

- Anyone at the screen can choose any name and see that person's history. They can also sign anyone out, or go straight to someone's library after a warning. There is no PIN and no lock. A child can sign a parent out, and the parent then needs their own sign-in to watch there again.
- Watching with others hides history only on that screen. Viewing is saved, so it shows on the person's other devices, and here once shown again.
- A browser's own History page and address suggestions list the addresses visited, a title's included. Its Back list keeps entries, named "Octave" while the screen is shared. A screen that went straight and then became shared keeps its earlier entries, named by their pages; opening one draws the question or Home.
- Pictures the system takes of the screen: a phone's app switcher, a browser's tab grid on a phone and its tab previews on hover, the TV's recent apps. Octave covers the page first where the platform allows; where it doesn't, the picture may show history.

## What jellyscale must give

- **Several sign-ins on one TV,** for Add a person: answered yes for the TV (jellyscale#329). Nothing new.
- **Nothing for watching with others, going straight or asking again:** they are done on the device.
- **Several sign-ins in one browser or on one phone: unverified.** The pinned contract reads the credential from `Authorization: Bearer` (`GET /api/v1/me`), and sign-in sets only a pending sign-in cookie. Nothing in it says whether a browser may hold more than one sign-in. Until that is known, the web and phones hold one, so their question shows one person and Add a person is the TV's. Nothing is filed: file only if the owner wants one browser or phone shared by several accounts.
- **A PIN or lock per person** would need jellyscale to:
  - keep a hashed PIN per profile;
  - check it on the server, with limited attempts and a lockout;
  - say which profiles need one;
  - let whoever runs the server reset it;
  - issue an unlock that runs out.

  JS-326 plans an optional PIN for limits by age rating, which is not a lock on history. Nothing is filed: file only if the owner asks for a lock.
- **A guest with no history** would need a guest identity on the server. Not designed; nothing filed.

## For the TV supplement (listed only; the TV session's)

- `tv/README.md` N2 points the account button at screen 09's B2; it now opens the account menu (`profile-menu.md`), as a side sheet.
- The visible Options control under a name: where it sits, how it takes focus, and the press counts with it.
- Holding Select: the release chooses nothing, and a held key never reaches the menu it opens.
- The account menu as a side sheet: its focus, and Back to the account button.
- The "Watching with others" line on the TV: where it sits, whether it takes focus, and large text.
- "Still here?" on the TV: any key keeps going and does nothing else, Back included.
- Coming back from the TV's Home or recent apps: the player pauses and reports first, and the media session loses the title and artwork.
- `status.md`:
  - row 12, "ask unless only one person is on the TV", is replaced;
  - row 36, "after a long absence", is decided by B7, to confirm on a TV.
- E8 applies on any shared TV, not only with two or more people.
- W1 widens: nothing of a person's history shows after the question comes back, even for a frame.

## For the phone and Apple apps (listed only)

- Telling a tablet from a phone: 09 says an iPad, or an Android device whose smallest width is 600 dp or more, and anything unclear is a tablet. Check foldables and Android's desktop windows.
- A tablet's "Is this your own device?": asked only on returning from the system browser after sign-in; Back is Decide later; a tablet that can't keep the answer is shared.
- A phone stays personal by default; "Others use this phone too" is in its account menu.
- When the app counts as put away: another app, or the screen locked.
- The app switcher's picture: cover the screen before the system takes it, on a shared screen.
- Picture-in-picture, the lock screen's media controls and the media session: closed and cleared as the question comes back.

## Unproven

- Whether a household with one person finds the question at every start reassuring or a chore.
- Whether viewers notice the line from the sofa, and understand that viewing is still saved.
- Whether 30 minutes, and asking every time a tab or app is put away, is too often. No comparable app documents its choice.
- Whether people find hold Select and press and hold. The visible Options control is there for those who don't; it hasn't been tried on a TV.
- Whether households answer the tablet's question, or mostly choose Decide later.
- Whether a browser or phone can hold several sign-ins.
- Whether asking again after idle time is a time limit under WCAG 2.2.1. The 20-second warning, and returning the same person to their page, meet it either way.
- Nothing has been on a TV or a real phone. The example ran in desktop Chromium and Firefox only.

## For the owner

- Approved on 2026-12-02, with tablets asking as above. No open questions.
