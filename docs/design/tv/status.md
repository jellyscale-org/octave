# Status of the Android TV supplement

**Platform: Android TV.** Working status, never part of a guiding document. The [rules](README.md), [browsing](browse.md), [shared screens](shared-screens.md) and the [player](player.md) carry none; if they become guiding, remove the README's one sentence that links here. Delete entries as they close. Nothing has run on a TV, emulator or receiver, except the look-check build of Home.

## Approved decisions

**Only these choices** (octave#407, #401, #478, and design changes A and B). Everything else in the supplement is **proposed**. The supplement as a whole is not approved.

| Approved | Rules |
|---|---|
| The shared design, Dark room, with Who's watching? as tiles in a row | [Design language](../README.md) |
| A shared TV asks who's watching every time Octave starts, one person included; Go straight to {name}'s library, which asks first, is that person's way out; still ask when the last viewer must sign in again, marked "Sign in again" | [Screen 09](../screens/09-whos-watching.md), B1 and B8 |
| A visible Options control on each name, as well as holding Select; the account button opens the account menu | Screen 09, B14; [profile-menu.md](../profile-menu.md) |
| In the focused row every card keeps its caption, in either side margin or cut by either edge; focus rests only on a card wholly inside the safe area | [Foundations](../foundations.md) §4; RC1 to RC4 |
| From 130% text, Home shows one title without the large preview, the film page loses its picture, and the show page its preview and episode pictures, its title and Resume scrolling away in the episode list | [Foundations](../foundations.md#larger-text-on-the-tv), screens 03 to 05 |
| Speed works while Dolby Atmos or DTS plays, with a warning. The choice recorded the caveat that speed may be unavailable for some audio | Screen 07, B22 |
| Chapters above the timeline (Up, Up, Select); speed and sleep timer under "Playback"; subtitle size and style as more columns in "Subtitles and audio", where a language or audio pick closes it and a size or style change keeps it open | Chapters above the timeline; Playback in the band; the Size and Style columns (not L1's focus rules); L2's close-or-stay-open |
| When Skip intro appears, Select pauses as usual: the button is not focused, and Up, then Select, skips | K1: unfocused, Select pauses; Up focuses Skip and Select skips (those parts of K2 and K6 only) |
| Speed: 0.75×, Normal, 1.25×, 1.5×, 2×. Sleep timer: Off, Stop after this episode, 15, 30 and 60 minutes. The choice recorded these caveats: the times are design guesses, Stop after this episode takes 7 presses and films don't offer it | The player's two Playback choice lists |
| Subtitle styles: Same as the TV (default), White with outline, White on black, Yellow on black. Sizes: Same as the TV (default), Small, Normal, Large, Very large. With a preview. Very small was dropped (about 14 px, under the 24 px floor for TV text) | The player's Size and Style lists; that there is a preview (L3) |
| Skip icons for 5, 10 and 30 seconds, the player showing the pair for the step in use | [Foundations](../foundations.md) §7; the player's band and K1 |

Not approved, among the rest: where the TV fills instead of the ring (FO2), where the Options control sits and its keys (W2 to W5), the line taking no focus (WL2), Tonight on one line (TN1), the Adjust sheet's shape (MO6 to MO8), whole chips with a chevron (QF3), the two-line meta line under Finish by (QF4), the order of coming back (CB2), the chapter list, when the surround warning shows (R4), speed with sound the TV cannot decode (R5), the focus moves in Size and Style (L1), where the skip button sits and its other keys, the words on screen that are not in `shared/words/`, Skip credits, how the sleep timer behaves, and how the preview is drawn.

## To confirm on a TV

| Item | Why |
|---|---|
| The question after a long absence, and on every return from the TV's Home | Screen 09, B7 decides it; only a TV can show whether it feels right |
| Captions in the focused row | The rule's likely cause was read from the look-check code, not run: the row hides a caption unless its card lies wholly inside the safe area, so a card reaching into the right margin showed none and captions changed as the row moved; and the focused caption took a rose fill and another colour, so a caption changed on every press. RC1 and RC2 rule out both; T4 and T6 check them at the next look |
| Geist Serif on Home's plate | Its thin strokes at 68 px and at 36 px, light on near-black, from the sofa; neither face has been on a TV |
| The fill in sheets | Whether a rose row in a side sheet is too bright in a dark room (review criterion C6) |

## Open

| Open | Why |
|---|---|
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
| Screen 03's counts with Tonight | Its table counts the list without Tonight; with Tonight shown each is one more (TN). Needs a line in screen 03, the web session's |
| A focused row's fill in the margin | Foundations §4 and screen 03 allow a focused list row's fill to reach the side margin; on the TV episode rows take the ring (FO3), so nothing uses it. Needs the web session's wording, or nothing |
| The skip icons' numbers on the TV | At `sys.size.icon` (40 px) the number inside a skip icon is about 11 px tall, too small to read from the sofa; the pictures draw the transport at 56 px. Needs a TV icon size for the transport, the web session's |
| The "hidden" mark | The account button's mark while watching with others has no icon in `shared/brand/icons/`; the pictures use a stand-in, a closed eye. Needs the icon, the web session's |
| Back from an Options control | Screen 09's B15 says Back on the question leaves Octave; W4 steps to the name first, one part at a time. Screen 09 says the supplement's keys apply where they differ |

## Unverified

- Which remotes send Previous (P2).
- Whether size and style change styled subtitles.
- Whether a TV set to tiny captions still gets them through Same as the TV.
- Speed with surround: Media3 [does not change the speed of audio passed through](https://github.com/androidx/media/blob/release/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/audio/DefaultAudioSink.java), so the player must decode it. Untried on any device or receiver.
- Chapters may miss the first release if jellyscale is late.
- Whether a TV tells an app when the viewer switches input (CB1), and whether Google TV's recent apps keeps a picture of the last screen (CB2).
- Whether the Shield, on an Android version before 12, offers a text size setting at all; 115%, 130% and 200% can be set from a computer.
- The system's long-press time on each remote, and whether every remote sends a held Select as a long press (G7).

## Words to deliver

Proposed wording, not in `shared/words/`: Speed; Normal; Sleep timer; Stop after this episode; Stops after this episode; Stops in {minutes} min; Pausing in 1 minute; Paused by your sleep timer; Your place is kept; Size; Style; the four size and three style names; the subtitle sample line, "She can see the mast."; "These subtitles come as pictures, so their look can’t change"; "This film’s sound can’t change speed on this TV" and its episode form; "Up, then Select to skip"; Version; Version: {name}; the screen reader's chapter sentence, with and without a name; a line saying a track switch didn't work, shown while the old track plays on; "Stop after {episode}" as a sleep timer choice; "No titles fit" on the Adjust sheet's primary. Existing keys and those design change A lists cover the rest.

## Pictures

Design pictures and their source are kept out of the repository. Pictures approved for a screen are kept on its issue ([review criteria](../review-criteria.md#the-drift-check-on-a-screens-pull-request)). Drawn for this revision: Home (opening, focus moved, the moods, Adjust, with others, 115%, 130%, 200%), Films with Finish by and its sheet, a film's page, a show's Tonight, Who's watching? with Options and a person's menu, the account menu, "Still here?", the player's band with Stop after and the 30-second skip, and the fill beside the ring. Not drawn at all: the version sheet, the sleep timer's end (it follows Still watching?), the band opened with Down or Select during an intro, the picture-subtitle and cannot-change-speed states, and the film page, show page and Who's watching? at large text.
