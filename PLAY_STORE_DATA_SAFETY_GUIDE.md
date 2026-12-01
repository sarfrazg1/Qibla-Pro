# Google Play Store Data Safety & AdMob Production Release Guide — QIBLA PRO

## Part A — Google Play Data Safety Declaration Checklist

Because **QIBLA PRO** stores GPS/manual coordinates strictly on-device via Jetpack DataStore (no developer backend) **and** includes the official **Google Mobile Ads SDK (`com.google.android.gms:play-services-ads:25.5.0`)**, Play Console requires you to answer Data Safety based on **both your app code and embedded third-party SDKs**.

### 1. Developer Data Collection
- **Does your app collect or share any required user data types?**
  - Declare **Yes** because the embedded **Google Mobile Ads (AdMob) SDK** collects telemetry for advertising, analytics, and fraud prevention when the device is online.
  - Note: Your own code (`QIBLA PRO`) does **not** transmit GPS coordinates, sensor readings, or user settings to any developer server.

### 2. Data Types Collected by Google Mobile Ads SDK (Verify Against Your AdMob Console Settings)
Review Google's official AdMob Data Safety guidance (`https://developers.google.com/admob/android/privacy/play-data-safety`) and declare the SDK's collected categories accurately:
1. **Location → Approximate location** (derived by Google from IP address when fetching ads):
   - Collected: **Yes** (by AdMob SDK, ephemeral/not stored by developer)
   - Shared: May be classified as shared depending on ad mediation/personalized ads configuration.
   - Purpose: Advertising or marketing, Analytics, Fraud prevention, security, and compliance.
   - *(Precise GPS location is **NOT** collected or transmitted off-device by QIBLA PRO; it remains strictly local on the user's device.)*
2. **App activity → App interactions** (ad views/clicks/taps):
   - Collected: **Yes** (by AdMob SDK)
   - Purpose: Advertising or marketing, Analytics, Fraud prevention.
3. **App info and performance → Crash logs & Diagnostics** (SDK crash/load performance):
   - Collected: **Yes** (by AdMob SDK)
   - Purpose: Analytics, Fraud prevention, security, and compliance.
4. **Device or other IDs → Device or other IDs** (Android Advertising ID / AdMob SDK identifiers):
   - Collected: **Yes** (by AdMob SDK)
   - Purpose: Advertising or marketing, Analytics, Fraud prevention.

### 3. Security & Deletion Practices
- **Is all user data collected encrypted in transit?** **Yes** (Google Mobile Ads SDK communicates over HTTPS/TLS).
- **Do you provide a way for users to request data deletion?**
  - On-device app settings, manual coordinates, and cached GPS fixes can be deleted immediately in-app via **Settings → Reset Preferences**.
  - For Google Advertising ID reset/deletion, users can manage **Settings → Privacy → Ads → Delete advertising ID** on Android.

### 4. Privacy Policy Hosting Requirement
- Host `PRIVACY_POLICY.md` (exported as HTML or Markdown) on your own public HTTPS webpage (e.g., GitHub Pages or your website), replace `[Hosting URL to be added before Google Play Store submission]` in `PRIVACY_POLICY.md` and `EnglishStrings.kt` / `UrduStrings.kt`, and paste that live HTTPS URL into Google Play Console → **App content → Privacy policy**.

---

## Part B — Replacing Test AdMob IDs With Production IDs

Currently, `/app/build.gradle.kts` defaults to official **Google Test AdMob IDs** so development and automated QA never trigger invalid-traffic policy violations:
- **Test App ID:** `ca-app-pub-3940256099942544~3347511713`
- **Test Banner Ad Unit ID:** `ca-app-pub-3940256099942544/6300978111`

When your Google AdMob account and Banner Ad Unit are ready for Play Store release:

1. In Google AdMob (`https://admob.google.com`), register **QIBLA PRO** (`com.aistudio.qiblapro.k7m2vx`) and create a **Banner** ad unit.
2. Provide your real IDs **without hardcoding them into source control** using Gradle properties or environment variables:
   - Option 1 (Environment Variables in CI/Secrets):
     ```bash
     export QIBLA_PROD_ADMOB_APP_ID="ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY"
     export QIBLA_PROD_BANNER_UNIT_ID="ca-app-pub-XXXXXXXXXXXXXXXX/ZZZZZZZZZZ"
     ```
   - Option 2 (Gradle `-P` properties at build time):
     ```bash
     gradle :app:bundleRelease \
       -PQIBLA_PROD_ADMOB_APP_ID="ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY" \
       -PQIBLA_PROD_BANNER_UNIT_ID="ca-app-pub-XXXXXXXXXXXXXXXX/ZZZZZZZZZZ"
     ```
3. `app/build.gradle.kts` automatically injects:
   - `AndroidManifest.xml` `<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID" android:value="${ADMOB_APP_ID}" />`
   - `BuildConfig.ADMOB_APP_ID`
   - `BuildConfig.ADMOB_BANNER_UNIT_ID`
   - `BuildConfig.ADMOB_USING_TEST_IDS` (`false` once both production IDs are set)
4. Also add an `app-ads.txt` file on your developer website domain if publishing on Google Play with AdMob.
