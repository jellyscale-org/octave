# 08 Settings

**What it is for.** The few choices a viewer makes once: the languages every title starts with, how playback behaves, Home's rows, and their account. Defaults are the design: most people never change a setting.

## Commonest tasks

On the TV, from Settings' opening focus on the first group. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Turn "Play the next episode by itself" off | 3 | Down, Right, Select |
| Change the subtitle language to French | 6 | Right, Down twice, Select, Down, Select |
| Open the device's caption settings | 6 | Right, Down four times, Select |
| Sign out | 5, with the confirmation | Down twice, Right, Select, Select |

Reaching Settings from Home takes 6: Up, Right four times to the account button (past Films, Shows and Search), Select. On a TV with two or more people the account button opens Who's watching? first, so it takes 8 ([screen 09](09-whos-watching.md)).

Once jellyscale keeps a viewer's rows, the Home group joins (screen 05, B16): switching Picked for today off takes 6 (Down twice, Right to Home's rows, Select, then Down, Select in the editor, which opens on Recently added), and Sign out takes 6. Once Your devices joins the Account group (B10), Sign out takes one more.

## Layout

- **TV: two panes.** The groups on the left; the focused group's settings, with their values, on the right as soon as the group has focus, before anything is chosen. What the focused setting does is written under the list.
- **The groups, in order:**
  - **Subtitles and audio:** Audio ("The film’s own language"), Subtitles ("When the audio isn’t in my language"), Subtitle language, "Show only my languages in menus", and "How subtitles look", which opens the device's own caption settings.
  - **Playback:** "Play the next episode by itself" (on), "Skip back and forward by" (10 seconds), "Play trailers by themselves" (off; shown only once jellyscale serves trailers).
  - **Home:** "Home’s rows" with how many are on Home ("5 of 10"), which opens the editor of screen 05 as its own page. The group appears once jellyscale keeps a viewer's rows (screen 05, B16).
  - **Account:** "Signed in to Fernhill as Owl" with the address, Add a person (TV only), Ask who's watching (TV, with two or more people; on), Your devices (once jellyscale lists them), Sign out, Use another server.
  - **About Octave:** Version, Licences, Credits, Copy details for support. Credits shows The Movie Database's logo and its notice, "This product uses the TMDB API but is not endorsed or certified by TMDB.", whenever the server says its data is in use, as TMDB's terms require ([API FAQ](https://developer.themoviedb.org/docs/faq)). The logo is TMDB's own file, never redrawn.
- **A setting with choices** opens them in the right pane; the group's settings move to the left with the chosen one marked, so the viewer sees where they are.
- **Phone:** two levels, the platform's grouped list: the groups, then a group's page.
- **Web:** both panes side by side, the groups as a list on the left.

## States

| State | Shows |
|---|---|
| `group` | A group has focus; its settings show at once |
| `setting` | Focus in the group; what the setting does, under the list |
| `choices` | A setting's choices in the right pane |
| `groups`, `playback` | The groups, then a group's page, on a phone |
| `panes` | Both panes on the web |
| The Home group | Home's rows |
| Sign out | "Sign out of Fernhill?" with Sign out focused and Cancel; on a TV, that signing in again needs a phone or computer (pattern: Sheet, centred) |
| Your devices | Each device with its kind and when it was last used, and Sign out this device (pattern: List row) |
| Saving fails | The switch returns to its old value, and the reason's words show under the list (pattern: Message, in place) |
| Long text, right to left | Values wrap under their names; the panes mirror (pattern: List row) |

## Behaviours

| # | What happens | TV remote | Touch | Keyboard | Pointer |
|---|---|---|---|---|---|
| B1 | **Opening.** The account button at the right of the top bar opens Settings, focused on the first group, its settings showing. On a TV with two or more people it opens Who's watching? ([screen 09](09-whos-watching.md)), whose Settings button does | Select on the account button | Tap | Enter | Click |
| B2 | **Moving.** Up and Down move between groups, and the right pane follows at once. Right moves into the group's settings; Left returns to the groups | D-pad | Tap a group | Arrow keys; Tab moves between the panes | Click |
| B3 | **A switch acts in place** with Select, with no confirmation, and says On or Off in words | Select | Tap | Space or Enter | Click |
| B4 | **A setting with choices** opens them in the right pane, the current one checked and focused. Select chooses and goes back; Back changes nothing | Select; Back | A page of choices | Enter; Escape | Click |
| B5 | **How subtitles look** opens the device's own caption settings; Octave keeps no copy of them, but for the TV's own subtitle size and style in the player (screen 07, B21). Where a platform can't open them, it says where they are | Select | Tap | Enter | Click |
| B6 | **Play the next episode by itself** is on by default, with its brakes written under it: the countdown one press stops, and Still watching? after three episodes in a row without a press (screen 07, B13 and B14) | — | — | — | — |
| B7 | **Play trailers by themselves** is off by default. When on, a film's page plays its trailer once, without sound, in the picture's place, never with reduced motion or on a TV with large text, as `settings.previewsHelp` says (screen 04) | — | — | — | — |
| B8 | **The Home group** holds "Home’s rows", which opens the editor (screen 05, B12 to B14); Back returns here | Select | Tap | Enter | Click |
| B9 | **Sign out** asks first, with Sign out focused, because on a TV signing in again needs a phone or computer. Signing out forgets the credential and the recent searches on this device and returns to sign-in. On a TV with others signed in, only this person is signed out and Who's watching? opens (screen 09) | Select, Select | Tap, Tap | Enter, Enter | Click, Click |
| B10 | **Your devices** lists the devices signed in to this account, this one first, and can sign any other out. Until jellyscale lists them, the Account group has no device list | Select | Tap | Enter | Click |
| B11 | **Use another server** returns to sign-in's address step and forgets nothing until a new sign-in succeeds (screen 01). On a TV with more than one person it says first that this then signs everyone out | Select | Tap | Enter | Click |
| B12 | **Copy details for support** copies the version, the device and the last reason codes, for whoever runs the server. Never a token, a password or an address with a credential | Select | Tap | Enter | Click |
| B13 | **Where settings live.** Subtitles and audio follow the viewer to every device. "Play the next episode by itself" is kept on this device until jellyscale keeps it for the viewer. Home's rows follow the viewer once jellyscale keeps them. The skip step and trailers are kept on this device. On a TV with several people, autoplay is each person's (screen 09) | — | — | — | — |
| B14 | **Back steps out a part at a time:** from choices to the group's settings, unchanged; then to the groups; then to the top bar | Back | System Back | Escape | — |

## Words

| Group | Keys |
|---|---|
| Groups | `nav.settings`, `heading.settings`, `heading.subtitlesAndAudio`, `heading.playback`, `heading.home`, `heading.account`, `heading.aboutOctave`, `heading.yourDevices` |
| Subtitles and audio | `settings.subtitlesAndAudioHelp`, `settings.audio`, `settings.subtitles`, `settings.subtitleLanguage`, `settings.onlyMyLanguages`, `settings.captionLook`, `settings.captionLookValue` |
| Playback | `settings.playbackHelp`, `settings.autoplay`, `settings.autoplayHelp`, `settings.skipStep`, `settings.previews`, `settings.previewsHelp`, `format.waitSeconds`, `state.on`, `state.off` |
| Home | `settings.homeHelp`, and screen 05's editor |
| Account | `account.signedInTo`, `account.signedInUnnamed`, `account.signOutTitle`, `account.signOutTitleUnnamed`, `account.signOutTvBody`, `devices.thisDevice`, `devices.lastUsed`, `action.signOut`, `action.signOutDevice`, `action.changeServer`, `action.cancel`, `who.addPerson`, `settings.askWhosWatching`, `account.otherServerTvBody` |
| About Octave | `settings.version`, `settings.licences`, `settings.credits`, `credits.tmdbNotice`, `action.copyDetails` |

## What jellyscale must give

- A viewer's languages, choosing how every film starts, with a pick remembered.
- Signing out of this device; an account turned off or a changed password ends a device's sign-in at once.
- The account's devices, with a way to sign one out.
- Whether The Movie Database's data is in use, for Credits.
- Keeping "Play the next episode by itself" and Home's rows for each viewer.

## Accessibility

- The groups are a list with the selected group marked; the right pane is named by the group ("Playback settings").
- Every switch reads its name and state ("Play the next episode by itself, on"); every setting with choices reads its value.
- The help text under the list is tied to the focused setting and read with it.
- At 200% text on phones and the web, values move under their names; nothing is cut.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): two panes still; values move under their names, what the focused setting does follows it, and each pane scrolls by whole items.
