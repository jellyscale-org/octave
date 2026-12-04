# Shared screens on the TV

**Platform: Android TV.** Adds to [Who's watching?](../screens/09-whos-watching.md) and [the menus](../profile-menu.md). Their rules, words and states apply; where they and this page differ on keys or focus, this page applies. A TV is shared until its one person goes straight.

## Who's watching?

- **W1.** Nothing of anyone's history shows before a choice, and nothing of the last person's after the question comes back, not even for a frame: the question is the first thing drawn at start and on return.
- **W2. Each name's Options control** sits centred under its name: the "more" icon in a round target of `sys.size.target-min`, named "Options for {name}". Add a person has none. The hint under the people is `who.hintTv`.

| # | From | Up | Down | Left | Right | Select | Hold Select | Back |
|---|---|---|---|---|---|---|---|---|
| W3 | A name | — | Its Options | The name before; from the first, — | The next name, then Add a person | Opens their Home (09, B2) | Their menu | Leaves Octave (09, B15) |
| W4 | An Options control | Its name | At large text, the hints (W9); otherwise — | The Options before; from the first, — | The next Options; from the last, — | Their menu | Their menu | Its name |
| W5 | Add a person | — | At large text, the hints (W9); otherwise — | The last name | — | The code screen (09, B11) | As Select | Leaves Octave |

- **W6.** Focus opens on whoever chose last; on their Options if they last watched with others (09, B1).
- **W7.** With more people than fit, the row scrolls to keep focus whole inside the safe area, and the Options line scrolls with it. A tile the edge cuts shows its plain plate, with no initial, name or Options.
- **W8.** After a menu closes unchanged, focus returns to the Options or the name that opened it.
- **W9. The hints at large text.** Down from any Options control or Add a person focuses the hints under the people as one reading block with the ring, as on a film's page (FP11). Up and Down scroll it by whole lines, with a chevron where more follow; Up from its first line, or Back, returns focus to the Options or Add a person it came from. So every hint, the warning that anyone can choose any name included, is reachable at 200%. Below large text the hints always show whole and take no focus.

### Presses

From start, three people signed in, the first having chosen last. Every count includes the final Select; the hold counts as one press.

| Task | With Options | Holding Select |
|---|---|---|
| Start as the person who chose last | 1 | — |
| Start as them, watching with others | 3 (Down, Select, Select) | 2 |
| Start as the next person, watching with others | 4 (Right, Down, Select, Select) | 3 |
| Sign the next person out | 7 (Right, Down, Select, Down, Select, Down, Select) | 6 |
| Go straight, with one person | 6 (Down, Select, Down, Select, Down, Select) | 5 |

## A person's menu

- **PM1.** A side sheet from the right, headed by the person's initial and name, named "Options for {name}". Each item is a row with its help line beneath ([profile-menu.md](../profile-menu.md)), focused by the ring round the row. It opens on its first item.
- **PM2.** Up and Down move; Left and Right do nothing. Back closes it unchanged (W8).
- **PM3.** Go straight and Sign out ask first, in a centred dialog, Cancel first and focused, the action under it. Back is Cancel. Cancel returns focus to what opened the menu.

## The account menu

- **AM1.** Select on the account button opens the account menu as a side sheet from the right, focus on its first item, which never shows history ([profile-menu.md](../profile-menu.md#the-account-menu)). The page behind keeps its state under the scrim.
- **AM2.** It is headed by the person's initial, with the "hidden" mark while watching with others, and their name; it is named "Account: {name}". Items as PM1.
- **AM3.** Up and Down move; Left and Right do nothing. Back, or Select on the account button again, closes it unchanged, focus on the account button.
- **AM4.** Watch with others and Stop watching with others act in place: the sheet closes, focus returns to the account button, and the page beneath changes in place.
- **AM5.** Switch profile draws Who's watching? in place, focus on this person, or on their Options while they were watching with others (W6). Settings opens Settings on its first group. Go straight and Sign out ask first, as PM3; Cancel returns focus to what opened the menu.
- **AM6.** At large text the sheet takes `sys.large-text.sheet-width`; every item and its help stay whole, and it scrolls by whole items.

From Home's opening focus, as screen 09 counts: watch with others 7, show the history again 8, switch to the next person 10, open Settings 9.

## While watching with others

- **WL1. Where the line sits.** At the top of every page, inside the safe area, on the ground: the "hidden" mark, then `who.withOthersLine` in secondary text, one line, wrapping at larger text. Under the top bar where there is one; above the page's first line on a film's page, a show's page and Settings' panes. The page beneath moves down by its height and never scrolls it away. On Home, Films and Shows the line heads the plate's words column, under the top bar and left of the picture, and the plate takes the height its words need ([browsing](browse.md#homes-plate), PL2).
- **WL2. In the player** the line is the band's first line while the band shows, as words, taking no focus, so the player's press limits hold. With nothing on screen the picture is left alone.
- **WL3. The line is a control** that opens the account menu (09, Layout), focused with the ring round the whole line.

| # | From | Up | Down | Left, Right | Select | Back |
|---|---|---|---|---|---|---|
| WL4 | The line | The current tab; on a page without a top bar, — | The page's last focus, else its opening place | — | The account menu, as AM1 | As from the page's first line |
| WL5 | A page's first line | The line | — | — | — | — |

- **WL6.** Closing the account menu opened from the line returns focus to the line, or to the account button if the line has gone (Stop watching with others).
- **WL7.** TalkBack reads the line when it appears, and before the page's content.

While watching with others, from Home's opening focus: go to Films 4 (Up twice, Right, Select); show the history again 4 (Up, Select, Down, Select); open Settings 5 (Up, Select, Down twice, Select). Through the account button the counts are one Up more than screen 09's.

## While going straight

Screen 09's line after going straight begins, on the next Home only.

- **GS1.** It sits between the plate and the first row: `who.straightLine`, then three buttons, Watch with others, Ask who's watching each time and Close. Focus still opens on Continue watching, so Resume stays 1 press.
- **GS2.** Up from the first row reaches the line's first button; Left and Right move along the three; Up from the line reaches the current tab; Down returns to the row's last focused card.
- **GS3.** Watch with others acts in place (AM4); Ask who's watching each time brings the question at once (09, B9); Close removes the line. After Watch with others or Close, focus returns to the first row's last focused card. The line never returns (09).
- **GS4.** While it shows, everything reached by Up from the first row is one Up further: go to Films 4, the account menu 7.

## Coming back

The question comes back at the moments screen 09 lists (B7). On the TV:

- **CB1. Put away** means Octave is no longer in front: the Home button, another app, the TV asleep or off, and another input where the TV reports it. The TV's screensaver, Ambient Mode, is not put away: Octave stays the app behind it, and the 30 minutes of B7 keep counting under it. Android TV starts Ambient Mode after 10 minutes without a press, and Octave holds it off only while a film the viewer started is playing ([Ambient Mode](https://developer.android.com/training/tv/playback/ambient-mode); TV-BU and TV-BY in [TV app quality](https://developer.android.com/docs/quality-guidelines/tv-app-quality)). Where Octave can't tell Ambient Mode from being put away, it treats it as put away, so the Home button always brings the question back. Approved, with CB1a and this fallback.
- **CB1a. Waking from the screensaver.** Within Ambient Mode's own 30 minutes, the TV returns to Octave: its first frame is the page as it was, or Who's watching? if B7's 30 minutes ran out under the screensaver. After that, the TV goes to its own Home screen, and opening Octave again asks (CB3).
- **CB2. As it is put away,** in this order: a film playing pauses and its place is reported; the media session ends and its title and artwork are cleared; the screen is covered with the plain ground, so a picture kept for recent apps holds nothing of anyone. Android TV already asks a video app to pause when the viewer leaves ([TV-NP](https://developer.android.com/docs/quality-guidelines/tv-app-quality)).
- **CB3. On return,** the first frame is Who's watching?, focus on the person who was watching (on their Options if they were watching with others). Choosing them returns to the page and focus they left; from the player, to the paused picture with the band shown ([player](player.md), P3).
- **CB4.** A TV that goes straight never asks: it returns to the same screen and focus (G6), the player paused.
- **CB5.** Back on the question that came back leaves Octave (09, B15).

## Still here?

- **SH1.** After 29 minutes 40 seconds without a press while no film plays (a paused film counts as not playing), a centred dialog over the page and its scrim: "Still here?", `who.stillHereBody`, and Keep going, focused with the ring. With Ambient Mode at its default, it is drawn under the screensaver, so it is seen only on a TV whose screensaver is off or starts later; the key that wakes the screensaver is the system's and does not count as Keep going.
- **SH2. Any key keeps going:** a direction, Select, Back, a media key. That press does nothing else: Back doesn't step back and Play/Pause doesn't play. The Home button is the system's; it puts Octave away (CB2).
- **SH3.** Without a press for 20 seconds, the question comes back (CB2, CB3).
- **SH4.** The words don't count down, and nothing in it moves. TalkBack reads it at once.
- **SH5.** At large text the dialog grows to its words' height, within the safe area.
