import { useEffect, useMemo, useState } from "react";

const volumeStep = 0.1;

function clampVolume(value: number): number {
  return Math.min(1, Math.max(0, Math.round(value * 10) / 10));
}

export interface Controls {
  readonly fullScreen: boolean;
  readonly pictureInPicture: boolean;
  readonly hasPictureInPicture: boolean;
  readonly skipSeconds: number;
  playPause(): void;
  skip(direction: 1 | -1): void;
  seek(time: number): void;
  setVolume(volume: number): void;
  stepVolume(direction: 1 | -1): void;
  toggleMute(): void;
  toggleFullScreen(): void;
  togglePictureInPicture(): void;
}

// Where the browser will not start a film with sound, play() is refused and the player waits on Play.
function play(video: HTMLVideoElement) {
  video.play().catch(() => undefined);
}

// skipSeconds is the viewer's stored skip step.
export function useControls(video: HTMLVideoElement | null, container: HTMLElement | null, skipSeconds: number): Controls {
  const [fullScreen, setFullScreen] = useState(false);
  const [pictureInPicture, setPictureInPicture] = useState(false);

  useEffect(() => {
    const onFullScreen = () => setFullScreen(document.fullscreenElement !== null && document.fullscreenElement === container);
    document.addEventListener("fullscreenchange", onFullScreen);
    return () => document.removeEventListener("fullscreenchange", onFullScreen);
  }, [container]);

  useEffect(() => {
    if (!video) return;
    const enter = () => setPictureInPicture(true);
    const leave = () => setPictureInPicture(false);
    video.addEventListener("enterpictureinpicture", enter);
    video.addEventListener("leavepictureinpicture", leave);
    return () => {
      video.removeEventListener("enterpictureinpicture", enter);
      video.removeEventListener("leavepictureinpicture", leave);
    };
  }, [video]);

  return useMemo<Controls>(() => ({
    fullScreen,
    pictureInPicture,
    hasPictureInPicture: document.pictureInPictureEnabled === true,
    skipSeconds,
    playPause: () => {
      // Before the engine gives the element its source, play() would leave it stuck at the start.
      if (!video?.src) return;
      if (video.paused) play(video);
      else video.pause();
    },
    skip: (direction) => {
      if (!video) return;
      const end = Number.isFinite(video.duration) ? video.duration : video.currentTime;
      video.currentTime = Math.min(end, Math.max(0, video.currentTime + direction * skipSeconds));
    },
    seek: (time) => {
      if (video) video.currentTime = time;
    },
    setVolume: (volume) => {
      if (!video) return;
      video.volume = clampVolume(volume);
      video.muted = volume === 0;
    },
    stepVolume: (direction) => {
      if (!video) return;
      video.volume = clampVolume(video.volume + direction * volumeStep);
      video.muted = false;
    },
    toggleMute: () => {
      if (video) video.muted = !video.muted;
    },
    toggleFullScreen: () => {
      if (document.fullscreenElement) document.exitFullscreen().catch(() => undefined);
      else container?.requestFullscreen().catch(() => undefined);
    },
    togglePictureInPicture: () => {
      if (!video) return;
      if (document.pictureInPictureElement) document.exitPictureInPicture().catch(() => undefined);
      else video.requestPictureInPicture().catch(() => undefined);
    },
  }), [video, container, fullScreen, pictureInPicture, skipSeconds]);
}
