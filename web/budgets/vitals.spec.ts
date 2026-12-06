// Lab Core Web Vitals in installed Chrome: the median of five cold loads at 10 Mbit/s, 40 ms and a 4x slower CPU.
// Interaction to Next Paint needs something to interact with; measure it with the first control.
import { devices, expect, test, type Browser, type BrowserContextOptions } from "@playwright/test";
import { appAddress, goesStraightToRobin } from "../e2e/servers.ts";

declare global {
  interface Window {
    vitals: { largestPaint: number; layoutShift: number };
  }
}

const bytesPerSecond = 10_000_000 / 8;

async function measureColdLoad(browser: Browser, options: BrowserContextOptions) {
  const context = await browser.newContext({ storageState: goesStraightToRobin, ...options });
  const page = await context.newPage();
  const session = await context.newCDPSession(page);
  await session.send("Network.enable");
  await session.send("Network.emulateNetworkConditions", {
    offline: false,
    latency: 40,
    downloadThroughput: bytesPerSecond,
    uploadThroughput: bytesPerSecond,
  });
  await session.send("Emulation.setCPUThrottlingRate", { rate: 4 });
  await page.addInitScript(() => {
    window.vitals = { largestPaint: 0, layoutShift: 0 };
    new PerformanceObserver((list) => {
      for (const entry of list.getEntries()) window.vitals.largestPaint = entry.startTime;
    }).observe({ type: "largest-contentful-paint", buffered: true });
    // The sum of all shifts: never less than the windowed score the metric reports.
    new PerformanceObserver((list) => {
      for (const entry of list.getEntries() as (PerformanceEntry & { value: number; hadRecentInput: boolean })[]) {
        if (!entry.hadRecentInput) window.vitals.layoutShift += entry.value;
      }
    }).observe({ type: "layout-shift", buffered: true });
  });
  await page.goto(appAddress, { waitUntil: "networkidle" });
  // On a busy machine the first frame can be shown after the network goes quiet; read the paint once it is reported.
  await page.waitForFunction(() => window.vitals.largestPaint > 0, undefined, { timeout: 10_000 });
  const vitals = await page.evaluate(() => window.vitals);
  await context.close();
  return vitals;
}

function median(values: number[]) {
  const sorted = values.toSorted((first, second) => first - second);
  return sorted[Math.floor(sorted.length / 2)] ?? Number.NaN;
}

const screens = { mobile: devices["Pixel 7"], desktop: devices["Desktop Chrome"] };

for (const [name, options] of Object.entries(screens)) {
  test(`Core Web Vitals on ${name}`, async ({ browser }) => {
    const runs = [];
    for (let run = 0; run < 5; run += 1) runs.push(await measureColdLoad(browser, options));
    const largestPaint = median(runs.map((vitals) => vitals.largestPaint));
    const layoutShift = median(runs.map((vitals) => vitals.layoutShift));
    console.log(`${name}: LCP ${Math.round(largestPaint)} ms, CLS ${layoutShift.toFixed(3)}`);

    expect(largestPaint).toBeGreaterThan(0);
    expect(largestPaint).toBeLessThanOrEqual(2500);
    expect(layoutShift).toBeLessThanOrEqual(0.1);
  });
}
