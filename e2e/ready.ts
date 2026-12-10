import { expect, type Page } from "@playwright/test";

export async function screenReady(page: Page, heading?: string) {
  const screen = heading === undefined
    ? page.getByRole("heading", { level: 1 }).first()
    : page.getByRole("heading", { level: 1, name: heading, exact: true });
  await expect(screen).toBeVisible();
}

export async function initialScreenReady(page: Page, heading?: string) {
  await screenReady(page, heading);
  await expect(page.locator("body")).toBeFocused();
}
