import { expect, test, type Page } from "@playwright/test";
import { appAddress } from "./servers.ts";

async function readVariantTokens(page: Page) {
  return page.evaluate(() => {
    const tokens = getComputedStyle(document.documentElement);
    return {
      textPrimary: tokens.getPropertyValue("--sys-color-text-primary").trim(),
      textSecondary: tokens.getPropertyValue("--sys-color-text-secondary").trim(),
      lineSubtle: tokens.getPropertyValue("--sys-color-line-subtle").trim(),
      lineStrong: tokens.getPropertyValue("--sys-color-line-strong").trim(),
      focus: tokens.getPropertyValue("--sys-motion-duration-focus").trim(),
      enter: tokens.getPropertyValue("--sys-motion-duration-enter").trim(),
      exit: tokens.getPropertyValue("--sys-motion-duration-exit").trim(),
      crossfade: tokens.getPropertyValue("--sys-motion-duration-crossfade").trim(),
      dwell: tokens.getPropertyValue("--sys-motion-duration-dwell").trim(),
      patience: tokens.getPropertyValue("--sys-motion-duration-patience").trim(),
      linger: tokens.getPropertyValue("--sys-motion-duration-linger").trim(),
    };
  });
}

function milliseconds(value: string) {
  if (value.endsWith("ms")) return Number.parseFloat(value);
  return Number.parseFloat(value) * 1000;
}

for (const colorScheme of ["dark", "light"] as const) {
  test(`contrast and reduced-motion settings apply without changing ${colorScheme} defaults`, async ({ page, browser }) => {
    await page.emulateMedia({ colorScheme, contrast: "no-preference", reducedMotion: "no-preference" });
    await page.goto(appAddress);
    const standard = await readVariantTokens(page);
    expect(standard.textSecondary).not.toBe(standard.textPrimary);
    expect(standard.lineSubtle).not.toBe(standard.lineStrong);
    expect(milliseconds(standard.focus)).toBeGreaterThan(0);

    const context = await browser.newContext({ colorScheme, contrast: "more" });
    const higherContrastPage = await context.newPage();
    await higherContrastPage.goto(appAddress);
    const higherContrast = await readVariantTokens(higherContrastPage);
    await context.close();
    expect(higherContrast.textSecondary).toBe(higherContrast.textPrimary);
    expect(higherContrast.lineSubtle).toBe(higherContrast.lineStrong);

    await page.emulateMedia({ reducedMotion: "reduce" });
    const reduced = await readVariantTokens(page);
    for (const duration of [reduced.focus, reduced.enter, reduced.exit, reduced.crossfade]) {
      expect(milliseconds(duration)).toBe(0);
    }
    expect(reduced.dwell).toBe(standard.dwell);
    expect(reduced.patience).toBe(standard.patience);
    expect(reduced.linger).toBe(standard.linger);

    await page.emulateMedia({ contrast: "no-preference", reducedMotion: "no-preference" });
    expect(await readVariantTokens(page)).toEqual(standard);
  });
}
