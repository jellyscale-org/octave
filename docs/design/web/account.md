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

## The account menu

The account button says who is signed in and offers Settings, Approve a TV and Sign out.

## Settings

The settings, their words and behaviour: [screen 08](../screens/08-settings.md).

- **One page.** Links to its groups sit at the side and wrap above the settings in a narrow window. Controls are in place: menus and switches, with no second pane of choices. A change saves at once.
- **Keyboard:** "Single-key shortcuts", on or off ([README](README.md#keyboard)), and "Every shortcut", which shows the list.
- **Account** also offers Approve a TV. Adding a person is the TV's.

## Commonest tasks

| Task | Clicks or taps |
|---|---|
| Sign in | 1, then what the sign-in page asks |
| Approve a TV after scanning its code, already signed in | 1: Approve, then proof if asked |
| The same, not signed in | 2: Sign in and Approve, with the sign-in page after each |
| Approve a TV by typing its code, signed in | 5: account, Approve a TV, the code field, Continue, Approve, with typing, then proof if asked |
| Turn "Play the next episode by itself" off | 3: account, Settings, the switch |
| Sign out | 3: account, Sign out, confirm |

Counts are presses in Octave; scanning and opening the scanned link aren't counted.

## Words

`action.approveTv`, `action.signOut`, `nav.settings`, `heading.keyboard`, `settings.singleKey`, `settings.singleKeyHelp`, `settings.everyShortcut`, `action.showShortcuts`.
