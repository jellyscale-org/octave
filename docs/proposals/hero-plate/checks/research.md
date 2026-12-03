# Research: Home's plate without repeating the card, its trailer, and the rows below it

**Platform: shared** (Android TV first; phones and the web checked). The research behind design change for octave#518: two rounds on the plate's picture, a deeper report on a cinematic plate without repetition, and a report on how many rows Home can show. Each finding carries its source's strength; anything not confirmed is marked unverified. Dated 2026-12-03. Where a section recommends a design, the decided design is in the proposal, not here.

## Round one: the plate's picture

- **Where the repeat comes from (strong; read in this repo).** `docs/design/screens/05-home.md` B4 and line 31 put the focused title's picture on the plate; `foundations.md` §6 gives the plate the same 16:9 picture as Continue watching's wide cards, the poster whole when there is no 16:9 picture (the same picture as a poster row's card), and a type card when there is none (the card's own type card). So the plate repeats its card in all three cases. On phones and the web the lead's title is left out of the rows, so it does not repeat there.
- **jellyscale (strong for today, plans unverified).** The published v1 operations (`internal/contract/v1/operations.json`) have no picture field yet. The server keeps one picture per title, chosen from images named after the file, `<name>-poster` or `poster` (`internal/collection/pictures.go`), so today that is usually a poster. Backdrops, logos and season and episode pictures are planned but not built (task "Titles show the synopses, artwork and people kept in files beside them", status todo). No separate 16:9 card picture is planned, so a backdrop would still serve both the wide card and the plate. Pictures made from frames come only as short-lived links (§6).
- **Platform guidance.** Android TV's Immersive list (developer.android.com/design/ui/tv/guides/components/immersive-list; strong, primary) shows the focused title's 16:9 background picture large beside a content block, with a scrim. That supports a picture on the plate, conflicts with §6's rule against scrims, and says nothing about repeating the card or about titles with only a poster or no picture. Apple tvOS: no primary source found (unverified).
- **Comparable apps (moderate to weak).** Jellyfin Android TV shows the focused title's backdrop behind its rows, blurred while browsing and sharp on the title's page; it has an off switch and sometimes skips the blur on weaker devices (jellyfin-androidtv issue 4716, discussion 4249). Infuse puts backdrops on its row cards, and users asked for the cards to use their thumbnail picture instead (Firecore forum). From memory, unverified: Netflix, Prime Video, Disney+ and the Apple TV app pair a card picture with a different textless key art plus a title logo in the hero, and Plex tints the background with colours from the artwork.
- **Option 1, words only.** The plate shows the title, facts, reason and note, with no picture. Pros: no repeat in any of the three cases, nothing to load when focus rests, the least memory, more room for 200% text and large text. Cons: moves away from Android TV's pattern and the plate looks less cinematic; only testing shows whether viewers miss the picture at 3 m.
- **Option 2, a different kind of picture.** The plate shows the backdrop when the card shows a poster; it uses a logo or no picture when the card already shows the backdrop, and no picture when the title has only a poster or none. Pros: matches the guidance and the large apps. Cons: depends on backdrops and logos that are not built yet and are rare in home libraries, has three cases to explain, decodes two pictures, and the plate jumps between a picture and no picture as focus moves.
- **Option 3, a colour from the picture.** The plate takes a flat tint taken from the card's picture, the way type cards take theirs, and shows its words on it. Pros: always available, one small decode or a value stored with the title, stays consistent. Cons: says little about the title, every tint has to keep text at 4.5:1, and a blur or gradient would break §6.
- **Option 4, logo or set title.** The plate shows the title's logo when it has one, and otherwise its title set large in the display face. Pros: tells the viewer which title it is without repeating the card, and the decode is small. Cons: logos are rare in home libraries, so most plates fall back to set text; the logo needs an accessible name; a mix of logos and set text looks uneven.
- **Costs, accessibility and what only testing answers.** Every option that drops the plate's picture removes the per-dwell fetch and the one wide decode B4 and §6 budget for, and leaves only the words to crossfade. The plate is not focusable and the card carries its name, so the plate's picture is decorative. Only testing answers: legibility at 3 m, whether viewers miss the picture, jank and memory on the low-memory box, and what share of real libraries have backdrops and logos.

## Round two: what current products do, and what pictures will exist

Platform: Android TV first (the plate); phones and the web already leave the lead's title out of the rows. Requirement: jellyscale-org/octave#518. Round one is `2026-12-03-hero-artwork.md`; this note closes its gaps and does not repeat it.

Strength key: **strong** = primary source, current; **moderate** = primary but old, indirect or company-reported; **weak** = second-hand, forum or inference. "Old" = older than two years (before December 2024).

### 1. What current products do when a card is focused

| Product | What the focused card does to the top of the screen | Source, date | Strength |
|---|---|---|---|
| Netflix (TV, 2025 redesign) | The focused card itself widens from a poster to a 16:9 card with a **different** picture (landscape key art with the title logo), and the facts and synopsis appear under it. No separate plate repeats it in the published screenshot. | Tudum, "Netflix Is Getting a New Look" (7 May 2025), screenshot viewed first-hand; about.netflix.com press release (7 May 2025): information "front and center" while browsing | strong for the screenshot; the top billboard's behaviour is not shown (unverified) |
| Apple TV app (tvOS 26) | Rows switched to vertical poster art; the published frame shows rows with the focused poster raised and its genre under it, and no plate repeating it. | Apple Newsroom, 9 June 2025, poster frame viewed first-hand; AppleInsider hands-on (second-hand) | strong for rows; hero behaviour unverified |
| Prime Video | A "hero rotator" at the top plays video on living-room devices as you browse. | aboutamazon.com, 23 July 2024 | moderate (old, promotional) |
| Disney+ | Autoplaying video in the home carousel; rows moved to "cinematic poster-style artwork". | disneyplus.com article (Nov 2025, updated Jan 2026); autoplay from heise and FlatpanelsHD (second-hand, Oct 2025) | moderate |
| Plex (new TV app) | Blurred background of the focused item; tile video previews on TV; an "ambient background gradient" on iOS. Release notes fix "Focused element still shown in blurred background", "Moving focus between tiles felt sluggish on low-performance TVs" and "The sponsored label ... was hard to read over bright artwork". Some users report the new Android TV app is harder to read. | Plex beta release notes (21 Sep 2026, first-hand); blur fix seen only as a search snippet; Reddit (weak) | moderate |
| Jellyfin Android TV, Infuse | As round one; Infuse support says it does not show episode-specific artwork on its Home screen. | Firecore community (undated in snippet) | weak |
| Kodi (Estuary) | Fanart as the background; `clearlogo` is a standard art type "overlaid images or video". | kodi.wiki Artwork types, Estuary settings (pages undated) | moderate |
| Google TV | No primary source found for focus behaviour on its home screen. | — | unverified |

**Reading.** The large services have moved away from a picture that repeats the card: Netflix makes the card itself the hero with a *different* picture and puts the words beneath it; Apple and Disney+ lean on poster rows; Prime Video and Disney+ fill the top with video. No current product found shows the focused card's own picture again, large, above it. None of these is an approved Octave pattern: card growth and autoplay both break `motion.md` ("Nothing scales or slides when focus moves"; "Nothing plays ... unless the viewer asked").

### 2. Platform guidance (primary)

- **Android TV, Immersive list** (developer.android.com/design/ui/tv/guides/components/immersive-list; page date not shown; strong). The anatomy pairs a *poster* card with a separate 16:9 *background image* and a content block; "When a card is in focus, a corresponding background image is displayed"; 16:9 "whenever possible"; subject top-right, "avoid using full screen crop". It also uses a "cinematic scrim" and scales the focused card 1.1, which Octave's foundations forbid. It supports a *different* picture on the plate; it says nothing about titles without one.
- **Apple tvOS HIG** (developer.apple.com, JSON of "Designing for tvOS", "Focus and selection", "Images", "Layout", "Motion", "Top Shelf"; strong). No in-app hero or backdrop component. Relevant rules: "Deliver beautiful, edge-to-edge artwork"; "In apps, generally avoid adding motion to UI interactions that occur frequently" and "Make motion optional" (Motion, change log to Sept 2025); focus "gently highlight[s] and expand[s]" items (parallax), which Octave does not use. Top Shelf's "carousel details" (full-screen imagery plus title and plot) is a system surface, not app guidance.
- **WCAG 2.2.2** (via NN/g, Mar 2024; strong for the rule): moving content over five seconds needs a way to pause or stop it.

### 3. Research on artwork, repetition, glance and motion

- **No study found** that measures a hero repeating its focused card's picture, or a text-only TV preview. What follows is indirect.
- **Repetition lowers attention.** "When users have seen the same image many times, they are more likely to overlook it" (NN/g, Using Imagery in Visual Design, 2023; moderate, web context). Users ignore decorative images and attend to information-carrying ones (NN/g eyetracking, 2010, updated 2026; zig-zag study 2017; moderate, old, web).
- **Artwork drives browsing, most for unfamiliar titles.** Netflix's 2014 research: artwork over 82% of focus while browsing, 1.8 s per title (about.netflix.com, May 2016; moderate, old, company-reported). Personalised artwork helped most "where the member had no prior interaction with the title", and changing a title's picture can "reduce recognizability" and "confuse people" (Netflix TechBlog, Dec 2017; moderate, old). For Octave: the card's picture is what does the browsing work and should stay stable; Continue watching titles are familiar by definition, so their plate gains least from any picture (inference).
- **Complementary evidence.** The same 2017 post says artwork's effect depends on the other evidence shown (synopses, trailers) and argues for assets that "highlight complementary aspects" (moderate). Supports a plate that adds what the card lacks, in words or in a different picture.
- **Motion and video.** NN/g: avoid autoplaying video, moving elements read as ads, give users control (Homepage principles, Mar 2024; Video usability; moderate). Apple's motion rule above (strong).
- **Readability over pictures** is a live problem elsewhere: Jellyfin users asked for blur toggles (round one), Plex fixed labels unreadable over bright artwork (Sept 2026). Octave already avoids it by never printing on artwork.

### 4. What pictures will exist

- **jellyscale (strong, read-only from its repo at `fc02dad0`).** Today one picture per title, from `<name>-poster` or `poster` (`internal/collection/pictures.go`). JS-330 (todo) will read poster, backdrop, logo, and a season's and an episode's own picture from files beside the media. JS-331 (todo, off until the operator turns it on) fills gaps from TMDB, fetched and served by jellyscale; TMDB data is refreshed within six months. Pictures made from a film (chapter pictures, posters made from frames) come only through short-lived links to a signed-in app (D-20261128-picture-access), and chapter pictures sit in the stage 5 placeholder JS-327.
- **TMDB offers (strong, developer.themoviedb.org).** Films: backdrops, logos, posters (`/movie/{id}/images`, page updated Oct 2025). Shows: backdrops, logos, posters; episodes: stills (`tv-series-images`, `tv-episode-images`). Each image carries a language tag; the reference example has many backdrops with no language (`iso_639_1: null`) and others tagged. That a null tag means a textless picture is TMDB community convention (unverified).
- **How common (unverified).** TMDB publishes no coverage statistics that I found. Its robots.txt disallows AI agents, so I took no sample (one popular film's page, read before checking, listed 116 backdrops, 78 logos, 165 posters: not representative). Coverage for obscure, older or foreign titles stays an open question.
- **Round one's "backdrops and logos are rare in home libraries" only partly holds.** Radarr's Kodi metadata writer saves every cover type it has, named by type (poster, fanart, clearlogo; `XbmcMetadata.cs`, `MediaCoverTypes`), and Sonarr's writes series and season poster, banner and fanart, and episode `-thumb` images (`XbmcMetadata.cs`), each behind a setting whose default I did not check. So libraries managed by these tools, or by Kodi or Jellyfin saving artwork beside the media, often carry backdrops (as `fanart`) and sometimes logos; hand-made libraries likely don't (inference). With JS-331 on, a matched film will usually have a backdrop (inference from TMDB's model; unverified share). **Until JS-330 ships, every title is poster-only.**

### 5. Memory and speed on a low-memory Android TV

Figures use Android's 4 bytes per pixel for `ARGB_8888` (developer.android.com, "Optimize bitmap memory"; strong). A software bitmap also keeps a GPU copy; a hardware bitmap keeps only that copy, which still counts toward Android vitals' bitmap metric (same page; Glide's hardware bitmaps page, 2018; strong).

| Plate picture | One decoded picture | During a crossfade (two) | Share of the 200 MB anon + graphics gate |
|---|---|---|---|
| None (words only) | 0 | 0 | 0 |
| Today's plate, 576 × 324 (`sys.size.plate-width`) | 0.71 MiB | 1.4 MiB (2.8 MiB if software) | about 0.7–1.4% |
| Full-width 1920 × 1080 | 7.9 MiB | 15.8 MiB (31.6 MiB if software) | about 8–16% |
| Full-width plus a blur pass | add about one more full-screen buffer (estimate; depends on implementation, unverified) | | |

For scale: one 216 × 324 row poster is 0.27 MiB, so today's plate costs about 2.7 posters and a full-width plate about 29. Each dwell also fetches and decodes one picture; decode time on the low box is unmeasured. A server-resized picture at the slot's size avoids the "oversized decode" waste Android names (decoding wider than the view costs the square of the ratio). The plate's cost is small at its current size; it becomes material only if it grows to full width, blurs, or plays video.

### 6. Options, including new ones

Judged against `principles.md`, `foundations.md` §2 and §6, `motion.md`, and the AGENTS.md TV gates (24 px text, 3 px focus, 280/200 MB, reduced motion, three flashes a second).

| # | Option | Fits Dark room? | Evidence | jellyscale | Verdict |
|---|---|---|---|---|---|
| 1 | **Words only** | Yes; frees 576 px for the words | Indirect support (repetition, familiar titles); against: Apple's "edge-to-edge artwork", Android's immersive list | Nothing new | Keep, as the base |
| 2 | **The other picture** (backdrop when the card shows a poster) | Yes, if shown whole | Android immersive list's anatomy; Netflix 2025 swaps poster for landscape art on focus | JS-330/331 | Keep, as an addition |
| 3 | Colour wash from the poster | **No**: "one neutral near-black ground with no tint"; every tint needs a 4.5:1 check | Plex and Jellyfin readability complaints | Nothing, or a stored colour | Drop |
| 4 | Logo, else set title | Partly: a logo is a picture with words; many logos are dark and can't meet 4.5:1 on near-black, so it fails the contrast gate unchecked | Kodi and TMDB carry logos; no usability evidence | JS-330/331 | Drop; the plate already sets the title in Geist Serif |
| A | **Context plate** (untested idea): the plate carries what the card can't: the episode's own name and line, time left and "ends at", the pick's reason in full, the note, and later the people in it | Yes; extends principle 8 (tonight, in clock time) and 7 (every row says why) | Netflix 2025 put synopsis, runtime, awards, cast "up-front while you browse" (strong that they did; no published result) | People need JS-330; the rest is served or planned | **Recommend** |
| B | **A picture of your place** (untested idea): for a show in Continue watching, the next episode's still; for a film, later, the chapter picture nearest where you stopped | Yes; differs from the card's picture; fits "one press to your place" | None found; spoiler risk from next-episode stills | Episode stills: JS-330 files or TMDB via JS-331; chapter pictures: stage 5, short-lived links | Recommend for episodes once served; the film frame stays a later idea |
| C | Card grows into the hero (Netflix-style) | **No**: "Nothing scales or slides when focus moves"; "a focused card's words don't change" | Strongest current-industry signal | Nothing new | Drop unless the owner reopens the motion rule; note B17 already merges card and plate at large text |
| D | Short silent preview after dwell | **No** by default: "Nothing plays ... unless the viewer asked"; previews are opt-in and only on a title's page; a second video decoder on the low box | NN/g against autoplay; WCAG 2.2.2 | Trailers are not planned | Drop |
| E | Ambient blurred colour field | **No**: tint and blur; extra full-screen buffer | Plex and Jellyfin: readability, sluggish on weak TVs | Nothing | Drop |

### 7. Recommendation

**Words own the plate; a picture appears there only when it is a different picture from the focused card's.** One rule, per card kind:

| Focused card shows | Plate picture | When missing |
|---|---|---|
| A poster (poster rows) | The title's wide picture (backdrop), whole, textless where jellyscale can tell | None |
| A wide picture (Continue watching), an episode | That episode's own still | None |
| A wide picture (Continue watching), a film | None (later, possibly the chapter picture at your place) | — |
| A poster in a 16:9 slot (poster-only title on a wide card) | None | — |
| A type card (no picture) | None | — |
| An action card | None (as B4 today) | — |

- **The plate's words don't move.** The words column keeps its width and place whether a picture is there or not; the picture sits at the trailing side and, when absent, that side is plain ground. Only the picture appears or goes, with the existing crossfade (instant under reduced motion). This keeps every plate looking finished when, as today, every title is poster-only.
- **The words become the context plate (option A):** title in Geist Serif, what it is, the place line with time left and "ends at", the episode's own name for a show, the pick's or score's reason, the note, and people once served. Every fact the card already shows in its caption is the plate's lead-in, not its whole content.
- **Never the poster on the plate:** a poster there reads as another, larger card in a screen of poster rows (inference; untested).
- **No logos, tints, blur, scaling or autoplay** (sections 6 and 2).
- **Today, with jellyscale's posters only, this is option 1 everywhere.** The rule adds pictures as JS-330 and JS-331 arrive, with no layout change.

Changes to approved documents this needs (for a proposal, not made here): `05-home.md` line 31, B4 and the `poster-only` state; `foundations.md` §6's row "Wide picture ... the plate above Home's rows" and "Poster in a 16:9 slot ... the plate".

**What it needs from jellyscale** (to file as `from:octave` requests after review; nothing posted):
1. In the contract, each picture named by kind (poster, wide picture, episode still, later chapter picture), with absence stated, so the app can choose "the other picture" without guessing.
2. JS-330 to read the names common tools write beside media: `fanart` and `backdrop` for a wide picture, `<episode>-thumb` for an episode still, alongside `poster` (Radarr and Sonarr writers above).
3. JS-331 to fill episode stills and prefer textless backdrops when TMDB marks them so.
4. Pictures offered at about the slot's size (576 × 324 on the TV canvas), so the TV never decodes a 4K backdrop for a small plate (whether jellyscale resizes: unverified).
5. Later, a chapter picture near a viewer's place through the short-lived links of D-20261128-picture-access, only if the seat test supports the idea.

**Risks.** The plate may feel less cinematic than the "top-tier" goal; the words-only plate departs from Android's immersive list; a mixed plate (picture on some titles) may read as uneven; episode stills can spoil; the context plate needs more lines, which must keep 24 px and fit under the safe area (B17 still takes over at large text); textless-backdrop detection depends on a TMDB convention.

### 8. What only testing answers, and how

Run on the owner's TV from the sofa, with the owner's word for that run, release-like builds, the room lit as for an evening film. Use the owner's own library (nothing committed) plus a fixture library that has backdrops and episode stills.

**Compare three plates behind a debug-only switch** (never in a release build): (C) today's plate, repeating the card, as control; (1+A) words-only context plate; (2+A+B) the recommended rule with pictures.

**Tasks, each variant, in rotated order:**
1. Resume what you were watching (presses, seconds).
2. Rest on a title in Recently added for three seconds, then look away: say its name, what it is, and for Continue watching how long is left and when it ends (glance recall).
3. Find something that ends before a stated time.
4. Hold Right along a row for five seconds; say whether anything flickered, distracted or looked broken.
5. After all three: which plate would you keep, and did anything feel missing?

**Measure on the low-memory box,** three runs each: `dumpsys meminfo` total and anon + graphics after scrolling through Home; janky frames with a key held through Home; time from dwell to plate settled.

**Pass:**
- Words-only (1+A) passes if glance recall is at least as good as the control in at least 9 of 10 trials, no viewer calls the plate empty or broken, and no task is slower than the control.
- The picture rule (2+A+B) passes if it adds no jank beyond the provisional 8% low-box target, keeps memory within 280 MB total and 200 MB anon + graphics, shows no flicker in the held-key run, and viewers do not report the picture-or-no-picture switch as uneven.
- If both pass, choose by stated preference; if words-only passes and the rule doesn't, ship words-only and drop pictures from the plate.

**Also measure, once JS-330 and JS-331 run on the owner's library:** the share of titles with a wide picture and of episodes with a still. If most titles lack one, the picture rule adds little and words-only is the whole answer.

## Deeper round: a plate without repeating the card

Octave's TV plate can be cinematic without repeating the focused card's picture. The way to do it is to treat the plate as **a film's title card, not a second picture frame**. Set the title large in Geist Serif on the raised tone, with a credits-style billing line, a programme note and the clock-time line. Add a picture only when it is **a different picture from the card's**: the title's 16:9 backdrop beside a poster card, or an episode's own still beside a Continue-watching card. Every other case gets type alone, including every title that has only a poster or no picture. The industry's own fixes for repetition are motion (trailers, autoplaying scenes) and a second art type (backdrop or fanart behind poster cards). Octave's Calm principle and dark-room rules exclude motion. The second art type is real but uneven: about **40% of the whole TMDB catalogue has a backdrop, against about 93% of popular shows**, and jellyscale today serves **one picture per title, usually a poster**. So the type composition has to carry the cinematic feel by itself on most plates for now. It also has the best fit with Octave's rules: near-zero memory, contrast and 24 px text by construction, and nothing that can flash. The evidence that type can feel cinematic comes from editorial services and title-design practice, not from TV usability studies. Whether viewers at three metres read a type-led plate as "cinematic" or "empty" is the central question only a sofa test can answer.

### Today every plate repeats its card, and the server can't yet offer anything else

The repetition is built into the approved design. Home's plate takes the focused title's 16:9 picture, which Continue watching's wide cards also use. A poster-only title gets the poster centred in the 16:9 slot, the same picture as its poster-row card. A title with no picture gets the same type card the row shows (`docs/design/screens/05-home.md` B4; `docs/design/foundations.md` §6). So the plate repeats in all three cases.

jellyscale can't yet supply an alternative. Its published v1 operations carry no picture field. The server keeps one picture per title, taken from `<name>-poster` or `poster` beside the file (`internal/collection/pictures.go` in the jellyscale repository). Reading backdrops, logos, and season and episode pictures from files beside the media is planned but not built ([JS-330](https://github.com/jellyscale-org/jellyscale/blob/main/tasks/tasks/JS-330.json)). Filling gaps from TMDB is also planned, **off by default** and turned on only with the operator's own key, with the server fetching and serving the pictures itself ([JS-331](https://github.com/jellyscale-org/jellyscale/blob/main/tasks/tasks/JS-331.json)). No fanart.tv source is planned. That rules out clearart, character art and 4K backgrounds unless they already sit beside the media.

Pictures made from the film itself have a different status. Chapter images, trickplay frames and posters generated from frames are served only through **short-lived links** to signed-in apps, while posters, backdrops and logos are public and cacheable at content-addressed URLs ([jellyscale picture-access decision](https://github.com/jellyscale-org/jellyscale/blob/main/tasks/decisions/D-20261128-picture-access.json)).

Once JS-330 and JS-331 land, coverage follows TMDB's popularity skew. A third-party profile of 1.27 million TMDB titles found a **poster on 80.5% and a backdrop on only 40.5%** ([Mostly Right dataset profile](https://mostlyright.md/datasets/movies-with-plot-summaries-and-ratings-since-1887/tables?table=movies&view=columns)). Among the 10,000 most popular shows only **6.8% lack a backdrop** ([Kaggle TMDB TV dataset](https://www.kaggle.com/datasets/riteshswami08/10000-popular-tv-shows-dataset-tmdb)). Letterboxd says most films on its platform lack a usable default backdrop under its textless, ≥1920×1080 rule ([Letterboxd support](https://support.letterboxd.com/hc/en-us/articles/17905163503247-Why-is-there-no-backdrop-image-showing-for-a-film)). Hero-quality backdrops are scarcer still.

Title logos are newer and probably rarer. TMDB added them only from December 2020 ([TMDB Talk](https://www.themoviedb.org/talk/5b8effd792514173b2000bb9)). No figure was found for logo or episode-still coverage. Libraries managed by Radarr, Sonarr, Kodi or Jellyfin often have `fanart` and episode `-thumb` files written beside the media. Hand-built libraries mostly don't (inference from those tools' writers and [Jellyfin's local image provider](https://github.com/jellyfin/jellyfin/blob/master/MediaBrowser.LocalMetadata/Images/LocalImageProvider.cs)).

The practical consequence: **any plate design must look finished when the title has only a poster.** On a default jellyscale install, that is every title.

### Big services buy "cinematic" with motion; library apps with a second art type

The large services stopped repeating the card mainly by putting **footage** in the hero. Max plays a preview at the top of Home when a title with a preview is focused, with switches to turn video and audio off ([TV Tech](https://www.tvtechnology.com/news/max-updates-homepage-user-interface)). Netflix's 2025 TV redesign brings synopsis, runtime, awards, Top 10 history and cast up front while browsing, and autoplays previews ([Netflix Tudum](https://www.netflix.com/tudum/articles/netflix-new-tv-layout)). Netflix concedes that some older TVs can't autoplay at all and fall back to stills ([Netflix Help](https://help.netflix.com/en/node/2102)). Apple's TV app autoplays background video ([Apple Support](https://support.apple.com/guide/tvapp/control-autoplay-for-videos-and-sound-atvbd0b95e5d/web)). None of these documents what the hero shows for a title without a preview, which is exactly Octave's common case.

Reception is the strongest evidence here, and it argues against motion. Viewers criticised the Netflix redesign as overly kinetic, and one reader reported motion sickness ([TechRadar](https://www.techradar.com/streaming/the-new-ui-is-borderline-unusable-netflix-subscribers-are-still-complaining-about-the-app-re-design-and-im-100-percent-with-them)). Netflix had already added an autoplay opt-out in 2020 after complaints ([Variety](https://variety.com/2020/tv/news/netflix-autoplay-turn-off-1203495489/)). A tvOS 26 review faulted text placed on posters and glass controls that are hard to see over video ([Six Colors](https://sixcolors.com/post/2025/06/tvos-26-brings-minor-additions-and-weird-priorities/)). Netflix reports that its own tests favoured the redesign but publishes no numbers ([The Verge](https://www.theverge.com/news/709342/netflix-says-people-like-its-new-tv-interface)).

The standards point the same way. WCAG 2.2.2 requires a pause, stop or hide control for anything that starts by itself and moves for over five seconds ([W3C](https://www.w3.org/WAI/WCAG22/Understanding/pause-stop-hide.html)). WCAG 2.3.3 links motion triggered by interaction to vestibular harm and recommends honouring the system's reduce-motion setting ([W3C](https://www.w3.org/WAI/WCAG22/Understanding/animation-from-interactions.html)). Apple's guidance is to make motion optional and to avoid it on frequent interactions ([Apple HIG: Motion](https://developer.apple.com/design/human-interface-guidelines/motion)).

Media-library apps avoid repetition through **different art types** instead. Jellyfin's Android TV app shows all of the focused item's backdrops, or its parent show's. It **never falls back to the poster**: with no backdrop it clears the background, and it offers off, blurred and sharp settings ([BackgroundService.kt](https://raw.githubusercontent.com/jellyfin/jellyfin-androidtv/master/app/src/main/java/org/jellyfin/androidtv/data/service/BackgroundService.kt); [BackdropBehavior.kt](https://raw.githubusercontent.com/jellyfin/jellyfin-androidtv/master/app/src/main/java/org/jellyfin/androidtv/preference/constant/BackdropBehavior.kt)). Kodi's Estuary skin uses the focused item's fanart, otherwise a default, and has a `no_fanart` switch ([Variables.xml](https://raw.githubusercontent.com/xbmc/xbmc/master/addons/skin.estuary/xml/Variables.xml)). Plex's Modern layout showed metadata once at the top, over a **colour field** taken from the artwork. It dropped the text titles under posters because posters already carry the title ([Plex blog, 2021](https://www.plex.tv/blog/choose-your-own-adventure-introducing-modern-layout/)). Infuse sidesteps the question by keeping fanart and logos off Home altogether ([Firecore support](https://support.firecore.com/hc/en-us/articles/4405042929559-Overriding-Artwork-and-Metadata)).

On weak TVs, products **drop** the effect rather than adapt it. Jellyfin can't blur on some devices ([issue #5999](https://github.com/jellyfin/jellyfin-androidtv/issues/5999)), and Plex on webOS loses its background during navigation ([Plex forum](https://forums.plex.tv/t/bug-lg-webos-background-artwork-does-not-appear-during-navigation-title-artwork-also-missing/945691)). A plate that leads with words and treats the picture as optional degrades the same way, on purpose.

Platform guidance supports a *different* picture, not the same one. Android TV's Immersive list pairs a poster card with a separate 16:9 background image. It asks for the subject at the top right, warns against a full-screen crop, and wants 16:9 images that don't look blurry. It also uses a scrim and a 1.1× focus scale, both of which Octave forbids ([Android Developers: Immersive list](https://developer.android.com/design/ui/tv/guides/components/immersive-list)). Netflix's published research is the only company evidence on artwork and choice. Artwork took over 82% of browsing attention, at about 1.8 s per title ([Netflix](https://about.netflix.com/en/news/the-power-of-a-picture)). Changing a title's image can hurt recognition, and an image's effect depends on the complementary evidence around it, such as synopses ([Netflix TechBlog](https://netflixtechblog.com/artwork-personalization-c589f074ad76)). **No published study compares a hero that repeats the card with one that doesn't, or a type-led TV hero with a picture hero.**

### Eight directions, ranked by evidence and fit

Evidence strength follows the notes' key. **Strong** means a primary source with method, or a binding standard. **Moderate** means primary guidance or a company report without method. **Weak** means second-hand reports, concepts or inference.

| Direction | Poster-only or no picture | Evidence and strength | Fit with Octave | Verdict |
|---|---|---|---|---|
| **1. Title-card plate**: title in Geist Serif, large, on the raised tone, with a billing line (director, year, running time) | Identical in every case, so it never repeats and never looks broken | Criterion Channel's serif titles with one accent and programme notes ([teardown](https://brands.nickharty.com/criterion-channel), weak, third-party); title designers keeping type separate from imagery ([Art of the Title](https://www.artofthetitle.com/title/the-girl-with-the-dragon-tattoo/), moderate as practice); MUBI concept work ([Devoco](https://www.devoco.studio/work/mubi), weak, concept). No TV reception data | Very high: Geist Serif is already the title-card face; about 0 MB | **Base** |
| **2. Programme note and clock-time line**: why it's here, time left, ends at | Independent of artwork | Netflix put synopsis, runtime and cast up front ([Tudum](https://www.netflix.com/tudum/articles/netflix-new-tv-layout), moderate, no published result); Criterion's programme voice (weak); Android asks to limit reading at 3 m ([Design for TV](https://developer.android.com/design/ui/tv/guides/foundations/design-for-tv), moderate, which pulls the other way) | Very high: Octave's principles that every row says why and that time is given in clock time; must hold 28 px body text and a short measure | **Base**, kept short |
| **3. The other picture**: backdrop beside a poster card; the episode's still beside a Continue-watching episode card | None shown | Immersive list anatomy (moderate); Jellyfin and Kodi practice (moderate, from code); Netflix's complementary-assets framing (moderate) | High, if shown whole and textless; changes the "poster in a 16:9 slot" rule for the plate; episode stills carry spoiler risk | **Add when served** |
| **4. Projection-ratio frame**: the plate's picture area drawn in the film's own ratio, such as 2.39:1 | The empty "screen" could hold the title card | Sundance identity's ratio frame device ([Porto Rocha](https://www.portorocha.com/sundance/), weak for UI) | Medium: holds only if nothing is cropped; needs aspect ratio from the server (unverified whether jellyscale exposes it) | Prototype only |
| **5. Frame from inside the film**: chapter image near the viewer's place | Many libraries have none | None found for a home hero | Medium to low: short-lived links that may never be logged or stored, spoiler risk, dark or blurred frames | Later, if testing asks for it |
| **6. Ambient tint from the artwork** | Falls back to the title-derived tint | Plex's colour field (moderate, old); Android's content-based colour advice; Plex and Jellyfin readability complaints (weak) | Conflicts with "one neutral ground, no tint" (`foundations.md` §2); every tint needs a 4.5:1 check; a hue change on each focus move is motion | Not recommended; proposal needed |
| **7. Title logo (clearlogo)** | Usually missing | Common in Plex, Kodi and Jellyfin heroes (weak) | Low: artwork with words, often dark on dark, so contrast can't be guaranteed; competes with the Geist Serif identity | Reject |
| **8. Motion**: autoplay preview, card growing into the hero, blur or glass | n/a | Spotify's vendor "up to" engagement figures ([Spotify](https://artists.spotify.com/en/blog/canvas-metrics-guide), weak); backlash and WCAG 2.2.2 and 2.3.3 (strong against) | Breaks Calm and "nothing scales on focus"; costs a second decoder or full-screen buffers | Reject |

Memory separates these directions sharply on the low-memory box. Google asks 1 GB TV apps to keep anonymous plus graphics memory at or under 200 MB, with graphics only 30–40 MB. It names full-screen backgrounds and on-device compositing of several images as the main pressure points ([Android Developers: TV memory](https://developer.android.com/training/tv/playback/memory)). At 4 bytes per pixel ([Android: bitmap memory](https://developer.android.com/topic/performance/memory/bitmaps)), sizes work out as follows:

- **Type plate:** about **0 MB** beyond the glyph caches.
- **Today's 576×324 plate picture:** **0.71 MiB**, or 1.4 MiB during a crossfade.
- **Full-width 1920×1080 picture:** **7.9 MiB**, or 15.8 MiB while two are crossfading. That is up to 16% of the gate, before any blur.

A tint extracted from a 64×36 decode costs under 0.1 MB. Its problem is the rule, not the memory. Directions 1 and 2 also meet the remaining gates by construction:

- text stays on solid ground above 24 px;
- contrast is fixed by tokens rather than by whatever a picture happens to be;
- nothing swaps brightness fast enough to approach WCAG's three-flashes rule ([W3C 2.3.1](https://www.w3.org/WAI/WCAG22/Understanding/three-flashes-or-below-threshold)).

### Recommendation: one title card, a second picture only when it adds one

**Make the plate an opening title, not a frame waiting for art.** Every plate carries the same composition in the same place:

- the title large in Geist Serif, in the display colour (a step below primary text, per `principles.md`), on the raised tone;
- one Geist billing line: year, running time and, once jellyscale serves people, director and two or three leads as plain server text;
- the place line in clock time (time left, "ends at"), and for an episode its own name;
- a one-sentence programme note: the row's reason or the note.

Rose stays reserved for "here and now" and never decorates the plate. The words column never moves or changes width.

**Add a picture at the trailing side only when it differs from the card.** It is shown whole, textless where jellyscale can tell, and never under the words:

| Focused card shows | Plate picture |
|---|---|
| A poster | The title's backdrop |
| A Continue-watching episode | The episode's still |
| A wide picture of a film | None |
| A poster in a 16:9 slot | None |
| A type card | None |
| An action card | None |

**Never put the poster on the plate.** In a screen of poster rows it reads as a larger duplicate card. Jellyfin and Kodi make the same choice by showing nothing when no backdrop exists. When there is no picture, the trailing side is plain ground and the title card stands alone, so a poster-only library sees a consistent, finished plate rather than a broken one.

**Keep the transitions calm.** The picture appears only after the existing dwell, with one crossfade, or a cut under reduced motion. The words swap as text. Pictures are requested at the slot's size, so the low-memory box never decodes a 4K backdrop for a 576 px plate.

This needs three things beyond the design itself:

- **A guiding-document proposal.** It would amend `05-home.md` B4, line 31 and the poster-only state, and the "wide picture" and "poster in a 16:9 slot" rows of `foundations.md` §6.
- **`from:octave` requests to jellyscale,** to be filed after review:
  - name each picture by kind (poster, wide picture, episode still), with absence stated;
  - read `fanart`, `backdrop` and `<episode>-thumb` beside media;
  - prefer textless backdrops when filling from TMDB;
  - serve pictures near the slot's size.
- **TMDB attribution.** When jellyscale reports TMDB data in use, the app must show TMDB's logo and the not-endorsed notice. It must also not cache that art beyond six months ([TMDB API Terms](https://www.themoviedb.org/api-terms-of-use)).

The steelman against this is serious. Android's pattern and Apple's call for edge-to-edge artwork both lead with pictures. Netflix's data says pictures do most of the browsing work, and a type-led plate on a top-tier client could read as austere. The counter is that the card already does the picture's browsing work two inches below. The plate's job is to add evidence the card lacks, and type is the only material available for every title today.

### What only a sofa test on a real TV can settle

The research can't answer five things.

1. **Whether a type-led plate reads as cinematic or empty** at about 2.6–3 m. That is the median UK viewing distance, and **about 40% of viewers prefer a dim or dark room** ([BBC R&D WHP 287](https://www.bbc.co.uk/rd/publications/whitepaper287)).
2. **Whether a plate that sometimes has a picture and sometimes doesn't looks uneven** as focus moves along a row.
3. **How large the Geist Serif title has to be to carry the plate**, and how many lines of note fit in the safe area before the large-text layout takes over.
4. **Whether swapping the backdrop picture causes glare or brightness swings** in a dark room. No study measures this.
5. **Real jank, memory and dwell-to-settled time on the low-memory box.**

Run it on the owner's TV with their word for that run, using a release-like build, their own library plus a fixture library that has backdrops and stills, and a debug-only switch between three plates:

- today's repeating plate, as the control;
- the type-only title card;
- the title card with the second-picture rule.

Ask viewers to resume, to recall a title's name, length and end time after a three-second glance, to find something that ends before a stated time, and to hold Right for five seconds and report any flicker. Finish with a stated preference and the question "did anything feel missing?".

On the low-memory box, record over three runs:

- `dumpsys meminfo` anonymous plus graphics after scrolling through Home;
- janky frames with a key held;
- time from dwell to plate settled.

Once JS-330 and JS-331 run on a real library, measure the share of titles with a backdrop and of episodes with a still. If that share is low, the second-picture rule adds little and the title card is the whole answer.

### Conclusion

Octave's constraints forbid the industry's two main ways of making a hero cinematic: footage and pictures under text. The art the server will have is too uneven to depend on. That leaves a choice of where "cinematic" lives. The evidence points to **composition rather than imagery**: the vocabulary of title cards, billing blocks and programme notes that cinema itself uses before a single frame appears. That vocabulary works the same for a famous film with 100 backdrops and a home video with nothing.

This turns the missing-art case from a fallback into the design. It also makes later art an upgrade rather than a dependency: when JS-330 and JS-331 arrive, pictures fill an empty slot without changing the layout. The decision that remains belongs to the sofa test, not to more desk research, since no published study answers it.

## Rows: one row and a peek

Octave's TV Home should show **one complete row of cards plus a deliberate sliver of the next row**, at the card sizes the repository already fixes — **216 × 324 px posters** and **352 × 198 px wide cards** — and should keep the featured area at its current **576 × 324 px picture**. That is the only one of the three candidate layouts that the 1080p canvas actually holds with whole captions inside the safe area, and it is the pattern every TV home screen that could be observed first-hand ships: a complete row with the next row's heading and card tops entering the frame ([Wholphin](https://github.com/user-attachments/assets/62bb1703-abdf-4154-9054-e00b6ceb57b5), [Plex](https://support.plex.tv/wp-content/uploads/sites/4/2018/11/Plex_HTPC-800x447.png), [Jellyfin Android TV](https://play-lh.googleusercontent.com/GnIwgO41kjTzeKovxsKp4UbhSc4UCzWD5ufZp2w3rttnOwnnPPfiOdhSPJwGtA-x-MtVdaF-M52CyKtd1nVFTg=w526-h296), [Prime Video](https://play-lh.googleusercontent.com/6Duk_olYl2paf6o7GN3Pwna13tTul9lUs97MRMcvmHlLUr9mi0JziMl6RtydEzmjruG1eOXjQ8ABCU4yspbeiA=w526-h296)). **Two full rows do not fit** under any hero at legible card sizes: two captioned poster rows need 913.7 px of a text-safe canvas that is 860 px tall below the top bar, so they cannot fit even with no featured area at all. A **taller featured area holding a 16:9 picture spends the rows it needs**: at 768 × 432 the peek disappears, at 960 × 540 the cards must shrink below half size, and at 1216 × 684 no row fits. Viewers learn that more exists from three cues that Octave already has — the peeked next row, the card cut at the trailing edge of every row, and the count in the row's heading — and no source in the literature measures whether any of them actually works. The remaining questions (does the peek get noticed, does 216 px artwork read at 3 m, does a bigger picture earn its row) can only be answered on a real television.

### One row plus a peek is the pattern the evidence supports

The two platforms that ship TV home screens resolve density the same way. Android TV's browse template stacks rows of media clusters vertically, navigated up and down between rows and left and right within a row, and its guidance warns against clutter and about the cognitive cost of too many panels, while telling designers to put the most important content first ([Android TV Design: Layouts](https://developer.android.com/design/ui/tv/guides/styles/layouts)). Fire TV states the 10-foot condition plainly — the viewer is ten feet or more away, so the interface needs simplicity, low information density, large well-separated elements and minimised text ([Fire TV Design and User Experience Guidelines](https://developer.amazon.com/docs/fire-tv/design-and-user-experience-guidelines.html)). Apple's tvOS guidance asks for partially hidden content to be symmetrical on both sides, which directs attention to what is fully visible, and keeps primary content inside a 60 pt top and bottom, 80 pt side inset ([Apple HIG: Layout, tvOS](https://developer.apple.com/design/human-interface-guidelines/layout#tvOS)). Android TV goes further and names the technique: partial visibility of the next card is a deliberate affordance achieved with 20 dp of peaking spacing ([Android TV Design: Cards](https://developer.android.com/design/ui/tv/guides/components/cards)). Partial visibility is therefore sanctioned on both platforms for the thing that follows, while important elements must stay whole inside the safe area.

What shipped products do matches that guidance rather than contradicting it. Every home screen observable from a first-hand capture — a media-library client with portrait posters, a commercial service with landscape tiles — shows one complete row with the next row entering the frame, and the space above the row is never a second row of cards but a text block over artwork or a panel for one title. The one home screen that shows a single row and no peek at all is Netflix's May-2025 layout, which spends that space on the focused title's synopsis instead ([Netflix Tudum](https://www.netflix.com/tudum/articles/netflix-new-tv-layout)). Two complete rows were never observed on a home screen; the densest capture found, four full rows of landscape tiles, belongs to Prime Video's search results rather than its home screen ([Prime Video search capture](https://play-lh.googleusercontent.com/WUd_JoJvzJcFp7l7Ac85pDxAFJTY50hjYWDjGSdhrNywa9H8gR_-UUbVHUevFNGOFYFzZhvcmPWS_du36yGn3SE=w526-h296)). That pattern is an observation from marketing and support images, so its strength is moderate rather than strong, but it is consistent across four independently built products and it points the same way as the primary platform guidance.

The mechanism behind the pattern is recognition. Netflix's own large-scale artwork experiments found that members look at artwork before anything else, that changing artwork raises take rate and streaming hours, and that images that never enter the viewport generate no impression at all ([Netflix TechBlog](https://netflixtechblog.com/selecting-the-best-artwork-for-videos-through-a-b-testing-f6155c4595f6)). The one controlled study of how many thumbnails a person can judge at once found accuracy collapsing as thumbnails shrink to fit more of them: nine 60 px thumbnails produced 30 wrong answers against seven for five 110 px thumbnails, and it concluded that size thresholds established for an isolated thumbnail do not hold when several appear together ([Size Matters!](https://ivi.fnwi.uva.nl/isis/publications/2011/HurstICMM2011/HurstICMM2011.pdf)). That study is a phone at arm's length, so its transfer to a sofa is weak, but the direction of the effect is the reason density has to be chosen deliberately rather than by filling the frame: **every extra card bought with a smaller card is paid for in recognition**.

Octave's own approved design already describes the recommended shape: one row under the featured area, with the next row peeking in below it, the rows scrolling a whole row at a time so the focused row sits under the featured area and the next one peeks beneath (`docs/design/screens/05-home.md`, B3). The research question here is therefore not whether the peek belongs, but whether the current geometry delivers it and how large the cards should be.

### Two full rows exceed the 1080p budget

The vertical arithmetic is decisive and comes from the repository's own tokens and implemented layout, so its strength is strong. Below the 64 px top bar and the 24 px gap, with a 54 px top inset and a 54 px bottom safe margin, the text-safe canvas is **860 px tall between y = 166 and y = 1026**, and the rows' band is that 860 px minus the featured area's height. With the current 576 × 324 px plate the rows' band is **536 px** and the rows' top is y = 490 (`shared/tokens/form-factor/tv.tokens.json`, `docs/design/foundations.md`). Row heights follow from the fixed rhythm — a 49.3 px heading, 16 px above the cards, 24 px between rows, a caption of 8 px ring reach plus 8 px padding plus title lines at 28 px and one meta line at 24 px — giving a focused poster row of **500.4 px** with a two-line title, a focused wide row of **394.4 px**, and an uncaptioned poster row of **389.3 px**.

Against the 536 px band, two rows fail by wide margins. A captioned poster row over an uncaptioned poster row needs 913.7 px, over by **377.7 px**; a captioned wide row over an uncaptioned poster row needs 807.7 px, over by **271.7 px**; even the smallest possible pair, two uncaptioned wide rows, needs 590.6 px, over by **54.6 px**. Two poster rows do not fit with the featured area removed altogether, because 913.7 px exceeds the whole 860 px text-safe canvas below the top bar. To fit two rows of pictures inside the current 536 px band, each row's picture would have to be at most **190.7 px tall** — about 339 px wide at 16:9 or 127 px wide at 2:3 — which is below both token sizes and leaves the focused row no caption space at all, something the design forbids. The conclusion is not marginal: **two full rows are impossible at any card size that can be read from the sofa**, and the way to reach them is not a taller featured area but a smaller one, a narrower card, or the removal of the row captions.

### Card size: the current sizes fit, and 240 px is the tighter alternative

At 1920 px wide, the current poster row shows **seven whole 216 px cards plus an eighth cut by the screen edge with 88 of its 216 px visible**; the current wide row shows **four whole 352 px cards plus a fifth cut at 288 of 352 px**, which is the four-and-a-half the token describes (`shared/tokens/form-factor/tv.tokens.json`). The cut card is the repository's own horizontal signal that more exists in the row, and its caption is cut with it by the same edge (`docs/design/components.md`, `docs/design/tv/browse.md`, RC1–RC4). Vertically the current poster row ends at y = 990.4 with a two-line caption, leaving **35.6 px inside the safe margin** and a narrow but present peek beneath.

Measured against platform reference layouts, the current poster row is denser than anything Android TV publishes: on the 960 dp canvas a TV px is half a dp, so a 216 px poster is a 108 dp card, below the **124 dp** of Android TV's five-card template, while the 352 px wide card is 176 dp, between the 196 dp four-card template and the 124 dp five-card one ([Android TV Design: Cards](https://developer.android.com/design/ui/tv/guides/components/cards)). These templates are layout references, not usability findings, but they are the closest thing to a published density standard and they frame the choice. Enlarging the poster to **240 px**, the width the Films grid already uses, gives **six whole cards plus a seventh cut at 192 of 240 px** — six cards sits inside the 3-to-6 range observed on real products, and 240 px is 120 dp, effectively the platform's five-card template. The cost is vertical: a 240 px poster is 360 px tall, which makes the focused row 536.4 px against a 536 px band — a 0.4 px miss that leaves **no room for a peek at all**. In other words, card size and the peek trade against each other directly under a fixed featured area: seven small cards plus a peek, or six larger cards with the peek gone. Enlarging the posters to 240 px is defensible only if the featured area gives back the height it needs — roughly 40 px to restore a usable peek — and the two-line caption cap has to hold, since a third caption line would cost a further 31 px. The third direction — shrinking the posters toward 190 px to fit eight cards and restore the peek — runs against the recognition evidence and is not recommended.

The wide card needs no change. At 352 px it is already between Android TV's four- and five-card templates, it matches the 4.8-cards-across shape of the shipped services, and it is the only row whose focused captions leave a comfortable 141 px of slack under the current plate.

### A taller 16:9 picture spends the rows it needs

Octave's featured area is a plate that follows focus: it shows the focused title's words and its 16:9 picture at 576 × 324 px beside them, and its height grows only when the words need more room (`docs/design/components.md`, `docs/design/tv/browse.md`). Making its picture taller while keeping 16:9 raises the plate's height by 9/16 of every extra pixel of width, and the rows' band shrinks one for one, from 860 px minus the plate height. The consequence is not a slower squeeze but a cliff.

| Plate picture | Plate height | Rows' band | Focused poster row that fits | What is given up |
|---|---|---|---|---|
| 576 × 324 (current) | 324 | 536 | 500.4 px at full-size 216 px posters | nothing; 35.6 px of slack, and the next row's heading no longer fits inside the safe area |
| 640 × 360 | 360 | 500 | 500.4 px misses by 0.4 px; 419.4 px at three-quarter posters | the peek reduces to about 45 px of picture on canvas and none inside the safe area |
| 768 × 432 | 432 | 428 | 419.4 px at three-quarter posters (162 × 243) | 8.6 px of slack and no peek at all |
| 960 × 540 | 540 | 320 | needs pictures under 45 % (96 × 144) | artwork far below any published legibility floor |
| 1216 × 684 | 684 | 176 | none: heading, gap and caption alone need 176.4 px | no row fits at all |

Read down the table and the order of sacrifice is fixed: the peek dies first, then the pictures of the focused row shrink through the documented ladder — to three quarters, then the plate's picture narrows, then the row's pictures shrink further — and by 960 × 540 the cards are smaller than the artwork recognition evidence can support. At the title page's 1216 × 684 px picture the rows cannot exist. The current 324 px plate therefore is not a lazy default; it is the largest featured area that still leaves a complete captioned row and a usable peek. **A taller 16:9 featured picture is a choice against the rows, not an addition to the screen.**

The same arithmetic explains the approved one-row-plus-peek behaviour, and it also exposes one loose end. Under a focused wide row the next row's heading fits inside the safe area (y = 908.4 to 957.7) and **106.3 px of the next row's pictures show**, which matches the design's expectation that the next row shows its heading and some of its pictures. Under a focused poster row the next row starts at y = 1014.4 and its heading would run past the safe-area line, so only pictures should show — the design says about 40 px of them, the arithmetic gives 65.6 px if the heading is suppressed, and the implemented app draws the heading unconditionally and reserves the caption's space, which leaves 0.3 px of picture visible (`android/app-tv/src/main/kotlin/dev/octave/tv/home/HomeRow.kt`, `android/app-tv/src/main/kotlin/dev/octave/tv/home/Cards.kt`). A third of a pixel is not a cue, so the specification and the implementation need reconciling before either is trusted as the answer to "how do viewers know more rows exist". At large text, above 130 %, the featured area disappears entirely and one large card fills the view (`docs/design/foundations.md`, `docs/design/screens/05-home.md`, B17), so whatever density is chosen at the default size must not disturb that layout.

### Only a television can answer the rest

Three cues are available today, and all three are cheap. The **peeked next row** is the cue both platforms endorse and every observed product except Netflix ships. The **card cut at the trailing edge** of every row, with its caption cut by the same edge, tells the viewer the row continues horizontally and costs nothing but the edge. The **count in the row's heading**, alongside the heading and the note, tells the viewer how much is there (`docs/design/screens/05-home.md`); Fire TV's platform pattern makes the same information explicit by showing the number of items and the focused position when a row is opened as a list ([Fire TV guidelines](https://developer.amazon.com/docs/fire-tv/design-and-user-experience-guidelines.html)). A dedicated per-row view-more card exists in exactly one observed product and spends a tile that could have held a title ([Wholphin source](https://github.com/damontecres/Wholphin/blob/fddbe79/app/src/main/java/com/github/damontecres/wholphin/ui/main/HomePage.kt)). On the evidence, Octave should keep its three cues and not spend a tile.

What the evidence cannot settle is whether they work. No study measures whether TV viewers notice a partly visible row, and no experiment quantifies whether a peek increases scrolling; the affordance is asserted by platform guidance and observed in screenshots, never measured ([Apple HIG: Layout, tvOS](https://developer.apple.com/design/human-interface-guidelines/layout#tvOS), [Android TV Design: Cards](https://developer.android.com/design/ui/tv/guides/components/cards)). No source in this research gives a minimum legible artwork size at 2.5–3 m; the nearest published floors are for text, and they conflict — Fire TV's 14 sp body text is about 28 px at 1080p, while signage guidance for a 3 m viewing distance asks for roughly 36 pt of body text on a 1080p canvas, and a 2017 legibility paper on real viewing distances could not be read in full, so its figures remain unverified ([Fire TV guidelines](https://developer.amazon.com/docs/fire-tv/design-and-user-experience-guidelines.html), [signage typography guide](https://digitalsignage.com/digital_signage/docs/guides/typography-viewing-distance/), [IHM 2017 record](https://hal.science/hal-01578483)). On a television, with a real sofa and a real remote, the questions that decide this design are therefore: whether the peeked sliver is noticed and acted on rather than read as noise; whether a 216 px poster is identified as quickly as a 240 px one at three metres; whether seven cards in a row invite mis-selection against six; whether the focused title's larger picture in a taller featured area improves comprehension enough to pay for the row it removes; and whether focus behaves through repeated vertical travel, since no data anywhere on presses per row, presses to a target, or focus stability exists in the public literature. The repository's own gates — no wrong, lost or invisible focus in three runs of 500 presses, and text no smaller than 24 px on the TV canvas — are the mechanism for answering them.

### Conclusion

The decision is largely made by arithmetic rather than taste: **one complete row plus a peek of the next, at 216 × 324 px posters and 352 × 198 px wide cards, under the current 324 px featured picture**, because two rows do not fit at readable sizes and a taller featured picture spends the peek first and the row second. The remaining judgement is how much the peek should show and how the design should reconcile its own figure of about 40 px of peeking pictures with the implemented geometry that currently produces effectively none beneath a poster row — a specification-versus-implementation discrepancy that should be settled before the layout is approved, not after. What the public record cannot supply is the last word: whether viewers see the cue and act on it, and whether the artwork reads at 3 m, are questions for a television in a room, not for a document.
