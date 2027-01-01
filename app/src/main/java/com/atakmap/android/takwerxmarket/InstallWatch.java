package com.atakmap.android.takwerxmarket;

/**
 * What the market does between "the file is verified" and "Android installed
 * it", for the first install step of an ATAK update (ops #1683) and for every
 * plugin install and update (ops #2433).
 *
 * Plugin rows used to skip this and hand the file straight to Android, then
 * quietly reset the row to Install after 90 s. On a phone that had not yet
 * allowed installs from ATAK that is the same dead end as the ATAK row had: the
 * operator taps Allow and Back, Android drops the install, and the row says
 * nothing (reported on TAK-MDM#34, measured on Market 1.13).
 *
 * Pure decisions, no Android types, so the cases are unit tested. The caller
 * feeds it the time and whether Android currently lets ATAK install apps, and
 * does what it answers.
 *
 * Why it exists. Android's installer runs in its own process and never reports
 * back to us. On a phone that has not yet allowed installs from ATAK, handing
 * the file over straight away made Android show "isn't allowed to install
 * unknown apps"; after the operator tapped Allow and Back it abandoned the
 * install session with no prompt and no signal, and the ATAK row stayed on
 * "Installing..." until ATAK restarted (measured 2026-12-02, Android 15).
 * So: while the permission is off the file is NOT handed over. The market opens
 * Android's Allow screen for ATAK itself, and hands the file over the moment
 * the permission turns on.
 *
 * The 60 s notice is the net under everything else (a cancelled prompt, a
 * closed Allow screen). It only changes the words on the row and offers Try
 * again; it never discards the verified file or the pending ATAK step. An
 * install that really takes two minutes (the S21, 2026-09-03, where a 90 s
 * timer threw the file away thirty seconds early) still finishes.
 */
final class InstallWatch {

    enum Action {
        /** Nothing to do. */
        NONE,
        /** Installs from ATAK are off: open Android's Allow screen, hand nothing over yet. */
        OPEN_SETTINGS,
        /** Give the verified file to Android now. */
        HAND_OVER,
        /** 60 s with no word from Android: say so on the row and offer Try again. */
        STALLED
    }

    /** How long a row waits in silence before it says the install did not finish. */
    static final long STALL_MS = 60_000;

    private boolean waitingForPermission;
    private boolean stalled;
    private long since;
    /** ATAK was back in front, with the permission on, at the tick before. */
    private boolean backAtLastTick;

    /** Start, or start over after Try again. */
    Action begin(long now, boolean canInstall) {
        since = now;
        stalled = false;
        backAtLastTick = false;
        if (!canInstall) {
            waitingForPermission = true;
            return Action.OPEN_SETTINGS;
        }
        waitingForPermission = false;
        return Action.HAND_OVER;
    }

    /**
     * Call about once a second while {@link #needsPolling()}.
     *
     * @param inFront is ATAK's window back in front of the operator? The
     * permission flips the moment the switch is tapped, while Android's Settings
     * screen is still on top, and Android 15 refuses an install launched from
     * an app with no visible window ("Background activity launch blocked",
     * measured 2026-12-02): the hand-over would be lost without a trace, the
     * very failure this class exists to end. So the file goes over only once
     * the operator is back.
     *
     * <p>And one tick after that: ATAK has focus while the screen is still
     * turning from the portrait Allow screen back to landscape. A hand-over
     * then made Android restart its installer and ask a second time, "update
     * this app?" (ops #3112, measured on ATAK 5.8, 2026-12-31).
     */
    Action tick(long now, boolean canInstall, boolean inFront) {
        boolean back = waitingForPermission && canInstall && inFront;
        if (back && backAtLastTick) {
            waitingForPermission = false;
            stalled = false;
            since = now;
            return Action.HAND_OVER;
        }
        backAtLastTick = back;
        if (!stalled && now - since >= STALL_MS) {
            stalled = true;
            return Action.STALLED;
        }
        return Action.NONE;
    }

    /**
     * Android's Allow screen would not open on this phone, so the caller fell
     * back to handing the file over at once (Android then asks in its own
     * way). Stop waiting for the permission, or turning it on later would
     * hand the same file over a second time.
     */
    void allowScreenUnavailable(long now) {
        waitingForPermission = false;
        since = now;
    }

    /**
     * The words on the status line when a row stalls. {@code label} is what the
     * operator sees on that row ("ATAK", or the plugin's name).
     */
    static String stalledNotice(String label) {
        return "Install did not finish. Tap Try again on the " + label + " row.";
    }

    /** The words on the status line while the Allow screen is open. */
    static String allowNotice() {
        return "Allow ATAK to install apps in the screen that opens, then"
                + " press Back. The install continues by itself.";
    }

    boolean isStalled() {
        return stalled;
    }

    /**
     * Still worth a one-second timer? Yes while the notice has not been shown
     * (it is due at 60 s) and while the permission is awaited, even after the
     * notice: an Allow at 90 s must still start the install.
     */
    boolean needsPolling() {
        return waitingForPermission || !stalled;
    }
}
