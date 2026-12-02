# Research: shared screens and personal profiles

**Platform: shared.** The neutral research that came before changing the approved Who's watching? (plan 004, change B). The question, about choosing who is watching, hiding history with others present, shared and personal devices, asking again, actions on another person's profile, hidden menus and confirmations, was asked without a suggested answer. Dated 2026-12-02.

Research date: 2 December 2026. Sources were read directly unless marked otherwise. This report describes evidence. It does not recommend a design.

**Strength key.** *Strong*: standard, platform guideline or controlled/peer-reviewed study. *Medium*: documented product behaviour (official help pages) or a reputable practitioner study. *Weak*: forums, press, single observation. **Unverified** means I could not open or confirm the source.

---

## 1. Choosing who is watching when the app opens

| Claim | Evidence for / against | Source (strength) |
|---|---|---|
| Apple advises apps not to ask people to pick a profile every time they become the current Apple TV user. | HIG (Managing accounts, tvOS): "avoid asking them to choose their profile every time they become the current user". Apple's sample code skips the app's picker when the current system user already has a saved profile. It still shows the picker when the Apple TV has only one user, when no profile is saved, or on tvOS 15. So Apple's skip depends on the system knowing who is present. It does not depend on there being only one profile. | https://developer.apple.com/design/human-interface-guidelines/managing-accounts ; https://developer.apple.com/documentation/tvservices/mapping-apple-tv-users-to-app-profiles (strong) |
| Apple TV itself can ask who is watching on wake, and the household can turn this off. | tvOS 27 has a "Choose Profile on Wake" switch and a "Suggested Profiles" show/hide option. You can also switch profiles from Control Center (press and hold the TV button) or in Settings. | https://support.apple.com/guide/tv/adjust-settings-for-profiles-and-accounts-atvb13056b3d/27/tvos/27 ; https://support.apple.com/guide/tv/switch-the-current-profile-atvb07c60378/27/tvos/27 (medium) |
| YouTube on TV may open on a "Who's Watching?" screen with a Guest option. | The help page says "If the app opens asking you 'Who's Watching?'", so the screen is conditional. It does not say when it appears. Press reports describe a 2024 rollout on Android TV. | https://support.google.com/youtube/answer/3015415 (medium); 9to5google.com, androidauthority.com (weak) |
| Netflix shows a profile-selection screen on TVs. | The help centre names the "profile selection screen" on TVs. Whether it appears on every launch, or when only one profile exists, is **undocumented**. Reddit users report that it always appears, even with one profile, and dislike it. | https://help.netflix.com/en/node/10421 (medium); reddit.com/r/netflix threads (weak) |
| Plex lets a device skip the picker and sign in to the last-used Home user. | "Skipping Pin Entry" in the player apps' General settings means the app "will not prompt to select a user or enter a PIN during startup on this device". If it is off, the app asks for a PIN at launch when the last user was PIN-protected. | https://support.plex.tv/articles/204232453-fast-user-switching/ (medium) |
| Jellyfin's login screen lists users unless an admin hides them. | Admins can "hide this user from login screens". The docs say new users are hidden by default. What clients do on reopen (stay signed in or ask again) is **undocumented** in the official docs. | https://jellyfin.org/docs/general/server/users/adding-managing-users/ (medium) |
| Google TV users find a profile prompt unwanted when only one profile exists. | A single help-forum thread. | support.google.com/googletv/thread/147764109 (weak) |

**Only testing can answer:** whether households with one signed-in person read an always-shown picker as reassurance or as friction; how often the wrong person is selected by default; and whether the result changes on TV, tablet and browser.

## 2. Watching with others present without exposing your history

| Claim | Evidence for / against | Source (strength) |
|---|---|---|
| Major apps offer a temporary "don't record" mode that expires by itself. | Spotify Private session: it applies to the whole account across devices and turns off "after 6 hours, or when you restart the app". Spotify's community knowledge base instead says "6 hours of inactivity" (a conflict). YouTube Incognito (mobile): a persistent black bar shows while it is on, it ends after 90 minutes of inactivity, and a message on next open says it has ended. | https://support.spotify.com/us/article/private-listening/ (medium); community.spotify.com KB 938 (weak, conflicting); https://support.google.com/youtube/answer/9040743 (medium) |
| Others use a lasting switch rather than a session. | YouTube "Pause watch history" (also on TV, in Settings) stays off until turned back on. Apple TV app "Use Play History" is a per-profile switch that controls recommendations and Continue Watching. | https://support.google.com/youtube/answer/95725 ; https://support.apple.com/guide/tv/adjust-tv-app-settings-atvbae11a68b/tvos (medium) |
| Guest or signed-out modes are the TV pattern for visitors. | YouTube TV guest mode: actions "won't affect your account's recommendations". Apple Shared iPad (managed/education only) has a Guest temporary session that deletes its data at sign-out. | https://support.google.com/youtube/answer/3015415 ; https://support.apple.com/guide/deployment/shared-ipad-overview-dep9a34c2ba2/web (medium) |
| Netflix has no private mode. You hide titles afterwards. | You hide titles from the web Account page. A hidden title can take "up to 24 hours" to disappear from all devices, and "Hide all" asks for confirmation. I found no Netflix incognito or private mode in the help centre. | https://help.netflix.com/en/node/22205 (medium) |
| A mode needs a clear, ongoing indicator. | NN/g on modes recommends clear visibility of the active mode and "at least two visual indicators". YouTube's persistent bar is a product example. | https://www.nngroup.com/articles/modes/ (medium) |

**Contested or thin:** how long a private mode should last (Spotify 6 h, YouTube 90 min idle, YouTube pause indefinite). I found no study comparing these.
**Only testing can answer:** whether viewers notice the private-mode indicator from sofa distance; whether they expect "private" to hide progress (place in a title) as well as history; and whether they remember to turn a lasting switch back on.

## 3. Shared versus personal devices

| Claim | Evidence for / against | Source (strength) |
|---|---|---|
| Household device and account sharing is common, including on "personal" phones. Trust and convenience drive it. | Multiple-methods study with a taxonomy of six sharing types. Quote: "She'll just grab any device that's closer". | Matthews et al., CHI 2016, https://doi.org/10.1145/2858036.2858051 (strong, though qualitative and from 2016) |
| Platforms model sharing through system users and profiles, not through a "this device is shared" setting. | tvOS: a default profile, other profiles, and a per-app "Runs as Current User" entitlement. Shared iPad exists only for managed organisations. | https://developer.apple.com/documentation/tvservices/personalizing-your-app-for-each-user-on-apple-tv (strong) |
| Browsers point people to private windows on shared computers. | Chrome: Incognito "can be useful… when you're using a shared computer". The session ends only when all Incognito windows are closed. | https://support.google.com/chrome/answer/95464 (medium) |

**Undocumented or unknown:** I found no current mainstream video app that asks "Is this a shared device?" or warns when a device type changes. Some web services once offered a "public or shared computer" sign-in choice; this is **unverified** for current products. I also could not confirm from Jellyfin docs that its web client has a "Remember me" option (**unverified**). No study measures whether people can classify their own devices accurately, or keep that classification up to date.

## 4. When to ask again

| Claim | Evidence for / against | Source (strength) |
|---|---|---|
| Re-asking on wake or launch is configurable on platforms that do it. | Apple TV "Choose Profile on Wake". Plex skip-PIN setting. Reddit reports a YouTube TV (live service) "Who's Watching" off switch (weak). | Sources in §1 (medium) |
| Inactivity timeouts exist for private modes. | YouTube Incognito 90 min. Spotify 6 h or app restart. | §2 (medium) |
| Security guidance gives idle timeouts, but for attacks, not household privacy. | OWASP: "2-5 minutes for high-value applications and 15-30 minutes for low risk applications". | https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html (medium; not about viewing) |
| Time limits and re-sign-in have accessibility requirements. | WCAG 2.2.1 Timing Adjustable (A): the user can turn off, adjust or extend a time limit, with at least 20 s warning; limits over 20 h are exempt. 2.2.5 Re-authenticating (AAA): the user can continue without data loss. 2.2.6 Timeouts (AAA): warn about inactivity that loses data. Whether a "who's watching" re-prompt counts as a "time limit" is an interpretation, not settled. | https://www.w3.org/WAI/WCAG22/Understanding/timing-adjustable.html ; …/re-authenticating.html ; …/timeouts.html (strong) |
| Reload and browser session restore keep tab state. | MDN: sessionStorage "survives over page reloads and restores". A new tab starts a new session, but a duplicated or opener-linked tab gets a copy. Session cookies are "restored, as if the browser was never closed" when the browser restores tabs. | https://developer.mozilla.org/en-US/docs/Web/API/Window/sessionStorage ; https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Set-Cookie (strong) |
| Back/Forward can show a frozen earlier page without a reload. | bfcache restores pages, and `pageshow` with `persisted` marks it. Since March–April 2025, Chrome also caches `Cache-Control: no-store` pages. It evicts them on cookie or authorisation changes, keeps them for at most 3 minutes, and excludes pages using WebSocket/WebRTC. Page-level state changes that don't touch cookies are not covered by that eviction (an inference from the documented rule). | https://web.dev/articles/bfcache ; https://developer.chrome.com/docs/web-platform/bfcache-ccns ; https://developer.mozilla.org/en-US/docs/Web/API/Window/pageshow_event (strong for behaviour) |
| tvOS can switch users while an app is in the foreground. | Apple says to save data in case "a user switch occurs while your app is in the foreground". | https://developer.apple.com/documentation/tvservices/personalizing-your-app-for-each-user-on-apple-tv (strong) |

**Undocumented:** Netflix, Disney+, Prime Video and Jellyfin do not document whether they re-ask after idle time, after backgrounding, or after a reload. Re-asking when an app returns from the background is documented by no one I checked.
**Only testing can answer:** what idle interval feels "someone else might be here now" in a living room, and whether re-prompts after Back/Forward or tab restore surprise people.

## 5. Actions on someone else's profile; PINs and locks

| Claim | Evidence for / against | Source (strength) |
|---|---|---|
| Optional per-profile 4-digit PINs are the norm. Some services frame them as convenience, not security. | Netflix Profile Lock: 4 digits, and creating one needs the account password; you can also require a PIN to add profiles. Disney+ Profile PIN: 4 digits (read through search snippet only, page did not render). Prime Video: profile lock, plus an account PIN that overrides all profile PINs and can restrict who creates or removes profiles. Apple TV app: per-profile "Require 4-Digit Code" "keeps others from accessing your watch history". Plex: the PIN "should not be considered true security", and admins are told to set one "else a user could switch to you and edit server settings". | https://help.netflix.com/en/node/114277 ; help.netflix.com/en/node/122551 (snippet); help.disneyplus.com parental-controls (snippet, partly unverified); https://www.primevideo.com/help?nodeId=T2VYxsiqT2CP35ChTf ; Apple TV app settings URL above; Plex URLs above (medium) |
| Jellyfin offers passwords, failed-attempt lockout (default 3 non-admin, 5 admin) and Quick Connect codes. It has no documented profile PIN. | An admin's Reset Password lets a user sign in with no password. | https://jellyfin.org/docs/general/server/users/adding-managing-users/ ; https://jellyfin.org/docs/general/server/quick-connect/ (medium) |
| Signing someone out from the shared device is usually possible. Deleting needs the owner. | YouTube TV: sign out an account on the device, or remotely through Google device activity. Apple TV: anyone at Settings can "Remove Profile" (no confirmation documented). Deleting a *managed* profile needs the managing person's Apple Account confirmation on a phone, and erases its history. | https://support.google.com/youtube/answer/7612539 ; https://support.apple.com/guide/tv/add-remove-or-delete-profiles-atvb0753b37d/27/tvos/27 (medium) |
| Kids-profile exit locks use the parent's credential. | Google TV "Kids lock" needs the adult's Google PIN or password to leave a kids profile. | https://support.google.com/googletv/answer/10070481 (medium) |

**Unknown:** no study I found measures whether adults in a household expect or use profile PINs, or how often PINs are shared within families.

## 6. Hidden menus (long-press, right-click, "more")

| Claim | Evidence for / against | Source (strength) |
|---|---|---|
| On Android TV, press-and-hold on Select is a sanctioned but optional route to more options. | "Select button… Press and hold can be used to show more options." Back must not be gated by confirmations. | https://developer.android.com/design/ui/tv/guides/foundations/navigation-on-tv (strong) |
| Context menus are hidden by default, so their items must also be reachable elsewhere. | Apple HIG: "hidden by default, so people might not know it's there". "Always make context menu items available in the main interface, too". Keep them short, put destructive items last and mark them. tvOS has "no additional considerations", and pull-down buttons are not supported on tvOS. A More button "can also hinder discoverability". | https://developer.apple.com/design/human-interface-guidelines/context-menus ; …/pull-down-buttons (strong) |
| Android's context menu is touch-and-hold. A popup or overflow menu is the visible alternative. | Android developer docs. | https://developer.android.com/develop/ui/views/components/menus (strong) |
| Users recognise kebab/meatball icons but can't predict what is inside. Small, low-contrast triggers get missed. | NN/g usability research: recognisable, but with "low information scent". Don't hide high-frequency actions. | https://www.nngroup.com/articles/contextual-menus-guidelines/ (medium) |
| WCAG: everything must work from a keyboard "without requiring specific timings for individual keystrokes" (2.1.1). Focus must be visible (2.4.7) and not fully hidden (2.4.11). | A long-press-only action on a keyboard depends on timing, so it fails 2.1.1 by this reading. 2.5.1 Pointer Gestures covers path-based and multipoint gestures. A long press is neither, so 2.5.1 does not directly apply (my interpretation). | https://www.w3.org/WAI/WCAG22/Understanding/keyboard.html ; …/pointer-gestures.html ; …/focus-not-obscured-minimum.html (strong) |
| Material 3 menu guidance | The pages need JavaScript and could not be read. A search snippet mentions 48×48 dp targets. **Unverified.** | m3.material.io/components/menus (unverified) |

**Thin:** I found no published research on whether TV-remote users discover press-and-hold. Practitioner articles (Smashing Magazine 2025) describe it as common. Developer bug reports show held Select keys "leaking" into the menu they open.
**Only testing can answer:** discovery rates for press-and-hold on each remote type, and whether a visible "more" button on focused items changes that.

## 7. Confirmations and warnings before private information becomes visible

| Claim | Evidence for / against | Source (strength) |
|---|---|---|
| Confirm uncommon, irreversible actions; don't confirm routine undoable ones; avoid alerts at app start. | Apple HIG Alerts. Use specific button titles, not "OK". Always include "Cancel". Use destructive styling only for actions people didn't deliberately choose. | https://developer.apple.com/design/human-interface-guidelines/alerts (strong) |
| Overused confirmations get clicked through. They must state specifically what will happen. Undo is preferred. | NN/g (Nielsen): "if you warn people too much, they stop paying attention". | https://www.nngroup.com/articles/confirmation-dialog/ (medium) |
| WCAG 3.3.4 needs reversible, checked or confirmed submissions for changes to user data. | Whether *revealing* history (rather than changing it) is in scope is not addressed by WCAG. This is an interpretation. | https://www.w3.org/WAI/WCAG22/Understanding/error-prevention-legal-financial-data.html (strong standard, uncertain fit) |
| Products confirm on leaving private modes only lightly. | YouTube shows a notice *after* Incognito ends. I found no documented warning before turning off Spotify Private session, YouTube pause or Apple "Use Play History". Netflix confirms "Hide all". | Sources in §2 (medium) |

**Unknown:** I found no study on warnings shown specifically before personal viewing history appears on a shared screen.

---

## Summary

**Well supported**
- Context and long-press menus are hard to discover. Their actions should also be reachable elsewhere, and keyboard or remote users must not depend on hold timing (Apple HIG, Android docs, NN/g, WCAG 2.1.1).
- Too many confirmations lose their effect. Good ones are specific and use clear button titles (Apple HIG, NN/g).
- Browser mechanics are well specified: sessionStorage, session restore, bfcache and Chrome's no-store eviction rules (MDN, Chrome).
- Device sharing in households is common and doesn't follow "personal" labels (Matthews 2016).

**Documented product behaviour, but varied or contested**
- Pickers on open: Apple says skip when the system knows the user, and offers a wake setting. Netflix appears always-on (weak evidence). Plex makes it optional.
- Private modes: duration and scope vary (6 h, 90 min idle, indefinite, account-wide). Spotify's own sources conflict.
- PINs: common and optional. Plex calls them not real security. Prime adds an account-level override.

**Unknown or undocumented**
- When Netflix, Disney+, Prime Video and Jellyfin re-ask after idle time, backgrounding or reload.
- Any explicit "shared device" setting or warning in current video apps.
- Discovery of press-and-hold on TV remotes.
- Warnings before private history becomes visible.
- Material 3 menu and dialog text (could not be read).

**Questions only real-viewer testing can settle:** acceptable re-prompt frequency in a living room; whether one-person households want a picker; legibility of private-mode indicators at distance; whether "private" should also freeze places in titles; whether a family will set and keep PINs; and how people classify, and later reclassify, shared devices.
