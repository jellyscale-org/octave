# Status of the Android TV supplement

**Platform: Android TV.** Working status, never part of a guiding document. The [rules](README.md), [browsing](browse.md), [shared screens](shared-screens.md) and the [player](player.md) carry no status but the word "Approved" on a decided rule; if they become guiding, remove the README's one sentence that links here. Delete entries as they close. Built so far: Home and the Films and Shows grids on sample data, checked on an emulator by the focus tests, and the look-check build of Home on a TV. Nothing else in this supplement has run.

## Approved decisions

**Only these choices** (octave#407, #401, #478, #525, #545, and design changes A, B, C and D). Everything else in the supplement is **proposed**. The supplement as a whole is not approved.

| Approved | Rules |
|---|---|
| The shared design, Dark room, with Who's watching? as tiles in a row | [Design language](../README.md) |
| A shared TV asks who's watching every time Octave starts, one person included; Go straight to {name}'s library, which asks first, is that person's way out; still ask when the last viewer must sign in again, marked "Sign in again" | [Screen 09](../screens/09-whos-watching.md), B1 and B8 |
| A visible Options control on each name, as well as holding Select; the account button opens the account menu; the "Watching with others" line is a control that opens it | Screen 09, B14 and Layout; [profile-menu.md](../profile-menu.md) |
| The question comes back after 30 minutes without a press while no film plays, warned 20 seconds before, and when Octave comes back after being put away | Screen 09, B7 |
| In the focused row every card keeps its caption, in either side margin or cut by either edge, and captions never blink; focus rests only on a card wholly inside the safe area. Kept at the screen's edges although Android TV's quality list asks for no text cut off by them (TV-OV); a public release on Google Play reopens it | [Foundations](../foundations.md) §4, [components](../components.md#row); RC1, RC2 and RC4's first sentence |
| The quick filter row on Films and Shows, Finish by as a menu, Sort always there beside the title, the letters in every order | Screen 02; F3, F6 |
| No Jump to a letter button on the TV: Right from the last card of any row enters the letters, at the focused title's letter in title order and the first with titles otherwise; at large text they fold into three columns, Left and Right moving between them; for a screen reader they are a group read before the grid | Screen 02, B5, B18 and Accessibility; [components](../components.md#letter-index); F3, F5 to F8 |
| In a folded index, a column whose letter in the same row has no titles gives focus to its nearest letter with titles, the earlier on a tie; at large text a screen reader reads the letters before the heading and filters, which scroll inside the grid (provisional, #525) | F7, F8 |
| From 130% text, Home shows one title without the large preview, and the film page loses its picture. The show page's rule, approved for the page with a preview, is redrawn for page B as one column without its picture (SP13, proposed) | [Foundations](../foundations.md#larger-text-on-the-tv), screens 04 and 05 |
| Speed works while Dolby Atmos or DTS plays, with a warning. The choice recorded the caveat that speed may be unavailable for some audio | Screen 07, B22 |
| Chapters above the timeline (Up, Up, Select); speed and sleep timer under "Playback"; subtitle size and style as more columns in "Subtitles and audio", where a language or audio pick closes it and a size or style change keeps it open | Chapters above the timeline; Playback in the band; the Size and Style columns (not L1's focus rules); L2's close-or-stay-open |
| When Skip intro appears, Select pauses as usual: the button is not focused, and Up, then Select, skips | K1: unfocused, Select pauses; Up focuses Skip and Select skips (those parts of K2 and K6 only) |
| Speed: 0.75×, Normal, 1.25×, 1.5×, 2×. Sleep timer: Off, Stop after this episode, 15, 30 and 60 minutes. The choice recorded these caveats: the times are design guesses, Stop after this episode takes 7 presses and films don't offer it | The player's two Playback choice lists, unchanged by T6 |
| Subtitle styles: Same as the TV (default), White with outline, White on black, Yellow on black. Sizes: Same as the TV (default), Small, Normal, Large, Very large. With a preview. Very small was dropped (about 14 px, under the 24 px floor for TV text) | The player's Size and Style lists; that there is a preview (L3) |
| Menus and lists on the TV take the pink ring, never a rose fill | FO1, FO2 |
| The TV's screensaver (Ambient Mode) is not leaving Octave: woken within the half hour, Octave shows the page as it was, and the 30 minutes keep counting under it. Where Octave can't tell the screensaver from the Home button, it asks who's watching | Screen 09, B7; CB1, CB1a |
| Skip icons for 5, 10 and 30 seconds, the player showing the pair for the step in use | [Foundations](../foundations.md) §7; the player's band, K1 |
| A film's page with the description above Resume and clear space between; Resume and its choices in the left column; the action tiles beside it under the picture; the cast with headshots starting below, the full cast one press down; facts that aren't reported hidden; people's photos only through the server | [Browsing](browse.md#a-films-page), FP1, FP2's place in the column, FP6's place, FP8's one press, FP12, FP13's photos and their source |
| Show page B from the mockups: the show and its choices at the left, the episodes with their descriptions at the right | Browsing, SP1; SP4's description |
| One Stop after choice, Off or after 1, 2 or 3 episodes, showing the finish time for the pick, in place of Tonight and its switch | Browsing, SP2, but not how its times are shown (below) |
| On a film's page, Trailer, Start over, Mark as watched and More as tiles with an icon over the label, Mark as watched on the page as well as in More; Resume or Play the one primary | Browsing, FP1, FP6 |
| Films, Shows and Home: the narrow, larger words column with a whole 16:9 picture beside it, level with the top bar, and the row closer under it; while focus is in the grid, a one-line summary in place of the filter line, which Up brings back | Browsing, PL1, LP1 to LP3 |
| From 130% text, Films and Shows show one title a line with its description | Browsing, LP8 |
| Collections, once served, behind one tab named "Collections" that lists them all, never one tab per collection; no wordmark in the top bar on Home, Films and Shows | N7, N8 on those screens; CO1 |
| Wording that calls everything on the server "the collection" says "your library" instead | The shared words; nothing in this supplement |

Not approved, among the rest: **how Stop after shows its times**, the time left to watch beside the finish time included: its words, the row's three lines, the menu's lines and its width (SP2, screen 03's B19 in design change F, `stopAfter.choice`); it may become a switch between the finish time and the time left, so keep it apart and easy to change; how the ring sits round a row (FO3), the ring in the margin (FO6), RC3's initial-only type card, RC4's scrolling step, RC5 to RC7, the plate's rules above the default size (PL2, PL3), PL4, where the Options control sits and its keys (W2 to W8), where the line sits and its keys (WL1 to WL6), the line in the player's band only (WL2), the going-straight line's keys (GS1 to GS4), the Adjust sheet's shape (MO6 to MO8), whole chips with a chevron (QF3), the two-line meta line under Finish by (QF4), the order of coming back (CB2), the sleep timer's list with no choice checked while the page's stop is set (T6), how a later stop survives Next episode (T7), the hints as a reading block at large text (W9), the chapter list, when the surround warning shows (R4), speed with sound the TV cannot decode (R5), the focus moves in Size and Style (L1), where the skip button sits and its other keys, the words on screen that are not in `shared/words/`, Skip credits, how the sleep timer behaves, and how the preview is drawn. From the title pages: the film page's sizes and spacing (FP1, FP6, FP13), its keys and counts (FP3 to FP8), the fact line's order and the age rating's box (FP1, FP12), the description's More scrolling to About instead of opening a sheet (FP3), the headshots taking no focus and the no-photo circle (FP13, though it follows components' Person rule), About's contents and order and the sources line's wording (FP8), More like this following About (FP8), the film page's larger text (FP11); the tiles' icons (FP6), the play group's contents and order and the Version row (FP2, V1 to V3), the menus at their rows (FP7); the season named in the action only when another is open (SP3), each row's More and still (SP4), the show's More at the end of the seasons' line (SP1, SP11), the show page's keys and larger text (SP5 to SP13); every size and position the plates are drawn at (PL1, LP1, LP4, LP6), the plates' titles in Geist Bold instead of Home's Geist Serif (PL1), the note's line rule (PL2), the plates above the default size (PL2, LP6), the grid, trailer and Shows (LP4, LP5, LP7) and how large text reaches the letters (LP8); the Collections list's keys and states (CO2 to CO7); the bar without the wordmark on Search and Settings, and with four tabs until collections are served (N7, N8).

## To confirm on a TV

| Item | Why |
|---|---|
| The question after a long absence, and on every return from the TV's Home | Screen 09, B7 decides it; only a TV can show whether it feels right |
| Captions in the focused row | The merged Home shows the caption of a card that starts inside the safe area, in the right margin or cut by the right edge, and its tests require it. A card cut by the left edge still shows none; RC1 rules that out. T4 and T6 check it at the next look |
| Geist Serif on a title's page | Its thin strokes at 68 px and at 36 px, light on near-black, from the sofa; neither face has been on a TV |
| The ring on rows in a sheet | Approved; whether a 4 px ring round a row of words is found at a glance from the sofa |
| The screensaver | Whether Octave can tell Ambient Mode from the Home button; if it can't, the fallback in CB1 applies |
| The title pages and plates | Whether 56 px of space before Resume is enough to find it at a glance; whether the cast's photos peeking at the foot read as more below; memory with a row of photos on the low-memory TV; whether a note at `lead` reads well from the sofa; whether a menu beside its row is found as easily as a side sheet; whether five tabs beside the picture feel crowded at 115% |

## For the web session

- `shared/tokens/component/components.tokens.json` gives `comp.button.*.fill-focus` the focus fill, and `contrast-pairs.json` checks a TV button and the current episode's row filled on focus. The TV rings both (FO1, FO3): remove those tokens and pairs, or record them as unused on the TV.
- Foundations §4 and screen 03 allow a focused list row's fill in the side margin; the TV uses none.
- Screen 03's counts change with the two-column page; design change F gives its new table.
- Skip icons on the TV: the number inside is about 28% of the icon's height, so about 11 px at `sys.size.icon` (40 px) and 16 px at the 56 px the pictures use. Reaching the 24 px text floor needs an icon of about 88 px, or a number drawn as text beside a plain icon. Needs a TV transport size or another icon.
- The "hidden" mark for the account button has no icon in `shared/brand/icons/`; the pictures use a stand-in, a closed eye.
- The film page's people: the Person component's photo becomes round on the TV, the people start below the actions and are read whole in About, and a person credited twice shows once. The sources line's wording ("Facts and pictures come from your server, which may take them from TMDB.") is proposed, not approved; who credits TMDB, the server or Octave, is the owner's call.
- Facts that aren't reported are hidden on a title's page; "Unknown" stays the info sheet's. Phones and the web decide their own pages.
- Three icons for `shared/brand/icons/`, listed in design change F: trailer, start over and mark as not watched. The pictures use stand-ins; mark as watched uses `check`.
- Design changes F (title pages), G (the plates and the trailer's places) and H (the top bar, Collections and "your library") carry every shared change behind the title pages, with their exact text; they go to the web session before the owner.
- Phones and the web keep Tonight, `player.stopsAfter` and their own layouts of screens 02 to 05 until the web session replaces them; the TV's Stop after uses its own keys.
- The web session words "your library" in `web/home.md` and its own pages; design change H lists the shared sentences and keys.
- Screen 09 puts the line "at the top of every page"; in the player the TV shows it only in the band (WL2), because nothing is drawn on the picture (screen 07).

## For the Product Owner

- Back from an Options control steps to its name rather than leaving Octave (W4), against screen 09's B15 wording, which the supplement may refine.
- The show page's Stop after leaves the approved sleep timer list unchanged; none of its choices is checked while that stop is set (T6), and a stop on a later episode survives Next episode (T7).
- Plan 018, stage C's owner check, "pause 31 minutes", now meets the screensaver at 10 minutes (and the question, if the owner rules so). Reword it.
- Change C's TV items are in F3, F6 and the quick filter rules; its named filters and Filters in the row aren't drawn on the TV yet.

## Open

| Open | Why |
|---|---|
| How Stop after shows its times | The time left to watch beside the finish time is recorded, but the wording may change, perhaps to a switch between the two; SP2's time text and `stopAfter.choice` are not settled |
| Collections from jellyscale | jellyscale's contract serves no collections yet; until it does, the tab doesn't show (N7) |
| A collection's own page | Not designed; CO4 opens a grid like Films and Shows until it is |
| "See all" on Home | In the TV plan's first release; the shared design has it on the web only |
| Licences on the TV | No page is drawn |
| Copy details for support | A TV has nowhere to paste, so what it does is undecided |
| Where Quality goes, once it arrives | Screen 07 puts it in the band, which with Playback puts How it plays 6 presses away. Suggested: inside How it plays |
| One column at large text (player L5) | Screen 07 shows two lists at large text; needs the web session's change |
| Unfocused Skip intro in the shared design | Review criterion T3 needs an exception. Screen 07's B4 puts Up on the timeline, and its B20 gives the remote only Select |
| The countdown and Skip credits (player CD1, CD2) | They differ from screen 07's B3, B4, B13 and B20; needs the web session's change |
| Closing Subtitles and audio (player L2) | Screen 07's B6 and `player.tracksHintTv` say every Select closes it, and `player.captionSettings` says subtitles follow the device's settings; needs the web session's change |
| Back from Films, Shows and Search | The shared screens go to the top bar, then leave Octave. Android TV says the [first screen seen is the last before the launcher](https://developer.android.com/design/ui/tv/guides/foundations/navigation-on-tv). On octave#409 |
| Autoplay and skip step during playback | Not in Playback |
| Banner and icon artwork | Not drawn |

## Unverified

- Which remotes send Previous (P2).
- Whether size and style change styled subtitles.
- Whether a TV set to tiny captions still gets them through Same as the TV.
- Speed with surround: Media3 [does not change the speed of audio passed through](https://github.com/androidx/media/blob/release/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/audio/DefaultAudioSink.java), so the player must decode it. Untried on any device or receiver.
- Chapters may miss the first release if jellyscale is late.
- Whether a TV tells an app when the viewer switches input (CB1), and whether Google TV's recent apps keeps a picture of the last screen (CB2). [`Activity.setRecentsScreenshotEnabled`](https://developer.android.com/reference/android/app/Activity#setRecentsScreenshotEnabled(boolean)) (API level 33) may keep it out; untried on Google TV.
- Whether Octave's activity is stopped while Ambient Mode shows, whether Octave can tell Ambient Mode from the Home button, and whether the key that wakes the screensaver reaches the app (CB1, CB1a, SH1).
- Whether the Shield, on an Android version before 12, offers a text size setting at all; 115%, 130% and 200% can be set from a computer.
- The system's long-press time on each remote, and whether every remote sends a held Select as a long press (G7).
- How Play's reviewers apply TV-OV to captions on artwork that bleeds to the edge; whether an internal test track is reviewed against the TV quality list at all.

## Words to deliver

Proposed wording, not in `shared/words/`: Speed; Normal; Sleep timer; Stop after this episode; Stops after this episode; Stops in {minutes} min; Pausing in 1 minute; Paused by your sleep timer; Your place is kept; Size; Style; the four size and three style names; the subtitle sample line, "She can see the mast."; "These subtitles come as pictures, so their look can’t change"; "This film’s sound can’t change speed on this TV" and its episode form; "Up, then Select to skip"; Version; Version: {name}; the screen reader's chapter sentence, with and without a name; a line saying a track switch didn't work, shown while the old track plays on; "Letters", the letter index's name for a screen reader; "No titles fit" on the Adjust sheet's primary. The title pages' words are in design changes F, G and H. Existing keys and those design change A lists cover the rest.

## Pictures

Design pictures and their source are kept out of the repository. Pictures approved for a screen are kept on its issue ([review criteria](../review-criteria.md#the-drift-check-on-a-screens-pull-request)). Drawn: Home (opening, focus moved, the moods, Adjust, with others, going straight, at 115%, 130% and 200%, and with others at all three), Films with Finish by and its sheet, a film's page (at all three, and with others), a show's Tonight (at all three), Who's watching? with Options (at all three, and its hints focused at 200%) and a person's menu, the account menu (at all three, and with the fill, the option not taken), "Still here?", the player's band, and the options for the screensaver and for words at the screen's edge. Drawn for the title pages, kept with the design files outside the repository: a film's page in one column (default, a choice's menu open, About, without versions or cast, at 115%, 130% and 200%), a show's page in two columns (default, Stop after open and chosen, the list focused, another season open, at 115%, 130% and 200%, and a long description at 200%), the plates on Films and on Home (default, a trailer, Finish by with a two-line title, a poster row, at 115%), five tabs on Films and Home (default and 115%) and the Collections list. Not drawn: a collection's page, the plate at 115% with a longer translation, the version sheet, the sleep timer's end, the band opened during an intro, the picture-subtitle and cannot-change-speed states, Settings with the line, a chip line after scrolling, and the named filters on the TV.
