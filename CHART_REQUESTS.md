# Chart requests (no personal data: no names, no addresses)

Users mail a PDF or photo of their tank's calibration chart from the app (Find my chart, Manage charts, About). Mail subject: `Dip chart request: <kl> KL tank · Wiz Dip Charts <ver>`. Mails live only in Gmail; this file records progress only.

## Intake
| received | Gmail subject | KL | status (received / digitised / shipped in <ver> / replied <date>) | chart `id` |
|---|---|---|---|---|
| | | | | |

## Digitising steps
1. Add a new record to `app/src/main/assets/charts.json` with every key: `id, name, kl, diameterCm, lengthCm, p1Cm, p2Cm, deadwoodLitres, maxDipCm, volumes (cumulative litres per cm, up to maxDipCm), tag, source, sourceSheet`.
2. `id` follows the existing `<kl>-<diaMm>-<lenMm>-<n>` pattern.
3. Add rows for the new chart to `app/src/test/resources/golden_calibration.csv`. Existing rows stay byte-identical.
4. Run `gradle :app:testDebugUnitTest` (GoldenCalibrationTest must stay green).
5. Bump version, add the chart to the changelog, ship, then reply.

## Reply template (send in the same Gmail thread after the release is live)
Good news: your <KL> KL tank chart is now in Wiz Dip Charts <ver>. Update the app from Google Play: https://play.google.com/store/apps/details?id=com.wizlabs.wizdipcharts. Then open Manage charts and pick '<name>'. Thanks for sending it! Wiz Labs
