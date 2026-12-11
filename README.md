# Cake – birthday reminder app

Web app in `www/`, wrapped as an Android app with Capacitor.
Push to `main` → GitHub Actions builds the APK → download it from **Releases** (or Actions → Artifacts).
Data is stored on the device only (localStorage). No login, no cloud.

## AI handover notes

If you're an AI picking this project back up, start here.

- **Widget build wiring**: `widget-src/` is NOT inside `android/` (that folder
  is generated fresh each CI run by `npx cap add android`). The
  "Add home-screen widgets" step in `.github/workflows/build-apk.yml` copies
  `widget-src/java/*.java` into the generated project and splices
  `widget-src/manifest_widgets.xml` into `AndroidManifest.xml`. Any new
  widget-related Java class or manifest entry must go through those two
  places, not into a local `android/` checkout (there isn't one committed).
- **Daily widget refresh (added 2026-12-07)**: widgets previously only
  redrew when `CakeWidgetPlugin.syncBirthdays()` ran (i.e. the app was
  opened and saved something), so the "days to go" count went stale
  overnight. Fixed with `WidgetUpdateScheduler` (arms a once-daily
  `AlarmManager` alarm just after midnight) + `WidgetAlarmReceiver`
  (refreshes all 4 providers, then reschedules) + `BootReceiver` (re-arms
  after reboot, needs `RECEIVE_BOOT_COMPLETED`, injected by the workflow
  since it must be a top-level manifest permission). Also armed from
  `MainActivity.onCreate` and from `syncBirthdays()` as a belt-and-braces.
  Along the way, fixed `TwoByOneWidgetProvider` (the 2x1 widget) never
  being refreshed on sync — it was missing from `requestUpdate()`.
- **To verify after a build**: check the Actions run log for the
  `AndroidManifest.xml` grep checks, and confirm the next APK's day counts
  advance correctly after a full day without opening the app.
- **Edit Birthday sheet redesign (2026-12-11)**: the add/edit form (`#ovF` in
  `www/index.html`) was rebuilt to match a mockup: header (close X, title,
  "Edit" pill that focuses the name field), 150px avatar with a camera badge
  (badge = pick photo, tap avatar = adjust/crop; "Remove photo" now lives in
  the crop sheet `#ovCrop`), a Name + Phone card (contact-picker button on
  the name row), a date card (tap the month / day text to open the existing
  pickers; "+ Add year" chip reveals the `#fy` year input), and a card with the
  Pin switch, "Share as backup" and "Delete birthday" rows. Element ids the
  JS depends on were kept (`fn fp fy fmBtn fdBtn pinToggle fshare fdl fs cf`
  etc.), so save/delete/share/pin logic is unchanged. Share + Delete rows are
  hidden when adding a new birthday. Styles are the `.fsheet/.fcard/.frow/.sw`
  block in the CSS; everything is flat (no shadows/gradients) and uses the
  existing tokens (`--surface`, `--soft`, `--line`, `--acc`, `--danger`).
  `bindDate()` takes `S.full=true` to show the full month name.
