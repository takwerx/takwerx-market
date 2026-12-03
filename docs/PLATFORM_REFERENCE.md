# Platform reference: Android install behaviour the Market depends on

Facts about Android that the Market's install step relies on. Each is marked
with where it was seen. Android's own documentation is the contract; where an
observation goes beyond it, both are kept.

## Install unknown apps (REQUEST_INSTALL_PACKAGES)

- The Market hands an APK to Android with `ACTION_VIEW` on a content URI (see
  `ApkInstaller.handToInstaller`). Android 8+ refuses unless the app (here ATAK,
  the host) is allowed to install unknown apps.
  `PackageManager.canRequestPackageInstalls()` reads the setting; the Allow screen
  is `Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES` with a `package:` URI.
- ✅ verified 2026-12-02 on the tak-official and tak-dev emulators (Android 15,
  Google installer): if the file is handed over while the setting is off,
  Android shows "your phone currently isn't allowed to install unknown apps from
  this source". After Settings, Allow, Back, it destroys the install session
  (logcat `PackageInstallerSession ... Session was abandoned`) and shows no
  install prompt. Nothing is reported to the app. The Market row stayed on
  "Installing..." (ops #1683).
- ✅ verified 2026-12-02 (tak-dev, Android 15): the setting turns on the moment
  the switch is tapped, while Settings is still on screen. An install launched
  then is refused: logcat `ActivityTaskManager: Background activity launch
  blocked! ... callingUidHasAnyVisibleWindow: false` (result code 102). Hand the
  file over only once ATAK's window has focus again.
- Not verified: Samsung's installer (Galaxy Tab Active 4/5) and Android 12 to 14.
  Android's documentation describes the same Allow screen and permission.
