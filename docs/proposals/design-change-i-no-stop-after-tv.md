# Proposal: design change I, no Stop after on the TV's show page

**Platform: Android TV.** Phones and the web keep Tonight and their own text. Status: approved (octave#545). Its shared text changes nothing until it merges. Tracked in octave#545.

## What is wrong or missing

- Choosing how many episodes to play is parked (octave#545). It may come back later as an optional setting, off by default.
- The TV's show page ships with Resume or Play, Audio and Subtitles, and episodes play on, one after another, after the player's countdown.
- The player's sleep timer is unchanged, "Stop after this episode" included.
- The shared screens (as merged by #550) and the TV supplement still give the TV a Stop after row, its keys, its words and its press counts.

## The exact new text

Links in the quoted text are written from this proposal; in place, they point to the same files from the edited document.

### Screen 03, `screens/03-seasons-and-episodes.md`

**Commonest tasks.** Delete the row "Stop after two episodes". Replace the row "Turn subtitles on | 6 | Down three times to Subtitles, Select, Down, Select" with:

> | Turn subtitles on | 5 | Down twice to Subtitles, Select, Down, Select |

**Layout.** Replace "Stop after (B19), Audio and Subtitles as choice rows, each giving its value." with:

> Audio and Subtitles as choice rows, each giving its value.

**States.** Delete the `stop-after` row.

**Behaviours.**

- In B4, replace "the action, Stop after, Audio and Subtitles" with "the action, Audio and Subtitles".
- In B17, replace its TV cell "— (the TV has Stop after, B19)" with "—".
- In B18, replace its TV cell "— (B19)" with "—".
- Delete B19 and B20.

**Words.** Delete the row "Stop after (TV)".

**Accessibility.** Delete "On the TV, Stop after is a menu button named with its value ("Stop after, 2 episodes"), and its choices are radio items, each read with where it stops." In the paragraph after the large-text bullets, replace "episode 6 of this season takes 8, episode 2 of the next season 8, and marking the episode in progress 9" with "episode 6 of this season takes 7, episode 2 of the next season 7, and marking the episode in progress 8".

### Screen 07, `screens/07-player.md`

In the band, delete "; on the TV, "Stops after episode 5", or "Stops after season 3, episode 1" (B20)".

### Components, `components.md`

**Band.** Delete " (on the TV, "Stops after episode 5")".

### The TV supplement, `tv/browse.md`

**SP1.** Replace "then Stop after, Audio and Subtitles as choice rows" with "then Audio and Subtitles as choice rows".

**SP2.** Replace the whole rule and its sub-bullets with:

> - **SP2. Episodes play on.** There is no Stop after on the page: after the episode the action plays, the next one plays after the player's countdown (07, B13 and B14). The player's sleep timer still offers "Stop after this episode" ([player](../design/tv/player.md), T4).

**Keys.** In SP6, replace the Down cell "Stop after" with "Audio". In SP7, replace "Stop after, Audio, Subtitles" with "Audio, Subtitles".

**Counts.** Delete the row "Stop after 2 episodes". Replace these rows:

> | Episode 6 of this season | 4 | Right, Down twice, Select | 7 |
> | Episode 2 of the next season | 6 | Right, Back, Right, Down twice, Select | 7 |
> | Subtitles on | 5 | Down twice, Select, Down, Select | 5 |
> | Read episode 6's description | 3 | Right, Down twice | 6 |
> | Mark episode 4 as watched | 5 | Right, Right to More, Select, Down, Select | 8 |

### The TV supplement, `tv/player.md`

- In the band's first bullet, replace "with "Stops after episode 5" when the viewer set it" with "with "Stops after this episode" when the sleep timer is set to it".
- Delete T6.
- Replace T7 with:

  > - **T7.** Next episode clears "Stop after this episode".

### The TV supplement, `tv/status.md`

**Approved decisions.**

- In the sleep timer's row, replace "The player's two Playback choice lists, unchanged by T6" with "The player's two Playback choice lists".
- Replace the row "One Stop after choice…" with:

  > | No Stop after row on the TV's show page: Resume or Play, Audio and Subtitles; episodes play on after the player's countdown; the sleep timer unchanged | Browsing, SP1, SP2; the player's T4 |
- In the title pages' row, delete ", except how Stop after shows its times", and replace "SP1 to SP13" with "SP1 to SP13 (SP2 as design change I gives it)".

**Not approved.** Delete the opening item "**how Stop after shows its times**…, so keep it apart and easy to change;", and the items "the sleep timer's list with no choice checked while the page's stop is set (T6)," and "how a later stop survives Next episode (T7),".

**For the web session.**

- End the bullet on design changes F, G and H at "They are approved." (deleting ", except how Stop after shows its times; their shared text is merged by the web session, which owns those files").
- In the next bullet, replace "the TV's Stop after uses its own keys" with "the TV has no Stop after on the show page".

**For the Product Owner.** Delete the bullet "The show page's Stop after leaves the approved sleep timer list unchanged…".

**Open.** Replace the row "How Stop after shows its times" with:

> | Choosing how many episodes to play | Parked; it may come back as an optional setting, off by default |

## What it affects

- **The TV:** the show page as above. The player's sleep timer list, its keys and its counts don't change.
- **Phones and the web:** nothing. Tonight (screen 03, B17 and B18) and `player.stopsAfter` stay as they are.
- **Words:** the TV no longer uses `heading.stopAfter`, `stopAfter.off`, `stopAfter.playsOn`, `stopAfter.offHelp`, `stopAfter.thisOne`, `player.stopsAfterEpisode` and `player.stopsAfterSeasonEpisode`. They stay in `shared/words/` until the web session decides whether any client needs them.
- **No new words, tokens or icons.**
- **Pictures:** the drawn show-page pictures still show the Stop after row; they are kept outside the repository and need redrawing before they go on the issue.
