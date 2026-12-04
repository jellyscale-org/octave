# Voice and words

How Octave talks, on every client. The words live in `shared/words/`:
- `vocabulary.en.json`: labels and formats;
- `reasons.en.json`: what Octave says when the server refuses or something fails. It awaits jellyscale's new contract, which gives the codes its entries answer.

## The voice

A friend who runs the film club: knows the films, speaks plainly, never fusses. Octave is calm, brief and specific. It tells you what happened and what you can do, then gets out of the way.

1. **Sentence case**, always. No all-caps labels, no exclamation marks, no "sorry", "oops" or "uh-oh".
2. **Say what happened, then what happens next.** "This film can't start yet. Fernhill is busy right now. Octave will try again in 34 seconds."
3. **No blame.** Never "you entered" or "invalid". Say what didn't work: "Sign-in didn’t finish."
4. **Buttons are verbs that keep their name.** "Try now" becomes "Trying again…", "Mark as watched" becomes "Watched", "Remove" leads to "Removed from Continue watching".
5. **No machinery in main sentences.** Never server error, admin, operator, token, transcode, worker, database, HTTP, API, codec or bitrate. Technical facts (4K, HDR, Dolby Vision, 5.1, HEVC) appear only in How it plays, in a title's facts, and in the filter that names them.
6. **Never a code or a status number** on screen. A reason code appears only in the diagnostics a viewer can copy for whoever runs the server.
7. **Privacy in the words.** Nothing tells one viewer what another watched. A notification never carries a title or a detail.

## One name for each thing

| Say | Never |
|---|---|
| Home, Films, Shows | Library, Movies, Series, TV |
| Continue watching | Recently watched |
| In progress (a quick filter and a state: titles you have a place in) | Started, Partly watched |
| Recently added | New, Latest |
| Ends at | Finishes at, Done at |
| Finish by | Done by, Ends before |
| Your filters; For everyone (the named filters, by who made them) | Saved searches, Presets, Smart collections, Custom |
| What kind of night? (the moods); Adjust | Mood picker, Vibe; Edit, Customise |
| Resume, Play, Start over | Continue, Watch, Restart |
| Mark as watched / Mark as not watched | Played, Seen |
| Remove from Continue watching | Hide, Delete |
| Clear your place | Clear saved progress, Reset, Delete progress, Forget |
| Details | Info, More info |
| Open in new tab | Open link, New window |
| Subtitles and audio; Audio; Subtitles | Languages, Tracks, Streams, CC |
| Not watched yet | Unwatched, Unplayed, New to you |
| Picked for today | For you, Recommended, Suggestions |
| Quality; Automatic | Bitrate, Resolution, Auto |
| How it plays | Playback info, Stats for nerds, Direct play |
| Try again, Try now | Retry, Reload |
| Sign in, Sign out | Log in, Login, Log out |
| Who's watching?; Switch profile | Choose a profile, Change user |
| Watch with others; Stop watching with others (history hidden on this screen, still saved) | Private mode, Incognito, Guest, Hide my history, Pause history |
| Go straight to {name}'s library, always naming the person; Ask who's watching each time | Skip profiles, Remember me, Auto sign-in |
| Is this your own device?; Only I use it; Others use it too | Public or private computer, Trusted device |
| your history (places, watched marks and what is drawn from them) | activity, watch data, viewing data |
| the sign-in page (where a viewer proves who they are); the sign-in service (what runs it, and who may be let in) | identity provider, provider, single sign-on, SSO, OpenID |
| whoever runs {server} | the admin, the operator, the owner |
| the server (only when the server's name cannot be used) | the backend, jellyscale |

**Your place** is how far you got in a title. Removing it from Continue watching keeps your place; Clear your place forgets it.

## Formats

| What | Format | Examples |
|---|---|---|
| Time left | Minutes, or hours and minutes, then "left" | 38 min left; 1 h 12 min left |
| Running time | The same, with no "left" | 52 min; 2 h 14 min |
| Episode, where space is tight | S, season number, space, E, episode number | S2 E4 |
| Episode, where there is room | Season and episode in words, a colon, the title | Season 2, episode 4: Night Shift |
| Episode, on the TV, where its season already shows | "episode" and its number | Resume episode 4 |
| Episode, on the TV, where another season shows | "season", its number, "episode" and its number | Resume season 2, episode 4 |
| A place in a film | h:mm:ss, or m:ss under an hour | 1:02:15; 38:20 |
| Counts | Digits with the locale's grouping | 1,204 films |
| Waiting time | Under 90 s: seconds. Under 90 min: whole minutes, rounded up. Otherwise hours | 34 seconds; 12 minutes; 2 hours |
| Clock time | The device's locale and 12- or 24-hour setting | 07:00; 7:00 AM |
| When it ends | "ends at" and the clock time, after the time left or running time; at the start of a line, "Ends at". Past midnight it is the clock time alone, in the device's format, with no date and no "tomorrow": every end Octave shows is less than a day away | 38 min left, ends at 23:14; Ends at 23:14; ends at 00:36; ends at 12:36 AM |
| A time to finish by | "Finish by" and a clock time; with none chosen, "Finish by: any time" | Finish by 23:30 |
| The order in use | "Sort:" and the order | Sort: Title, A to Z |
| A length limit, in a mood's rule only | "Under" or "Over" and a running time | under 1 h 40 min |
| Episodes in a sentence | E and the number; "and" before the last | E4 and E5; E4, E5 and E6 |
| Lists | Commas, and "and" before the last; long lists end "and N more" | Velvet Interval, Glasshouse Summer and three more |

The middle dot is not used as a separator; lines say things in words or put facts on separate lines.

## Tonight's time

- **Ends at** is now plus the time left: from the viewer's place, or from the start for a title not started. It is worked out again each minute and whenever the place changes, so a paused film's end moves on. It shows only where the server serves the running time, and the place where there is one.
- **Stop after's time (TV)** is what is left to watch of the chosen episodes: the rest of a part-watched episode and the whole of each other, summed exactly and rounded once, only for display, as a running time. Its end is now plus that sum, worked out again each minute.
- **Finish by** offers "any time", then five times half an hour apart, the first a whole or half hour at least 45 minutes away. A title passes when it would end by that time if started now; a show is judged by its next episode. A chosen time that has passed returns to "any time". The choice is shared by Films, Shows and Home's moods, and kept on this device while Octave is open. A time past midnight reads as the clock time alone ("Finish by 12:00 AM").
- **A mood's rule is one sentence**, read from its parts in order: the kinds, the length, the ages, then the finish time, and how many titles fit. "Comedy, family or animation, under 1 h 40 min, for any age. 7 titles fit." With a time: "Thriller, horror, crime or mystery, any length, for any age, finished by 23:30. 4 titles fit." Genre names are the server's, shown as untrusted words.
- **The moods,** in this order: Any mood, Light and short, Edge of the seat, Something gentle, Big and sweeping, Strange and curious. The names are Octave's words. Each mood's rule is shared data beside the words, so every client applies the same one.
- **A reason is plain and specific:** "Not watched yet", "Watched in 2021", "Because you watched East of the Orchard", "Also adventure". Never "Recommended" or "For you".

## Naming the server

Octave names the server by its own name only where the message is about **the server itself**:
- signing in to it and being signed out of it;
- reaching it, its being busy and its failing;
- who runs it.

Everything else talks about the film, the show or your library, and never names the server.

| Where | Example | Uses the name? |
|---|---|---|
| Sign-in heading, with the address always shown beneath it | Sign in to Fernhill / media.example.com | Yes |
| The account sheet | Signed in to Fernhill as Owl / media.example.com | Yes |
| Reaching, busy, failing | Can't reach Fernhill. / Fernhill is busy right now. / Something went wrong on Fernhill. | Yes |
| Signed out | You've been signed out of Fernhill. | Yes |
| Who to ask | Ask whoever runs Fernhill. | Yes |
| About a title or your library | This film isn't available any more. / No films here yet. | No |
| Buttons, tabs, menus, notifications, the window or tab title | Try now; Sign in; "Octave" | Never |

A name is never put inside a longer sentence or made possessive.

### When the name cannot be used

The name is **unusable** when, after cleaning, any of these is true:
- it is empty;
- it has no letter or digit;
- it is the server software's default name, `jellyscale` in any letter case.

Then every message uses general words: "the server is busy right now", "ask whoever runs the server". Sign-in and the account sheet show the address in the name's place.

**Before the name is known**, only during a first sign-in before the server has answered, Octave shows the address the viewer typed: "Connecting to media.example.com…". If that server never answers, the address stays in the message: "Couldn't reach media.example.com." Octave Web is served by the server itself, so it shows its own address until the name arrives.

**After sign-in** the name is kept with the account and shown at once at the next launch; when the server reports a new name, it replaces the old one without comment.

### Cleaning and showing the name

The server's name is untrusted text. Every client treats it the same way, and the cases in `shared/words/server-name-vectors.json` hold the expected results.

1. **Clean it.**
   - Normalise to Unicode NFC.
   - Remove control characters (C0 and C1).
   - Remove the bidirectional formatting characters U+200E, U+200F, U+202A to U+202E and U+2066 to U+2069.
   - Remove zero-width spaces (U+200B) and U+FEFF.
   - Turn line breaks and tabs into spaces, collapse runs of spaces, and trim.
   - Keep zero-width joiners and non-joiners: emoji and several scripts need them.
2. **Shorten it in sentences**, at every text size.
   - At most 32 user-perceived characters (grapheme clusters).
   - A longer name is cut at the last space within the first 30 and gets "…"; with no space there, it is cut at 30.
   - Headings allow two lines, then cut the same way. The account sheet shows the whole cleaned name, wrapped.
   - When a shortened name ends a sentence, its ellipsis replaces the full stop: "You’ve been signed out of Fernhill Community Film…"
3. **Isolate its direction.** Wrap the name in a direction isolate (Unicode FSI and PDI, HTML `<bdi>`, or the platform's isolate), so a right-to-left name never reorders the sentence around it. A sentence keeps the direction of the interface language.
4. **Show it as plain text.** Never interpret markup, never turn it into a link, and never put it in an address, a file name or a log line.
5. **Screen readers** read the name once, as text, inside the sentence.

## Other untrusted words

The same care applies to every word the server sends: titles, original titles, notes, episode names and track names.
- Clean them as in step 1 above, isolate their direction, and show them as plain text.
- The layout shortens long ones (lines, then "…"), never the data, and never on the TV at large text ([foundations.md](foundations.md)).
- A line that can be cut takes its direction from its own words (the first strong character), so it is cut at its end in either interface direction; one or two lines still align with the interface.
- A title in another script is shown in its own script, in that script's face ([foundations.md](foundations.md) §3).

## Right-to-left and other languages

- Every string is a key in the catalogue, with ICU plural and select forms.
- Layouts allow 40% longer text.
- In a right-to-left interface language the layout mirrors, progress lines and the player's timeline included. Transport symbols follow each platform's own symbol set.
- A title is marked with its language for screen readers when the server says what it is.
