package com.atakmap.android.takwerxmarket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.atakmap.android.takwerxmarket.DowngradeGate.Kind;

import org.junit.Test;

/**
 * Would Android refuse the file as a downgrade? (ops #1683). Numbers are the
 * real ones measured on 2026-12-04.
 */
public class DowngradeGateTest {

    /** The S21+ case: catalog market 1.8 for 5.8.0 over market 1.9 for 5.6.0. */
    @Test
    public void olderMarketBuildIsRefusedInPlainWords() {
        String why = DowngradeGate.refusal(Kind.MARKET, "TAKwerx Market",
                "1.8 () - [5.8.0]", 108005080L, "1.9 () - [5.6.0]", 109005060L);
        assertNotNull(why);
        assertTrue(why, why.contains("1.8 for ATAK 5.8.0"));
        assertTrue(why, why.contains("1.9 for ATAK 5.6.0"));
        assertTrue(why, why.contains("Nothing was installed"));
    }

    /** After the release: market 1.10 for 5.8.0 over 1.10 for 5.6.0 goes through. */
    @Test
    public void sameReleaseForNewerAtakPasses() {
        assertNull(DowngradeGate.refusal(Kind.MARKET, "TAKwerx Market",
                "1.10 () - [5.8.0]", 110005080L, "1.10 () - [5.6.0]", 110005060L));
    }

    /** Play Store civSmall 5.7.0.18 is built later than tak.gov 5.8.0.10. */
    @Test
    public void laterBuiltAtakRefusesOlderBuildWithHigherVersion() {
        String why = DowngradeGate.refusal(Kind.ATAK, "ATAK-CIV",
                "5.8.0.10 (daaa2b7)", 1793994885L,
                "5.7.0.18 (c30d2a7f)[playstore]", 1795142511L);
        assertNotNull(why);
        assertTrue(why, why.contains("Play Store"));
        assertTrue(why, why.contains("5.8.0.10 (daaa2b7)"));
    }

    /** Play Store 5.6.0.12 (Jan 2026) to tak.gov 5.8.0.10 (Nov 2026): allowed. */
    @Test
    public void playStore56To58010Passes() {
        assertNull(DowngradeGate.refusal(Kind.ATAK, "ATAK-CIV",
                "5.8.0.10 (daaa2b7)", 1793994885L,
                "5.6.0.12 (9c9a5897)[playstore]", 1769863102L));
    }

    @Test
    public void notInstalledAlwaysPasses() {
        assertNull(DowngradeGate.refusal(Kind.PLUGIN, "FOBS", "0.5 () - [5.8.0]", 5L, null, -1L));
    }

    /** Android replaces a package with the same versionCode: allowed. */
    @Test
    public void sameCodePasses() {
        assertNull(DowngradeGate.refusal(Kind.PLUGIN, "FOBS",
                "0.5 () - [5.8.0]", 5005080L, "0.5 () - [5.8.0]", 5005080L));
    }

    @Test
    public void olderPluginNamesItself() {
        String why = DowngradeGate.refusal(Kind.PLUGIN, "Cam Depot",
                "1.3 () - [5.7.0]", 103005070L, "1.4 () - [5.7.0]", 104005070L);
        assertEquals("Cam Depot 1.3 for ATAK 5.7.0 is older than the 1.4 for ATAK 5.7.0"
                + " on this device, so Android would refuse it. Nothing was installed.", why);
    }

    @Test
    public void cleanLeavesOtherNamesAlone() {
        assertEquals("5.8.0.10 (daaa2b7)", DowngradeGate.clean("5.8.0.10 (daaa2b7)"));
        assertEquals("unknown version", DowngradeGate.clean(null));
        assertEquals("1.9 for ATAK 5.6.0", DowngradeGate.clean("1.9 () - [5.6.0]"));
    }
}
