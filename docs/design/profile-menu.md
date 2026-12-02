# A person's menu and the account menu

What can be done about who is watching, on every client. Anyone at the screen can open these menus, so nothing in them shows history, and nothing in them can show history with one press. Rules and words: [Who's watching?](screens/09-whos-watching.md).

## Opening them

| Menu | Opened by | Shown as |
|---|---|---|
| A name's menu, on Who's watching? | Its Options control (⋯) on every client; holding Select on the name (TV); pressing and holding it (touch); right-click, the context-menu key or Shift+F10 (web) | TV: a side sheet. Touch: a bottom sheet. Web: a menu at the control or the pointer; a bottom sheet in a narrow window |
| The account menu | The account button in the top bar; while watching with others, also the "Watching with others" line | As a name's menu, from the button or the line |

Holding, right-clicking and the menu key are shortcuts: every item is reachable by Options or the account button without them.

## A name's menu

| Item, in this order | Offered when | Does |
|---|---|---|
| Watch with others, with "{name}'s library, without anything {name} has started or finished. What you watch is saved to {name} as usual." | Always | Opens their Home with their history hidden ([09](screens/09-whos-watching.md), B3) |
| Go straight to {name}'s library, with "Skip this question while {name} is the only one signed in here. Asks first." | They are the only one signed in, and the screen asks | Asks first (B8) |
| Sign out {name}, with "Asks first. {name}'s place stays on {server}." | Always | Asks first (B12) |

Settings and Switch profile are not in it: nobody is watching yet.

## The account menu

It is headed by the person's name. Its first item depends on whether their history shows, so the press that opens it, or one more Select or Enter, never shows history.

| Screen | History shows | History hidden (watching with others) |
|---|---|---|
| Shared | Watch with others; Switch profile; Settings; Go straight to {name}'s library…; Approve a TV (web); Sign out | Switch profile; Stop watching with others; Settings; Go straight to {name}'s library…; Approve a TV (web); Sign out |
| Personal | Watch with others; Settings; Ask who's watching each time; Approve a TV (web); Sign out | Settings; Stop watching with others; Ask who's watching each time; Approve a TV (web); Sign out |

Watch with others has the help "Hides {name}'s history here. What you watch is saved as usual."; Stop watching with others has "Shows {name}'s history on this screen now."

- **Stop watching with others is never first.** There is no "Keep watching with others": closing the menu (Back, Escape, outside it, or the same button again) keeps history hidden.
- **Go straight to {name}'s library…** shows only while they are the only one signed in and the screen asks. On a screen that goes straight, the item is "Ask who's watching each time", or on a phone "Others use this phone too: ask who's watching", on a tablet "Others use this tablet too: ask who's watching".
- **Switch profile** brings the question back ([09](screens/09-whos-watching.md), B7). A personal screen has no question, so no Switch profile.

## Behaviour

- It opens focused on its first item. **The press, click, release or key that opens it chooses nothing.**
- Back or Escape closes it unchanged, focus on what opened it. On the web, Tab closes it too; Up and Down wrap, Home and End jump.
- **A click or tap outside only closes it:** nothing beneath is pressed, followed, scrolled or opened, by either mouse button.
- **Press and hold** is timed by Octave where the platform sends no event for it; moving or scrolling cancels it, and lifting the finger chooses nothing. After a hold, focus is on the first item, and only what the lifting finger sends is ignored: a hold that slides off the name never swallows the next tap, and a key press or an assistive technology's activation is never ignored.
- **Watch with others and Stop watching with others act in place,** with no confirmation: the same page, view and focus. Focus returns to what opened the menu, or to the account button if the line it was opened from has gone.
- **Go straight and Sign out ask first,** centred ([components.md](components.md), Sheet and scrim), their buttons one under the other: **Cancel**, first and focused, then the action named in full ("Go straight to {name}'s library", "Sign out"). Back or Escape is Cancel, and focus returns to what opened the menu.

## Words

`who.withOthers`, `who.withOthersHelp`, `who.withOthersHere`, `who.stopWithOthers`, `who.stopWithOthersHelp`, `who.switchProfile`, `who.goStraight`, `who.goStraightHelp`, `who.askEachTime`, `who.othersUseThisPhone`, `who.othersUseThisTablet`, `who.signOutAction`, `who.options`, `nav.settings`, `action.approveTv`, `action.signOut`, `action.cancel`.

## Accessibility

- Each menu is named: "Options for {name}", or "Account: {name}". Each item reads its name, then its help.
- Every item is also a named action on the name for a screen reader, so nobody needs to hold.
- At 200% text and at large text on the TV, every item and its help stay whole; the list scrolls by whole items.
