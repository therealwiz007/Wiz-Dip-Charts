# Haiku release report: Wiz Dip Charts 2.2.0 (12)

Status: **Changes in review.** Publishing overview shows "Changes in review" with one row: Production, "12 (2.2.0)", "Start staged rollout at 20%". Sent once on 2026-12-12. Google review is pending (typically up to 7 days). 100 % is a later step (3 days after approval if vitals are clean).

## Build and tests
- Tests: `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease`. Unit tests 109 run, 0 failures, 0 errors, 0 skipped (from `app/build/test-results/testDebugUnitTest`). Build successful. Unsigned release APK 1,590,090 bytes. lintVital ran in the release build.
- Merge: `feat/dip-charts-2.2.0` @ f0cafa2 merged `--no-ff` into `main` as 056a3f8, pushed (f27bb50..056a3f8).
- CI `Wiz Dip Charts - Production APK and AAB` run 48926104705 on 056a3f8: success.
- Artifacts downloaded to `dist/ci/`: AAB `dist/ci/Wiz Dip Charts (2.2.0) AAB/Wiz Dip Charts (2.2.0).aab` (3,536,152 bytes, under 10 MB, uploaded whole, no split); APK `dist/ci/Wiz Dip Charts (2.2.0) APK/Wiz Dip Charts (2.2.0).apk`.
- aapt2 on CI APK: package com.wizlabs.wizdipcharts, versionCode 12, versionName 2.2.0, minSdk 24, targetSdk 36, compileSdk 36.
- apksigner on CI APK: Signer #1 CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs, L=Ambala, ST=Haryana, C=IN. SHA-256 4e2eea81...ae1fac.

## Play Console (Wiz Dev profile, deviceId 0b464a84-...; dev account 5669646636695105274 confirmed)
- Policy status (account): "No issues found with your developer account." Publishing overview for Dip Charts: no open policy issue shown before the send.
- Before the send: Production track "Latest release: 11 (2.1.0)", status Active, "Available on Google Play", released Dec 7. Not rejected, not in review. Decision rule met: create 12 anyway.
- Create release "12 (2.2.0)": bundle uploaded (Target SDK 36, API 24+). Previous 11 bundle shown as "Not included" (superseded by 12, which contains everything in 11).
- Release notes: en-US and hi-IN, from `fastlane/metadata/android/{en-US,hi-IN}/changelogs/12.txt` (2 of 2 languages).
- Staged roll-out: 20 % (48 of 241 installs targeted), available in all targeted countries.
- Only warning on the review page: "This App Bundle contains native code, and you've not uploaded debug symbols" (version code 12). Advisory, not blocking. Not acted on.
- "Submit 1 change for review" list held exactly one row, sent once:
  - Production | 12 (2.2.0) | Start staged rollout at 20%
- After the send, Publishing overview "Changes in review" shows that same single row. Play's quick checks were still running ("Up to 14 minutes remaining").
- Listing, graphics, screenshots, title, icon and data safety: not touched.

## Chart-request sweep
- SKIPPED this time: Gmail profile not specified (per the Opus instruction). Chart requests not checked. Open item for the next run. This release adds no chart, so no reply is due.

## Not done (carried from PRE_PUBLISH_CHECK)
- bn/ta/te/mr UI (planned 2.3.0). Lint offline (androidx.collection-jvm not in cache). Jank %, 10-min memory, API 26 and API 36 runs, RTL, tablet, TalkBack, real phone, launcher menu, font 1.3, sound by ear, sheet image at font 2.0. Opus accepts these per PRE_PUBLISH_CHECK.

## Next
- Review check about 2026-12-19. 100 % three days after approval if vitals are clean.
- ASO pass when the user allows listing changes.

---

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
