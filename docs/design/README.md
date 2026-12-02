# Design language

Octave's one design language, Dark room, for every client. It is made for watching with the lights down, so the pictures stay the brightest thing on screen. The web session owns it and `shared/` ([architecture](../architecture.md)); each platform may add a design supplement.

| Document | Holds |
|---|---|
| [principles.md](principles.md) | What every screen must achieve, and what makes it Dark room |
| [voice.md](voice.md) | Words, names, formats, and how the server is named |
| [foundations.md](foundations.md) | Tokens, colour, type, large text, space, shape, artwork, icons |
| [motion.md](motion.md) | What moves, and when |
| [components.md](components.md) | Every component and its states |
| [platforms.md](platforms.md) | What the family shares, what each client decides, and how tokens reach code |
| [title-menu.md](title-menu.md) | What can be done with a title, on every client |
| [profile-menu.md](profile-menu.md) | A person's menu and the account menu, on every client |
| [web/](web/README.md) | The web client's screens, keys and addresses |
| [tv/](tv/README.md) | The Android TV design supplement |
| [review-criteria.md](review-criteria.md) | What a design review checks |

The screens: what each is for on every client, and its layout and input on the TV and phones.

1. [Signing in](screens/01-sign-in.md)
2. [Films and Shows](screens/02-films-and-shows.md)
3. [Seasons and episodes](screens/03-seasons-and-episodes.md)
4. [A film's details](screens/04-title-details.md)
5. [Home](screens/05-home.md)
6. [Search](screens/06-search.md)
7. [The player](screens/07-player.md)
8. [Settings](screens/08-settings.md)
9. [Who's watching?](screens/09-whos-watching.md)

Shared data, which every client generates its own code from:
- `shared/tokens/`: design tokens, and the colour pairs whose contrast must hold;
- `shared/words/`: the vocabulary, the reason words and the server-name test cases;
- `shared/brand/`: the wordmark and the icons.
