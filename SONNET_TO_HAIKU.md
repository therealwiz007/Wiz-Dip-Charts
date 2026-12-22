# SONNET_TO_HAIKU Wiz Dip Charts 2.2.2 (14)
- Changes: edge-to-edge through the Wiz helper (no deprecated bar APIs); update card inset via WindowInsetsCompat (master wiz-update UpdateUi fixed + copied); | 15 | ChartRequest REQUEST_EMAIL = valvetecho77@gmail.com (ChartRequestTest) | PASS | test green |. No calculation/data/permission/listing/icon/name change.
- Repo https://github.com/therealwiz007/Wiz-Dip-Charts · local D:/Claude Code/Wiz-Dip-Charts · branch fix/dip-charts-2.2.2 (base main @ a5442ee) · tip = `git log -1` of the branch · no merge done.
- applicationId com.wizlabs.wizdipcharts · versionName 2.2.2 · versionCode 14 · compile/target SDK 36 · previous Play 2.2.1 (13) built, not uploaded (Haiku verifies); live 2.2.0 (12)
- Signing: CI secrets KEYSTORE_BASE64/KEYSTORE_PASSWORD/KEY_ALIAS/KEY_PASSWORD (Common.jks); local release APK unsigned. Play gets the CI AAB: verify CN=Wiz Labs and versionCode 14.
- Build: assembleDebug + assembleRelease PASS offline (lintVital excluded, lint-gradle not cached). Unsigned release APK 1,590,086 B. Tests 109 unit tests green (GoldenCalibration byte-identical).
- Emulator: see PRE_PUBLISH_CHECK_DipCharts.md (shots `qa/2026-12-23/`). Not tested: API 26-29, TalkBack, tablet.
- Diff stat main..HEAD:
```
 README.md                                          |  3 +-
 STATUS.md                                          |  7 +++++
 app/build.gradle.kts                               |  4 +--
 app/src/main/java/com/wizlabs/update/UpdateUi.java |  6 +++-
 .../java/com/wizlabs/wizdipcharts/MainActivity.kt  |  3 +-
 .../java/com/wizlabs/wizdipcharts/WizEdgeToEdge.kt | 35 ++++++++++++++++++++++
 .../com/wizlabs/wizdipcharts/ui/main/DipApp.kt     |  8 ++---
 app/src/main/res/values/themes.xml                 |  2 +-
 fastlane/metadata/android/en-US/changelogs/14.txt  |  1 +
 fastlane/metadata/android/hi-IN/changelogs/14.txt  |  1 +
 10 files changed, 57 insertions(+), 13 deletions(-)
```
- Locked paths proof: `git diff --stat main..HEAD -- fastlane store-assets` = only changelogs/14.txt (en-US, hi-IN).
- Release notes: fastlane/metadata/android/en-US/changelogs/14.txt and hi-IN (Display fixes and stability.)
- Release instructions: Production, staged 20 %, name `14 (2.2.2)`, release notes only. Do NOT open Store listing, Graphics, Main store listing or Store settings.
- Decisions: used helper in place of enableEdgeToEdge; FD setTextZoom(100) untouched (Opus review); QA shots + checklist placed outside store-assets (locked).
