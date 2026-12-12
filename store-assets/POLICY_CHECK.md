# POLICY_CHECK: Wiz Dip Charts 2.2.0 (12), 2026-12-12

Opus clears this before Haiku. Every claim the app, the stock-sheet image, the widget, the changelog and the privacy text make, its source, and where the disclaimer sits.

| # | Claim (where it appears) | Source | Disclaimer / where |
|---|---|---|---|
| 1 | Tank volumes per dip (main screen, stock screen, widget, day-end sheet) | `charts.json` as printed in the listed calibration sources (unchanged; `GoldenCalibrationTest` byte-identical) | Main: "Chart volumes are shown as printed. Deadwood is listed for reference and is not deducted." About: "Charts are shown as printed in the sources listed on each chart. Always check against your station's calibration chart." Sheet footer: "Volumes are read from the tank charts as printed. Check them against your tank's calibration certificate." |
| 2 | Day-end sheet image: opening, receipts, sales, closing, totals | Opening = last saved day on the phone; receipts and sales = numbers the user types (or "Fill sales" = opening + receipts - closing, an editable suggestion); closing = today's dips | Screen intro: "Closing is today's dips. Opening is the last saved day. Type receipts and sales; the app cannot know them." Image footer carries the calibration-certificate line. The image makes no accounting, tax or legal-compliance claim |
| 3 | Oil-company names (IOCL, BPCL, HPCL; "IOC" in chart source names) | Names appear only as chart source labels in `charts.json` | New line "Not affiliated with IOCL, BPCL, HPCL or any oil company." on the sheet image footer and in About (next to the chart disclaimer). Added because company names appear in the chart sources |
| 4 | "Made with Wiz Dip Charts" + Play link on the sheet (share card) | Own app; link is `play.google.com/store/apps/details?id=com.wizlabs.wizdipcharts` with referrer `utm_source=share&utm_medium=dipcharts` | No store, rating or performance claim, no ad |
| 5 | Share-app text | Same Play link with the referrer | None needed |
| 6 | Widget "Tank stock": last reading per favourite tank (product, capacity, litres, time) | The user's own saved readings, copied to a private prefs file on the phone | Widget is a display of the user's data; no calibration claim beyond row 1 (opens the app on tap) |
| 7 | Shortcuts "New dip reading", "Stock" | Static launcher shortcuts | None needed |
| 8 | "More Wiz apps" list (Fuel Density, Bill Box, GPS Camera, PDF Master, Photo Fit) | Own live apps; one-line descriptions copied from PUBLISHED facts; Play links only | No rating, install-count, "best", "free of ads" or comparison claim |
| 9 | Hindi translation (UI, changelog hi-IN) | Machine translation, marked as such in `values-hi/strings.xml` | Same disclaimers as English (strings translated 1:1; placeholders checked) |
| 10 | Sounds and vibration | Local playback only, OFF by default for sound | None needed |
| 11 | Changelog 12.txt en-US + hi-IN (267 / 268 chars) | This branch | No "no ads", "offline", "best", "official" or government wording; says "Same charts, same litres." |
| 12 | Privacy text: "stock sheet image stays on device until you share it" | New section 4b in `privacy-policy.html` (root + `app/src/main/assets/`), Last updated 12 Dec 2026 | Matches code: image written to `cacheDir/share`, shared only through the user's share sheet via FileProvider |

## Other policy checks
- Government info / impersonation: none. App is not an official or government app and says so on the sheet and About.
- Permissions: unchanged (INTERNET, ACCESS_NETWORK_STATE for Play updates). No new permission, no storage permission (FileProvider cache), no notification permission, no AD_ID.
- Data collected or shared by the app: none (no analytics, no ads, no accounts). Data safety form unchanged. The share and widget features keep data on the phone.
- Ads: none; ad-ready stub only (`AdsSetup.ENABLED=false`). No "no ads" claim anywhere.
- User-generated content: none. Share image is created locally and sent only when the user picks a target.
- Store listing, screenshots, graphics, icon and names: untouched (S8/S9 N/A).
- Residual risks for Opus: (a) the Hindi strings are machine translated; (b) company names appear in chart-source labels (covered by the not-affiliated line); (c) "Fill sales" suggests a sales number from stock arithmetic; it is labelled editable and the screen says the app cannot know sales.
