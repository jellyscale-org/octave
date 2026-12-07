export type IconName = "add" | "back" | "next" | "search" | "account" | "more" | "play" | "check" | "down" | "alert" | "hidden" | "start-over" | "mark-not-watched" | "subtitles-and-audio";

export function Icon({ name }: { name: IconName }) {
  return <span className={`icon icon--${name}`} aria-hidden="true" />;
}
