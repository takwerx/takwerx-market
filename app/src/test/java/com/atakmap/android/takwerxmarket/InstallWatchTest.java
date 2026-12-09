package com.atakmap.android.takwerxmarket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.atakmap.android.takwerxmarket.InstallWatch.Action;

import org.junit.Test;

/**
 * The decisions behind an ATAK update's first install step (ops #1683).
 *
 * The bug: on a phone that had never allowed installs from ATAK, the Market
 * handed the file to Android straight away. Android showed "isn't allowed to
 * install unknown apps", the operator tapped Allow and Back, and Android then
 * abandoned the install session without a prompt and without telling anyone.
 * The row stayed on "Installing..." until ATAK restarted.
 *
 * The fix, as decisions: do not hand the file over while the permission is off;
 * hand it over the moment it turns on; and say so on the row when nothing has
 * happened for 60 s, without throwing the verified file away.
 */
public class InstallWatchTest {

    private static final long SEC = 1000L;

    @Test
    public void permissionOn_handsOverAtOnce() {
        InstallWatch w = new InstallWatch();
        assertEquals(Action.HAND_OVER, w.begin(0, true));
    }

    @Test
    public void permissionOff_opensTheAllowScreenAndDoesNotHandOver() {
        InstallWatch w = new InstallWatch();
        assertEquals(Action.OPEN_SETTINGS, w.begin(0, false));
        // Still off a few seconds later: nothing to do, above all no hand-over.
        assertEquals(Action.NONE, w.tick(5 * SEC, false, true));
        assertEquals(Action.NONE, w.tick(30 * SEC, false, true));
    }

    /** The reported case: Allow, then Back. The file goes over once, right then. */
    @Test
    public void permissionOff_thenAllowed_handsOverOnceAndRestartsTheClock() {
        InstallWatch w = new InstallWatch();
        assertEquals(Action.OPEN_SETTINGS, w.begin(0, false));
        assertEquals(Action.NONE, w.tick(8 * SEC, false, true));
        assertEquals(Action.HAND_OVER, w.tick(10 * SEC, true, true));
        // Not a second time.
        assertEquals(Action.NONE, w.tick(11 * SEC, true, true));
        // The 60 s count starts at the hand-over (10 s), not at the tap (0 s).
        assertEquals(Action.NONE, w.tick(69 * SEC, true, true));
        assertEquals(Action.STALLED, w.tick(70 * SEC, true, true));
    }

    /**
     * Measured on Android 15: the permission turns on while Settings is still
     * on screen, and a hand-over then is blocked ("Background activity launch
     * blocked"). The file must wait for ATAK to be back in front.
     */
    @Test
    public void permissionOn_butSettingsStillInFront_waitsForTheOperatorToComeBack() {
        InstallWatch w = new InstallWatch();
        assertEquals(Action.OPEN_SETTINGS, w.begin(0, false));
        assertEquals(Action.NONE, w.tick(5 * SEC, true, false));
        assertEquals(Action.NONE, w.tick(6 * SEC, true, false));
        assertEquals(Action.HAND_OVER, w.tick(7 * SEC, true, true));
        assertEquals(Action.NONE, w.tick(8 * SEC, true, true));
    }

    @Test
    public void nothingBeforeSixtySeconds_thenOneNoticeOnly() {
        InstallWatch w = new InstallWatch();
        w.begin(0, true);
        assertEquals(Action.NONE, w.tick(59_999, true, true));
        assertEquals(Action.STALLED, w.tick(60 * SEC, true, true));
        assertTrue(w.isStalled());
        assertEquals(Action.NONE, w.tick(61 * SEC, true, true));
    }

    /**
     * The S21 case (2026-09-03): the install really took over two minutes. The
     * notice appears once and changes only the row's words. The watch asks for
     * nothing else (no hand-over, no discard), so a package-added that arrives
     * at 125 s still finds everything in place.
     */
    @Test
    public void aTwoMinuteInstall_isNeverCutOff() {
        InstallWatch w = new InstallWatch();
        assertEquals(Action.HAND_OVER, w.begin(0, true));
        int stalled = 0;
        for (long t = SEC; t <= 125 * SEC; t += SEC) {
            Action a = w.tick(t, true, true);
            assertTrue("only the notice is allowed, got " + a + " at " + t,
                    a == Action.NONE || a == Action.STALLED);
            if (a == Action.STALLED)
                stalled++;
        }
        assertEquals(1, stalled);
        // The watch no longer needs the one-second timer: the row has said it.
        assertFalse(w.needsPolling());
    }

    /** Deny or Back on the Allow screen: after 60 s the row says so, and keeps listening. */
    @Test
    public void permissionNeverGranted_noticeAt60s_andKeepsWatchingThePermission() {
        InstallWatch w = new InstallWatch();
        assertEquals(Action.OPEN_SETTINGS, w.begin(0, false));
        assertEquals(Action.STALLED, w.tick(60 * SEC, false, true));
        assertTrue(w.isStalled());
        // The notice is not the end: Allow at 90 s still starts the install.
        assertTrue(w.needsPolling());
        assertEquals(Action.NONE, w.tick(75 * SEC, false, true));
        assertEquals(Action.HAND_OVER, w.tick(90 * SEC, true, true));
        assertFalse(w.isStalled());
    }

    /** Tap Try again after the notice: same start as the first time. */
    @Test
    public void tryAgain_startsOver() {
        InstallWatch w = new InstallWatch();
        w.begin(0, true);
        assertEquals(Action.STALLED, w.tick(60 * SEC, true, true));
        assertEquals(Action.HAND_OVER, w.begin(100 * SEC, true));
        assertFalse(w.isStalled());
        assertEquals(Action.NONE, w.tick(159 * SEC, true, true));
        assertEquals(Action.STALLED, w.tick(160 * SEC, true, true));
    }

    @Test
    public void tryAgain_withPermissionStillOff_opensTheAllowScreenAgain() {
        InstallWatch w = new InstallWatch();
        w.begin(0, false);
        assertEquals(Action.STALLED, w.tick(60 * SEC, false, true));
        assertEquals(Action.OPEN_SETTINGS, w.begin(70 * SEC, false));
    }

    /** If the Allow screen cannot open, the old hand-over takes over and nothing waits for a permission. */
    @Test
    public void allowScreenUnavailable_stopsWaitingForThePermission() {
        InstallWatch w = new InstallWatch();
        assertEquals(Action.OPEN_SETTINGS, w.begin(0, false));
        w.allowScreenUnavailable(1 * SEC);
        // Permission turning on later must not trigger a second hand-over.
        assertEquals(Action.NONE, w.tick(20 * SEC, true, true));
        assertEquals(Action.STALLED, w.tick(61 * SEC, true, true));
    }
}
