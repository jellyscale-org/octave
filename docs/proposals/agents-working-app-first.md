# Proposal: a working app first, in AGENTS.md

**Platform: shared.** Status: proposed; awaiting a fresh-context review and the owner's approval. Tracked in octave#556.

## What is wrong or missing

- Agents spend most of their time refining designs and fixing details of screens that don't yet reach a server. After weeks of work no client browses or plays from jellyscale.
- `AGENTS.md` sets no priority between delivery and refinement, so every session picks its own, and new tasks join the board without being ranked against what a viewer needs first.
- The Product Owner's agent file says to keep work on Octave's purpose, but not that a working app comes first, nor that it keeps the delivery order.

## The exact new text

### `AGENTS.md`

Add this section after "Start here":

> ## Focus
>
> - Put a working app first: Home, the Films and Shows lists, the film and show pages, playback and playback settings, on Android TV and the web.
> - Take your next task from the Product Owner's order on the board; start nothing else without the Product Owner.
> - Rank every new task against that list; park any task that moves no item on it, but run groundwork for a listed item in parallel.
> - Never park a security fix, a safety-rule breach, a crash, a broken binding gate, or a CI or dependency fix that holds up a listed item.

### `.claude/agents/product-owner.md`

Replace "Keep the work on Octave's purpose; hardening, process and tooling come second." with:

> - Keep the work on a working app first (`AGENTS.md`, Focus); hardening, process and tooling come second.
> - Keep the delivery order on the board, give each session its next deliverable, and park every task that moves no item on the list.

## What it affects

- Every agent and session: what they start next, and which bugs and refinements they take up.
- The Product Owner: owns the order and parks what doesn't serve it.
- `AGENTS.md` grows by seven lines (a heading, four rules and two blank lines), from 197 to 204; it is already past its target of about 150 lines.
- "Prove each feature on Android TV and the web before the Android phone and Apple apps build it; run groundwork in parallel" stays as it is.
- What is parked now, and why, is in `docs/plans/005-working-app.md`, not in the rule.
- No code, design or test changes.
