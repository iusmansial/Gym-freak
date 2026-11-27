# Privacy Policy — Kinetiq

**Effective Date:** November 27, 2026  
**Last Updated:** November 27, 2026  
**Application:** Kinetiq (Android — `com.aistudio.kinetiq.vxrmkp`)

Kinetiq is a 100% offline workout, nutrition, and body progress tracking app. Your fitness logs, meals, measurements, and progress photos belong solely to you. Because Kinetiq runs entirely on your device with no accounts or cloud servers, your personal data never leaves your phone unless you explicitly choose to export a backup file.

---

## 1. Zero Data Transmission & 100% On-Device Storage

Kinetiq is engineered as an offline-first application:

- **No Cloud Servers or Sync:** Kinetiq does not operate remote servers, cloud databases, or remote APIs to collect or store your data.
- **No Internet Permission:** Kinetiq does not declare or request the `android.permission.INTERNET` permission in `AndroidManifest.xml`.
- **On-Device SQLite Database:** All workouts, custom exercises, training plans, routines, meal logs, hydration records, body measurements, and user preferences are stored locally in an app-private Room SQLite database (`kinetiq_fitness.db`).
- **App-Private Photo Storage:** Optional progress photos attached to body check-ins are copied directly into Kinetiq's private internal directory (`filesDir/progress_photos`). They are not published to shared galleries and are inaccessible to other apps on standard Android devices.

---

## 2. Information You Choose to Store Locally

All information stored by Kinetiq is entered directly by you on your device:

- **Profile & Preferences:** Display name/alias, age, biological sex selection (used solely for local BMR/TDEE calorie estimates), height, weight, training goal, experience level, equipment access, unit system (`Metric` or `Imperial`), theme selection, rest timer preferences, and daily calorie, macronutrient, and hydration targets.
- **Workout & Exercise History:** Training plans, routines, weekly schedules, custom exercises, active and completed workout sessions, sets, repetitions, weights, set types, personal records, and exercise notes.
- **Nutrition & Hydration Data:** Daily meal logs, custom food items, saved recipes/meals, weekly diet planner entries, and water intake logs.
- **Body Progress & Photos:** Body weight, optional body fat percentage, tape measurements (chest, waist, arm, leg), check-in notes, and optional progress photos saved inside `filesDir/progress_photos`.

---

## 3. No Accounts, Ads, Trackers, or Third-Party Sharing

- **No Accounts or Login:** You never need an email address, phone number, or password to use Kinetiq.
- **No Advertising or Analytics SDKs:** Kinetiq contains no advertising networks, no ad identifiers, no usage analytics, and no behavioral tracking SDKs.
- **No Third-Party Data Sharing:** Because Kinetiq collects nothing off-device, we never sell, rent, share, or disclose your personal or health information to any third party.

---

## 4. Android Permissions & System APIs Explained

Kinetiq follows Android's data-minimization principles and requests only what is strictly needed:

- **Vibration (`android.permission.VIBRATE`):** Used solely to trigger optional haptic/vibration cues when a workout rest timer countdown completes.
- **Android Photo Picker (`PickVisualMedia`):** Used only when you explicitly choose to attach a progress photo to a body check-in. The system Photo Picker grants one-time read access exclusively to the specific photo you select—Kinetiq requires **zero** broad storage permissions (no `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE`, or `WRITE_EXTERNAL_STORAGE`).
- **Storage Access Framework (`CreateDocument` / `OpenDocument`):** Used only when you voluntarily tap **Export JSON** or **Import JSON** in **Profile & Settings** to save or restore a backup file at a location you choose.
- **Unused Sensitive Permissions:** Kinetiq does **not** request Location, Camera, Microphone, Contacts, Phone, Bluetooth, or Internet permissions.

---

## 5. Your Data Rights, Backup & Deletion Controls

You maintain complete, direct control over your data at all times:

- **Export Data (`Export JSON`):** Export a portable JSON snapshot of your profile, exercises, plans, routines, sessions, nutrition logs, water logs, and body measurements at any time via **Profile & Settings → Export JSON**. *(Note: Binary progress photo files stored in `filesDir/progress_photos` remain locally on-device and are not embedded inside JSON text backups.)*
- **Import Data (`Import JSON`):** Restore a previously exported Kinetiq JSON backup via **Profile & Settings → Import JSON**.
- **Delete Individual Entries:** Delete specific workout sessions, custom exercises, meal logs, custom foods, saved recipes, water entries, or body check-ins directly within the app.
- **Reset Application Data:** Tap **Profile & Settings → Reset Application Data** to permanently delete all workout history, custom routines, nutrition logs, body measurements, and all locally stored progress photos in `filesDir/progress_photos`, restoring default starter templates.
- **Uninstall App:** Uninstalling Kinetiq from your Android device removes the app's private SQLite database and `filesDir/progress_photos` directory. *(Standard Android OS backup settings managed in your device's system settings apply at the operating system level.)*

---

## 6. Children's Privacy

Kinetiq is designed for general adult fitness and workout tracking and is not directed to children under the age of 13 (or the minimum age required by applicable local law). Kinetiq does not knowingly collect, transmit, or store personal data from children on any server.

---

## 7. Health, Fitness & Nutrition Disclaimer

Kinetiq provides workout logging, general exercise form guidance, and estimated daily calorie and macronutrient targets (calculated locally using the Mifflin-St Jeor equation) for informational and personal fitness tracking purposes only. Kinetiq is not a medical device and does not provide medical, clinical, diagnostic, or dietary advice. Consult a qualified physician or registered dietitian before starting any new exercise or nutrition program.

---

## 8. Changes to This Policy & Contact

If future versions of Kinetiq introduce optional online or backup features, this Privacy Policy will be updated before any such feature is released.

For privacy questions or support regarding Kinetiq, please contact:

- **Developer / Publisher:** `[Developer or Studio Name]`
- **Support Email:** `hudevelopers1@gmail.com`
- **Policy URL (GitHub Pages / Website):** `[https://your-username.github.io/kinetiq/PRIVACY_POLICY]`
