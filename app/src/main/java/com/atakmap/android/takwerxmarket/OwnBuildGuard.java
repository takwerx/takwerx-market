package com.atakmap.android.takwerxmarket;

/**
 * Is the installed copy of a plugin the developer's own build, one the market
 * must not replace (ops #2462, takwerx-market#34)?
 *
 * A developer runs a dev-signed ATAK and installs their own plugin builds,
 * signed with their own key. The catalog holds only tak.gov-signed builds.
 * Android will not update across two keys, so the market's "Uninstall, then
 * install" offer removes the working copy and its data (Map Depot 1.16 lost when
 * 1.17 was offered, on ATAK 5.9.0.4). That cannot be undone from the market.
 *
 * The decision keys off the installed copy and the host, not the host alone: a
 * Play Store ATAK is not signed by tak.gov either, and its users load tak.gov
 * plugins every day, so a host-only rule would switch their updates off.
 *
 * Pure decision, no Android types, so the cases are unit tested.
 */
final class OwnBuildGuard {

    private OwnBuildGuard() {
    }

    /**
     * True when the installed plugin is signed by something other than
     * tak.gov AND the running ATAK is not a tak.gov build either.
     *
     * On a tak.gov ATAK a plugin with another key cannot load, so removing it
     * and installing the market's build is the right offer and stays. When the
     * installer's signers could not be read ({@code installedSignersKnown}
     * false) nothing is claimed: the old behavior applies.
     */
    static boolean isOwnBuild(boolean installed, boolean isPlugin, boolean installedSignersKnown,
            boolean installedTakSigned, boolean hostIsTakSigned) {
        return installed && isPlugin && installedSignersKnown
                && !installedTakSigned && !hostIsTakSigned;
    }

    /** The sentence for the status line and the toast. */
    static String refusal(String label, String installedVersion) {
        String v = DowngradeGate.clean(installedVersion);
        return "Your own build of " + label + " (" + v + ") is installed, signed with a key"
                + " other than tak.gov's. Android cannot update it from the market, and"
                + " removing it would lose the working copy. Nothing was changed.";
    }

    /** The short line under the row's name. */
    static String rowNote(String installedVersion) {
        return "Your own build " + PluginVersion.number(installedVersion)
                + "  ·  not replaced by the market";
    }
}
