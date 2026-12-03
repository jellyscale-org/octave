# Proposal: design change E, the letter strip instead of Jump to a letter

**Platform: shared** (phones and the web's narrow layout; tablets, the wider web and the TV only lose a word). Status: reviewed and approved on 2026-12-03, without the hold-to-open grid. It changes nothing until it merges. Tracked in octave#525.

## What is wrong or missing

- Tried on a phone, the Jump to a letter button was redundant and hard to find among the filters. Decided on octave#525: no visible Jump to a letter anywhere, phones included; the side letter strip is the way to jump, by drag or tap, with a route kept for screen readers.
- Change D's text still puts the button and its grid of letters on phones and in the web's narrow layout.

## Where the exact new text is

On branch `design/letter-strip`, one commit touching only `docs/design/`: `docs(shared): make the letter strip the way to jump on phones, with no Jump to a letter button` — `screens/02-films-and-shows.md`, `web/films-and-shows.md`, `web/README.md`, `components.md` (Letter index).

## What changes

- **The strip:** one control down a phone's right edge, at least 48 dp (44 pt) wide, inside Android's gesture insets, and as tall as the space beside the grid. Touch and pointer act on it as a whole: the letter under the finger shows large, lifting chooses it, a tap is the same, and sliding off sideways cancels. A spot with no titles chooses the next letter that has some. In another order, lifting switches to title order, and the line under the count offers Back to the earlier order. The button and its grid of letters go.
- **Screen readers and keyboards:** the strip is also the "Letters" group, an accessibility container holding a button named "Jump to M" for each letter with titles (letters with none skipped), before the grid in the apps' reading order, and on the web reached by "Skip to letters" and as one Tab stop with arrows inside. The focused letter shows the ring and the large letter; Enter or Space chooses it. No hidden copy is needed, so the grid sheet isn't kept for it.
- **Short phones and large text:** the strip never folds on a phone, which would take the grid's width; it draws every second letter with a dot between, then every third, while every letter keeps its spot, and the large letter grows with the text size. Tablets and the wider web keep change D's whole letters and folding.

## The gates, checked

- **WCAG 2.2, 2.5.8 Target Size (Minimum):** "Targets that allow for values to be selected spatially based on position within the target are considered one target", with sliders as the example ([Understanding 2.5.8](https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html), note 1). The strip, at least 48 px wide and hundreds tall, is that one target: met.
- **WCAG 2.2, 2.5.7 Dragging Movements:** the same page's slider example accepts "click/tap anywhere on the slider track" as the way without dragging ([Understanding 2.5.7](https://www.w3.org/WAI/WCAG22/Understanding/dragging-movements.html)). A tap on the strip is that: met.
- **Android, 48 dp:** "each interactive UI element have a focusable area, or touch target size, of at least 48dp x 48dp" ([Android accessibility](https://developer.android.com/guide/topics/ui/accessibility/apps)). The strip is one element, at least 48 dp each way: met.
- **Apple, 44 pt:** iOS and iPadOS controls default to 44 by 44 pt, with 28 by 28 pt as the minimum ([HIG, Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)). The strip is wider and taller than 44 pt: met.
- **The web README's 48 px rule** gets the strip as its one named exception, on the strength of that WCAG note; the strip's letters are buttons only for screen readers and keyboards.

## The compromise

The gates are met by the strip as one control, not by each letter. Each letter's own spot is small: about 20 dp tall and 48 dp wide on a typical phone, smaller held sideways. An unsteady hand may land a letter off; the large letter shown before lifting, and sliding off to cancel, let it correct, but it still needs care. The grid of large letters behind Jump to a letter didn't have this. Android's back gesture shares the right edge; the strip is inset from it, and how well that works needs a device test.

## For the owner

Accept the small letter spots as the price of no button? If not, the smallest fix is to bring back the grid of large letters, opened by touching and holding the strip, with nothing added to the line of controls.

## Unproven

- How often a tap lands one letter off, and whether viewers find the strip without a button; only testing on phones can say.
- Whether the strip reads clearly with every second or third letter drawn on short screens and at large text.

## What it affects

- **The web's Films and Shows page, narrow layout:** the button and grid sheet go; the strip takes taps at any spot and keyboard arrows.
- **Phone apps,** when designed: the strip as above.
- **The TV supplement** (`docs/design/tv/`, the TV session's): F3, F6 and the status row still name Jump to a letter from change C; the TV already has no button since change D.
- **Words:** `action.jumpToLetter` leaves the line; letters keep their names, "Jump to M".
