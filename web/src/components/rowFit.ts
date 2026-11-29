// How much of the card at the window's edge shows.
const peek = 0.4;

// Sizes cards from their token size so that, from the row's start, the window's edge cuts one.
export function fitCards(track: HTMLElement) {
  const style = getComputedStyle(track);
  const token = Number.parseFloat(style.getPropertyValue("--card-token"));
  const gap = Number.parseFloat(style.columnGap);
  const room = track.clientWidth - Number.parseFloat(style.paddingInlineStart);
  const whole = Math.max(1, Math.round((room - peek * token) / (token + gap)));
  track.style.setProperty("--card-width", `${(room - whole * gap) / (whole + peek)}px`);
}

// Marks cards the window cuts, which show their picture only.
export function markCutCards(track: HTMLElement) {
  const edges = track.getBoundingClientRect();
  for (const card of track.children) {
    const box = card.getBoundingClientRect();
    card.toggleAttribute("data-cut", box.left < edges.left - 1 || box.right > edges.right + 1);
  }
}
