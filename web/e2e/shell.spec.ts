import AxeBuilder from "@axe-core/playwright";
import { expect, test } from "@playwright/test";
import { appAddress, prefixedAddress } from "./servers.ts";
import { watchPolicy } from "./violations.ts";

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];

for (const address of [appAddress, prefixedAddress]) {
  test(`the app opens at ${new URL(address).pathname} with nothing refused or missing`, async ({ page }) => {
    const failures: string[] = [];
    page.on("pageerror", (error) => failures.push(error.message));
    page.on("response", (response) => {
      if (!response.ok()) failures.push(`${response.status()} ${response.url()}`);
    });
    const violations = await watchPolicy(page);

    await page.goto(address, { waitUntil: "networkidle" });

    await expect(page.getByRole("heading", { name: "Octave" })).toBeVisible();
    expect(await violations()).toEqual([]);
    expect(failures).toEqual([]);
  });
}

for (const colorScheme of ["light", "dark"] as const) {
  test(`the app has no serious accessibility finding in ${colorScheme}`, async ({ page }) => {
    await page.emulateMedia({ colorScheme });
    await page.goto(appAddress);
    await expect(page.getByRole("heading", { name: "Octave" })).toBeVisible();

    // axe injects its script through the browser's test protocol, so the page's policy stays on.
    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();

    const serious = results.violations.filter(({ impact }) => impact === "serious" || impact === "critical");
    expect(serious).toEqual([]);
  });
}
