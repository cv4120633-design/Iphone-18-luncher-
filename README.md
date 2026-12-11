# iOS Style Launcher (Android)

A lightweight, native Java Android home-screen app inspired by the iOS visual style. It is a launcher, not an iOS emulator and not an operating-system replacement.

## Included

- Android HOME/DEFAULT launcher registration.
- First-run welcome prompt; the user can explore without choosing it as default.
- Real installed launcher-app discovery and app launching.
- Scrollable app library with app labels and installed app icons.
- Home screen with app shortcuts, dock-style row, clock/date, and swipe-up to open the app library.
- Long-press app shortcut for Open / App info.
- Wallpaper selection through Android's document picker (sets the system wallpaper, which the home screen displays).
- Control Center-style shortcut menu that opens the relevant Android Settings screens.
- Settings screen with default-home and return-to-original-home options.
- No root, paid SDK, analytics, network calls, or third-party runtime dependencies.

## Requirements

- Android 10 (API 29) or newer.
- Build uses Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17, compile SDK 35.
- The `QUERY_ALL_PACKAGES` permission is used because app discovery is the core function of a launcher. Sideloading is supported; Google Play has additional review rules for this permission.

## Easiest free APK build: GitHub Actions

This repository includes `.github/workflows/build-apk.yml`. GitHub Actions builds the debug APK in the cloud, so you do not need Android Studio, Android SDK, or Gradle installed on your phone or computer.

1. On GitHub, create a **new public repository** (public repositories generally include free Actions minutes; GitHub usage limits and policies can change).
2. Extract this ZIP on a computer. On the repository page choose **Add file → Upload files**, then upload the extracted project contents, including the `.github` folder. Commit to the `main` branch.
3. Open the repository's **Actions** tab and select **Build Android APK**. If it did not start automatically, choose **Run workflow**.
4. Wait for the workflow to finish with a green check. Open that run, scroll to **Artifacts**, and download `ios-style-launcher-debug-apk`.
5. Extract the downloaded artifact ZIP. It contains `app-debug.apk`. Transfer it to the Android phone and open it to install. Android may ask you to allow installs from that file manager/browser; only enable this for the app you are using, then turn it off again afterward.

No online APK builder is required. The included GitHub Actions workflow is the free build method. GitHub may require account verification or impose usage limits; if Actions is unavailable on the account, this project ZIP alone is not an APK.

## Set as default / switch back

- Open the installed app and choose **Choose default** on the welcome prompt, or open **Launcher Settings → Set as default launcher**.
- Android displays its Home-app role/system settings. Select **iOS Style Launcher** and confirm.
- To switch back, open this launcher's **Launcher Settings → Switch back to original launcher**. Android's Home settings lets you select the previous launcher. You can also use Android Settings → Apps → Default apps → Home app (wording differs by device).
- Choosing **Explore first** does not change the default launcher.

## Important Android limitations

- A normal third-party launcher cannot replace the system notification shade, lock screen, or status bar. The Control Center-style menu is a shortcut panel into genuine Android settings, not a replacement for system controls.
- Real Android widgets are not hosted in this initial build. The home screen provides app shortcuts and a dock-style area; Android widget hosting requires additional binding/host flows and device-specific permission handling.
- Folder creation, icon pack support, notification badges, and extensive gesture customization are not implemented in this initial build.
- The clock/date are refreshed when the screen is rebuilt, not by a persistent background service.
- The UI uses Android's actual installed app icons rather than repackaging Apple artwork. It is iOS-inspired, not an exact copy of a released iPhone interface.

## Verification status

Performed in the project-generation environment:
- XML parsing of the manifest and resource file.
- Project tree and required build/configuration file presence checks.
- Static source checks for launcher intent categories, installed-app query, app launch, wallpaper picker, and default-home role request.

Not performed here:
- Android compilation, APK installation, emulator/device interaction, runtime permission checks, visual comparison, memory profiling, or battery profiling. This environment does not have Android SDK/Gradle installed. The GitHub Actions workflow is provided to perform the cloud build; a successful workflow is required before calling the APK build verified.
