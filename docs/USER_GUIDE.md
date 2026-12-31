# TAKwerx Market for ATAK — User Guide

**Version 1.14 · takwerx**

**Download TAKwerx Market 1.14** (pick the one matching your ATAK-CIV version, sideload, then load it in ATAK's Plugins manager):

- **ATAK-CIV 5.6:** https://github.com/takwerx/takwerx-market/releases/download/v1.14/ATAK-Plugin-TakwerxMarket-1.14--5.6.0-civ-release.apk
- **ATAK-CIV 5.7:** https://github.com/takwerx/takwerx-market/releases/download/v1.14/ATAK-Plugin-TakwerxMarket-1.14--5.7.0-civ-release.apk
- **ATAK-CIV 5.8:** https://github.com/takwerx/takwerx-market/releases/download/v1.14/ATAK-Plugin-TakwerxMarket-1.14--5.8.0-civ-release.apk
- **ATAK-CIV 5.9:** https://github.com/takwerx/takwerx-market/releases/download/v1.14/ATAK-Plugin-TakwerxMarket-1.14--5.9.0-civ-release.apk

All releases: https://github.com/takwerx/takwerx-market/releases

TAKwerx Market lists every takwerx ATAK plugin, shows which of them run on the
ATAK you are holding, and installs them without leaving ATAK. Sideload this one
plugin and you can get the rest from inside the app. It also tells you when
something you already have is out of date, and lets you load, unload or remove a
plugin from the same list.

---

## Before you start

Published builds exist for **ATAK-CIV 5.6, 5.7, 5.8 and 5.9**. Plugins are matched
to the ATAK release they were built against, so download the one for the ATAK
version on your device. A build for an older ATAK often still loads on a newer
one, but it can fail when you use it, if ATAK removed something the plugin
calls, and the failure does not look like a version problem.

The market needs outbound HTTPS to read the catalog and to download a plugin.
No account, no key, no configuration, and no TAK server involvement. It does not
read or transmit your position, callsign, or anything else; it only fetches.

---

## The toolbar and the startup notice

![The market icon in the ATAK toolbar, with a count of two updates waiting](screenshots/01-toolbar-badge.jpg)

The market icon carries a red count whenever updates are waiting, drawn the way
ATAK badges its own tools.

![The startup notice: TAKwerx Market: 1 update available](screenshots/13-startup-toast.jpg)

When ATAK starts, the market checks the catalog quietly in the background. If
anything you have is out of date it says so once, then leaves you alone. If
everything is current it says nothing at all.

---

## The pane

![The market pane with one update waiting, one plugin to install, and one installed and loaded](screenshots/02-pane-updates.png)

Open it from the toolbar. The header says how many plugins are available for
your ATAK, and under it whether any have updates waiting. The count on the
toolbar icon is the same number.

Each row is one plugin: its name, its version, and what the market can do about
it.

- **Amber** with an arrow, `0.1 → 0.5`, means an update is available: what you
  have beside what is on offer, and an **Update** button.
- **Green** `Installed 1.4 · LOADED` means you are current and the plugin is
  running in ATAK. No button, because there is nothing to do.
- A plain version with an **Install** button is a plugin you do not have.

**Refresh** re-reads the catalog if you want to check again immediately.

### Why some plugins are not offered

ATAK plugins are built against one ATAK release and only load on that release.
The market reads the ATAK you are running and offers only what matches it.
Anything built for a different ATAK is still listed, grayed out, saying which
release it was built for. It is not hidden: a list that silently drops things
reads as though nothing else exists.

One kind of row is not grayed: a plugin built for the previous ATAK that we
tested on your ATAK (it loaded, its main screen opened, and it calls nothing the
new ATAK removed). It reads **Install** or **Update** with *checked on this ATAK*
beside the version. When its developer ships a build for your ATAK, that build
replaces it by itself. Plugins we have not tested on your ATAK stay grayed.

---

## Installing and updating

Tap **Install** or **Update**. The market downloads the plugin, checks it, and
hands it to Android. The row shows the download as it happens.

![A row showing Downloading… 76% with a progress bar](screenshots/03-downloading.png)

Two things are checked before Android is ever asked. The download must match
the fingerprint published in the catalog, so a truncated or altered file is
discarded rather than installed. And the plugin must be signed by the TAK
Product Center: everything in the market is built and signed by tak.gov from
published source, and anything else is refused, with the reason shown.

![Android asking whether to update the app, with the market row behind it saying Installing…](screenshots/04-android-update-dialog.jpg)

Android then asks you to confirm. That prompt is Android's own and cannot be
skipped: no app on your phone can install another one silently.

**The first time, Android asks to allow installs from ATAK.** The market opens
that Android screen for you before it hands the file over. Switch on **Allow from
this source**, then press Back. The install goes on by itself, with the same
file.

**If an install does not finish**, for example you pressed Back without allowing
it, or you cancelled Android's prompt, then after about a minute the row offers
**Try again** and the status line says **Install did not finish. Tap Try again on
the** *plugin name* **row.** Tap Try again; nothing is downloaded twice. **Update
all** stops at that row: once it is installed, tap Update all again for the rest.

### What you will see next

Three things happen in a row, and all three are normal.

![Android's App installed screen, with ATAK's toast saying the plugin was uninstalled on top of it](screenshots/05-done-screen-and-uninstalled-toast.jpg)

1. **Android's "App installed" screen.** Tap **Done**.
2. **A toast saying the plugin was uninstalled.** During an update ATAK notices
   the old copy being replaced and says so. Nothing has gone wrong; the market
   row underneath says *Installing…* for exactly that reason.

![ATAK asking whether to load the plugin, with the row behind it saying Installed 0.5 · UNLOADED](screenshots/06-load-plugin-prompt.jpg)

3. **ATAK asks "Load plugin?"** This is the same question it asks after any
   install, from any source. Say **OK**.

![The Loaded plugin toast, with the row now green and LOADED](screenshots/07-loaded-toast.jpg)

The row turns green with **LOADED** and the toolbar count goes down by one. The
row updates on its own; you do not need to reopen the market or refresh it.

---

## Unloading and uninstalling

Tap the **row** itself, on the plugin's name rather than its button, to get the
actions for a plugin you already have.

![The row actions dialog for Traffic 0.5: Unload from ATAK, Uninstall Traffic, Cancel](screenshots/09-row-actions.jpg)

That is the same set of things ATAK's own plugin manager offers, without
leaving the market.

**Unload from ATAK** takes a plugin out of the running ATAK but leaves it on the
phone. The row says **UNLOADED** in amber, and the same menu offers to load it
again.

![The Traffic row reading Installed 0.5 · UNLOADED](screenshots/10-row-unloaded.png)

**Uninstall** removes it from the phone. Android asks you to confirm, as it does
for any app.

![Android asking whether to uninstall the app](screenshots/11-android-uninstall-dialog.jpg)

When it is gone, the row goes back to offering **Install**, the plugin's icon
leaves the toolbar, and the market's own toast says which one was removed.

![The Uninstalled Traffic toast, with the row back to 0.5 and an Install button](screenshots/12a-just-after-uninstall.jpg)

Uninstalling a plugin does not touch the data it downloaded into ATAK. Maps,
elevation and cameras are still there for the next install.

---

## All up to date

![The pane with every plugin installed and loaded, header reading All up to date, no count on the icon](screenshots/14-all-up-to-date.png)

When every plugin is installed and current the header says so in green, the
count leaves the toolbar icon, and no row has a button.

If everything you have is current but some plugins are not installed, the header
says **No updates** and how many are not installed, so *all* is only ever said
when it means all.

### After an ATAK upgrade

Move from ATAK 5.7 to 5.8 and every plugin you had is still installed but was
built for 5.7. Many keep loading (on ATAK 5.9.0.4 every build made for 5.8 that we
tried loaded), but a plugin can still fail when the new ATAK removed
something it uses. Get the 5.8 market from the downloads above, and each of those
plugins shows up amber as
**built for 5.7.0.CIV → 5.8.0.CIV** with an **Update** button. One tap each and
you are moved over.

![After an ATAK upgrade: Cam Depot 1.1 built for 5.7.0.CIV, offered the 5.8.0.CIV build](screenshots/18-after-atak-upgrade.png)

If you update ATAK yourself, you sideload the matching market once, because the
market you had was built for the old ATAK. It may still load, but the matching
build is the one the market keeps current. If
the market updates ATAK, you do not: it puts its own new build on first.

The market also updates itself. When a new market is out it is a row like any
other; Update replaces it and ATAK loads the new one. The pane you are
looking at belonged to the old copy, so it clears its list and says only
"TAKwerx Market updated. Press Back, then open the market again." Do that. If
the market then looks the same as before, quit and reopen ATAK once.

If the market is updated or unloaded some other way while its pane is open (an
MDM push, or TAK Package Mgmt), the pane says "This pane is out of date. Press
Back, then open the market again."

### Updating ATAK itself

When a newer ATAK-CIV is out, the market shows it as a row of its own, above
the plugins, with an **Update** button. If more than one newer release is
available the row says so, and Update asks which one you want. A same-release
update, 5.7.0.5 to 5.7.0.14 say, is simpler: ATAK alone goes to Android, and
the market and your plugins keep working as they are.

On ATAK-MIL or ATAK-GOV the row is grayed and says which ATAK it found. The
market carries ATAK-CIV only; those builds are updated through tak.gov.

![The ATAK-CIV row above the plugins on a 5.7 phone, offering 5.8.0.4 or 5.7.0.14](screenshots/19-atak-row.png)

![Update ATAK to which version? 5.8.0.4 (newest) new release, plugins are rebuilt for 5.8.0 after; or 5.7.0.14, new release, plugins are rebuilt for 5.7.0 after](screenshots/22-atak-version-chooser.png)

For a new release the market's own build for it goes on first, then ATAK. You
will see ATAK ask to load the new market while Android is already installing
ATAK behind it; tap Cancel on that one, it loads after the restart.

![ATAK asking to load TAKwerx Market, with Android's ATAK Installing… dialog on top](screenshots/24-market-then-atak.png)

![The ATAK row downloading, 30%](screenshots/23-atak-downloading.png)

Tap it and read the warning, because this one restarts ATAK. The market
downloads ATAK (about 370 MB), then its own build for the new ATAK, and checks
both. Then two Android prompts, back to back: first the market's new build,
then ATAK. If ATAK asks to load TAKwerx Market between the two, tap Cancel; it
loads after the restart. Do not cancel the ATAK install once it starts.

**The first time, Android asks to allow installs from ATAK.** The market opens
that Android screen for you. Switch on **Allow from this source**, then press
Back. The update goes on by itself, with the same file, nothing downloads
twice. If you press Back without allowing it, or an install does not finish,
the ATAK row says **Install did not finish. Tap Try again.** after about a
minute. Tap Try again and the market asks again. (Before 1.10 this case left the
row on *Installing…* until you closed and reopened ATAK. If a device is still on
an older market, do that once and tap Update again.)

**If the market says the device's ATAK is a later build**, Android will not
install the offered ATAK over it, even when its version number is higher. ATAK's
build number is the date it was built, and some Play Store builds are newer than
the tak.gov release. Update that ATAK from where it came from. The market says so
before it downloads anything.

ATAK comes back on the new version. Open the market: every plugin you had is
listed as *built for 5.7.0.CIV → 5.8.0.CIV*, and **Update all** moves them over
one after another, each with the same three screens as a single update.

The ATAK file is the TAK Product Center's own release, copied unchanged and
carrying its signature; the market checks that signature, and that the file is
the version it was told, before Android ever sees it. An ATAK that did not come
from tak.gov cannot be updated from here, and the market says so instead of
letting Android fail.

**Vector tile packages and ATAK 5.8.** ATAK 5.8.0.4 does not start with a
vector tile package (Map Depot's public-lands maps) on the phone. 5.8.0.5 fixed
that, and it is the 5.8 the market offers, so a phone with packages updates to
it like any other. If the market is ever offered an older 5.8 build on a phone
with packages, it refuses that one and says so: tap Refresh, then Update, and
choose 5.8.0.5 or newer.

![After the ATAK update and Update all: every plugin on 5.8, header All up to date](screenshots/21-all-on-58.png)

When it is done the header says **All up to date**, ATAK's own row reads
Installed with the new version, and the count leaves the toolbar icon. Nothing
you had downloaded into ATAK was touched.

After a new release, each plugin's row reads like "1.0 built for 5.6.0.CIV →
1.1 for this ATAK": what is on the phone and what it was built for, then what
is offered for the ATAK you are now on.

### "signed with a different key"

If the market says a plugin on your device was signed with a different key, you
are running a build that did not come from tak.gov, usually a development build.
Android will not replace an app with one signed by a different key, so the market
offers to uninstall the one you have; then install from the market. This is
Android's rule, not the market's, and the market stops you before Android shows
its own less helpful message.

### Your own plugin build on a development ATAK

If you build plugins yourself and run a development ATAK, your own plugin build
is not signed by tak.gov. The market leaves it alone. The row reads *Your own
build 1.9 · not replaced by the market* and has no **Update** button. The
market never offers to uninstall it, the startup count on the toolbar icon does
not include it, and **Update all** skips it. Your working build and its data stay
as they are. You can still remove it yourself from the row menu (tap the row,
then **Uninstall**).

This applies only when both the plugin and ATAK came from somewhere other than
tak.gov. On an ATAK from tak.gov, or from the Play Store, nothing changes.

---

## Settings and this guide

![Settings, Tool Preferences, with TAKwerx Market in the list](screenshots/15-tool-preferences.png)

Settings → Tool Preferences → TAKwerx Market.

![The TAKwerx Market preferences page, with the single Plugin Documentation entry](screenshots/16-tool-preferences-page.png)

**Plugin Documentation** opens this guide on the device, as a PDF.

![The user guide open on the device](screenshots/17-manual-open.jpg)

There is deliberately nothing else there. The market reads one list, the
TAKwerx one, and that cannot be changed from the device. ATAK can import
preferences from a data package, so a setting for it would be a way to point the
market somewhere else without you doing anything, and what the market offers you
is exactly the thing worth being sure about.

---

## The market is installed but not in ATAK's plugin list

Android lists TAKwerx Market as installed, but ATAK's **Plugins** screen (TAK
Package Mgmt) has no row for it, so there is no checkbox to load it and no icon
in the toolbar. Other plugins you sideloaded may be missing from the list too.

This is ATAK, not the market. ATAK builds that screen from a file it keeps,
`atak/support/apks/sideloaded/product.inf`, and on a phone where that file is
out of date or missing, a plugin installed while ATAK was not running never gets
a row. Without a row ATAK never loads it, and the market cannot fix this itself,
because it is the plugin that is not loaded. It has been reported to the TAK
Product Center: https://github.com/TAK-Product-Center/atak-civ/issues/14

**Fix: sync the list.** In **Plugins**, tap the blue circular arrows at the top,
then **OK** on *Sync Packages*. ATAK scans what is installed and writes the file
again. **Last Updated** at the top right resets to a few seconds, the count goes
up, and **TAKwerx Market** appears at the bottom of the list as *Not loaded*.
Tick it and choose **Load**. It does not matter what state the file is in: a
sync that finishes replaces it completely, whether it is out of date, missing,
damaged, or already edited by hand.

![TAK Package Mgmt after a sync: Last Updated 0s, and the TAKwerx Market row at the bottom, Not loaded](screenshots/25-package-mgmt-after-sync.png)

**If Last Updated does not change,** the sync did not finish and the file was
not rewritten. Add the market's line to the end of the file yourself, with a
file manager or with adb, then quit and reopen ATAK. The row appears, and you
tick it as above:

```
Android,plugin,com.atakmap.android.takwerxmarket.plugin,TAKwerx Market,1.8,108005080,,,Install and update takwerx plugins,,21,com.atakmap.app@5.8.0.CIV,-1
```

```bash
adb shell "echo 'Android,plugin,com.atakmap.android.takwerxmarket.plugin,TAKwerx Market,1.8,108005080,,,Install and update takwerx plugins,,21,com.atakmap.app@5.8.0.CIV,-1' >> /sdcard/atak/support/apks/sideloaded/product.inf"
```

On ATAK 5.6 or 5.7, change `5.8.0.CIV` to `5.6.0.CIV` or `5.7.0.CIV`. The next
sync that does finish rewrites the line with the real details, so it does not
need to be exact.

---

## Getting help

Every takwerx plugin has its own repository, with its downloads, its own guide
and its own issue tracker. If something in the market is wrong, raise it here:
https://github.com/takwerx/takwerx-market/issues
