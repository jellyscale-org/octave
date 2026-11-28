# The title menu

Everything that can be done with a title from wherever it is listed, on every client. Posters and cards carry no buttons.

## Opening it

| Client | Opened by | Shown as |
|---|---|---|
| TV | Holding Select | A side sheet |
| Touch | Pressing and holding | A bottom sheet |
| Web | Right-click, the context-menu key or Shift+F10; pressing and holding on touch | A menu at the pointer or the focused item; a bottom sheet in a narrow window |

**Used on:** every card on Home, Films, Shows and Search, and every episode row.

## Actions

The order is the same in every menu and in More on a title's page.

| Action, in this order | Applies when | Does |
|---|---|---|
| Remove from Continue watching | The title, or this episode, is on Continue watching | Takes it off and keeps your place |
| Mark as watched, or Mark as not watched | A film or an episode: one of the two, by its current mark | Changes the mark at once |
| Details | The title has a page and this is not it. An episode has none | Opens the title's page |
| Open in new tab | Web only, where there is a Details | Opens the title's page in a new tab |
| Resume, or Play | Always. Resume when you have a place in the title. A show names the episode ("Resume S2 E4") | Plays at once |
| Start over | You have a place in the title | Plays from the beginning |
| Clear your place | You have a place in the title | Asks first, then forgets your place. The watched mark stays |

After them, on a Home row, come the row's name and its actions ([Home](screens/05-home.md), B6).

- **What does not apply is left out,** and so is what the server cannot do. Nothing shows disabled.
- **Changing the mark never loses your place.** Where you have a place, Mark as watched and Mark as not watched are offered only if the place is kept, or the change can be undone, restoring the mark and the place together. The TV has no Undo, so there the place must be kept.
- **A Continue watching card for a show stands for its episode:** every action is about that episode, except that Details opens the show at that season and Remove takes the show off Continue watching.
- **A show anywhere else** has Details, then Resume or Play. Marking a whole show joins only once the server can do it in one step, and then asks first.

## Behaviour

- It opens focused on its first item. **The press, click, release or key that opens it chooses nothing.**
- Back or Escape closes it unchanged, with focus on the card. On the web, Tab closes it too; Up and Down wrap, Home and End jump.
- **A click or tap outside only closes it:** nothing beneath is pressed, followed, scrolled or opened, by either mouse button. The next press works as usual.
- **After a press and hold,** only what the lifting finger sends is ignored. A key press or an assistive technology's activation is never ignored.
- **After an action,** focus stays on the card. After Remove from Continue watching, or Clear your place on Continue watching, it goes to the card that took its place (the new last one, or the next row once none is left); after Move, to the moved row's card; after Hide, to the next row. Change Home… opens the editor on that row.
- **Nothing is only here:** every title action is also on the title's page, and an episode's in its row's menu, opened by its More button. The row actions are also in Home's editor.
- **Large text on the TV:** the sheet takes `sys.large-text.sheet-width`; names wrap; the list shows whole entries only and scrolls to keep focus whole, with a chevron where more follow; a row's name never shows without its first action. The title's note follows the last action ([components.md](components.md), Reading block).

## On the web

- **Press and hold** must work in every browser the web supports: Octave times the hold itself where the browser sends no event for it, and moving or scrolling cancels it. The browser's own preview of a held link is turned off on posters.
- **Open in new tab** opens the title's page. Middle-click and Ctrl-click stay the browser's own, and Shift+right-click is left to the browser.

## Clear your place

- A confirmation, centred ([components.md](components.md), Sheet and scrim); at large text on the TV it takes the safe area. It says "Clear your place in {title}?" and "It will start from the beginning next time. You can’t undo this."
- Its buttons, one under the other, are **Cancel**, first and focused, then **Clear your place**: on the TV, Down then Select clears.
- Back or Escape is Cancel. After clearing, a toast says "Your place is cleared." It has no Undo.

## Where each action is on a title's page

| Action | A film's page | A show's page |
|---|---|---|
| Resume or Play | The main button | The main button, and each episode row |
| Start over | Its own button | The episode row's More |
| Mark as watched or not | More; the web shows it as a button | The episode row's More; the whole show, in the show's More |
| Remove from Continue watching | More | The show's More, and the episode row's More |
| Clear your place | More | The episode row's More |

Open in new tab is the browser's own there, and Details is the page itself.

## Words

`action.removeFromContinue`, `action.markWatched`, `action.markNotWatched`, `action.details`, `action.openInNewTab`, `action.resume`, `action.play`, `action.resumeEpisode`, `action.playEpisode`, `action.startOver`, `action.clearPlace`, `action.cancel`, `clearPlace.title`, `clearPlace.body`, `toast.clearedPlace`.

## What jellyscale must give

Each action shows only once the server can do what it needs.

- Playing from your place, and from the beginning when asked.
- A title's page.
- Marking watched and not watched, keeping your place or restoring both. A whole show in one step, for marking a show.
- Taking a title off Continue watching and keeping your place. Putting it back, for its Undo.
- Forgetting your place in a title without changing its mark, for Clear your place.
- Whether each listed title is watched or part-way through, and whether it is on Continue watching.
- A viewer's Home rows, for the row actions.
