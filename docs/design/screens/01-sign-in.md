# 01 Signing in

**What it is for.** Getting a device onto the viewer's server, safely.
- **A TV signs in only by approval from a signed-in phone or computer; it never asks for a password.**
- **More than one person on a TV** ([Who's watching?](09-whos-watching.md)): each signs in with their own approval, on the same code screen.
- **Phones and the web sign in with a name and password,** or through the household's own sign-in where there is one. The TV's screens don't change between the two.
- **Approval needs** jellyscale's TV approval, and Octave Web served by every install.
- **Order:** Octave Web's sign-in and its page for approving a TV ship before the Android TV app.

## Commonest tasks

| Task | Presses or taps | How |
|---|---|---|
| Type the server's address on the TV, the first time | About 77; fewer where the keyboard has a ".com" key; none where Google's phone keyboard can type it | The system keyboard, then Continue |
| Sign the TV in | None on the TV | The phone or computer approves |
| Approve a TV from a phone | 3 taps and a password the password manager can fill | Scan the code, Approve, confirm with the password |
| Get a new code on the TV | 1 | Select (focus rests on New code) |
| Sign in on a phone or the web | 1 tap after the name and password | Sign in |

## Layout

- **TV and desktop: two panes.** The question, or the server's name and address, on the left; the fields and buttons, or the code, on the right (Android TV's [actions layout](https://developer.android.com/design/ui/tv/guides/styles/layouts)). The wordmark is at the top left inside the safe area.
- **The TV's code screen:**
  - left: "Sign in to Fernhill", the address beneath, three numbered steps (scan, check the code, Approve), a line for a phone or computer without a camera, then New code (focused) and Use another server (quiet);
  - right: the code in the display serif, a QR code of it, and "The code works for a few minutes. When it runs out, a new one appears by itself."
- **Phone: one column.** The wordmark, the heading, the address line and the fields. The system keyboard covers the lower half while a field is active, so the primary button sits directly under the last field.
- **Approving on a phone or computer:** "Approve a TV?", the server and account, the device and its kind, the code to match, and Approve and Decline as the same kind of button, the same size, side by side. Whether the network is the same as the phone's or different (in the notice colour) shows only if jellyscale says so.
- **Octave Web has no address step.** The server serves it, so it opens on Sign in with the server's name.

## States

| State | Shows |
|---|---|
| `address` | First view on the TV: "Where is your server?" with the address field focused |
| `connecting` | "Connecting to media.example.com…"; the name is not known yet |
| `cant-reach` | The no-answer words naming the address; Try again focused |
| `plain-http` | The plain address warning, for this device or the home network (native apps) |
| `plain-page` | Octave Web on a page that isn't secure: the warning above the form |
| `plain-http-refused` | A plain address anywhere else, refused under the field |
| `code` | The TV's code, QR code and address; focus on New code |
| `cant-approve` | A server that can't approve TVs: why, Try again focused, Use another server |
| `approved` | "You’re signed in", then Home |
| `declined` | "This TV wasn’t approved", Get a new code focused |
| The code runs out | A new code replaces it in place; focus stays (pattern: Code) |
| `sign-in` | Phone and web: "Sign in to Fernhill", the address beneath, the name filled in, focus on the password |
| `signing-in` | "Signing in…"; the button cannot be pressed |
| `refused` | credentials-not-accepted under the password |
| `too-many-tries` | too-many-tries, with when Sign in returns |
| `account-off` | account-off: ask whoever runs the server |
| `long-name`, `rtl-name`, `no-name` | The server-name rule: shortened at a word, isolated, or replaced by "Sign in" |
| `approve`, `other-network` | The phone's question, on the same network or a different one |
| `confirm`, `done` | The fresh sign-in, and "Living room TV is signed in" |
| `signed-out`, `provider` | A phone that isn't signed in: a password, or the household's sign-in |
| `type-code` | On a computer: type the code |

## Behaviours

| # | What happens | TV remote | Touch | Keyboard | Pointer |
|---|---|---|---|---|---|
| B1 | The TV opens on the address step with focus on the field; Octave Web opens on Sign in | Focus on the field | — | The field has focus | — |
| B2 | Typing an address. The field asks for the keyboard's address layout, and Google's phone keyboard can type into it. It is a one-time step on each TV. Octave doesn't look for servers on the home network, and the TV never serves a web page of its own | Select opens the system keyboard; Back closes it | Tapping opens the keyboard; its action key reads Continue | Typing; Enter is Continue | Clicking places the caret |
| B3 | Continue asks the server at that address for its name and contract. Until it answers, the line says "Connecting to {address}…" and Continue says "Connecting…" | — | — | — | — |
| B4 | No answer: the no-answer words name the typed address. Try again takes focus; Octave tries again every 15 seconds; "Change the address" returns to B1 | Try again is focused | Try again is the primary | Focus on Try again | — |
| B5 | **Plain `http://` addresses on a native app** are used only for this device or the home network, and only after a warning. Octave decides from the address the name resolves to, before sending anything. **This device or the home network** means loopback, private (RFC 1918, RFC 4193) or link-local; for those the warning shows, Cancel is primary and focused, and Continue anyway carries on. The TV's warning speaks of its sign-in, never of a password (`signIn.plainHttpBodyTv`). **Any other plain address** is refused under the field with `signIn.plainHttpRefused`, and the field keeps focus. **Octave Web** has no address to refuse: when the browser reports no secure context, its sign-in and approval pages show the warning above the form | Back is Cancel | A tap outside the sheet is Cancel | Escape is Cancel | Clicking the scrim is Cancel |
| B6 | **The server's name** (cleaned, shortened, isolated) always shows with the address the device connected to beneath it, so a name cannot pretend to be another site | — | — | — | — |
| B7 | **The TV's code.** Once the server answers, the TV starts an approval and shows the code, its QR code and the address. Nothing here needs a press, and focus rests on New code. The server sets the code's format and lifetime | Select on New code gets one at once | — | — | — |
| B8 | **The code runs out:** a new one replaces it in place, without a press, and screen readers hear it once | — | — | — | — |
| B9 | **Approving.** Scanning the QR code opens the server's approval page in the phone's browser with the code filled in; it never approves by itself. Without a camera, the viewer opens the address, chooses Approve a TV and types the code. If the browser isn't signed in, it signs in first: by password, or through the household's provider. It shows the device and the code to match, and the network where jellyscale says; Decline is as prominent as Approve. Approving needs a fresh sign-in, checked by the server, good for that one action, once and only for minutes | — | Approve or Decline | Tab to Approve or Decline | Click |
| B10 | **A different network** from the phone's, where jellyscale says, is named in the notice colour, with "If someone asked you to approve a TV, choose Decline" | — | — | — | — |
| B11 | **Approved:** the TV says "You’re signed in", with the account, and opens Home. **Declined:** the TV says so, with Get a new code focused | Focus on Get a new code | — | — | — |
| B12 | **A server that can't approve TVs** leaves the TV no way in, so it says why and what would help, with Try again focused and Use another server beside it | Try again is focused | — | — | — |
| B13 | **Typing the code on a computer:** "Code on the TV", letters only, the dash optional; Continue shows the same approval as a phone | — | — | Typing; Enter | — |
| B14 | **Phones and the web sign in with a password.** Focus moves to Password when Name is filled; Name's keyboard action is Next, Password's is Go | — | The keyboard's action keys | Tab and Shift+Tab; Enter submits | — |
| B15 | While signing in, the button says "Signing in…" and nothing can be sent twice | — | — | — | — |
| B16 | credentials-not-accepted: the name stays, the password is cleared and focused, and the words appear under it. They never say which of the two was wrong | — | The password is cleared; the keyboard stays | Focus on Password | — |
| B17 | too-many-tries: the words say how long, Sign in is disabled and says when it returns, and nothing is sent until then | — | Sign in is disabled | Tab skips Sign in | — |
| B18 | account-off: the words name whoever runs the server; OK takes focus and closes them | — | — | Focus on OK | — |
| B19 | The server-name rule ([voice.md](../voice.md)): at most 32 characters cut at a word with an ellipsis; a right-to-left name in an isolate; a missing name, or the default `jellyscale`, gives "Sign in" with the address beneath | — | — | — | — |
| B20 | "Use another server" returns to the address step and forgets nothing until a new sign-in succeeds. On a TV with more than one person, it first says that this will then sign everyone out (`account.otherServerTvBody`) | A quiet button | A button | A button | A link-styled button |
| B21 | Back on the first step leaves the app; on later steps it goes back a step | Back | System Back | Escape does nothing on the page | — |

## Words

| Group | Keys |
|---|---|
| The address step | `signIn.whereIsServer`, `signIn.addressLabel`, `signIn.addressHint`, `signIn.plainHttpTitle`, `signIn.plainHttpBody`, `signIn.plainHttpBodyTv`, `signIn.plainHttpContinue`, `signIn.plainHttpRefused`, `signIn.notOctaveServer`, `signIn.notOctaveServerHint`, `signIn.addressInvalid`, `state.connecting`, `action.continue`, `action.cancel` |
| The TV's code | `signIn.headingNamed`, `signIn.headingUnnamed`, `signIn.stepScan`, `signIn.stepCheck`, `signIn.stepApprove`, `signIn.noCamera`, `signIn.codeLifetime`, `signIn.readStepsHintTv`, `action.newCode`, `action.changeServer` |
| Outcomes | `signIn.approvedTitle`, `signIn.approvedBody`, `signIn.declinedTitle`, `signIn.declinedBody`, `signIn.cantApproveTitle`, `signIn.cantApproveTitleUnnamed`, `signIn.cantApproveBody`, `action.getNewCode`, `action.tryAgain` |
| Approving | `approve.title`, `approve.device`, `approve.network`, `approve.code`, `approve.sameNetwork`, `approve.otherNetwork`, `approve.check`, `approve.warnSame`, `approve.warnOther`, `approve.signInFirst`, `approve.comeBack`, `approve.passwordManager`, `approve.confirmTitle`, `approve.confirmBody`, `approve.doneTitle`, `approve.doneBody`, `approve.typeCodeTitle`, `approve.typeCodeBody`, `approve.typeCodeLabel`, `approve.typeCodeHint`, `action.approveTv`, `action.approve`, `action.decline`, `action.done`, `action.continueWithProvider` |
| Password sign-in | `signIn.nameLabel`, `signIn.passwordLabel`, `state.signingIn`, `action.signIn`, `action.showPassword` |
| Reasons | `no-answer`, `credentials-not-accepted`, `too-many-tries`, `account-off`, `invalid-body` and `server-failure` ([reasons.en.json](../../../shared/words/reasons.en.json)): working names until jellyscale's new contract publishes its own |

## What jellyscale must give

- Reaching a server and reading its name and published contract.
- Password sign-in for apps: a failed sign-in says nothing about which accounts exist, and guessing is bounded without locking the real person out. Octave Web's sign-in is a cookie its page's scripts cannot read.
- TV approval: the TV shows a short code that lives a stated time; a person signed in elsewhere sees the code with the device and app asking, and approves it; guessing codes is bounded; approving from a web sign-in needs a fresh sign-in.
- Octave Web in every install, with nothing copied in.
- The household's own sign-in, with the list of a person's own devices.
- Whether an approval is on the same network as the phone; without it, the approval says nothing about the network.
- The code kept out of server logs: it is not a credential, but it is handled with care.

## Accessibility

- Every field has a visible label. An error is tied to its field and read when it appears.
- "Show" reveals the password; it is a toggle with its state read.
- Paste and password managers work in every field (WCAG 2.2 3.3.8).
- The code is read letter by letter; the QR code's name says what it opens and repeats the code.
- A countdown or a new code is announced when it starts and when it ends, never every second.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): the address step and the outcomes are one column, what can be pressed under the question. On the code screen the code, its QR code and New code stay on the right; the steps and the lines after them are a block on the left that Left from the buttons reaches and Up and Down scroll. A line under the buttons says so (`signIn.readStepsHintTv`).
