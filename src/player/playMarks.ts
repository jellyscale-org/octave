const pressedName = "octave:play-pressed";
const frameName = "octave:first-frame";

let playbackNumber = 0;
let framedNumber = 0;

// A Play press numbers its playback; only that number leaves this module.
export function markPlayPressed(): void {
  playbackNumber += 1;
  performance.mark(pressedName, { detail: playbackNumber });
}

export function markFirstFrame(): void {
  if (framedNumber === playbackNumber) return;
  framedNumber = playbackNumber;
  performance.mark(frameName, { detail: playbackNumber });
}

// Marks one video's first presented frame after Play, and no later frame of the same playback.
export function watchFirstFrame(video: HTMLVideoElement): () => void {
  let cancelFrame: (() => void) | undefined;

  const onPlaying = () => markFirstFrame();
  const onPlay = () => {
    video.removeEventListener("play", onPlay);
    if (video.requestVideoFrameCallback) {
      const handle = video.requestVideoFrameCallback(() => markFirstFrame());
      cancelFrame = () => video.cancelVideoFrameCallback(handle);
      return;
    }
    // Without a frame callback, the first playing event is the nearest the browser can say a frame is shown.
    video.addEventListener("playing", onPlaying, { once: true });
  };

  video.addEventListener("play", onPlay);
  return () => {
    video.removeEventListener("play", onPlay);
    video.removeEventListener("playing", onPlaying);
    cancelFrame?.();
  };
}
