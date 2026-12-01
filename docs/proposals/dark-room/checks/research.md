# Research: a film and show library app, often used in a dark room

**Platform: shared.** The neutral research that came before changing the approved design (plan 004, step 1). The question was asked without a suggested answer. Dated 2026-11-30.

**Strength of each source:** Study; Platform guidance; Standard; Expert guidance; Observed product (the source's own observation unless marked "checked"); Second-hand. Pages were read directly or through a search tool that returned page text; many are keyword extracts, not full reads. Pages that could not be opened are listed at the end and support nothing.

## 1. Backgrounds, colour and light mode

**For light surfaces (legibility)**
- Piepenbrock, Mayr and Buchner, in-press paper: "the positive polarity advantage linearly increased with decreasing character size"; participants "reported no significant difference" in rated readability. *Study* (proofreading on a monitor, not a TV). [PDF](https://www.psychologie.hhu.de/fileadmin/redaktion/Oeffentliche_Medien/Fakultaeten/Mathematisch-Naturwissenschaftliche_Fakultaet/Psychologie/AAP/Publikationen/in_press/Piepenbrock_Mayr_Buchner_inpress_.pdf)
- Nielsen Norman Group: "in users with normal vision, light mode leads to better performance most of the time." On Dobres (2017): no polarity effect in simulated daytime, and "during nighttime, light mode led to better performance" (*second-hand* for Dobres). It advises against dark by default for general audiences and wants a choice. *Expert.* [Dark mode](https://www.nngroup.com/articles/dark-mode/)
- The same page: no significant difference by polarity on fatigue in the Piepenbrock study. So "dark is less tiring" is not shown there, nor is the reverse.

**For dark**
- Apple: "it can make sense for an app that supports immersive media viewing to use a permanently dark appearance that lets the UI recede and helps people focus on the media." It calls this a rare case, and says people "generally expect all apps and games to respect their preference." *Platform.* [Dark Mode](https://developer.apple.com/design/human-interface-guidelines/dark-mode)
- Android TV: "Build from dark themes, to create cinematic experiences." Its tooling also generates light schemes. *Platform.* [Colour system](https://developer.android.com/design/ui/tv/guides/styles/color-system)
- Nielsen Norman Group: some people with cloudy ocular media, such as cataract, read better on dark (Legge: seven participants, CRT era). *Study, second-hand, small.*
- Nielsen Norman Group (2023): in a cited VR study, dark reduced fatigue in a dim room, but the "advantage over a dimly lit light mode was still very small"; low light makes dark support more important; media-heavy designs gain less from dark mode; "Mirror the device's operating system dark mode settings by default." *Expert.* [Dark mode issues](https://www.nngroup.com/articles/dark-mode-users-issues/)

**Comparable apps**
- Nielsen Norman Group (2023): Netflix, Hulu, Disney+, Peacock, Kanopy, Max and Prime Video, "none of which can be switched into light mode" (said of phone apps; may be out of date; not rechecked). *Observed.*
- Jellyfin's web client source has a themes folder with `dark`, `light`, `appletv` and others, light-named variants included (checked). That shows a light theme ships, not that people use it. *Observed.* [jellyfin-web themes](https://github.com/jellyfin/jellyfin-web/tree/master/src/themes)
- Plex's and Emby's theme options: unverified.

**Pure black, near-black or tinted**
- No controlled study comparing them for a media app was found (a limited search).
- Fan and others (2024): 50 people aged 20 to 32, a desktop monitor, a black background, 0, 5 and 10 lux, reading Chinese. More ambient light lowered measured fatigue; text colour mattered, but colour was confounded with luminance and varied between subjects. It never compared backgrounds. *Study, weak for this question.* [PMC](https://pmc.ncbi.nlm.nih.gov/articles/PMC11175232/)
- Common advice against pure white on pure black, and Material 2's `#121212` with desaturated accents: the Material page could not be opened. *Second-hand, unverified.*
- OLED black smear: only user posts and vendor blogs surfaced, not opened. *Unverified;* to test on target panels.
- Halation and astigmatism: no primary study found showing that near-black or off-white fixes it. Light text on dark "can appear bolder and larger than the same text on a light background", partly from scatter in the eye. *Expert.* [Irradiation illusion](https://colorandcontrast.com/irradiation-illusion/)

**How artwork's colour is seen**
- "Image contrast (of emissive images…) increases with the luminance of surround lighting" (Bartleson–Breneman), and colourfulness increases with luminance (Hunt). *Second-hand* (an encyclopaedia). It concerns surround light, not a UI's background. [Colour appearance model](https://en.wikipedia.org/wiki/Color_appearance_model)
- No evidence was found on how a tinted UI background changes a poster's colour. A neutral surround is the cautious inference, not a finding.

**Contrast, accent, bright rooms**
- WCAG: text "at least 4.5:1", large text 3:1. *Standard.* [Contrast (minimum)](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html)
- Meaningful non-text cues and control states need 3:1 against adjacent colours. *Standard.* [Non-text contrast](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast.html)
- Apple: a minimum of 4.5:1; "strive for a contrast ratio of 7:1, especially in small text". *Platform.*
- Nielsen Norman Group (2023) shows a saturated blue at 4.59:1 still seeming to blur on dark grey: passing the ratio is not proof of comfort. *Expert, one example.*
- Reflections on TVs in bright rooms, dark against light UI: no direct study found.

## 2. Small titles, light on dark

- Size is the best-supported lever: the polarity penalty grows as characters shrink (Piepenbrock, above).
- Apple: "In general, avoid light font weights"; thin custom fonts need larger sizes; tvOS default 29 pt, minimum 23 pt. *Platform.* [Typography](https://developer.apple.com/design/human-interface-guidelines/typography)
- Android TV: "Any text on TV needs to have a legible font width, as thinner lines are not instantly recognisable"; "use typefaces with large counters and apt optical sizing"; "avoid decorative fonts". *Platform.* [TV typography](https://developer.android.com/design/ui/tv/guides/styles/typography)
- Nielsen Norman Group (2023): thin fonts get "swallowed up" on dark; heavy ones can "bleed", and light text looks bolder. More weight is not always better. *Expert.*
- Arditi and Cho found "no difference in legibility between typefaces that differ only in the presence or absence of serifs" in reading speed, with a tiny size-threshold effect; a small sample, not about polarity or TV. *Study.* [PMC](https://pmc.ncbi.nlm.nih.gov/articles/PMC4612630/)
- High-contrast display faces at small sizes: no direct study found. The platforms' advice on thin strokes and decorative faces argues for keeping them large; that their hairlines fail at small sizes is an inference to test.

## 3. Browsing

**Size against density**
- Netflix, reported by a fan news site about a test: moving video out of the tile "frees up space in the rows below, so more titles fit on screen and rows should be easier to scan". It also reports that Netflix earlier said members preferred bigger boxes. No data published; the two pull opposite ways. *Second-hand.* [Report](https://www.whats-on-netflix.com/news/netflix-tv-app-redesign-test-sidebar-menu/)
- Android TV offers card layouts from one to five across, lists 2:3 and 16:9 among common ratios, and prescribes no best density. *Platform.* [Cards](https://developer.android.com/design/ui/tv/guides/components/cards), [Layouts](https://developer.android.com/design/ui/tv/guides/styles/layouts)
- Bollen and others (a movie recommender, 5 against 20 titles): larger good sets "do not necessarily result in higher choice satisfaction", as attractiveness is offset by choice difficulty. *Study;* it used title lists, not artwork. [Choice overload](https://research.tue.nl/en/publications/understanding-choice-overload-in-recommender-systems/)
- No study of poster size against findability on TV was found.

**Large featured areas**
- For: Android TV says carousels highlight relevant content and are "visually appealing"; scrim the art so title and action stay clear. *Platform, no data.* [Featured carousel](https://developer.android.com/design/ui/tv/guides/components/featured-carousel)
- Against, on phones: carousels are sequential; "most people stop after viewing 3–4 different pages". *Expert.* [Mobile carousels](https://www.nngroup.com/articles/mobile-carousels/)
- The cost of a large featured area pushing rows down on a TV: no evidence found.

**Sideways rows**
- Nielsen Norman Group, desktop (2014): traditional sideways scrollbars have "a high interaction cost"; "even strong cues such as arrows frequently remain unnoticed"; arrows shown only on hover risk never being found; essential content should not be only sideways. It accepts sideways scrolling for secondary browsing, and notes that phone users swipe comfortably. *Expert, with user testing; old, not about media.* [Horizontal scrolling](https://www.nngroup.com/articles/horizontal-scrolling/)
- Apple: indicators typically appear once scrolling starts, so "displaying partial content at the edge of a view indicates that there's more content"; tvOS views have no scroll indicators. *Platform.* [Scroll views](https://developer.apple.com/design/human-interface-guidelines/scroll-views), [Layout](https://developer.apple.com/design/human-interface-guidelines/layout)
- WCAG 2.5.7: dragging needs a single-pointer alternative unless essential or left to the browser, so native scrolling is exempt and custom drag-only rows are not. *Standard.* [Dragging movements](https://www.w3.org/WAI/WCAG22/Understanding/dragging-movements.html)
- An inference, not a finding: a mouse needs a visible, lasting way to page (buttons) and a peeking card; hiding the scrollbar is defensible only with those. Visible against hidden scrollbars in media rows: no comparative study found.

## 4. Moods, quick filters and reasons

- Choosing by mood: mostly prototypes and music research were found, and **no solid user study showing mood filters help people choose films or shows** (a limited search, not proof of absence). Moodplay could not be opened.
- Quick filters for films and shows: no evidence either way. Choice-overload work suggests narrowing can ease choice, but did not test filters (an inference).
- Netflix (a vendor announcement, no data): recommendations "more responsive to your moods and interests in the moment" come from behaviour, not a mood picker. *Observed claim.* [Announcement](https://about.netflix.com/news/unveiling-our-innovative-new-tv-experience)
- Tintarev and Masthoff: "Contrary to expectation, personalization was detrimental to effectiveness, though it may improve user satisfaction." *Study* of simple explanations. A liked explanation need not help a better choice. [Abstract](https://research-portal.uu.nl/en/publications/evaluating-the-effectiveness-of-explanations-for-recommender-syst)
- The same abstract lists seven separate aims for an explanation (transparency, scrutability, trust, effectiveness, persuasiveness, efficiency, satisfaction). It does not show that short reasons help in a household library.

## Verdict

**Well supported**
- Meet WCAG text and non-text contrast; it is a floor, not a guarantee of comfort.
- For normal vision, small text generally performs better dark on light; with light on dark, give small text size and avoid thin weights.
- Dark-first is an accepted platform choice for immersive media. That is acceptance, not proof of better comfort or performance.
- Desktop users can miss sideways content; give clear cues and controls that don't need dragging.

**Contested or thin**
- Dark and eye strain; any benefit in dark rooms (comfort, glare) against acuity, which favoured light even at simulated night.
- Light mode. For it: preference, bright rooms, legibility, the system setting. Against it: focus on the media, the cost of a second theme, the norm among large services. A fair option: dark by default on TV, and a decision on the web and phones whether to follow the system. Nielsen Norman Group and Apple's general rule favour a choice; Apple's media exception permits dark only.
- Black against near-black against tinted; halation; OLED smear; accent saturation; the size of a featured area; tile density; hidden scrollbars.
- Mood choices, quick filters and "why recommended": little or no direct evidence for films and shows.

**What only testing with real viewers and devices can answer**
- Comfort over a whole evening, in their dark and bright rooms, on their OLED and LCD panels, including people with astigmatism or older eyes.
- The smallest readable title at real sofa distance, for each face and weight.
- Whether artwork looks right against each background.
- Time to choose, giving up and satisfaction across tile sizes, with and without a featured area.
- Whether mouse users find the rest of a row; whether moods and reasons are used and help.
- Whether anyone wants light mode.

## Not opened (unverified, not relied on)

A 2019 legibility review (blocked; a search excerpt said extreme weights slow reading), an eye-tracking study of light fonts (blocked), Material 2's dark theme page, Moodplay (blocked), PubMed records, a thesis on the same topic, the text of ITU-R BT.2035, and posts about OLED smear.
