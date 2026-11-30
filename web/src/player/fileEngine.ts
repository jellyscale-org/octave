import type { Engine, EngineListener, PlayerSource, SubtitleLink } from "./engine.ts";
import { trackLabel } from "./labels.ts";
import type { MediaScope } from "./linkGuard.ts";
import { fetchMediaText } from "./mediaFetch.ts";

const idle: Engine = { chooseAudio: () => undefined, chooseSubtitles: () => undefined, facts: () => ({}), destroy: () => undefined };

// A subtitle is fetched through the media client and handed to <track> as a blob: address, revoked once read,
// so its link never sits in the page and a redirect is refused. One the server does not have is left out.
async function subtitleTrack(scope: MediaScope, subtitle: SubtitleLink): Promise<HTMLTrackElement | undefined> {
  const text = await fetchMediaText(scope, subtitle.link);
  if (text === undefined) return undefined;
  const address = URL.createObjectURL(new Blob([text], { type: "text/vtt" }));
  const element = document.createElement("track");
  element.kind = "subtitles";
  element.srclang = subtitle.language;
  element.label = trackLabel({ language: subtitle.language });
  const revoke = () => URL.revokeObjectURL(address);
  element.addEventListener("load", revoke, { once: true });
  element.addEventListener("error", revoke, { once: true });
  element.src = address;
  return element;
}

// An original file in <video>. Chrome and Firefox expose one audio track.
// The element itself follows a same-origin redirect and holds the link in its src: no page can stop either,
// so the server must answer media without a redirect (jellyscale#326).
export async function startFile(
  video: HTMLVideoElement,
  source: PlayerSource,
  scope: MediaScope,
  startAt: number,
  listener: EngineListener,
): Promise<Engine> {
  const loaded = await Promise.all(source.subtitles.map((subtitle) => subtitleTrack(scope, subtitle))).catch(() => undefined);
  if (!loaded) {
    listener.failed();
    return idle;
  }
  const elements = loaded.filter((element) => element !== undefined);
  elements.forEach((element) => video.append(element));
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
      elements.forEach((element) => {
        URL.revokeObjectURL(element.src);
        element.remove();
      });
      video.load();
    },
  };
}
