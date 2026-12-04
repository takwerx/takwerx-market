package com.atakmap.android.takwerxmarket;

/**
 * Would Android refuse this file as a downgrade? Decided before the file is
 * handed over, because Android will not say so afterwards (ops #1683).
 *
 * Android replaces an installed app only with a file whose versionCode is the
 * same or higher. The market hands files over with ACTION_VIEW, which reports
 * nothing back, so a refused file left the row on "Installing..." for good.
 * Measured 2026-12-04 on an S21+ (Android 15) with the Play Store ATAK 5.6.0.12:
 * the ATAK update's first step put the catalog's market 1.8 for 5.8.0 (code
 * 108005080) over the market 1.9 for 5.6.0 (code 109005060), and the log said
 * INSTALL_FAILED_VERSION_DOWNGRADE while the pane said Installing.
 *
 * ATAK itself is the other case. ATAK's versionCode is the time of the build,
 * not the release: the Play Store ("civSmall") 5.7.0.18 carries 1795142511 and
 * the tak.gov 5.8.0.10 carries 1793994885, so 5.8.0.10 is a downgrade on that
 * phone even though its version number is higher.
 *
 * Pure decision, no Android types, so the cases are unit tested.
 */
final class DowngradeGate {

    /** What is being installed, for the words of the refusal. */
    enum Kind {
        /** ATAK itself. */
        ATAK,
        /** This market's own build (the first step of an ATAK update). */
        MARKET,
        /** Any other plugin. */
        PLUGIN
    }

    private DowngradeGate() {
    }

    /**
     * Null when Android will take the file; otherwise the sentence for the
     * status line. {@code installedCode} below zero means not installed, and
     * anything goes onto a clean slot.
     */
    static String refusal(Kind kind, String label, String fileVersion, long fileCode,
            String installedVersion, long installedCode) {
        if (installedCode < 0 || fileCode >= installedCode)
            return null;
        String file = clean(fileVersion);
        String here = clean(installedVersion);
        switch (kind) {
            case ATAK:
                return "This device's ATAK (" + here + ") is a later build than ATAK "
                        + file + ", so Android will not install " + file + " over it."
                        + " This happens with the Play Store ATAK. Update ATAK from"
                        + " where it came from.";
            case MARKET:
                return "The market for the new ATAK (" + file + ") is older than the"
                        + " market on this device (" + here + "), so Android would"
                        + " refuse it. Nothing was installed. Try again after the"
                        + " market's catalog is updated.";
            default:
                return label + " " + file + " is older than the " + here
                        + " on this device, so Android would refuse it. Nothing was"
                        + " installed.";
        }
    }

    /** "1.8 () - [5.8.0]" reads as "1.8 for ATAK 5.8.0"; anything else unchanged. */
    static String clean(String versionName) {
        if (versionName == null || versionName.trim().isEmpty())
            return "unknown version";
        String v = versionName.trim();
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^([0-9][0-9.]*)\\s*\\([^)]*\\)\\s*-\\s*\\[([0-9.]+)\\]$").matcher(v);
        if (m.matches())
            return m.group(1) + " for ATAK " + m.group(2);
        return v;
    }
}
