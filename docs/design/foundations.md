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
| Reference, `ref.*` | `primitive/*.tokens.json` | Raw values with no meaning: the ink, paper, pink and state ramps and the TV's near-black; faces and weights; the space steps; durations and easings | System tokens only |
| System, `sys.*` | `semantic/*.tokens.json`, `form-factor/*.tokens.json`, `component/motion.tokens.json` | Roles: colours by purpose, type roles, spacing, sizes, focus geometry, motion roles | Components and screens |
| Component, `comp.*` | `component/components.tokens.json` and overrides in a form factor's file | The few decisions a role cannot carry, such as what a TV button looks like at rest | That component |

### Modes

The resolver applies, in this order:
1. the reference set;
2. components;
3. the device's **appearance** (dark or light);
4. its **form factor** (TV, phone, tablet or desktop). The TV's colours are applied here, after appearance, so **the TV is always dark** whatever the device says;
5. **contrast** (standard or more);
6. **motion** (full or reduced).

### What must hold

In every colour mode:
- every pair in `shared/tokens/contrast-pairs.json` reaches its threshold: text 4.5:1; meaningful lines and focus changes 3:1; an inactive control's words 3:1; the player's bands checked over white and black video;
- every hex fallback matches its OKLCH value;
- on the TV no text is under 24 px and body text is 28 px; elsewhere body text is at least 16.

## 2. Colour

- **Two inks and paper.** Indigo ink is the ground of dark mode; paper is the ground of light mode. The TV's ground is a near-black with no tint. Pink is the second ink.
- **Pink means "here and now".** Focus, your place in a film, the selected tab or track, a running countdown, and on touch screens and the web the primary action. Nothing decorative is pink, and quiet buttons are underlined text in the text colour.
- **The same role, a different shade per ground.** On ink and the TV's near-black, focus and place use pink 400, with ink text on a pink fill. On paper they use pink 600 with paper text on it.
- **States always come with words and a symbol:** notice (amber), positive (green), danger (red). Colour is never the only sign.
- **The player is dark on every device.** Its bands are ink at 94% opacity.
- **More contrast.** With the device's increase-contrast setting, every text role uses the primary text colour and subtle lines become strong.

## 3. Type

### Faces

| Face | Used for |
|---|---|
| Noto Serif Display, bold | Titles, numerals, card titles; never below 24 px on the TV or 16 elsewhere |
| Noto Serif, regular | A title's note on phones, tablets and the web |
| Noto Sans, regular and bold | Everything the interface says; the note on the TV |

- **Licence.** SIL Open Font License 1.1.
- **Other scripts.** Apps bundle Latin, Greek and Cyrillic, and use the system's fonts for other scripts: Android's are Noto; Apple's are its own families. The web loads Noto subsets only when such characters appear (`unicode-range`).
- **Web loading.** Preload the two faces of the first screen. Use `font-display: swap` with a metric-matched fallback (`size-adjust`, `ascent-override`), so swapping faces does not shift the layout.

### Scale

- **One modular scale.** Ratio 1.25, with a root size per form factor: TV 28, phone 16, tablet 17, desktop 17. A title keeps the same proportion to its body text on every device.
- **Floors.** No text under 24 px on the TV canvas and none under 13 elsewhere.
- **Larger text.** Phones and tablets scale every role with the system font scale or Dynamic Type, to 200% and Apple's largest standard size; layouts wrap rather than cut, and the web does the same at 200% zoom. Text breaks only between words, hyphenating a word too long for its line.

### Larger text on the TV

The TV scales every role with the device's text size: Android TV passes it to apps from Android 12 and asks that layouts [rearrange to fit](https://developer.android.com/training/tv/accessibility). Its settings offer up to 130%. **From 130% the TV uses its large-text layouts,** designed for up to 200%, with Android's nonlinear sizes and the sizes in `sys.large-text.*`. Below 130% it uses the ordinary layouts.

Above the default size, the ordinary layouts give a little, and nothing they show at the default size is lost:
- **Card and plate captions take up to three lines.**
- **Home's plate takes the height its words need,** and the rows start under it. Where the focused row's captions would then pass the safe area, pictures give way before words: the row's pictures shrink to three quarters, then the plate's picture narrows, then the row's pictures shrink further.
- **A film's note takes up to four lines,** and the letter index spreads over its whole height.
- **A long list scrolls by whole items,** keeping what has focus whole.

**At large text no word or function is lost; only pictures and previews give way:** Home's large preview, a film page's picture and previews (Trailer stays), and a show page's preview and, where the words need their room, its episode pictures.
- **No line limit and no ellipsis,** and nothing under another thing or outside the safe area. The server-name rule still shortens a long server name; the address always shows in full.
- **Pictures give way before words.** A picture that stays sits beside its words, never above a clamped caption.
- **Fewer to a view:** Home shows one card, its words beside its picture; Films and Shows two across; search results one per row. Browsing costs more presses there, and each screen says which counts change.
- **Lists show whole items only,** with a chevron where more follow, and scroll so what has focus is whole. A row of cards cut at the foot of a list shows its pictures and no words.
- **Words with nothing to press after them take focus as a block,** with the pink ring; Up and Down scroll it by whole lines or items, with a chevron where more follow.
- **A note shows whole on the focused card or row, or not there at all.** One too long is replaced by "Hold Select for the full description." (`details.holdForDescription`) and read whole in that item's menu, which at large text carries the note under its actions.
- **Where buttons or quick filters wrap,** Left and Right still move through them in order, so the counted tasks keep their presses. Up and Down move between the lines, to the nearest one above or below; Up from the first line and Down from the last leave the group, as from a single line.
- **The wordmark keeps its size;** it is a logo, not text.

Each screen's rules say what it does at large text.

## 4. Space and layout

- **Grids.** Every gap is a step of the space scale. Each form factor names its page inset, gutter and six stack steps (xs to 2xl).
- **The TV's safe area.**
  - Insets are 96 px at the sides and 54 px at top and bottom, Android TV's [5% margin](https://developer.android.com/design/ui/tv/guides/styles/layouts) (48 dp and 27 dp).
  - Apple TV: 80 and 60 points.
  - Pictures may bleed to the screen's edge, and a focused row's fill may reach into the margin; text and controls may not, except, below large text, the caption of a card the focused row cuts at the right edge (the left edge, right to left) ([components.md](components.md#row)).
- **Columns.** The TV's poster grid has six columns (`sys.layout.columns`); phones use two, tablets four, and the web as many as fit.
- **Measure.** Reading text never runs past 70 characters a line.

## 5. Shape and depth

- **Square corners everywhere.** `ref.radius.none` is the only radius.
- **No shadows.** A sheet or dialog sits on the raised tone, with the scrim between it and the page.
- **Rules.** A tab's selection is a pink bar, 3 px thick (4 on the TV). Fields show a 2 px rule in the strong line colour.

## 6. Artwork

| Kind | Shape | Used for |
|---|---|---|
| Poster | 2:3, shown whole | Films and Shows grids (`sys.size.poster-width` on the TV) |
| Wide picture | 16:9, shown whole | The plate above Home's rows and beside a season's episodes (`sys.size.plate-width`); larger on a film's page, two-thirds of the width |
| Row poster | 2:3 | Posters in Home's rows (`sys.size.row-poster-width`) |
| Wide card | 16:9 | Continue watching's cards (`sys.size.wide-card-width`) |
| Still | 16:9 | Episode rows (`sys.size.thumb-width`); none on phones |
| Poster in a 16:9 slot | 2:3, shown whole, centred on the placeholder tone | The plate, wide cards and a film's page, when there is a poster but no 16:9 picture |
| No artwork | The shape of the slot it fills | A type card: the title in the display serif on the placeholder tone, its initial large behind it |

- **No overprint.** Nothing is drawn on artwork: no text, badges or scrims.
- **When a picture is missing.** An episode borrows its show's picture. A 16:9 slot for a title with a poster but no wide picture shows the poster whole, never cropped. A title with no picture at all gets a type card. A row's thumbnail stays the plain placeholder tone, because the title is already beside it.
- **Request what is drawn.** Request and decode each picture at the size it is drawn, never the original.
- **Who may load a picture.**
  - Every link the server gives is on the address the app reached it at and is answered without a redirect.
  - Posters, backdrops, logos and photos of people load with no credential and may be cached for as long as wanted; their address changes when the picture does.
  - Pictures made from a film or taken out of its file (chapter pictures, previews while seeking, posters made from a frame, pictures embedded in the file) arrive only as short-lived links given to a signed-in app. Treat them like a film's link: never log, store, share or show them, and ask again when one stops working.
- **Memory.** On the TV, the plate decodes one wide picture at a time and follows focus only after it has rested for `sys.motion.duration.dwell`, so a held key never loads pictures it passes.

## 7. Icons

- **The set** is in `shared/brand/icons/`, drawn on a 24-unit grid with a 2-unit stroke and square ends to match the type: play, pause, rewind 10, forward 10, back, next, down, check, more, subtitles and audio, quality, retry, search, account, alert, home, film and show. The web player's volume, mute, picture in picture and full screen icons join the set with its spec.
- **Words beside them.** Icons always appear with a word, except the player's transport, Back and More (⋯), and on the web the row arrows and the player's Mute, picture in picture and full screen. Each of these has an accessible name, and on the web a tooltip.
- **One source.** Each platform generates its assets from these files.
- **The wordmark** is drawn outlines (`shared/brand/wordmark.svg`), not a font.

## 8. Motion

Motion is quick and print-like: fills change, plates crossfade, sheets fade in. Lists and rows scroll to keep focus in view. Nothing else moves across the screen, and nothing scales on focus. The durations are tokens (`sys.motion.duration.*`); [motion.md](motion.md) sets the rules.
