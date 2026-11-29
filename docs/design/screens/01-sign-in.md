# 01 Signing in

**What it is for.** Getting a device onto the viewer's server, safely.
- **A TV signs in only by approval from a signed-in phone or computer; it never asks for a password.**
- **Phones and the web sign in on the sign-in page of the server's own sign-in service,** in the browser: on a phone, the system browser, never a view inside Octave. Octave never asks for, sees or keeps a name, password or passkey, and has no sign-up, invitation or password reset. No build, development builds included, signs in any other way. What the sign-in page asks, and how it looks, is that service's.
- **More than one person on a TV** ([Who's watching?](09-whos-watching.md)): each signs in with their own approval, on the same code screen.
- **Approval needs** jellyscale's TV approval, and Octave Web served by every install.
- **Order:** Octave Web's sign-in and its page for approving a TV ship before the Android TV app.

**The web** has its own layout and controls: [Signing in on the web](../web/account.md). This file's layout and input are the TV's and phones'. Of phones it settles only what is said here about signing in in the browser, and the words; the phone app's design settles the rest.

## Commonest tasks

| Task | Presses or taps | How |
|---|---|---|
| Type the server's address on the TV, the first time | About 77; fewer where the keyboard has a ".com" key; none where Google's phone keyboard can type it | The system keyboard, then Continue |
| Sign the TV in | None on the TV | The phone or computer approves |
| Approve a TV from a phone already signed in to Octave Web | 1 after scanning, then proof if asked | Approve |
| Get a new code on the TV | 1 | Select (focus rests on New code) |
| Sign in on a phone or the web | 1, then what the sign-in page asks | Sign in |

Counts are presses in Octave; scanning and opening the scanned link aren't counted.

## Layout

- **TV: two panes.** The question, or the server's name and address, on the left; the fields and buttons, or the code, on the right (Android TV's [actions layout](https://developer.android.com/design/ui/tv/guides/styles/layouts)). The wordmark is at the top left inside the safe area.
- **The TV's code screen:**
  - left: "Sign in to Fernhill", the address beneath, three numbered steps (scan, check the code, Approve), a line for a phone or computer without a camera, then New code (focused) and Use another server (quiet);
  - right: the code in the display serif, a QR code of it, and "The code works for a few minutes. When it runs out, a new one appears by itself."
- **Phone: one column.** The wordmark, the heading, the address line, Sign in, and under it that signing in happens on the sign-in page.
- **A sign-in that didn't work** keeps that page, with the words above Sign in (pattern: Message, in place).
- **Approving on a phone or computer:** "Approve a TV?", the server and account with the address beneath (B6), the code to match, the device and its kind, the warning that approving signs that TV in as this account (`approve.warn`), and Approve and Decline as the same kind of button, the same size, side by side, with a line under them that the viewer may be asked to prove it's them. Whether the network is the same as the phone's or different (in the notice colour) shows only if jellyscale says so.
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
| `account-off` | account-off: ask whoever runs the server, above Sign in |
| `plain-http-sign-in` | Native phone apps: the sign-in page's address is plain, on this device or the home network; the warning, Cancel primary |
| `plain-http-sign-in-refused` | Native phone apps: any other plain sign-in page is not opened; why, above Sign in |
| `signed-out` | After Sign out: "You’re signed out", and that the sign-in page may still remember the viewer |
| `long-name`, `rtl-name`, `no-name` | The server-name rule: shortened at a word, isolated, or replaced by "Sign in" |
| `approve`, `other-network` | The approval question, on the same network or a different one |
| `approve-signed-out` | A browser that isn't signed in: "Sign in to approve a TV", Sign in |
| `done` | "Living room TV is signed in", where to sign it out, Done |
| `declined-phone` | After Decline: "Living room TV wasn’t approved", that the viewer chose Decline, Done |
| `not-approved` | The proof was not accepted: unfinished, too old, or another person's. "Living room TV wasn’t approved", Try again |
| `approve-not-let-in`, `approve-account-off` | The viewer is no longer let in, or the account is off: "Nothing was approved." above the words of `not-let-in` or `account-off`, Sign in |
| `approve-provider-down` | Nothing was approved, because the sign-in service isn't answering; Try again |
| `code-ran-out` | The code ran out while the viewer was away: nothing was approved; scan or type the new one; Continue opens `type-code` |
| `type-code` | On a computer: type the code |

## Behaviours

| # | What happens | TV remote | Touch |
|---|---|---|---|
| B1 | The TV opens on the address step with focus on the field; Octave Web opens on Sign in | Focus on the field | — |
| B2 | Typing an address. The field asks for the keyboard's address layout, and Google's phone keyboard can type into it. It is a one-time step on each TV. Octave doesn't look for servers on the home network, and the TV never serves a web page of its own | Select opens the system keyboard; Back closes it | Tapping opens the keyboard; its action key reads Continue |
| B3 | Continue asks the server at that address for its name and contract. Until it answers, the line says "Connecting to {address}…" and Continue says "Connecting…" | — | — |
| B4 | No answer: the no-answer words name the typed address. Try again takes focus; Octave tries again every 15 seconds; "Change the address" returns to B1 | Try again is focused | Try again is the primary |
| B5 | **Plain `http://` addresses on a native app** are used only for this device or the home network, and only after a warning. Octave decides from the address the name resolves to, before sending anything. **This device or the home network** means loopback, private (RFC 1918, RFC 4193) or link-local; for those the warning shows, Cancel is primary and focused, and Continue anyway carries on. The warning says that what is watched can be seen and the sign-in copied; on a TV it is the TV's sign-in (`signIn.plainHttpBodyTv`). **Any other plain address** is refused under the field with `signIn.plainHttpRefused`, and the field keeps focus. **Octave Web** has no address to refuse: when the browser reports no secure context, its sign-in and approval pages show the warning above the buttons. **The sign-in page's address** follows the same rule on a native app, judged before Octave opens it: https; or plain on this device or the home network, after the warning (`signIn.plainHttpSignInTitle`, `signIn.plainHttpBody`); otherwise not opened (`signIn.plainHttpSignInRefused`) | Back is Cancel | A tap outside the sheet is Cancel |
| B6 | **The server's name** (cleaned, shortened, isolated) always shows with the address the device connected to beneath it, so a name cannot pretend to be another site | — | — |
| B7 | **The TV's code.** Once the server answers, the TV starts an approval and shows the code, its QR code and the address. Nothing here needs a press, and focus rests on New code. The server sets the code's format and lifetime | Select on New code gets one at once | — |
| B8 | **The code runs out:** a new one replaces it in place, without a press, and screen readers hear it once | — | — |
| B9 | **Approving.** Scanning the QR code opens the server's approval page in the phone's browser with the code filled in; it never approves by itself. Without a camera, the viewer opens the address, chooses Approve a TV and types the code. If the browser isn't signed in, it signs in first, on the sign-in page, and comes back to the approval. It shows the device and the code to match, the network where jellyscale says, and always `approve.warn`. The device's name and kind are only what the asking device says: untrusted text, shown as plain text, cleaned, shortened and isolated as the server's name is (B19). Decline is as prominent as Approve, and asks for nothing more | — | Approve or Decline |
| B10 | **A different network** from the phone's, where jellyscale says, is named in the notice colour, and the warning takes that colour too. The same network, or no word on it, never drops the warning | — | — |
| B11 | **Approved:** the TV says "You’re signed in", with the account, and opens Home; the phone shows `done`. **Declined:** the TV says so, with Get a new code focused; the phone shows `declined-phone`. On the phone, Done opens Home | Focus on Get a new code | Done |
| B12 | **A server that can't approve TVs** leaves the TV no way in, so it says why and what would help, with Try again focused and Use another server beside it | Try again is focused | — |
| B13 | **Typing the code on a computer:** "Code on the TV", letters only, the dash optional; Continue shows the same approval as a phone | — | — |
| B14 | **Proof before approving.** Approve from the web goes to the sign-in page for the viewer to prove who they are. The TV is approved only when the server accepts that proof: made for this approval, good for that one TV, once, and only for minutes; a session left open at the sign-in service is not enough. Back in Octave the TV is approved without a second Approve. Anything else approves nothing. The viewer's own proof, when they are no longer let in or their account is off: `approve-not-let-in` or `approve-account-off`, and Sign in then follows B17. The sign-in service not answering: `approve-provider-down`, shown only when Octave learns it before leaving or on coming back; otherwise the browser shows its own error page (B16). The code run out: `code-ran-out`. Anything else, including another person's proof whatever their access: `not-approved`. Try again, on `not-approved` and `approve-provider-down`, returns to the approval question, never straight to the sign-in page, or to `code-ran-out` if the code has run out | — | Approve, Try again |
| B15 | **Sign in** goes to the sign-in page, on a phone in the browser, and comes back signed in, on the web to the page the viewer was after. While Octave leaves or finishes, the button says "Signing in…" and nothing can be sent twice. Octave never goes to the sign-in page by itself; only a press does | — | Sign in |
| B16 | **Coming back with no answer** from the sign-in service (Back, the page closed) leaves Sign in ready, with no message. **An answer that is neither success nor a case in B17 or B18,** a reported cancel included, shows `sign-in-failed`. Where the browser shows its own error page because the sign-in page never loaded, Octave can say nothing there; Back returns to a working Sign in | — | System Back |
| B17 | **Not let in.** The viewer sees no title, list, picture or count. The words say who gives access. Sign in asks who they are again, so another person can use the device and the same refused person isn't just sent round. A sign-in service that shows its own refusal and never comes back leaves Octave nothing to show | — | Sign in |
| B18 | **Account off** (account-off): the words name whoever runs the server, above Sign in, which then asks who they are, as in B17. **The sign-in service not answering** is never shown as being signed out, shut out or turned off, and signs nobody out. A TV waiting for approval keeps its code | — | Sign in |
| B19 | The server-name rule ([voice.md](../voice.md)): at most 32 characters cut at a word with an ellipsis; a right-to-left name in an isolate; a missing name, or the default `jellyscale`, gives "Sign in" with the address beneath | — | — |
| B20 | "Use another server" returns to the address step and forgets nothing until a new sign-in succeeds. On a TV with more than one person, it first says that this will then sign everyone out (`account.otherServerTvBody`) | A quiet button | A button |
| B21 | Back on the first step leaves the app; on later steps it goes back a step | Back | System Back |
| B22 | **After any sign-in ends** (Sign out, signed out elsewhere, a time or idle limit, the account off or removed, the person no longer let in), the next sign-in in that browser or on that phone doesn't go through as that person unless they prove who they are, so a sign-in service's open session never undoes it. Back shows nothing of theirs. Octave signs itself out; it doesn't promise that the sign-in service, or anything else using it, is signed out | — | — |

## Words

| Group | Keys |
|---|---|
| The address step | `signIn.whereIsServer`, `signIn.addressLabel`, `signIn.addressHint`, `signIn.plainHttpTitle`, `signIn.plainHttpBody`, `signIn.plainHttpBodyTv`, `signIn.plainHttpContinue`, `signIn.plainHttpRefused`, `signIn.plainHttpSignInTitle`, `signIn.plainHttpSignInRefused`, `signIn.notOctaveServer`, `signIn.notOctaveServerHint`, `signIn.addressInvalid`, `state.connecting`, `action.continue`, `action.cancel` |
| The TV's code | `signIn.headingNamed`, `signIn.headingUnnamed`, `signIn.stepScan`, `signIn.stepCheck`, `signIn.stepApprove`, `signIn.noCamera`, `signIn.codeLifetime`, `signIn.readStepsHintTv`, `action.newCode`, `action.changeServer` |
| Outcomes | `signIn.approvedTitle`, `signIn.approvedBody`, `signIn.declinedTitle`, `signIn.declinedBody`, `signIn.cantApproveTitle`, `signIn.cantApproveTitleUnnamed`, `signIn.cantApproveBody`, `action.getNewCode`, `action.tryAgain` |
| Approving | `approve.title`, `approve.device`, `approve.network`, `approve.code`, `approve.sameNetwork`, `approve.otherNetwork`, `approve.check`, `approve.warn`, `approve.signInFirst`, `approve.comeBack`, `approve.proofNext`, `approve.notDoneTitle`, `approve.notDoneBody`, `approve.providerDownBody`, `approve.codeRanOutTitle`, `approve.codeRanOutBody`, `approve.declinedBody`, `approve.nothingApproved`, `approve.doneTitle`, `approve.doneBody`, `approve.typeCodeTitle`, `approve.typeCodeBody`, `approve.typeCodeLabel`, `approve.typeCodeHint`, `action.approveTv`, `action.approve`, `action.decline`, `action.done` |
| Phone and web sign-in | `signIn.onSignInPage`, `signIn.failedTitle`, `signIn.failedBody`, `signIn.notLetInTitle`, `signIn.notLetInBody`, `signIn.providerDownTitle`, `signIn.providerDownBody`, `signIn.signedOutTitle`, `signIn.signedOutBody`, `state.signingIn`, `action.signIn` |
| Reasons | `no-answer`, `account-off`, `invalid-body` and `server-failure` ([reasons.en.json](../../../shared/words/reasons.en.json)): working names until jellyscale's new contract publishes its own. How the contract tells a failed sign-in, not being let in and the sign-in service not answering apart is its to say; until it does, their words have no reason code, and a failure Octave can't tell apart is `sign-in-failed` |

## What jellyscale must give

- Reaching a server and reading its name and published contract.
- Sign-in through the operator's sign-in service, for phone apps and Octave Web, with only the app or page that started it receiving the sign-in. Octave Web's sign-in is a cookie its page's scripts cannot read.
- A way to tell apart a sign-in that failed, a person who isn't let in, an account turned off and a sign-in service that isn't answering, both when signing in and when proving for an approval, and for an approval whether the proof was the viewer's own. Whether the service is answering, before the browser leaves Octave. A sign-in service may show its own refusal and never come back.
- After any sign-in ends, or after a refusal, a next sign-in that doesn't silently reuse whoever the sign-in service still has signed in (B17, B22).
- TV approval: the TV shows a short code that lives a stated time; a person signed in elsewhere sees the code with the device and app asking, and approves it; guessing codes is bounded.
- A fresh proof for approving from a web sign-in, checked by the server (B14): a session left open at the sign-in service is not enough, and the proof is good for that one approval, once, and only for minutes. Whether a sign-in service can be made to give one, and when it asks the viewer, is unproven; until it is proven, Octave's words say only that the viewer may be asked.
- Devices and TVs already signed in keep working while the sign-in service is down. Until the server does that, Octave's words don't say it.
- Octave Web in every install, with nothing copied in.
- The list of a person's own devices (a later stage).
- Plain HTTP: for native apps, the sign-in page's address before the app opens it, so the app can apply B5. Whether signing in through a sign-in service works at all over plain HTTP is unproven.
- Whether an approval is on the same network as the phone; without it, the approval says nothing about the network.
- The code kept out of server logs: it is not a credential, but it is handled with care.

## Accessibility

- Every field has a visible label. An error is tied to its field and read when it appears. A sign-in's outcome is read when its page appears.
- Paste works in every field.
- The sign-in page's accessibility is the sign-in service's. Octave's own steps ask nobody to remember or retype anything but a TV's code.
- The code is read letter by letter; the QR code's name says what it opens and repeats the code.
- A countdown or a new code is announced when it starts and when it ends, never every second.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): the address step and the outcomes are one column, what can be pressed under the question. On the code screen the code, its QR code and New code stay on the right; the steps and the lines after them are a block on the left that Left from the buttons reaches and Up and Down scroll. A line under the buttons says so (`signIn.readStepsHintTv`).
