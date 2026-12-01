# One family, different apps

You can tell that Octave on a TV, in a browser and on a phone are related. They are not the same app: each client's layout and controls are designed for its device.

## What the family shares

### Identity

| Shared | Where it is set |
|---|---|
| The wordmark and the icons | [foundations.md](foundations.md) §7, `shared/brand/` |
| Dark only: a neutral near-black ground and one rose, which means "here and now"; state colours with words | [foundations.md](foundations.md) §2, `shared/tokens/` |
| Geist Serif for a title set large, Geist for everything else | [foundations.md](foundations.md) §3 |
| Large artwork shown whole, soft corners, no shadows, nothing printed on artwork but the play mark, words on solid ground, type cards | [principles.md](principles.md), [foundations.md](foundations.md) §5 and §6 |
| Shelves: rows that scroll sideways with no scrollbar, captions that move with their cards | [components.md](components.md#row) |
| A rose ring for focus; a rose line for the viewer's place; a player with its words on a solid band | [principles.md](principles.md) |
| One name for each thing, the voice, formats, reason sentences and the server-name rules | [voice.md](voice.md), `shared/words/` |
| Nothing plays, moves or reorders unless the viewer asked | [principles.md](principles.md), [motion.md](motion.md) |

### Promises

- **A thing keeps its name, icon and meaning** on every client, even where it moves.
- **One press, tap or click resumes** what you were watching, and every screen has one obvious next step.
- **Selecting a title does one thing:** in Continue watching it resumes; anywhere else it opens the title's page. Episode rows play.
- **Posters and cards carry no buttons.** Everything else about a title is in [the title menu](title-menu.md), and every one of those actions is also on the title's page.
- The accessibility, safety and untrusted-text rules hold everywhere.

## What each client decides

Each client designs these from its own device's conventions: navigation and where it sits, screen layout, density and type scale, how focus, hover and pressed look, opening focus, the order and place of actions on a page, menus and sheets, what shows at once and what is a step away, shortcuts, addresses and history, and which features suit the device.

- **A pattern made for one device stays there** unless another client's own design takes it. The plate that follows focus, two TV panes, the letter keyboard and side sheets are the TV's.
- **The primary action stays the most prominent one** on its screen.

| Client | Designed in |
|---|---|
| Android TV | [screens/](screens/): the TV parts. A rose ring always shows focus; Back steps out one part at a time |
| The web, Octave Web, served by the jellyscale server itself | [web/](web/README.md) |
| Android phones and tablets, iPhone and iPad | The phone and touch parts of [screens/](screens/), until each app's own design. A tablet's keyboard and pointer are designed with its app |
| Apple TV | Its own design, not yet written. Whether it uses Apple's own player is open; [the player](screens/07-player.md) doesn't decide it |

## Each platform's build

- **Android TV:** Jetpack Compose. The safe area is 5%: 96 by 54 px of the 1080p canvas, which is 48 by 27 dp ([foundations.md](foundations.md) §4).
- **Android phones and tablets:** Jetpack Compose. Touch targets are at least 48 dp.
- **iPhone and iPad:** SwiftUI. Touch targets are at least 44 pt, and the largest standard Dynamic Type size loses nothing.
- **Apple TV:** SwiftUI. The safe area is 80 by 60 points ([foundations.md](foundations.md) §4).

## The device's settings

Each client reads these from the device and offers no copy of them, but for the TV's subtitle size and style:

| Setting | What Octave does |
|---|---|
| Light or dark | Octave is dark on every device and doesn't read it |
| More contrast | The `contrast-more` mode: every text role uses the primary text colour, and subtle lines become strong |
| Less motion | The `motion-reduced` mode ([motion.md](motion.md)) |
| Text size | Every text role scales with it, to 200% and the largest standard Dynamic Type size; layouts wrap rather than cut. The TV changes layouts from 130% ([foundations.md](foundations.md#larger-text-on-the-tv)) |
| Captions | Subtitles look the way the device's caption settings say. "How subtitles look" opens those settings. On the TV a viewer can also set their own size and style in [the player](screens/07-player.md) |

## Tokens reach code only by generation

- **`shared/tokens/` is the only source.** Each platform generates its tokens from it: Kotlin for Android, Swift for Apple, CSS custom properties for the web. No colour, size or duration is ever typed by hand.
- **Units.** A `px` token is a dp on Android phones and a pt on Apple. On the TV a `px` is a pixel of the 1080p canvas, so it is half a dp on Android TV and one point on tvOS ([foundations.md](foundations.md) §1).
- **The resolver's modes** (form factor, contrast, motion) become each platform's own switches: Android's configuration and theme, Apple's environment values, and CSS media queries on the web (`prefers-contrast`, `prefers-reduced-motion`). The web declares `color-scheme: dark`, so the browser's own controls and scrollbars are dark too.
