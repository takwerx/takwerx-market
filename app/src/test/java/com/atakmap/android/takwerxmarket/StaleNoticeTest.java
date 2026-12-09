package com.atakmap.android.takwerxmarket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The words an old pane keeps after ATAK unloads it (ops #1683). */
public class StaleNoticeTest {

    @Test
    public void selfUpdateSaysWhatHappenedAndWhatToDo() {
        assertEquals("TAKwerx Market updated. Press Back, then open the market again.",
                StaleNotice.text(true));
    }

    @Test
    public void anyOtherUnloadSaysOnlyThatThePaneIsOld() {
        assertEquals("This pane is out of date. Press Back, then open the market again.",
                StaleNotice.text(false));
    }

    /**
     * The words outlive the copy that wrote them, so they never claim a load
     * state: 1.11's "was unloaded" sat on top of a market ATAK had loaded again.
     */
    @Test
    public void neitherClaimsALoadState() {
        for (boolean b : new boolean[] { true, false }) {
            String t = StaleNotice.text(b).toLowerCase();
            assertFalse(t, t.contains("unloaded"));
            assertFalse(t, t.contains("loaded"));
            assertTrue(t, t.contains("press back"));
        }
    }
}
