const pressedName = "octave:play-pressed";
const frameName = "octave:first-frame";

let playbackNumber = 0;
let pendingNumber: number | undefined;

// A Play press numbers its playback; only that number leaves this module.
export function markPlayPressed(): void {
  playbackNumber += 1;
  pendingNumber = playbackNumber;
  performance.mark(pressedName, { detail: playbackNumber });
}

// Only Play-button playbacks are paired. A card, menu or countdown start finds nothing pending, so it leaves no pair.
export function watchFirstFrame(video: HTMLVideoElement): () => void {
  const number = pendingNumber;
  pendingNumber = undefined;
  let marked = false;
  let cancelFrame: (() => void) | undefined;

  const onFrame = () => {
    if (number === undefined || marked) return;
    marked = true;
    performance.mark(frameName, { detail: number });
  };
  const onPlay = () => {
    video.removeEventListener("play", onPlay);
    if (video.requestVideoFrameCallback) {
      const handle = video.requestVideoFrameCallback(onFrame);
      cancelFrame = () => video.cancelVideoFrameCallback(handle);
      return;
    }
    // Without a frame callback, the first playing event is the nearest the browser can say a frame is shown.
    video.addEventListener("playing", onFrame, { once: true });
  };

  video.addEventListener("play", onPlay);
  return () => {
    video.removeEventListener("play", onPlay);
    video.removeEventListener("playing", onFrame);
    cancelFrame?.();
    // The number belongs to this watcher alone. Leaving without a frame drops it, so no later start can use it.
  };
}
