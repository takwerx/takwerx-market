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
- ✅ verified 2026-12-31 (tak-official emulator, ATAK 5.8.0.12, signed Market
  1.15, ops #3112): focus is not enough. ATAK has focus while the screen still
  turns from the portrait Allow screen to landscape (about 0.6 s after Back). A
  hand-over in that time made Android relaunch `InstallStaging`, open two
  `PackageInstallerActivity` screens, and ask a second time "Do you want to
  update this app?". The Market waits for one more one-second check.
- Since Market 1.15, plugin rows use the same install watch as the ATAK row
  (`InstallWatch`), so both ask for the permission before the file is handed over.
- Not verified: Samsung's installer (Galaxy Tab Active 4/5) and Android 12 to 14.
  Android's documentation describes the same Allow screen and permission.

## ATAK plugins built for the previous ATAK

- ✅ verified 2026-12-08 on the tak-official emulator (official ATAK-CIV 5.9.0.3
  and 5.9.0.4, tak.gov-signed builds made for 5.8): all 21 of our newest builds
  and all 13 community builds the Market lists installed with ATAK running,
  passed the "Load plugin?" prompt, and ATAK logged `signature verified` and
  `Loaded plugin`. A build made for 5.8 is NOT refused by 5.9. This is why
  `README.md` of earlier releases ("ATAK marks them incompatible and they never
  load") is wrong for 5.8 builds on 5.9. Not verified: builds made for 5.6 or
  5.7 on 5.9.
- ✅ verified 2026-12-08 (dev ATAK 5.9.0.4): "loads" is not "works". FOBS 0.7
  (made for 5.8) loads on 5.9 and closes ATAK at the first track tap, because
  5.9 removed `Marker.setMarkerHitBounds` (`NoSuchMethodError`). The proof list
  (`community/proven.json`) therefore needs the main screen opened and the
  plugin's ATAK calls looked up in the new ATAK, not a load alone (ops #1959,
  ops #1962).
- The Market offers such a build on a newer ATAK only when the catalog's
  `<ATAK>/proven.inf` names its exact file (package, version, SHA-256). The row
  keeps its own `plugin-api` (the build's real target) so ATAK's Update Server
  path ignores it as before.
