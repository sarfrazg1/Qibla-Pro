# Privacy Policy — QIBLA PRO

**Effective Date:** December 1, 2026  
**Application Name:** QIBLA PRO  
**Package ID:** `com.aistudio.qiblapro.k7m2vx`  
**Developer:** Rao Muhammad Sarfraz  
**Hosted Privacy Policy URL:** `[Hosting URL to be added before Google Play Store submission]`

---

## 1. Overview

**QIBLA PRO** is an offline-first Islamic Qibla finder designed to calculate the direction and distance to the Holy Kaaba (`21.4225° N, 39.8262° E`) using your device's built-in GPS receiver and orientation sensors. We respect your privacy and minimize all data access to what is strictly necessary for app functionality and optional ad-supported distribution.

---

## 2. Information Accessed and Processed On-Device

### A. Foreground Location (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`)
- **Purpose:** Used strictly while the app is open in the foreground to compute accurate Qibla bearing, Haversine distance to the Holy Kaaba, and geomagnetic declination via Android's offline `LocationManager.GPS_PROVIDER` and `GeomagneticField`.
- **No Background Location:** QIBLA PRO never requests or accesses `ACCESS_BACKGROUND_LOCATION`.
- **Optional Manual Coordinates:** You may disable Automatic GPS in Settings and enter latitude/longitude manually at any time.
- **Storage:** Your most recent valid GPS fix and/or manually entered coordinates are stored **locally on your device only** using Android Jetpack DataStore so Qibla direction remains available offline. QIBLA PRO does **not** upload or transmit your GPS coordinates to any developer server.

### B. Device Motion & Orientation Sensors
- **Purpose:** QIBLA PRO reads your device's Rotation Vector, Magnetometer, and Accelerometer (`SensorManager`) solely in memory on-device to render real-time compass heading and Qibla alignment feedback.
- **Storage:** Sensor readings are never recorded, persisted, or transmitted off your device.

### C. Local Preferences
- Language (English / Urdu), Theme (Dark / Light), Vibration toggle, Auto GPS toggle, Compass Feedback Mode, Magnetic Declination toggle, and Alignment Tolerance (`±1°`, `±2°`, `±3°`, `±5°`) are stored strictly locally on your device via Android DataStore.
- You can erase all locally stored settings, manual coordinates, and cached GPS fixes at any time using **Settings → Reset Preferences**.

---

## 3. Third-Party Services & Advertising (Google AdMob)

QIBLA PRO integrates the **Google Mobile Ads SDK (`com.google.android.gms:play-services-ads`)** to display non-intrusive anchored banner advertisements on the Home, Settings, and About screens (banners are automatically hidden while your phone is aligned with Qibla).

- When an internet connection is available, the Google Mobile Ads SDK may automatically collect and transmit device and diagnostic telemetry—such as the Android **Advertising ID**, IP address (for coarse geolocation/fraud prevention), device/OS model, app interactions (ad impressions/clicks), and SDK crash/performance diagnostics—directly to Google in accordance with Google's privacy policy:  
  https://policies.google.com/privacy
- Advertising requests are **non-blocking**: QIBLA PRO's GPS, compass, and Qibla calculations work 100% offline with zero degradation if ads fail to load or when offline/in Airplane Mode.
- **Developer Server Collection:** The developer (**Rao Muhammad Sarfraz**) does **not** operate any backend server, analytics database, or cloud account system and receives **no** personal location or user profile data.

---

## 4. External Links

The About screen includes optional buttons that open external third-party platforms via your browser or installed apps:
- **Facebook Page:** https://www.facebook.com/share/14w4Eq4YQHy/
- **WhatsApp Business:** https://wa.me/923360074976

Interaction with those external services is governed by their respective privacy policies.

---

## 5. Children's Privacy

QIBLA PRO does not knowingly collect personal information from children. If you deploy this app in regions requiring consent management (GDPR/CCPA/UMP) or targeting children, configure the appropriate AdMob Consent (UMP SDK) and Play Families settings before release.

---

## 6. Contact Information

For questions, support, or privacy inquiries, contact the developer:
- **Developer:** Rao Muhammad Sarfraz
- **Facebook Page:** https://www.facebook.com/share/14w4Eq4YQHy/
- **WhatsApp Business:** https://wa.me/923360074976
