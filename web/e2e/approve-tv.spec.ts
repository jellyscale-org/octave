import AxeBuilder from "@axe-core/playwright";
import { expect, test, type APIRequestContext, type BrowserContext, type Page } from "@playwright/test";
import { screenReady } from "./ready.ts";
import { emptyBrowser, fakeServerAddress } from "./servers.ts";
import { addPersonButton, endAtServer, recordRequests, seedSignIn, signInButton, type Sent } from "./signIn.ts";
import { watchPolicy } from "./violations.ts";

// Approving a TV from a phone or computer, against the fake server's operations built from the contract.
test.use({ storageState: emptyBrowser });

const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];
const approveQuestion = (page: Page) => page.getByRole("heading", { level: 1, name: "Approve a TV?" });
const approveButton = (page: Page) => page.getByRole("button", { name: "Approve", exact: true });
const declineButton = (page: Page) => page.getByRole("button", { name: "Decline", exact: true });
const codeField = (page: Page) => page.getByRole("textbox", { name: "Code on the TV" });
const deviceQuestion = (page: Page) => page.getByRole("heading", { level: 1, name: "Is this your own device?" });
// What the TV says it is keeps its own direction inside the sentence.
const isolated = (name: string) => `\u2068${name}\u2069`;
const warning = "Approving signs this TV in as the account signed in here. If you can’t see this code on a TV in front of you, or someone sent it to you, choose Decline.";

async function waitingTv(request: APIRequestContext, options: { name?: string | null; ended?: boolean } = {}): Promise<string> {
  const query = new URLSearchParams();
  const name = options.name === undefined ? "Shield TV" : options.name;
  if (name !== null) query.set("name", name);
  if (options.ended) query.set("ended", "true");
  const answer = await (await request.post(`${fakeServerAddress}fake/tv?${query}`)).json();
  return answer.code;
}

async function approvedBy(request: APIRequestContext, code: string): Promise<string | null> {
  const answer = await (await request.get(`${fakeServerAddress}fake/tv/state?code=${code}`)).json();
  return answer.approvedBy;
}

async function steer(context: BrowserContext, name: string, value: string) {
  await context.addCookies([{ name, value, url: fakeServerAddress }]);
}

function approvals(sent: readonly Sent[]) {
  return sent.filter((request) => request.method === "POST" && new URL(request.url).pathname.startsWith("/api/v1/tv-approvals/"));
}

// The code reached the server only in its own operations: the approval's path and the proof trip's query. The
// link the person opened is the TV's own, whose fragment no browser sends.
function expectCodeOnlyInOperations(sent: readonly Sent[], code: string) {
  for (const request of sent.filter((each) => each.url.includes(code.slice(0, 4)))) {
    const address = new URL(request.url);
    expect(address.origin).toBe(new URL(fakeServerAddress).origin);
    const operation = address.pathname === "/api/v1/sign-in/web" || address.pathname.startsWith("/api/v1/tv-approvals/");
    expect(operation || (address.pathname === "/tv" && address.search === "")).toBe(true);
  }
}

async function sessionStorageText(page: Page) {
  return page.evaluate(() => JSON.stringify(Object.entries(sessionStorage)));
}

test("a signed-in browser opens the TV's link, sees what the TV says it is, and approves it with a proof", async ({ page, request }) => {
  const violations = await watchPolicy(page);
  const sent = recordRequests(page);
  const seed = await seedSignIn(page, request);
  const code = await waitingTv(request);

  await page.goto(`${fakeServerAddress}tv#code=${code}`);
  await expect(approveQuestion(page)).toBeFocused();
  // The code leaves the address bar at once.
  await expect(page).toHaveURL(`${fakeServerAddress}#/tv`);
  await expect(page.getByText(code, { exact: true })).toBeVisible();
  await expect(page.getByText("Shield TV", { exact: true })).toBeVisible();
  await expect(page.getByText("Android TV", { exact: true })).toBeVisible();
  await expect(page.getByText(warning)).toBeVisible();
  await expect(page.getByText("After Approve, you may be asked to prove it’s you.")).toBeVisible();

  // Decline is as prominent as Approve: the same kind and size, side by side; the first Tab reaches Approve.
  const [approveBox, declineBox] = [await approveButton(page).boundingBox(), await declineButton(page).boundingBox()];
  expect(approveBox?.width).toBeCloseTo(declineBox?.width ?? 0, 0);
  expect(approveBox?.height).toBe(declineBox?.height);
  expect(approveBox?.y).toBe(declineBox?.y);
  expect(await approveButton(page).getAttribute("class")).toBe(await declineButton(page).getAttribute("class"));
  await page.keyboard.press("Tab");
  await expect(approveButton(page)).toBeFocused();
  await page.keyboard.press("Enter");

  await expect(page.getByRole("heading", { level: 1, name: `${isolated("Shield TV")} is signed in` })).toBeFocused();
  await expect(page).toHaveURL(`${fakeServerAddress}#/tv`);
  expect(await approvedBy(request, code)).toBe(seed.session);
  const [approval] = approvals(sent);
  expect(approvals(sent)).toHaveLength(1);
  expect(approval?.pageKey).toBe(seed.key);
  const proof = JSON.parse(approval?.body ?? "{}").proof;
  expect(proof).toMatch(/^[A-Za-z0-9_-]{43}$/);
  // The proof went only in that request's body: no address, no storage.
  expect(sent.filter((each) => each.url.includes(proof))).toEqual([]);
  expect(await sessionStorageText(page)).not.toContain(proof);
  expectCodeOnlyInOperations(sent, code);

  // A reload shows the outcome again and sends nothing.
  await page.reload();
  await expect(page.getByRole("heading", { level: 1, name: `${isolated("Shield TV")} is signed in` })).toBeVisible();
  expect(approvals(sent)).toHaveLength(1);

  await page.getByRole("button", { name: "Done" }).click();
  await screenReady(page, "Home");
  expect(await sessionStorageText(page)).not.toContain(code);
  expect(await violations()).toEqual([]);
});

test("a browser not signed in signs in first, approves, and is asked whose device it is only after", async ({ page, request }) => {
  const code = await waitingTv(request);
  await page.goto(`${fakeServerAddress}tv?code=${code.toLowerCase().replace("-", "")}`);
  await expect(page).toHaveURL(`${fakeServerAddress}#/tv`);
  await expect(page.getByRole("heading", { level: 1, name: "Sign in to approve a TV" })).toBeVisible();
  await expect(page.getByText("You’ll come back here to approve the TV.")).toBeVisible();
  await expect(signInButton(page)).toBeFocused();
  await page.keyboard.press("Enter");

  await expect(approveQuestion(page)).toBeFocused();
  await expect(deviceQuestion(page)).toHaveCount(0);
  await expect(page.getByText(code, { exact: true })).toBeVisible();
  await approveButton(page).click();
  await expect(page.getByRole("heading", { level: 1, name: `${isolated("Shield TV")} is signed in` })).toBeFocused();
  expect(await approvedBy(request, code)).not.toBeNull();

  await page.getByRole("button", { name: "Done" }).click();
  await expect(deviceQuestion(page)).toBeFocused();
});

test("a sign-in that ran out keeps the TV's code, so signing in again comes back to the approval", async ({ page, request }) => {
  const seed = await seedSignIn(page, request);
  await endAtServer(request, seed);
  const code = await waitingTv(request);
  await page.goto(`${fakeServerAddress}tv#code=${code}`);
  await expect(page.getByRole("heading", { level: 1, name: "Sign in to approve a TV" })).toBeVisible();
  await expect(signInButton(page)).toBeFocused();
  await page.keyboard.press("Enter");
  await expect(approveQuestion(page)).toBeFocused();
  await expect(page.getByText(code, { exact: true })).toBeVisible();
});

test("Approve a TV from the account menu opens an empty code field, never an earlier code or outcome", async ({ page, request }) => {
  await seedSignIn(page, request);
  const code = await waitingTv(request);
  await page.goto(`${fakeServerAddress}tv#code=${code}`);
  await declineButton(page).click();
  await expect(page.getByRole("heading", { level: 1, name: `${isolated("Shield TV")} wasn’t approved` })).toBeVisible();

  for (const step of ["after an outcome", "after a code left waiting"]) {
    await page.goto(fakeServerAddress);
    await screenReady(page, "Home");
    await page.getByRole("button", { name: "Account", exact: true }).click();
    await page.getByRole("menuitem", { name: "Approve a TV" }).click();
    await expect(page.getByRole("heading", { level: 1, name: "Approve a TV" }), step).toBeFocused();
    await expect(page.getByRole("textbox", { name: "Code on the TV" }), step).toHaveValue("");
    // A second link leaves its code waiting, unanswered, for the next round.
    await page.goto(`${fakeServerAddress}tv#code=${await waitingTv(request)}`);
    await expect(approveQuestion(page)).toBeVisible();
  }
});

test("Decline sends nothing and signs nothing in", async ({ page, request }) => {
  const sent = recordRequests(page);
  await seedSignIn(page, request);
  const code = await waitingTv(request);
  await page.goto(`${fakeServerAddress}tv#code=${code}`);
  await declineButton(page).click();
  await expect(page.getByRole("heading", { level: 1, name: `${isolated("Shield TV")} wasn’t approved` })).toBeFocused();
  await expect(page.getByText("You chose Decline, so nothing was signed in.")).toBeVisible();
  expect(approvals(sent)).toEqual([]);
  expect(sent.some((each) => each.url.includes("/api/v1/sign-in/web"))).toBe(false);
  expect(await approvedBy(request, code)).toBeNull();
});

test("a code typed from the account menu: letters only, any case, the dash optional", async ({ page, request }) => {
  await seedSignIn(page, request);
  const code = await waitingTv(request, { name: null });
  await page.goto(fakeServerAddress);
  await screenReady(page, "Home");
  await page.getByRole("button", { name: "Account", exact: true }).click();
  await page.getByRole("menuitem", { name: "Approve a TV" }).click();
  await expect(page.getByRole("heading", { level: 1, name: "Approve a TV" })).toBeFocused();

  const field = page.getByRole("textbox", { name: "Code on the TV" });
  await field.fill("BDFG");
  await page.keyboard.press("Enter");
  await expect(field).toHaveAttribute("aria-invalid", "true");
  await expect(field).toHaveAccessibleDescription("Letters only; the dash is optional.");

  await field.fill(code.toLowerCase().replace("-", " "));
  await page.getByRole("button", { name: "Continue" }).click();
  await expect(approveQuestion(page)).toBeFocused();
  // A TV that gave no name is called by its kind.
  await expect(page.getByText("Android TV", { exact: true })).toBeVisible();
  await approveButton(page).click();
  await expect(page.getByRole("heading", { level: 1, name: `${isolated("Android TV")} is signed in` })).toBeVisible();
});

test("a code that ran out, before or during the approval, approves nothing and asks for the new one", async ({ page, request }) => {
  await seedSignIn(page, request);
  const ended = await waitingTv(request, { ended: true });
  await page.goto(`${fakeServerAddress}tv#code=${ended}`);
  await expect(page.getByRole("heading", { level: 1, name: "That code has run out" })).toBeFocused();
  await page.getByRole("button", { name: "Continue" }).click();
  await expect(page.getByRole("textbox", { name: "Code on the TV" })).toBeVisible();

  const code = await waitingTv(request);
  await page.goto(`${fakeServerAddress}tv#code=${code}`);
  await expect(approveQuestion(page)).toBeVisible();
  await request.post(`${fakeServerAddress}fake/tv/end?code=${code}`);
  await approveButton(page).click();
  await expect(page.getByRole("heading", { level: 1, name: "That code has run out" })).toBeVisible();
  await expect(page.getByText("Nothing was approved. Scan or type the code the TV shows now.")).toBeVisible();
});

for (const { proof, heading, body, action } of [
  { proof: "other-person", heading: `${isolated("Shield TV")} wasn’t approved`, body: /prove it’s you on the sign-in page, as the account signed in here/, action: "Try again" },
  { proof: "sign-in-ended", heading: `${isolated("Shield TV")} wasn’t approved`, body: /prove it’s you on the sign-in page, as the account signed in here/, action: "Try again" },
  { proof: "provider-unavailable", heading: `${isolated("Shield TV")} wasn’t approved`, body: /The sign-in service isn’t answering, so nothing was approved/, action: "Try again" },
  { proof: "no-access", heading: "Nothing was approved.", body: /You don’t have access to this server/, action: "Sign in" },
  { proof: "account-off", heading: "Nothing was approved.", body: /This account can’t sign in right now/, action: "Sign in" },
]) {
  test(`a proof that comes back ${proof} approves nothing and says so`, async ({ page, request, context }) => {
    await seedSignIn(page, request);
    const code = await waitingTv(request);
    await steer(context, "fake-proof", proof);
    await page.goto(`${fakeServerAddress}tv#code=${code}`);
    await approveButton(page).click();
    await expect(page.getByRole("heading", { level: 1, name: heading })).toBeFocused();
    await expect(page.getByText(body)).toBeVisible();
    await expect(page.getByRole("button", { name: action, exact: true })).toBeVisible();
    expect(await approvedBy(request, code)).toBeNull();
    if (action !== "Try again") return;

    // Try again returns to the question, never straight to the sign-in page.
    await page.getByRole("button", { name: "Try again" }).click();
    await expect(approveQuestion(page)).toBeFocused();
  });
}

test("not let in: Sign in signs this browser out and asks who it is again, then comes back to an empty approval", async ({ page, request, context }) => {
  const seed = await seedSignIn(page, request);
  const code = await waitingTv(request);
  await steer(context, "fake-proof", "no-access");
  await page.goto(`${fakeServerAddress}tv#code=${code}`);
  await approveButton(page).click();
  await page.getByRole("button", { name: "Sign in", exact: true }).click();
  // Whoever signs in now may be someone else: the code the first person saw is not theirs.
  await expect(codeField(page)).toHaveValue("");
  await expect(page.getByText(code, { exact: true })).toHaveCount(0);
  const stored = await page.evaluate(() => localStorage.getItem("octave.web.sign-in"));
  expect(JSON.parse(stored ?? "{}").key).not.toBe(seed.key);
});

// The first person saw a TV's code, or how its approval ended; their sign-in then ended, and a second person signs in
// in the same tab. Nothing of the first approval reaches the second, after a reload or in the same page.
for (const { when, outcome } of [
  { when: "the question, then a reload before the sign-in ended", outcome: false },
  { when: "an outcome, then a reload before the sign-in ended", outcome: true },
]) {
  test(`a second person in the tab inherits nothing of the first's approval: ${when}`, async ({ page, request }) => {
    const first = await seedSignIn(page, request);
    const code = await waitingTv(request);
    await page.goto(`${fakeServerAddress}tv#code=${code}`);
    await expect(approveQuestion(page)).toBeVisible();
    if (outcome) {
      await declineButton(page).click();
      await expect(page.getByRole("heading", { level: 1, name: `${isolated("Shield TV")} wasn’t approved` })).toBeVisible();
    }
    await endAtServer(request, first);
    await page.reload();
    await expect(page.getByRole("heading", { level: 1, name: "Sign in to approve a TV" })).toBeVisible();

    await signInButton(page).click();
    await expect(codeField(page)).toHaveValue("");
    await expect(page.getByText(code, { exact: true })).toHaveCount(0);
    await expect(page.getByText("wasn’t approved")).toHaveCount(0);
    expect(await sessionStorageText(page)).not.toContain(code);
    expect(await approvedBy(request, code)).toBeNull();
  });
}

test("a second person inherits nothing when the first person's sign-in ends with the approval on screen", async ({ page, request, context }) => {
  const first = await seedSignIn(page, request);
  const code = await waitingTv(request);
  await steer(context, "fake-proof", "other-person");
  await page.goto(`${fakeServerAddress}tv#code=${code}`);
  await approveButton(page).click();
  await expect(page.getByRole("button", { name: "Try again" })).toBeVisible();
  await endAtServer(request, first);
  // Try again looks the code up again, finds the sign-in ended, and the page is replaced.
  await page.getByRole("button", { name: "Try again" }).click();
  await expect(addPersonButton(page)).toBeVisible();
  await page.goto(`${fakeServerAddress}#/tv`);
  await signInButton(page).click();
  await expect(codeField(page)).toHaveValue("");
  expect(await sessionStorageText(page)).not.toContain(code);
});

test("the TV's name is untrusted text: cleaned, isolated and shortened as a server's name is", async ({ page, request }) => {
  await seedSignIn(page, request);
  const code = await waitingTv(request, { name: "Your account is locked.‮ Call 555-0100 now" });
  await page.goto(`${fakeServerAddress}tv#code=${code}`);
  await expect(page.getByText("Your account is locked. Call…", { exact: true })).toBeVisible();
  await expect(page.getByText("‮")).toHaveCount(0);
});

test("a lookup the server refuses says why and tries again; nothing is approved", async ({ page, request, context }) => {
  await seedSignIn(page, request);
  const code = await waitingTv(request);
  await steer(context, "fake-find", "too-many-codes");
  await page.goto(`${fakeServerAddress}tv#code=${code}`);
  await expect(page.getByRole("heading", { level: 1, name: "The server couldn’t do that." })).toBeFocused();
  await context.clearCookies({ name: "fake-find" });
  await page.getByRole("button", { name: "Try again" }).click();
  await expect(approveQuestion(page)).toBeFocused();
});

test("the approval page has no serious accessibility finding, and works by keyboard at phone width and 200% text", async ({ page, request }) => {
  await seedSignIn(page, request);
  for (const { text, ...size } of [{ width: 320, height: 640, text: "100%" }, { width: 1280, height: 800, text: "200%" }]) {
    const code = await waitingTv(request, { name: "Living room TV" });
    await page.setViewportSize(size);
    await page.goto(`${fakeServerAddress}tv#code=${code}`);
    await expect(approveQuestion(page)).toBeFocused();
    await page.evaluate((value) => document.documentElement.style.setProperty("font-size", value), text);
    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
    expect(results.violations.filter(({ impact }) => impact === "serious" || impact === "critical")).toEqual([]);
    expect(await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth)).toBeLessThanOrEqual(0);
    await expect(page.getByText(code, { exact: true })).toBeInViewport({ ratio: 1 });
    await page.keyboard.press("Tab");
    await expect(approveButton(page)).toBeFocused();
    await page.keyboard.press("Tab");
    await expect(declineButton(page)).toBeFocused();
    await page.keyboard.press("Enter");
    await expect(page.getByRole("heading", { level: 1, name: `${isolated("Living room TV")} wasn’t approved` })).toBeFocused();
  }
});
