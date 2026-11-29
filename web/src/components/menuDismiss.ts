const pressEvents = ["mousedown", "mouseup", "click", "auxclick", "contextmenu"];

export function swallow(event: Event): void {
  event.preventDefault();
  event.stopPropagation();
}

// The menu is gone before the dismissing press ends, so the rest of that press is caught here.
export function swallowRestOfPress(): void {
  function stop() {
    for (const name of pressEvents) document.removeEventListener(name, swallow, true);
    document.removeEventListener("pointerdown", stop, true);
    document.removeEventListener("keydown", stop, true);
  }
  for (const name of pressEvents) document.addEventListener(name, swallow, true);
  document.addEventListener("pointerdown", stop, true);
  document.addEventListener("keydown", stop, true);
}
