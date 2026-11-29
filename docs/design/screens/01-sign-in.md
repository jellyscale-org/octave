# 01 Signing in

**What it is for.** Getting a device onto the viewer's server, safely.
- **A TV signs in only by approval from a signed-in phone or computer; it never asks for a password.**
- **Phones and the web sign in on the sign-in page of the server's own sign-in service,** in the browser. Octave never asks for, sees or keeps a name, password or passkey, and has no sign-up, invitation or password reset. No build, development builds included, signs in any other way. What the sign-in page asks, and how it looks, is that service's.
- **More than one person on a TV** ([Who's watching?](09-whos-watching.md)): each signs in with their own approval, on the same code screen.
- **Approval needs** jellyscale's TV approval, and Octave Web served by every install.
- **Order:** Octave Web's sign-in and its page for approving a TV ship before the Android TV app.

**The web** has its own layout and controls: [Signing in on the web](../web/account.md). This file's layout and input are the TV's and phones'. Of phones it settles only what is said here about signing in in the browser, and the words; the phone app's design settles the rest.

## Commonest tasks

| Task | Presses or taps | How |
|---|---|---|
| Type the server's address on the TV, the first time | About 77; fewer where the keyboard has a ".com" key; none where Google's phone keyboard can type it | The system keyboard, then Continue |
| Sign the TV in | None on the TV | The phone or computer approves |
| Approve a TV from a phone already signed in to Octave Web | 2 taps, then what the sign-in page asks to prove it's you | Scan the code, Approve, prove it |
| Get a new code on the TV | 1 | Select (focus rests on New code) |
| Sign in on a phone or the web | 1, then what the sign-in page asks | Sign in |

## Layout

- **TV: two panes.** The question, or the server's name and address, on the left; the fields and buttons, or the code, on the right (Android TV's [actions layout](https://developer.android.com/design/ui/tv/guides/styles/layouts)). The wordmark is at the top left inside the safe area.
- **The TV's code screen:**
  - left: "Sign in to Fernhill", the address beneath, three numbered steps (scan, check the code, Approve), a line for a phone or computer without a camera, then New code (focused) and Use another server (quiet);
  - right: the code in the display serif, a QR code of it, and "The code works for a few minutes. When it runs out, a new one appears by itself."
- **Phone: one column.** The wordmark, the heading, the address line, Sign in, and under it that signing in happens on the sign-in page.
- **A sign-in that didn't work** keeps that page, with the words above Sign in (pattern: Message, in place).
- **Approving on a phone or computer:** "Approve a TV?", the server and account, the device and its kind, the code to match, that approving asks the viewer to prove it's them again, and Approve and Decline as the same kind of button, the same size, side by side. Whether the network is the same as the phone's or different (in the notice colour) shows only if jellyscale says so.
- **Octave Web has no address step.** The server serves it, so it opens on Sign in with the server's name.

## States

| State | Shows |
|---|---|
| `address` | First view on the TV: "Where is your server?" with the address field focused |
| `connecting` | "Connecting to media.example.com…"; the name is not known yet |
| `cant-reach` | The no-answer words naming the address; Try again focused |
| `plain-http` | The plain address warning, for this device or the home network (native apps) |
| `plain-page` | Octave Web on a page that isn't secure: the warning above the buttons |
| `plain-http-refused` | A plain address anywhere else, refused under the field |
| `code` | The TV's code, QR code and address; focus on New code |
| `cant-approve` | A server that can't approve TVs: why, Try again focused, Use another server |
| `approved` | "You’re signed in", then Home |
| `declined` | "This TV wasn’t approved", Get a new code focused |
| The code runs out | A new code replaces it in place; focus stays (pattern: Code) |
| `sign-in` | Phone and web: "Sign in to Fernhill", the address beneath, Sign in |
| `signing-in` | "Signing in…" while Octave leaves for the sign-in page and while it finishes coming back; the button cannot be pressed |
| `sign-in-failed` | "Sign-in didn’t finish", above Sign in |
| `not-let-in` | The sign-in service knows the person but they aren't let in: "You don’t have access to Fernhill", who to ask, Sign in |
| `provider-down` | "The sign-in service for Fernhill isn’t answering", Sign in |
| `account-off` | account-off: ask whoever runs the server |
| `signed-out` | After Sign out: "You’re signed out", and that signing in again asks who you are |
| `long-name`, `rtl-name`, `no-name` | The server-name rule: shortened at a word, isolated, or replaced by "Sign in" |
| `approve`, `other-network` | The approval question, on the same network or a different one |
| `approve-signed-out` | A browser that isn't signed in: "Sign in to approve a TV", Sign in |
| `done` | "Living room TV is signed in" |
| `not-approved` | The proof was not finished, or came from another person: "Living room TV wasn’t approved", Try again |
| `approve-provider-down` | Nothing was approved, because the sign-in service isn't answering; Try again |
| `code-ran-out` | The code ran out while the viewer was away: nothing was approved; Continue opens `type-code` |
| `type-code` | On a computer: type the code |

## Behaviours

| # | What happens | TV remote | Touch |
|---|---|---|---|
| B1 | The TV opens on the address step with focus on the field; Octave Web opens on Sign in | Focus on the field | — |
| B2 | Typing an address. The field asks for the keyboard's address layout, and Google's phone keyboard can type into it. It is a one-time step on each TV. Octave doesn't look for servers on the home network, and the TV never serves a web page of its own | Select opens the system keyboard; Back closes it | Tapping opens the keyboard; its action key reads Continue |
| B3 | Continue asks the server at that address for its name and contract. Until it answers, the line says "Connecting to {address}…" and Continue says "Connecting…" | — | — |
| B4 | No answer: the no-answer words name the typed address. Try again takes focus; Octave tries again every 15 seconds; "Change the address" returns to B1 | Try again is focused | Try again is the primary |
| B5 | **Plain `http://` addresses on a native app** are used only for this device or the home network, and only after a warning. Octave decides from the address the name resolves to, before sending anything. **This device or the home network** means loopback, private (RFC 1918, RFC 4193) or link-local; for those the warning shows, Cancel is primary and focused, and Continue anyway carries on. The warning says that what is watched can be seen and the sign-in copied; on a TV it is the TV's sign-in (`signIn.plainHttpBodyTv`). **Any other plain address** is refused under the field with `signIn.plainHttpRefused`, and the field keeps focus. **Octave Web** has no address to refuse: when the browser reports no secure context, its sign-in and approval pages show the warning above the buttons | Back is Cancel | A tap outside the sheet is Cancel |
| B6 | **The server's name** (cleaned, shortened, isolated) always shows with the address the device connected to beneath it, so a name cannot pretend to be another site | — | — |
| B7 | **The TV's code.** Once the server answers, the TV starts an approval and shows the code, its QR code and the address. Nothing here needs a press, and focus rests on New code. The server sets the code's format and lifetime | Select on New code gets one at once | — |
| B8 | **The code runs out:** a new one replaces it in place, without a press, and screen readers hear it once | — | — |
| B9 | **Approving.** Scanning the QR code opens the server's approval page in the phone's browser with the code filled in; it never approves by itself. Without a camera, the viewer opens the address, chooses Approve a TV and types the code. If the browser isn't signed in, it signs in first, on the sign-in page, and comes back to the approval. It shows the device and the code to match, and the network where jellyscale says; Decline is as prominent as Approve, and asks for nothing more | — | Approve or Decline |
| B10 | **A different network** from the phone's, where jellyscale says, is named in the notice colour, with "If someone asked you to approve a TV, choose Decline" | — | — |
| B11 | **Approved:** the TV says "You’re signed in", with the account, and opens Home. **Declined:** the TV says so, with Get a new code focused | Focus on Get a new code | — |
| B12 | **A server that can't approve TVs** leaves the TV no way in, so it says why and what would help, with Try again focused and Use another server beside it | Try again is focused | — |
| B13 | **Typing the code on a computer:** "Code on the TV", letters only, the dash optional; Continue shows the same approval as a phone | — | — |
| B14 | **Proof before approving.** Approve from the web always sends the viewer to the sign-in page to prove who they are again; having just signed in, or still being signed in there, is not enough. The server checks the proof. It is good for approving that one TV, once, and only for minutes. Back in Octave the TV is approved without a second Approve. Anything else approves nothing: `not-approved`, with Try again returning to the question, never straight to the sign-in page | — | Approve |
| B15 | **Sign in** goes to the sign-in page, on a phone in the browser, and comes back signed in, on the web to the page the viewer was after. While Octave leaves or finishes, the button says "Signing in…" and nothing can be sent twice. Octave never goes to the sign-in page by itself; only a press does | — | Sign in |
| B16 | **Coming back without finishing** (cancelled, Back, closed, or a failure Octave can't name) leaves Sign in ready. When the sign-in service answers with a failure, `sign-in-failed` shows. Where the browser shows its own error page because the sign-in page never loaded, Octave can say nothing there; Back returns to a working Sign in | — | System Back |
| B17 | **Not let in.** The viewer sees no title, list, picture or count. The words say who gives access. Sign in asks who they are again, so another person can use the device and the same refused person isn't just sent round | — | Sign in |
| B18 | **Account off** (account-off): the words name whoever runs the server; OK takes focus and closes them, and Sign in then asks who they are, as in B17. **The sign-in service not answering** is never shown as being signed out, shut out or turned off, and signs nobody out. A TV waiting for approval keeps its code | — | — |
| B19 | The server-name rule ([voice.md](../voice.md)): at most 32 characters cut at a word with an ellipsis; a right-to-left name in an isolate; a missing name, or the default `jellyscale`, gives "Sign in" with the address beneath | — | — |
| B20 | "Use another server" returns to the address step and forgets nothing until a new sign-in succeeds. On a TV with more than one person, it first says that this will then sign everyone out (`account.otherServerTvBody`) | A quiet button | A button |
| B21 | Back on the first step leaves the app; on later steps it goes back a step | Back | System Back |
| B22 | **After signing out**, the next sign-in in that browser or on that phone doesn't go through as the person who left unless they prove who they are. Back shows nothing of theirs. Octave signs itself out; it doesn't promise that the sign-in service, or anything else using it, is signed out | — | — |

## Words

| Group | Keys |
|---|---|
| The address step | `signIn.whereIsServer`, `signIn.addressLabel`, `signIn.addressHint`, `signIn.plainHttpTitle`, `signIn.plainHttpBody`, `signIn.plainHttpBodyTv`, `signIn.plainHttpContinue`, `signIn.plainHttpRefused`, `signIn.notOctaveServer`, `signIn.notOctaveServerHint`, `signIn.addressInvalid`, `state.connecting`, `action.continue`, `action.cancel` |
| The TV's code | `signIn.headingNamed`, `signIn.headingUnnamed`, `signIn.stepScan`, `signIn.stepCheck`, `signIn.stepApprove`, `signIn.noCamera`, `signIn.codeLifetime`, `signIn.readStepsHintTv`, `action.newCode`, `action.changeServer` |
| Outcomes | `signIn.approvedTitle`, `signIn.approvedBody`, `signIn.declinedTitle`, `signIn.declinedBody`, `signIn.cantApproveTitle`, `signIn.cantApproveTitleUnnamed`, `signIn.cantApproveBody`, `action.getNewCode`, `action.tryAgain` |
| Approving | `approve.title`, `approve.device`, `approve.network`, `approve.code`, `approve.sameNetwork`, `approve.otherNetwork`, `approve.check`, `approve.warnSame`, `approve.warnOther`, `approve.signInFirst`, `approve.comeBack`, `approve.proofNext`, `approve.notDoneTitle`, `approve.notDoneBody`, `approve.providerDownBody`, `approve.codeRanOutTitle`, `approve.codeRanOutBody`, `approve.doneTitle`, `approve.doneBody`, `approve.typeCodeTitle`, `approve.typeCodeBody`, `approve.typeCodeLabel`, `approve.typeCodeHint`, `action.approveTv`, `action.approve`, `action.decline`, `action.done` |
| Phone and web sign-in | `signIn.onSignInPage`, `signIn.failedTitle`, `signIn.failedBody`, `signIn.notLetInTitle`, `signIn.notLetInBody`, `signIn.providerDownTitle`, `signIn.providerDownBody`, `signIn.signedOutTitle`, `signIn.signedOutBody`, `state.signingIn`, `action.signIn` |
| Reasons | `no-answer`, `account-off`, `invalid-body` and `server-failure` ([reasons.en.json](../../../shared/words/reasons.en.json)): working names until jellyscale's new contract publishes its own. How the contract tells a failed sign-in, not being let in and the sign-in service not answering apart is its to say; until it does, their words have no reason code, and a failure Octave can't tell apart is `sign-in-failed` |

## What jellyscale must give

- Reaching a server and reading its name and published contract.
- Sign-in through the operator's sign-in service, for phone apps and Octave Web, with only the app or page that started it receiving the sign-in. Octave Web's sign-in is a cookie its page's scripts cannot read.
- A way to tell apart a sign-in that failed, a person who isn't let in, an account turned off and a sign-in service that isn't answering.
- After signing out, or after a refusal, a next sign-in that doesn't silently reuse whoever the sign-in service still has signed in (B17, B22).
- TV approval: the TV shows a short code that lives a stated time; a person signed in elsewhere sees the code with the device and app asking, and approves it; guessing codes is bounded; approving from a web sign-in needs a fresh proof at the sign-in service (B14). Whether every sign-in service can be made to ask again is unproven.
- Octave Web in every install, with nothing copied in.
- The list of a person's own devices (a later stage).
- Plain HTTP: whether signing in through a sign-in service works at all over it is unproven.
- Whether an approval is on the same network as the phone; without it, the approval says nothing about the network.
- The code kept out of server logs: it is not a credential, but it is handled with care.

## Accessibility

- Every field has a visible label. An error is tied to its field and read when it appears. A sign-in's outcome is read when its page appears.
- Paste works in every field.
- The sign-in page's accessibility is the sign-in service's. Octave's own steps ask nobody to remember or retype anything but a TV's code.
- The code is read letter by letter; the QR code's name says what it opens and repeats the code.
- A countdown or a new code is announced when it starts and when it ends, never every second.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): the address step and the outcomes are one column, what can be pressed under the question. On the code screen the code, its QR code and New code stay on the right; the steps and the lines after them are a block on the left that Left from the buttons reaches and Up and Down scroll. A line under the buttons says so (`signIn.readStepsHintTv`).
