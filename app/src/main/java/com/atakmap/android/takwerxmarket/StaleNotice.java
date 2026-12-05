package com.atakmap.android.takwerxmarket;

/**
 * The one line an old market pane is left showing when ATAK unloads the copy
 * that drew it (ops #1683).
 *
 * Nothing can change these words afterwards: the copy that wrote them is
 * gone. So they must stay true whatever happens next -- ATAK loads the new
 * market, the operator taps Cancel, or the plugin is gone for good. 1.11 said
 * "TAKwerx Market was unloaded" and the S21+ (2026-12-04) showed it on top of
 * a market ATAK had just loaded again. No state word goes here, only what
 * happened before this copy left and what the operator does next.
 *
 * Pure text, no Android types, so the words are unit tested.
 */
final class StaleNotice {

    static final String AFTER_SELF_UPDATE =
            "TAKwerx Market updated. Press Back, then open the market again.";
    static final String OUT_OF_DATE =
            "This pane is out of date. Press Back, then open the market again.";

    private StaleNotice() {
    }

    /**
     * @param replacedItself the market was installing its own new build when
     * ATAK unloaded it
     */
    static String text(boolean replacedItself) {
        return replacedItself ? AFTER_SELF_UPDATE : OUT_OF_DATE;
    }
}
