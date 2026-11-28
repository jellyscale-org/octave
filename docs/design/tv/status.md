# Status of the Android TV supplement

**Platform: Android TV.** Working status, never part of a guiding document. The [rules](README.md) and the [player](player.md) carry none; if they become guiding, remove the README's one sentence that links here. Delete entries as they close. Nothing has run on a TV, emulator or receiver.

## Approved by the owner

**Only these choices** (octave#407, #401). Everything else in the supplement is **proposed**. The supplement as a whole is not approved.

| Approved | Rules |
|---|---|
| The shared design, Who's watching as tiles in a row | [Design language](../README.md) |
| Ask who's watching unless only one person is on the TV; still ask when the last viewer must sign in again, marked "Sign in again" | [Screen 09](../screens/09-whos-watching.md), B1 |
| From 130% text, Home shows one title without the large preview, the film page loses its picture, and the show page its preview and episode pictures, its title and Resume scrolling away in the episode list | [Foundations](../foundations.md#larger-text-on-the-tv), screens 03 to 05 |
| Speed works while Dolby Atmos or DTS plays, with a warning. The owner had been told speed may be unavailable for some audio | Screen 07, B22 |
| Chapters above the timeline (Up, Up, Select); speed and sleep timer under "Playback"; subtitle size and style as more columns in "Subtitles and audio", where a language or audio pick closes it and a size or style change keeps it open | Chapters above the timeline; Playback in the band; the Size and Style columns (not L1's focus rules); L2's close-or-stay-open |
| When Skip intro appears, Select pauses as usual: the button is not focused, and Up, then Select, skips | K1: unfocused, Select pauses; Up focuses Skip and Select skips (those parts of K2 and K6 only) |
| Speed: 0.75×, Normal, 1.25×, 1.5×, 2×. Sleep timer: Off, Stop after this episode, 15, 30 and 60 minutes. The owner had been told that the times are the designer's guess, that Stop after this episode takes 7 presses and that films don't offer it | The player's two Playback choice lists |
| Subtitle styles: Same as the TV (default), White with outline, White on black, Yellow on black. Sizes: Same as the TV (default), Small, Normal, Large, Very large. With a preview. The owner dropped Very small (about 14 px, under the 24 px floor for TV text) | The player's Size and Style lists; that there is a preview (L3) |

Not approved, among the rest: the chapter list, when the surround warning shows (R4), speed with sound the TV cannot decode (R5), the focus moves in Size and Style (L1), where the skip button sits and its other keys, the words on screen that are not in `shared/words/`, Skip credits, how the sleep timer behaves, and how the preview is drawn.

## Open

| Open | Why |
|---|---|
| "See all" on Home | In the TV plan's first release; the shared design has it on the desktop only |
| Licences on the TV | No page is drawn |
| Copy details for support | A TV has nowhere to paste, so what it does is undecided |
| Skip step | Settings offers one; screen 07, its counts, icons and names say 10 seconds |
| Where Quality goes, once it arrives | Screen 07 puts it in the band, which with Playback puts How it plays 6 presses away. Suggested: inside How it plays |
| One column at large text (player L5) | Screen 07 shows two lists at large text; needs the web session's change |
| Unfocused Skip intro in the shared design | Review criterion T3 needs an exception. Screen 07's B4 puts Up on the timeline, and its B20 gives the remote only Select |
| The countdown and Skip credits (player CD1, CD2) | They differ from screen 07's B3, B4, B13 and B20; needs the web session's change |
| Closing Subtitles and audio (player L2) | Screen 07's B6 and `player.tracksHintTv` say every Select closes it, and `player.captionSettings` says subtitles follow the device's settings; needs the web session's change |
| Back from Films, Shows and Search | The shared screens go to the top bar, then leave Octave. Android TV says the [first screen seen is the last before the launcher](https://developer.android.com/design/ui/tv/guides/foundations/navigation-on-tv). On octave#409 |
| This folder | `docs/design/tv/` needs the web session's agreement and a link from the design language's README |
| Who's watching after a long absence | Until tried on a TV |
| Autoplay and skip step during playback | Not in Playback |
| Banner and icon artwork | Not drawn |

## Unverified

- Which remotes send Previous (P2).
- Whether size and style change styled subtitles.
- Whether a TV set to tiny captions still gets them through Same as the TV.
- Speed with surround: Media3 [does not change the speed of audio passed through](https://github.com/androidx/media/blob/release/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/audio/DefaultAudioSink.java), so the player must decode it. Untried on any device or receiver.
- Chapters may miss the first release if jellyscale is late.

## Words to deliver

Proposed wording, not in `shared/words/`: Speed; Normal; Sleep timer; Stop after this episode; Stops after this episode; Stops in {minutes} min; Pausing in 1 minute; Paused by your sleep timer; Your place is kept; Size; Style; the four size and three style names; the subtitle sample line, "She can see the mast."; "These subtitles come as pictures, so their look can’t change"; "This film’s sound can’t change speed on this TV" and its episode form; "Up, then Select to skip"; Version; Version: {name}; the screen reader's chapter sentence, with and without a name; and a line saying a track switch didn't work, shown while the old track plays on. Existing keys cover the rest.

## Pictures

Design pictures and their source are kept out of the repository. Pictures approved for a screen are kept on its issue ([review criteria](../review-criteria.md#the-drift-check-on-a-screens-pull-request)). Not drawn at all: the version sheet, the sleep timer's end (it follows Still watching?), the band opened with Down or Select during an intro, and the picture-subtitle and cannot-change-speed states.
