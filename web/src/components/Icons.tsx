export type IconName = "back" | "next" | "search" | "account";

export function Icon({ name }: { name: IconName }) {
  return <span className={`icon icon--${name}`} aria-hidden="true" />;
}
