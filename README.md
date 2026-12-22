# Wiz Dip Charts

Android tank dip / calibration lookup app by Wiz Labs.

## Included
- "Tank Steel & Signal Orange" design with Barlow numbers; light and dark follow the device (or pick in Settings).
- Dipsy, a brass dipstick helper (code-drawn, decorative): first run, empty stock, Find chart, copy toast.
- First-run tank setup (find your chart, pick from the list, or skip), 7-day stock history saved on the phone, and big-number mode.
- Dip → Volume lookup and reverse Volume → Dip lookup for the bundled 10, 15, 20, 50 and 70 KL charts.
- One-tap tank switching from a row of chips; each tank shows its product name (Petrol, Diesel or custom).
- Tanks are named by capacity, diameter × length (cm) and deadwood, e.g. `20 KL - 211×625 DW: 18 L`.
- Each tank remembers its own last dip, so switching tanks never loses an entry.
- Fill level bar with % full and space left (capacity minus chart volume) for planning tanker unloads.
- **Today's stock**: every tank dipped today, with per-product totals; copy or share the report as text.
- Copy and share any single reading.
- **Favourites, day-end sheet, widget, shortcuts, Hindi (2.2.0)**: star tanks to put them first; share a day-end stock sheet as an image; "Tank stock" home-screen widget; shortcuts New dip reading and Stock; English and Hindi.
- Decimal dip interpolation between adjacent whole-centimetre chart rows.
- Tank-specific P1, P2 and deadwood information shown with the selected tank.
- Calibration data (21 charts) stored in `app/src/main/assets/charts.json`.
- No account or analytics. Internet permission is used for Google Play updates. Ads-ready and ad-SDK-free: no ad SDK is linked and no ads are shown in this version (`AdsSetup.ENABLED=false`; ads may come later via Google AdMob).

## Changelog
- **2.2.2 (14)**: display fixes: edge-to-edge via the Wiz helper (no deprecated bar APIs) and an update-card inset without the deprecated getter. No chart, litre, listing, icon or name change.
- **2.2.1 (13)**: contact email changed to valvetecho77@gmail.com (chart requests, feedback, privacy policy, website). No other change.
- **2.2.0 (12)**: faster start (charts load off the main thread, baseline profile), Dipsy and the gauge wave rest after 20 s idle, favourite tanks, day-end stock sheet shared as a PNG image, Tank stock widget, launcher shortcuts (New dip reading, Stock), Hindi, optional sounds and vibration (sounds off by default), Show Dipsy switch, More Wiz apps. Calibration maths unchanged.
- **2.1.0 (11)**: can't find your tank's chart? Request a dip chart from Find my chart, Manage charts or About: pick a PDF or photo and your mail app opens addressed to Wiz Labs. New Send feedback row in About. No new permission; Calibration maths unchanged.
- **2.0.0 (10)**: new Tank Steel & Signal Orange design, new text-free icon and splash, Dipsy mascot, first-run setup, stock history (7 days shown, 30 days kept, local only), big-number mode, Settings/About with theme and in-app privacy policy, 200% font support, landscape layout. Ad SDK and UMP removed (ads-ready, SDK-free). Edge-to-edge cleanup. Chart numbers unchanged (golden test).
- 1.11 (9): edge-to-edge theme cleanup, fragment 1.8.6.

## App identity
- Display name: Wiz Dip Charts
- Application ID: `com.wizlabs.wizdipcharts`
- Version: 2.2.2 (versionCode 14)
- Minimum Android: 7.0 (API 24)
- Target Android: 16 (API 36)

## Build through GitHub Actions
1. Upload the contents of this folder to a new GitHub repository (keep `.github/workflows/android.yml`).
2. Add repository Actions secrets for the app's upload keystore:
   - `KEYSTORE_BASE64`
   - `KEYSTORE_PASSWORD`
   - `KEY_ALIAS`
   - `KEY_PASSWORD`
3. Push to `main` or `master` to run tests and produce a debug APK.
4. In GitHub → Actions → Android build → Run workflow, manually start the workflow to create the signed Play Store `.aab`.
5. Download the artifact named `wiz-dip-charts-signed-release-aab`, extract the ZIP, and upload the `.aab` in Play Console.

Use a dedicated upload keystore for this app, keep a secure offline backup, and never commit the `.jks` or passwords to the repository. Google Play App Signing should be enabled when creating the Play Console app.

## Calibration data release gate
The app validates chart structure at startup (zero starting value, strictly increasing rows, valid maximum dip, finite values, unique tank sizes, and deadwood below the maximum chart volume). This confirms data integrity only; it does **not** prove the values match an approved petroleum calibration chart. Before production release, independently compare every tank's chart rows and deadwood values with the approved source chart.

## Calculation rules
- Forward lookup: linear interpolation between whole-cm chart rows.
- The interpolated calibration chart value is displayed directly.
- Reverse lookup: inverse-interpolate the entered chart volume directly.
- Deadwood is displayed as tank metadata; it is not separately added or subtracted. Confirm that the supplied chart data already reflects the intended calibration basis before operational use.

## Branding and Play Store assets
- Adaptive launcher icons (including round variants) and legacy density-specific PNG icons are included under `app/src/main/res/`.
- Android 12+ splash-screen branding is configured in `app/src/main/res/values-v31/`.
- Google Play listing title, descriptions, icon and feature graphic are in `fastlane/metadata/android/en-US/`.
- A draft privacy policy is provided in `PRIVACY_POLICY.md`; review the developer contact details and confirm it matches the final shipped app before publishing.
- A standalone 512 × 512 icon and 1024 × 500 feature graphic are in `store-assets/`.
