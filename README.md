# Expense Widget
Widget-only Android expense tracker. No launcher activity, account, network or storage permissions.

## Build
Open in Android Studio with JDK 17, SDK 35 and Gradle 8.9 (or run `gradle :app:assembleDebug`). No Gradle wrapper is bundled. Alternatively push this entire directory, including hidden `.github` and `signing/debug.keystore`, to GitHub. Actions > Build debug APK > Run workflow > download expense-widget-debug artifact after success. Extract and install APK, then long-press home screen > Widgets > Expense Widget.

## Behavior
Four categories open a dialog. Tea saves 10 INR under Food. Monthly total uses device-local calendar month and updates after writes and periodic widget refresh (approximately 30 minutes or longer depending on Android). CSV exports all entries with UTC ISO dates via system file picker. Amount is stored as integer paise, date as epoch milliseconds. Database and repository are reusable; preserve application ID and signing key to keep data across updates. No destructive migrations; add explicit Room migrations for future schema changes and commit generated schemas.

## Signing
The committed debug-only key has public credentials (android/androiddebugkey). Never use it for production or trust it as a security boundary. Keep the same file for compatible debug updates.

## Verification checklist
Install, add widget, save each category, cancel popup, reject zero/negative/overprecision, tap Tea twice, verify totals, export CSV, reboot, install updated APK over old one and verify persistence. Test month rollover and multiple widgets. This source was not compiled or device-tested in the authoring environment.
