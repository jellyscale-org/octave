# Signing in, the account and Settings on the web

## Signing in and approving a TV

Behaviour, states, words and server needs: [screen 01](../screens/01-sign-in.md).

- **One narrow column** at every width. There is no address step and no code screen.
- **Sign-in is one button.** The sign-in page opens in the same tab, with no pop-up or frame, and returns to Octave.
- **Sign-in opens with Sign in focused,** so Enter is enough. This is the one page that focuses a control as it opens.
- **Coming back by the browser's Back** finds Sign in ready, never stuck on "Signing in…".
- **Every outcome is on a page of Octave's,** reachable again by reload without repeating anything.
- **After a sign-in ends,** by Sign out or any other way, the whole page is replaced: Back, reload and other open tabs show nothing of the person who left.
- **Approve and Decline** are the same kind of button, the same size, side by side.
- **Proving it's you** is on the sign-in page too. Leaving Approve for it keeps the TV's code, and coming back lands on that approval's outcome.

## Is this your own device?

Rules, words and answers: [screen 09](../screens/09-whos-watching.md#is-this-your-own-device), which a tablet shares. On the web:

- **When.** Only in the page load right after a sign-in completes. A sign-in started to approve a TV ends at that approval's outcome first; the question comes before anything else.
- **Escape is Decide later.** A reload, link or restored tab before an answer is shared and shows Who's watching?.
- **A browser that can't keep the answer** (storage blocked or cleared on closing) isn't asked: it is shared.
- **Focus** starts on the heading; the first Tab reaches Only I use it.
- **After answering,** the viewer lands on the page they asked for at sign-in, through Who's watching? if the browser is shared.

## Who's watching? on the web

Rules, words and states: [screen 09](../screens/09-whos-watching.md).

- **One sign-in per browser,** until jellyscale and Octave's sign-in can hold more. So the question shows one person, with no Add a person: it is there so that nothing of theirs shows before a choice, and so they can watch with others. Another person signs in after this one signs out.
- **Layout:** the wordmark, then the question and the people in one column, centred. Each person is a tile with their name, then its Options button (⋯); Tab reaches the name, then Options. In a narrow window or at 200% zoom, tiles take the whole width.
- **Focus** starts on the heading, as on any page Octave loads; the first Tab reaches the first name, so a stray Enter chooses nobody.
- **Opening a name's menu:** Options, right-click, the context-menu key, Shift+F10, or pressing and holding on touch ([profile-menu.md](../profile-menu.md)).
- **B7 on the web.** The question comes back on every load, reload, link opened, restored tab or session, a page restored from the browser's back-forward cache, the tab put away (another tab, the window minimised or hidden), Switch profile, and 30 minutes without input while no film plays. Each time the address becomes `/who`, replacing the current entry.
- **The page is cleared as the tab is hidden,** not when it returns: the film pauses and its place is reported, picture-in-picture closes, full screen ends, the media controls lose the title and artwork, and the question replaces the page before the browser can keep a picture of it or store it in its back-forward cache.
- **Several tabs:** hiding in one tab hides in every tab; showing applies only to its own tab (screen 09, B6).
- **On a shared browser the tab title is always "Octave",** whatever the page, so the tab, the window list and the Back list name nothing.
- **What links do.** A link or bookmark opened on a shared browser shows the question first, then Home: never the linked page, which may be someone else's restored tab.
- **The "Watching with others" line** sits under the header, stays in view while the page scrolls, and is a button that opens the account menu. When it appears or goes, the page doesn't move under the viewer.

## The account menu

The account button shows who is signed in and opens their account menu ([profile-menu.md](../profile-menu.md)): Watch with others or Stop watching with others, Switch profile, Settings, Go straight or Ask who's watching each time, Approve a TV and Sign out, in the order that menu gives.

## Settings

The settings, their words and behaviour: [screen 08](../screens/08-settings.md).

- **One page.** Links to its groups sit at the side and wrap above the settings in a narrow window. Controls are in place: menus and switches, with no second pane of choices. A change saves at once.
- **Keyboard:** "Single-key shortcuts", on or off ([README](README.md#keyboard)), and "Every shortcut", which shows the list.
- **Account** also offers Approve a TV, and "Who's watching?" ([screen 08](../screens/08-settings.md), B15) as a choice of two, where the first-sign-in answer can be changed. Adding a person is the TV's.

## Commonest tasks

| Task | Clicks or taps |
|---|---|
| Sign in | 1, then what the sign-in page asks |
| Approve a TV after scanning its code, already signed in | 1: Approve, then proof if asked |
| The same, not signed in | 2: Sign in and Approve, with the sign-in page after each |
| Approve a TV by typing its code, signed in | 5: account, Approve a TV, the code field, Continue, Approve, with typing, then proof if asked |
| Turn "Play the next episode by itself" off | 3: account, Settings, the switch |
| Sign out | 3: account, Sign out, confirm |
| Answer "Is this your own device?" | 1 |
| Start, on a shared browser | 1: the name |
| Watch with others, from Who's watching? | 2: Options, Watch with others |
| Watch with others, from any page | 2: account, Watch with others |
| Show the history again | 2: account, Stop watching with others |
| Go straight to {name}'s library | 3: account, Go straight to {name}'s library…, confirm |
| Ask who's watching each time, after going straight | 2: account, Ask who's watching each time |

Counts are presses in Octave; scanning and opening the scanned link aren't counted.

## Words

`action.approveTv`, `action.signOut`, `nav.settings`, `heading.keyboard`, `settings.singleKey`, `settings.singleKeyHelp`, `settings.everyShortcut`, `action.showShortcuts`, `device.question`, `device.questionHelp`, `device.onlyMe`, `device.onlyMeHelp`, `device.othersToo`, `device.othersTooHelp`, `device.decideLater`, `device.decideLaterHelp`, and screen 09's words.

New words: `device.question` "Is this your own device?"; `device.questionHelp` "If others use it, Octave asks who's watching each time it opens, so nothing of yours shows until you choose. You can change this in Settings."; `device.onlyMe` "Only I use it"; `device.onlyMeHelp` "Opens straight to {name}'s library, with {name}'s history showing at once."; `device.othersToo` "Others use it too"; `device.othersTooHelp` "Asks who's watching each time."; `device.decideLater` "Decide later"; `device.decideLaterHelp` "Treated as shared until you decide in Settings."
