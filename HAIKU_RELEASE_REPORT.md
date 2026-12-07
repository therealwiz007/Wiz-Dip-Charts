# Haiku release report: Wiz Dip Charts 2.1.0 (11)

Status: **Changes in review.** Publishing overview shows "Changes in review" with "11 (2.1.0)" (Production, staged rollout 20%). Google review is pending (typically up to 7 days). Production stays at 20%; 100% is a later item (PRE_PUBLISH_CHECK step 13).

## Version and build
- applicationId com.wizlabs.wizdipcharts, versionCode 11 (was 10), versionName 2.1.0, minSdk 24, targetSdk 36, compileSdk 36 (app/build.gradle.kts). Play read the uploaded bundle as version 11 (2.1.0), target SDK 36, API 24+.
- Branch feat/chart-request-2.1.0 @ 6594895, merged `--no-ff` into main as b4cbc30 (pushed, origin/main cb028c3..b4cbc30).
- Local: `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease` BUILD SUCCESSFUL; tests 80 run, 0 failures, 0 errors, 0 skipped. Unsigned release APK 1,418,373 bytes (local only).

## CI and signing
- CI "Wiz Dip Charts - Production APK and AAB" run 47815900121 on b4cbc30: success.
- CI artifacts: "Wiz Dip Charts (2.1.0) AAB" (id 16058550502, 3,259,090 bytes) and APK (id 16057647323, 1,343,497 bytes).
- AAB downloaded to `dist/ci/aab/Wiz Dip Charts (2.1.0).aab` (git-ignored), 3,309,092 bytes, SHA-256 0542fc72992d80725c5b96bccd5dddc7b8a3d756e2a2995a39f7de7170cf73c8.
- Signer checked with keytool: CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs, L=Ambala, ST=Haryana, C=IN. SHA-256 of cert 4E:2E:EA:81:42:86:BC:1E:4B:73:37:B5:0D:96:42:2D:65:9C:2F:57:FA:11:BD:E0:E0:00:05:C3:54:AE:1F:AC.
- Version code inside the AAB: not decoded locally (no bundletool; aapt2 cannot read the proto manifest). Play's upload page showed version 11 (2.1.0), which confirms it.

## Play Console (dev account 5669646636695105274, app Wiz Dip Charts: Petrol Pump)
- Production > Create new release (draft id 7). AAB uploaded (one file, 3.2 MB, no split needed). Old 10 (2.0.0) bundle left out of the release ("Not included").
- Release name "11 (2.1.0)".
- Release notes from fastlane changelogs/11.txt, en-US and hi-IN (tagged `<en-US>` / `<hi-IN>` in the single notes box; Play shows "2 of 2 languages").
- Staged rollout 20%, country availability: all targeted countries.
- Preview warning (not blocking): "App bundle contains native code, and you've not uploaded debug symbols." Logged, not fixed.
- Save, then Publishing overview: "Submit 1 change for review" dialog said "Send 1 change for review"; sent. Item: "11 (2.1.0), Start staged rollout at 20%".
- Data safety: no change (none needed). App content: no change. Store listing text and graphics: NOT changed in this run (see below).

## Standing chart-request rule (Gmail)
- Gmail search subject:"Dip chart request" (user's Chrome): no messages matched. CHART_REQUESTS.md unchanged. No replies sent (this release adds no chart).

## Not done / open
- Store listing: the en-US and hi-IN full-description lines (repo files fastlane/metadata/android/*/full_description.txt) were not pushed to Play in this run. Listing counts are in store-assets/LISTING_COUNTS.md. Needs a separate listing edit + review if wanted.
- No store art uploaded (per release plan).
- Production 100%: pending. Due after 3 clean days with no vitals spike. Not started.
- Gmail compose with attachment: still NOT TESTED on the emulator (Gmail not signed in).
- Standard debt unchanged: S1, S2, S2h, S4, S11, S12. Master wiz-update review gap (90 days) still open for Opus.

## Evidence
- store-assets/PRE_PUBLISH_CHECK.md: no FAIL lines; every line marked. Steps 0–11 re-checked against repo state at b4cbc30. Steps 12–13 done as above.
- Repo: b4cbc30 (main). Previous release 2.0.0 (10) report is overwritten by this file; history is in git.
