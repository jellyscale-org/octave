# 08 Settings

**What it is for.** The few choices a viewer makes once: the languages every title starts with, how playback behaves, Home's rows, their account, and whether this device asks who's watching. Defaults are the design: most people never change a setting.

**The web** has its own layout and controls: [Settings on the web](../web/account.md). This file's layout and input are the TV's and phones'.

## Commonest tasks

On the TV, from Settings' opening focus on the first group. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Turn "Play the next episode by itself" off | 3 | Down, Right, Select |
| Change the subtitle language to French | 6 | Right, Down twice, Select, Down, Select |
| Open the device's caption settings | 6 | Right, Down four times, Select |
| Sign out, on a TV that goes straight to its one person's library | 7, with the confirmation | Down twice, Right, Down twice, Select, Select |
| Go straight to my library, with one person | 8, with the confirmation | Down twice, Right, Select, Down, Select, then Down, Select on the confirmation |

On a shared TV, Sign out's question has Cancel focused, so it takes one more.

Reaching Settings from Home takes 9 on a shared TV: Up, Right four times to the account button (past Films, Shows and Search), Select, then Down twice to Settings in the account menu, Select ([profile-menu.md](../profile-menu.md)). On a TV that goes straight to its one person's library, Settings is one place higher, so it takes 8.

Once jellyscale keeps a viewer's rows, the Home group joins (screen 05, B16): switching Picked for today off takes 6 (Down twice, Right to Home's rows, Select, then Down, Select in the editor, which opens on Recently added), and Sign out takes 8. Once Your devices joins the Account group (B10), Sign out takes one more.

## Layout

- **TV: two panes.** The groups on the left; the focused group's settings, with their values, on the right as soon as the group has focus, before anything is chosen. What the focused setting does is written under the list.
- **The groups, in order:**
  - **Subtitles and audio:** Audio ("The film’s own language"), Subtitles ("When the audio isn’t in my language"), Subtitle language, "Show only my languages in menus", and "How subtitles look", which opens the device's own caption settings.
  - **Playback:** "Play the next episode by itself" (on), "Skip back and forward by" (5, 10 or 30 seconds; 10 until changed), "Play trailers by themselves" (off until jellyscale says which trailers pass a flashing check, then on on a TV and off on phones and the web; shown only once jellyscale serves trailers).
  - **Home:** "Home’s rows" with how many are on Home ("5 of 10"), which opens the editor of screen 05 as its own page. The group appears once jellyscale keeps a viewer's rows (screen 05, B16).
  - **Account:** "Signed in to Fernhill as Owl" with the address, "Who's watching?" (B15), Add a person (TV only), Your devices (once jellyscale lists them), Sign out, Use another server.
  - **About Octave:** Version, Licences, Credits, Copy details for support. Credits shows The Movie Database's logo and its notice, "This product uses the TMDB API but is not endorsed or certified by TMDB.", whenever the server says its data is in use, as TMDB's terms require ([API FAQ](https://developer.themoviedb.org/docs/faq)). The logo is TMDB's own file, never redrawn.
- **A setting with choices** opens them in the right pane; the group's settings move to the left with the chosen one marked, so the viewer sees where they are.
- **Phone:** two levels, the platform's grouped list: the groups, then a group's page.

## States

| State | Shows |
|---|---|
| `group` | A group has focus; its settings show at once |
| `setting` | Focus in the group; what the setting does, under the list |
| `choices` | A setting's choices in the right pane |
| `groups`, `playback` | The groups, then a group's page, on a phone |
| The Home group | Home's rows |
| Sign out | "Sign out of Fernhill?" with Sign out focused and Cancel; on a TV, that signing in again needs a phone or computer (pattern: Sheet, centred). On a shared screen, screen 09's question (B12), Cancel focused |
| Who's watching?, one person | "Ask each time" or "Go straight to Owl's library", with what each does under the list |
| Who's watching?, two or more | "Ask each time", with "More than one person is signed in here, so Octave always asks." and no choices |
| Going straight | Screen 09's confirmation (B8), Cancel focused |
| Your devices | Each device with its kind and when it was last used, and Sign out this device (pattern: List row) |
| Saving fails | The switch returns to its old value, and the reason's words show under the list (pattern: Message, in place) |
| Long text, right to left | Values wrap under their names; the panes mirror (pattern: List row) |

## Behaviours

| # | What happens | TV remote | Touch |
|---|---|---|---|
| B1 | **Opening.** The account button at the right of the top bar opens the account menu ([profile-menu.md](../profile-menu.md)); its Settings opens Settings, focused on the first group, its settings showing | Select on the account button, then Settings | Tap, then Settings |
| B2 | **Moving.** Up and Down move between groups, and the right pane follows at once. Right moves into the group's settings; Left returns to the groups | D-pad | Tap a group |
| B3 | **A switch acts in place** with Select, with no confirmation, and says On or Off in words | Select | Tap |
| B4 | **A setting with choices** opens them in the right pane, the current one checked and focused. Select chooses and goes back; Back changes nothing | Select; Back | A page of choices |
| B5 | **How subtitles look** opens the device's own caption settings; Octave keeps no copy of them, but for the TV's own subtitle size and style in the player (screen 07, B21). Where a platform can't open them, it says where they are | Select | Tap |
| B6 | **Play the next episode by itself** is on by default, with its brakes written under it: the countdown one press stops, and Still watching? after three episodes in a row without a press (screen 07, B13 and B14) | — | — |
| B7 | **Play trailers by themselves** follows `motion.md` (What plays by itself). Until jellyscale says whether each trailer passed a flashing check, it is off on every device, and its help is `settings.previewsHelpUnchecked`, which says Octave can't check trailers for flashing yet. Once jellyscale says so, it is on by default on a TV and off on phones and the web, where pages open without focus resting and a trailer would cost data unasked; only trailers that passed then play, and the help is `settings.previewsHelp`. A viewer's own choice is kept when the default changes. When a trailer may play, where focus rests on a title for 3 s, on Home's plate (screen 05, B19) and a film's page (screen 04, B6), it plays once, without sound, in the picture's frame, never with reduced motion or at large text. Turning the setting off stops a trailer playing and starts no other | — | — |
| B8 | **The Home group** holds "Home’s rows", which opens the editor (screen 05, B12 to B14); Back returns here | Select | Tap |
| B9 | **Sign out** asks first. On a screen that goes straight to its one person's library, with Sign out focused, because on a TV signing in again needs a phone or computer. On a shared screen, anyone may be pressing, so it is screen 09's question (B12), Cancel focused. Signing out forgets the credential and the recent searches on this device and returns to sign-in; what the next person there must do is screen 01's B22. On a TV with other people on it, only this person is signed out, and screen 09 (B7) says what opens next | Select, Select | Tap, Tap |
| B10 | **Your devices** lists the devices signed in to this account, this one first, and can sign any other out. Until jellyscale lists them, the Account group has no device list | Select | Tap |
| B11 | **Use another server** returns to sign-in's address step and forgets nothing until a new sign-in succeeds (screen 01). On a TV with more than one person it says first that this then signs everyone out | Select | Tap |
| B12 | **Copy details for support** copies the version, the device and the last reason codes, for whoever runs the server. Never a token, a sign-in or an address with a credential | Select | Tap |
| B13 | **Where settings live.** Subtitles and audio follow the viewer to every device. "Play the next episode by itself" is kept on this device until jellyscale keeps it for the viewer. Home's rows follow the viewer once jellyscale keeps them. The skip step and trailers are kept on this device. On a TV with several people, autoplay is each person's (screen 09) | — | — |
| B14 | **Back steps out a part at a time:** from choices to the group's settings, unchanged; then to the groups; then to the top bar | Back | System Back |
| B15 | **Who's watching?** says whether this device asks ([screen 09](09-whos-watching.md#shared-and-personal-screens)). With one person signed in it offers "Ask each time" and "Go straight to {name}'s library". Under the list: "Ask each time keeps everyone's history hidden until someone chooses. Going straight shows {name}'s history at once, to anyone looking." Choosing Go straight asks first (screen 09, B8); Cancel or Back changes nothing. Choosing Ask each time acts at once, with no confirmation, and the question comes (screen 09, B9). With two or more people signed in it offers no choice. On a tablet or the web, the answer to "Is this your own device?" sets it (screen 09) | Select | Tap |

## Words

| Group | Keys |
|---|---|
| Groups | `nav.settings`, `heading.settings`, `heading.subtitlesAndAudio`, `heading.playback`, `heading.home`, `heading.account`, `heading.aboutOctave`, `heading.yourDevices` |
| Subtitles and audio | `settings.subtitlesAndAudioHelp`, `settings.audio`, `settings.subtitles`, `settings.subtitleLanguage`, `settings.onlyMyLanguages`, `settings.captionLook`, `settings.captionLookValue` |
| Playback | `settings.playbackHelp`, `settings.autoplay`, `settings.autoplayHelp`, `settings.skipStep`, `settings.previews`, `settings.previewsHelp`, `settings.previewsHelpUnchecked`, `format.waitSeconds`, `state.on`, `state.off` |
| Home | `settings.homeHelp`, and screen 05's editor |
| Account | `account.signedInTo`, `account.signedInUnnamed`, `account.signOutTitle`, `account.signOutTitleUnnamed`, `account.signOutTvBody`, `devices.thisDevice`, `devices.lastUsed`, `action.signOut`, `action.signOutDevice`, `action.changeServer`, `action.cancel`, `who.addPerson`, `account.otherServerTvBody`, `settings.whosWatching`, `settings.askEachTime`, `settings.goStraight`, `settings.whosWatchingHelp`, `settings.alwaysAsks`, and screen 09's going-straight words |
| About Octave | `settings.version`, `settings.licences`, `settings.credits`, `credits.tmdbNotice`, `action.copyDetails` |

New words: `settings.whosWatching` "Who's watching?"; `settings.askEachTime` "Ask each time"; `settings.goStraight` "Go straight to {name}'s library"; `settings.whosWatchingHelp` "Ask each time keeps everyone's history hidden until someone chooses. Going straight shows {name}'s history at once, to anyone looking."; `settings.alwaysAsks` "More than one person is signed in here, so Octave always asks."

Changed and new words: `settings.previewsHelp` "Where you rest on a title, on Home and on a film's page, a trailer checked for flashing plays once, without sound, where its picture is. Back stops it. Never with reduced motion, or on a TV with large text."; `settings.previewsHelpUnchecked` "Where you rest on a title, on Home and on a film's page, its trailer plays once, without sound, where its picture is. Octave can't check trailers for flashing yet. Back stops it. Never with reduced motion, or on a TV with large text."

## What jellyscale must give

- A viewer's languages, choosing how every film starts, with a pick remembered.
- Signing out of this device, and an account turned off or removed in jellyscale, end the sign-in at once.
- A person removed or shut out at the sign-in service loses access within a time jellyscale states, which its plan allows to be up to a day. Octave never says such a removal acts at once.
- The account's devices, with a way to sign one out.
- Whether The Movie Database's data is in use, for Credits.
- Keeping "Play the next episode by itself" and Home's rows for each viewer.

## Accessibility

- The groups are a list with the selected group marked; the right pane is named by the group ("Playback settings").
- Every switch reads its name and state ("Play the next episode by itself, on"); every setting with choices reads its value.
- The help text under the list is tied to the focused setting and read with it.
- At 200% text on phones and the web, values move under their names; nothing is cut.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): two panes still; values move under their names, what the focused setting does follows it, and each pane scrolls by whole items.
