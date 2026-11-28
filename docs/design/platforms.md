# Platforms

How each client turns the language into its own app: what stays the same, what adapts, and how tokens reach code.

## What never changes

Principle 5 ([principles.md](principles.md)): names, the order of actions, icons, reason sentences and states are the same on every client. A button called Resume on the TV is Resume on a phone, in the same place in its row, with the same words when it can't work.

## What adapts

Only size, density and input:

| | TV | Phone | Tablet | Web |
|---|---|---|---|---|
| Input | Remote: D-pad, Select, Back, and media keys where the remote has them | Touch, and the system Back | Touch, and a keyboard if attached | Keyboard and pointer, or touch |
| Focus | Always shown: a pink block or ring | Not shown while touching | Shown with a keyboard | Shown for the keyboard (`:focus-visible`), never on click |
| Appearance | Always dark | The device's light or dark setting | The same | The same |
| Sheets | A side sheet from the right; the subtitles and audio overlay centred | A bottom sheet | A side sheet or a dialog | A dialog or a menu |
| Back | The remote's Back steps out one part at a time, then leaves the screen | System Back | System Back | The browser's Back; Escape closes a sheet |
| Home's plate | Follows focus | Becomes the lead: Continue watching's first title, large, with Resume | The same as phones | The lead stays put; keyboard focus moves through the cards |

## Each platform

- **Android TV:** Jetpack Compose. The safe area is 5%: 96 by 54 px of the 1080p canvas, which is 48 by 27 dp ([foundations.md](foundations.md) §4).
- **Android phones and tablets:** Jetpack Compose. Touch targets are at least 48 dp.
- **The web, Octave Web:** served by the jellyscale server itself.
- **iPhone and iPad:** SwiftUI. Touch targets are at least 44 pt, and the largest standard Dynamic Type size loses nothing.
- **Apple TV:** SwiftUI. The safe area is 80 by 60 points ([foundations.md](foundations.md) §4). Whether it uses Apple's own player is open; [the player](screens/07-player.md) doesn't decide it.

## The device's settings

Each client reads these from the device and offers no copy of them, but for the TV's subtitle size and style:

| Setting | What Octave does |
|---|---|
| Light or dark | Phones, tablets and the web follow it. The TV and the player are always dark |
| More contrast | The `contrast-more` mode: every text role uses the primary text colour, and subtle lines become strong |
| Less motion | The `motion-reduced` mode ([motion.md](motion.md)) |
| Text size | Every text role scales with it, to 200% and the largest standard Dynamic Type size; layouts wrap rather than cut. The TV changes layouts from 130% ([foundations.md](foundations.md#larger-text-on-the-tv)) |
| Captions | Subtitles look the way the device's caption settings say. "How subtitles look" opens those settings. On the TV a viewer can also set their own size and style in [the player](screens/07-player.md) |

## Tokens reach code only by generation

- **`shared/tokens/` is the only source.** Each platform generates its tokens from it: Kotlin for Android, Swift for Apple, CSS custom properties for the web. No colour, size or duration is ever typed by hand.
- **Units.** A `px` token is a dp on Android phones and a pt on Apple. On the TV a `px` is a pixel of the 1080p canvas, so it is half a dp on Android TV and one point on tvOS ([foundations.md](foundations.md) §1).
- **The resolver's modes** (appearance, form factor, contrast, motion) become each platform's own switches: Android's configuration and theme, Apple's environment values, and CSS media queries on the web (`prefers-color-scheme`, `prefers-contrast`, `prefers-reduced-motion`).
