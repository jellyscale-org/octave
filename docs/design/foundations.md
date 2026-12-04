# Foundations

Colour, type, space, shape, artwork, icons and motion for every Octave client. Every value comes from `shared/tokens/`; these rules never restate a value a token holds without naming it.

## 1. Tokens

### Format

- **Files.** Tokens use the Design Tokens Community Group's [Format Module 2025.10](https://www.designtokens.org/TR/2025.10/format/) (`*.tokens.json`), combined into modes by its [Resolver Module 2025.10](https://www.designtokens.org/TR/2025.10/resolver/) (`shared/tokens/octave.resolver.json`).
- **Colours** are written in OKLCH with an sRGB hex fallback.
- **Sizes** are `px`: dp on Android, pt on Apple (Format Module §8.2.1). On the TV a `px` is a pixel of the 1920 by 1080 canvas: two per Android TV dp, one per tvOS point.

### Layers

| Layer | Files | Holds | Who may read it |
|---|---|---|---|
| Reference, `ref.*` | `primitive/*.tokens.json` | Raw values with no meaning: the neutral, rose and state ramps; faces and weights; the space steps; the corner radii; durations and easings | System tokens only |
| System, `sys.*` | `semantic/*.tokens.json`, `form-factor/*.tokens.json`, `component/motion.tokens.json` | Roles: colours by purpose, type roles, spacing, sizes, focus geometry, motion roles | Components and screens |
| Component, `comp.*` | `component/components.tokens.json` and overrides in a form factor's file | The few decisions a role cannot carry, such as what a TV button looks like at rest | That component |

### Modes

Octave has one appearance, dark, on every device. The resolver applies, in this order:
1. the reference set;
2. components;
3. the colours for the device: the TV's (`tv-dark`) or every other device's (`handheld-dark`);
4. its **form factor** (TV, phone, tablet or desktop);
5. **contrast** (standard or more);
6. **motion** (full or reduced).

### What must hold

In every colour mode:
- every pair in `shared/tokens/contrast-pairs.json` reaches its threshold: text 4.5:1; meaningful lines and focus changes 3:1; an inactive control's words 3:1; the player's bands checked over white and black video;
- every hex fallback matches its OKLCH value;
- on the TV no text is under 24 px and body text is 28 px; elsewhere body text is at least 16.

## 2. Colour

- **Dark only.** Every client, and the player, sit on one neutral near-black ground with no tint. There is no light appearance, and the device's light or dark setting changes nothing.
- **Two raised tones** sit above the ground for menus, sheets, panels and placeholders. Layers separate by these tones, never by shadows.
- **Text in three steps.** Primary text is a warm off-white; secondary text, for meta lines and help, is a muted warm grey; display text, for titles set large, is a step dimmer than primary, so large type never glares.
- **Rose means "here and now".** Focus, your place in a film, the selected tab, filter or track, a running countdown, and the primary action. Nothing decorative is rose, and quiet buttons are underlined text in the text colour.
- **The primary action is tinted, never filled:** rose words and a rose border on a dark rose tint. Rose fills only small things: the focus fill where the TV uses one, a skip link, selected text. Text on it is the dark on-rose colour.
- **The place line's track** is a lighter grey that reaches 3:1 against the ground, with a gap of ground between it and the rose fill.
- **States always come with words and a symbol:** notice (amber), positive (green), danger (red). Colour is never the only sign.
- **The player's band** is the ground colour at 94% opacity.
- **More contrast.** With the device's increase-contrast setting, every text role uses the primary text colour and subtle lines become strong.

## 3. Type

### Faces

Two faces from one maker: Geist for everything, and Geist Serif for the large title of a film or show.

| Face and weight | Used for |
|---|---|
| Geist Serif, its one weight | The title of a film or show set large, and only that: a title's own page, Home's large cards at large text on the TV and Home's lead on phones and the web. In the display text colour, tracked slightly tight |
| Geist Bold, the display weight | Card titles, row headings, page headings, numerals, type cards, the sign-in code, and any title smaller than the serif's minimum |
| Geist SemiBold | Tabs, buttons, quick filters, labels and an episode's line |
| Geist Regular | Notes, meta lines, help and everything else |

- **Where Geist Serif may appear.** It has one weight and thin strokes, so only large and only for a title's name. Never below 28 px on phones, tablets and the web, or 36 px on the TV's canvas. Where a title would be set smaller (a long title made smaller, a narrow window), it is set in the display weight instead. Never in a card's caption, a row or page heading, an episode's name, a button, a menu, the player, a number or a code.
- **I, l and 1 always differ.** Geist's `ss05` (a serifed I) is on for all Geist text. Without it, Geist's tailed l and flagged 1 still tell them apart from its plain I. Geist Serif's I, l and 1 differ as drawn.
- **Zeros.** Both faces draw an open zero, narrower than O, so years read as numbers. Only the sign-in code uses Geist's `ss09`, which slashes the zero (and swaps the 1); nothing else does.
- **Tabular figures** (`tnum`) for every time, countdown, clock time and the timeline, so digits don't shift as they change. Their zero stays open. Other figures stay proportional.
- **Never lighter than Regular,** on any client or at any size.
- **Licence.** SIL Open Font License 1.1, with no Reserved Font Name; Octave ships subsets with the licence beside them.
- **Characters: English and everyday accented Latin first.** Octave ships one subset of each face: basic Latin, Latin-1 Supplement, Latin Extended-A and common punctuation, which hold English and everyday accented Latin in film titles (é, ñ, ü, ø, å, ç, ß, ł, ō, ő and the like). Both files have all of those; a few rarer characters in these ranges are missing and fall back like any other (both lack ĕ, ĭ and ŏ; the serif also lacks ŋ and ŧ, and symbols such as ±, ² and ½). Everything else (Vietnamese, Greek, Cyrillic and other scripts) is left to the device:
  - a missing character falls back on its own, never the whole title: the serif to Geist, then to the system's fonts. A browser chooses a face for each character ([CSS Fonts 4 §5](https://www.w3.org/TR/css-fonts-4/#font-matching-algorithm)); apps rely on the system's own fallback (Android's; Apple's own families);
  - so a title in other letters may mix faces; it is always shown, never dropped or replaced.
- **Web loading.** Preload Geist on every page, and Geist Serif on the pages whose first screen shows a title large (Home, a title's page). Use `font-display: swap` with a metric-matched fallback (`size-adjust`, `ascent-override`), so swapping faces does not shift the layout.

### Scale

- **One modular scale.** Ratio 1.25, with a root size per form factor: TV 28, phone 16, tablet 17, desktop 17. A title keeps the same proportion to its body text on every device.
- **Floors.** No text under 24 px on the TV canvas and none under 13 elsewhere.
- **Larger text.** Phones and tablets scale every role with the system font scale or Dynamic Type, to 200% and Apple's largest standard size; layouts wrap rather than cut, and the web does the same at 200% zoom. Text breaks only between words, hyphenating a word too long for its line.

### Larger text on the TV

The TV scales every role with the device's text size: Android TV passes it to apps from Android 12 and asks that layouts [rearrange to fit](https://developer.android.com/training/tv/accessibility). Its settings offer up to 130%. **From 130% the TV uses its large-text layouts,** designed for up to 200%, with Android's nonlinear sizes and the sizes in `sys.large-text.*`. Below 130% it uses the ordinary layouts.

Above the default size, the ordinary layouts give a little, and nothing they show at the default size is lost:
- **Card and plate captions take up to three lines.**
- **A plate (Home, Films and Shows) takes the height its words need,** and the rows start 32 px under it; its note takes up to five lines. Where the focused row's captions would then pass the safe area, pictures give way before words: the row's pictures shrink, at most to three quarters, while the plate's picture keeps its size beside the words. Where the captions still pass it, the note gives lines back, to three at least, and the row's pictures take the largest size that then fits.
- **A film's note takes up to four lines,** and the letter index spreads over its whole height.
- **A long list scrolls by whole items,** keeping what has focus whole.

**At large text no word or function is lost; only pictures and previews give way:** Home's large preview, a film page's picture and previews (Trailer stays), and a show page's picture and, where the words need their room, its episode pictures.
- **The plates give way:** Home's words join its focused card; on Films and Shows each title takes a line, with its words beside its poster.
- **No line limit and no ellipsis,** and nothing under another thing or outside the safe area. The server-name rule still shortens a long server name; the address always shows in full.
- **Pictures give way before words.** A picture that stays sits beside its words, never above a clamped caption.
- **Fewer to a view:** Home shows one card, its words beside its picture; Films and Shows one title a line; search results one per row. Browsing costs more presses there, and each screen says which counts change.
- **Lists show whole items only,** with a chevron where more follow, and scroll so what has focus is whole. A row of cards cut at the foot of a list shows its pictures and no words.
- **Words with nothing to press after them take focus as a block,** with the rose ring; Up and Down scroll it by whole lines or items, with a chevron where more follow.
- **A note shows whole on the focused card or row, or not there at all.** One too long is replaced by "Hold Select for the full description." (`details.holdForDescription`) and read whole in that item's menu, which at large text carries the note under its actions.
- **Where buttons or quick filters wrap,** Left and Right still move through them in order, so the counted tasks keep their presses. Up and Down move between the lines, to the nearest one above or below; Up from the first line and Down from the last leave the group, as from a single line.
- **The wordmark keeps its size** where it shows; it is a logo, not text.

Each screen's rules say what it does at large text.

## 4. Space and layout

- **Grids.** Every gap is a step of the space scale. Each form factor names its page inset, gutter and six stack steps (xs to 2xl).
- **The TV's safe area.**
  - Insets are 96 px at the sides and 54 px at top and bottom, Android TV's [5% margin](https://developer.android.com/design/ui/tv/guides/styles/layouts) (48 dp and 27 dp).
  - Apple TV: 80 and 60 points.
  - Pictures may bleed to the screen's edge, and a focused row's fill may reach into the margin.
  - Text and controls may not, with one exception below large text: a card in the focused row keeps its caption wherever the card is. A card that reaches into a side margin, wholly on screen or cut by the screen's edge, shows its caption laid out as on any card, and the edge cuts the caption where it cuts the picture ([components.md](components.md#row)).
  - That caption is never the only place its words appear: focus rests only on a card wholly inside the safe area, and the row scrolls to bring a card there before focus reaches it, so the focused card's caption is always whole inside the safe area.
- **Columns.** The TV's poster grid has six columns (`sys.layout.columns`); phones use two, tablets four, and the web as many as fit.
- **Measure.** Reading text never runs past 70 characters a line. A note beside a picture on the TV is held to about 50 (`sys.size.note-measure`).

## 5. Shape and depth

- **Soft corners, sized to what they round** (`ref.radius.*`):
  - small: cards, stills, buttons, fields, menu items and the place line's ends;
  - large: the plate, a film's picture, panels, menus, sheets and dialogs;
  - full: quick filters, mood choices, the account button and the row arrows.
- **The focus ring follows the corners** of what it surrounds, past its gap of ground.
- **No shadows.** On a near-black ground they don't show. A menu, sheet or dialog sits on a raised tone with a subtle line round it, and a sheet or dialog has the scrim between it and the page.
- **Rules.** A tab's selection is a rose bar, 3 px thick (4 on the TV). Buttons, quick filters and fields are outlined in the strong line colour.

## 6. Artwork

| Kind | Shape | Used for |
|---|---|---|
| Poster | 2:3, shown whole | Films and Shows grids (`sys.size.poster-width` on the TV) |
| Wide picture | 16:9, shown whole | The plates' picture on the TV, on Home, Films and Shows (`sys.size.plate-width`), and the show's picture on its page; Home's lead on phones and the web; larger on a film's page (1024 by 576 on the TV) |
| Row poster | 2:3 | Posters in Home's rows (`sys.size.row-poster-width`) |
| Wide card | 16:9 | Continue watching's cards (`sys.size.wide-card-width`) |
| Still | 16:9 | Episode rows (`sys.size.thumb-width`); none on phones. The frame of Home's plate, for a show's episode in Continue watching |
| Poster in a 16:9 slot | 2:3, shown whole, centred on the placeholder tone | The plate's frame, the lead, wide cards and a film's page, when there is a poster but no other 16:9 picture. In Home's plate this is the one case that repeats the focused card's picture |
| No artwork | The shape of the slot it fills | A type card: the title in the display weight on a dark tint of its own, its initial large behind it in a lighter tint |

- **Large.** Artwork is the large step of each size, so posters and wide cards, not the interface, fill the screen: fewer, larger cards to a row, and a grid's columns as wide as its size allows. The sizes are tokens.
- **Corners.** A picture takes the corners of its slot ([§5](#5-shape-and-depth)); it is never cropped to fit them beyond that.
- **No overprint.** Nothing is drawn on artwork: no text, badges, scrims or gradients. The one mark is the **play mark** on a Continue watching card: a small dark disc with a white play symbol at the picture's bottom leading corner, because that card alone plays when chosen. It shows with focus or a pointer over the picture on the TV and the web, and always on touch, where nothing has focus. It carries no word, and the card's name says "Resume".
- **The type card's tint** comes from the title itself, so the same title has the same tint on every client and a row of type cards never reads as broken. Its words reach 4.5:1 on the lightest tint.
- **A plate shows a different picture from its card.** Its frame holds the wide picture beside a poster card, an episode's still or another wide picture beside a Continue watching card, and the title's own one picture (its poster whole, or its only wide picture) only when it has no other ([05](screens/05-home.md), Layout). A picture whose kind the server doesn't name never counts as different.
- **When a picture is missing.** An episode borrows its show's picture. A 16:9 slot for a title with a poster but no wide picture shows the poster whole, never cropped. A title with no picture at all gets a type card. A row's thumbnail stays the plain placeholder tone, because the title is already beside it.
- **Request what is drawn.** Request and decode each picture at the size it is drawn, never the original.
- **Who may load a picture.**
  - Every link the server gives is on the address the app reached it at and is answered without a redirect.
  - Posters, backdrops, logos and photos of people load with no credential and may be cached for as long as wanted; their address changes when the picture does.
  - Pictures made from a film or taken out of its file (chapter pictures, previews while seeking, posters made from a frame, pictures embedded in the file) arrive only as short-lived links given to a signed-in app. Treat them like a film's link: never log, store, share or show them, and ask again when one stops working.
- **Memory.** On the TV, a plate decodes one picture at its picture's size at a time and follows focus only after it has rested for `sys.motion.duration.dwell`, so a held key never loads pictures it passes. A trailer in the frame plays at the frame's size, with a small buffer of its own, only after 3 s of rest, and only on a TV that can play it beside Home ([05](screens/05-home.md), B19).

## 7. Icons

- **The set** is in `shared/brand/icons/`, drawn on a 24-unit grid with a 2-unit stroke and round ends and joins, to sit with the soft corners: play, pause, skip back and skip forward, back, next, down, check, more, subtitles and audio, quality, retry, search, account, alert, home, film and show, and on the TV's film page trailer, start over and mark as not watched (mark as watched uses check). The web player's volume, mute, picture in picture and full screen icons join the set with its spec.
- **Skip back and skip forward** come once for each skip step a viewer can choose, 5, 10 and 30 seconds, each with its number drawn inside it. The player always shows the pair for the step in use, so an icon never shows a number the press doesn't skip.
- **Words beside them.** Icons always appear with a word, except the player's transport, Back and More (⋯), and on the web the row arrows and the player's Mute, picture in picture and full screen. Each of these has an accessible name, and on the web a tooltip. A tile's word is under its icon.
- **One source.** Each platform generates its assets from these files.
- **The wordmark** is drawn outlines (`shared/brand/wordmark.svg`), not a font.

## 8. Motion

Motion is quick and quiet: rings and fills change, plates crossfade, sheets fade in. Lists and rows scroll to keep focus in view, and captions move with their cards. Nothing else moves across the screen, and nothing scales on focus. The durations are tokens (`sys.motion.duration.*`); [motion.md](motion.md) sets the rules.
