import type { Engine, EngineListener, PlayerSource } from "./engine.ts";
import { trackLabel } from "./labels.ts";
import { isInScope, type MediaScope } from "./linkGuard.ts";

// An original file in <video>, its subtitles as WebVTT <track>s. Chrome and Firefox expose one audio track.
// shortcut: the element follows a same-origin redirect and the policy only bounds the origin; a fetched stream refuses redirects.
export function startFile(
  video: HTMLVideoElement,
  source: PlayerSource,
  scope: MediaScope,
  startAt: number,
  listener: EngineListener,
): Engine {
  if (!source.subtitles.every((subtitle) => isInScope(scope, subtitle.link))) {
    listener.failed();
    return { chooseAudio: () => undefined, chooseSubtitles: () => undefined, facts: () => ({}), destroy: () => undefined };
  }

  const elements = source.subtitles.map((subtitle) => {
    const element = document.createElement("track");
    element.kind = "subtitles";
    element.srclang = subtitle.language;
    element.label = trackLabel({ language: subtitle.language });
    element.src = subtitle.link;
    video.append(element);
    return element;
  });
  const subtitles = elements.map((element, index) => ({ id: String(index), label: element.label }));

  const choose = (id: string | undefined) => {
    elements.forEach((element, index) => {
      element.track.mode = String(index) === id ? "showing" : "disabled";
    });
    listener.tracks({ audio: [], subtitles, subtitleId: id });
  };

  // Only the code is read: an error's message can carry the link.
  const onError = () => listener.failed();
  const onMetadata = () => {
    if (startAt > 0) video.currentTime = startAt;
  };
  video.addEventListener("error", onError);
  video.addEventListener("loadedmetadata", onMetadata, { once: true });
  video.src = scope.link;
  choose(undefined);

  return {
    chooseAudio: () => undefined,
    chooseSubtitles: choose,
    facts: () => ({}),
    destroy: () => {
      video.removeEventListener("error", onError);
      video.removeEventListener("loadedmetadata", onMetadata);
      video.removeAttribute("src");
      elements.forEach((element) => element.remove());
      video.load();
    },
  };
}
