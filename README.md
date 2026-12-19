# Aero Notes

An offline Android note app with a Windows 7 "Aero" glass look.

- **Tabs**: each tab is its own list. Tap **+** to add a tab. Long-press a tab to rename or delete it.
- **Notes**: type in the bar at the bottom and tap **Add** or the keyboard's **Next** key. The keyboard stays open so you can add the next note right away.
- Tap a note to tick it off. Long-press it to edit it. Tap **✕** to delete it. **Clear done** removes the ticked notes from the current tab.
- **Text size**: tap **Aa** in the title bar and pick Small, Medium, Large or Extra large. The app remembers your choice.
- **Offline**: the app has no INTERNET permission, so Android blocks every network connection. Notes are saved only on the phone, and backup and device-transfer are turned off.

## Build

Push to `main` on GitHub. The **Build APK** workflow builds the app and checks that the APK has no network permission. Download `AeroNotes-apk` from the run's Artifacts, unzip it, and install `app-debug.apk` on the phone.

Stack: Kotlin, Jetpack Compose, minSdk 26 (Android 8.0+). Notes are stored in `notes.json` in the app's private storage, and a `.bak` copy is kept.
