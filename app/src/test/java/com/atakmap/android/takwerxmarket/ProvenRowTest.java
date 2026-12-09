package com.atakmap.android.takwerxmarket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * A plugin built for ATAK 5.8 that was checked on ATAK 5.9 is offered on 5.9
 * (ops #1959). The row stays truthful: its own plugin-api still says 5.8.
 */
public class ProvenRowTest {

    private static final String RUNNING_59 = "com.atakmap.app@5.9.0.CIV";
    private static final String BUILT_58 = "com.atakmap.app@5.8.0.CIV";
    private static final String SHA_A =
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    private static final String SHA_B =
            "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
    private static final String PKG = "com.example.kestrel";
    private static final String VER = "0.3 (abc123) - [5.8.0]";

    private static MarketEntry plugin(String pkg, String version, String sha, String api) {
        return new MarketEntry("Android", "plugin", pkg, "Kestrel Weather", version, 1,
                "https://example.org/k.apk", "", "", sha, 21, api, 100);
    }

    private static List<MarketEntry> list(MarketEntry... e) {
        List<MarketEntry> l = new ArrayList<>();
        Collections.addAll(l, e);
        return l;
    }

    private static Set<String> proofFor(String pkg, String version, String sha) {
        return MarketCatalog.parseProven(pkg + "," + version + "," + sha + "\n");
    }

    @Test
    public void rowWithoutProofIsStillDimmedOnTheNewAtak() {
        MarketEntry e = plugin(PKG, VER, SHA_A, BUILT_58);
        assertEquals(MarketEntry.Status.INCOMPATIBLE, e.status(RUNNING_59));
        assertFalse(e.isProvenOffer(RUNNING_59));
    }

    @Test
    public void provenRowIsOfferedAsAnInstall() {
        MarketEntry e = plugin(PKG, VER, SHA_A, BUILT_58);
        MarketCatalog.applyProven(list(e), proofFor(PKG, VER, SHA_A));
        assertTrue(e.proven);
        assertTrue(e.isProvenOffer(RUNNING_59));
        assertEquals(MarketEntry.Status.NOT_INSTALLED, e.status(RUNNING_59));
    }

    @Test
    public void proofIsTiedToTheExactFile() {
        MarketEntry other = plugin(PKG, VER, SHA_B, BUILT_58);
        MarketCatalog.applyProven(list(other), proofFor(PKG, VER, SHA_A));
        assertFalse("a different file under the same name is not proven", other.proven);
        assertEquals(MarketEntry.Status.INCOMPATIBLE, other.status(RUNNING_59));

        MarketEntry newer = plugin(PKG, "0.4 (def456) - [5.8.0]", SHA_A, BUILT_58);
        MarketCatalog.applyProven(list(newer), proofFor(PKG, VER, SHA_A));
        assertFalse("a newer version is not proven by an older proof", newer.proven);
    }

    @Test
    public void installedProvenBuildReadsInstalledNotUpdate() {
        MarketEntry e = plugin(PKG, VER, SHA_A, BUILT_58);
        MarketCatalog.applyProven(list(e), proofFor(PKG, VER, SHA_A));
        e.installed = true;
        e.installedVersion = VER;
        e.installedPluginApi = BUILT_58;       // the phone has the 5.8 build
        assertFalse(e.installedForOtherAtak(RUNNING_59));
        assertEquals("the button must clear after the install",
                MarketEntry.Status.INSTALLED, e.status(RUNNING_59));
    }

    @Test
    public void newerProvenBuildIsAnUpdateOfTheInstalledOne() {
        MarketEntry e = plugin(PKG, "0.4 (def456) - [5.8.0]", SHA_A, BUILT_58);
        MarketCatalog.applyProven(list(e), proofFor(PKG, "0.4 (def456) - [5.8.0]", SHA_A));
        e.installed = true;
        e.installedVersion = VER;
        e.installedPluginApi = BUILT_58;
        assertEquals(MarketEntry.Status.UPDATE_AVAILABLE, e.status(RUNNING_59));
    }

    @Test
    public void ordinaryRowKeepsItsOldRules() {
        // Built for the running ATAK: unchanged behaviour, proven or not.
        MarketEntry e = plugin(PKG, "0.5 () - [5.9.0]", SHA_A, RUNNING_59);
        e.installed = true;
        e.installedVersion = "0.5 () - [5.9.0]";
        e.installedPluginApi = BUILT_58;       // old 5.8 build still on the phone
        assertTrue(e.installedForOtherAtak(RUNNING_59));
        assertEquals(MarketEntry.Status.UPDATE_AVAILABLE, e.status(RUNNING_59));
        assertFalse(e.isProvenOffer(RUNNING_59));
    }

    @Test
    public void realBuildForTheRunningAtakWinsOverAProof() {
        MarketEntry real = plugin(PKG, "0.5 () - [5.9.0]", SHA_B, RUNNING_59);
        MarketCatalog.applyProven(list(real), proofFor(PKG, "0.5 () - [5.9.0]", SHA_B));
        assertTrue(real.proven);
        assertFalse("a build made for this ATAK is never a proof row", real.isProvenOffer(RUNNING_59));
        assertTrue(real.isCompatibleWith(RUNNING_59));
    }

    @Test
    public void proofNeverMakesTheRowStrictlyCompatible() {
        // The ATAK update path asks isCompatibleWith for a Market build made for
        // the NEW ATAK. A proof must not satisfy it.
        MarketEntry market = plugin("com.atakmap.android.takwerxmarket.plugin", VER, SHA_A, BUILT_58);
        MarketCatalog.applyProven(list(market),
                proofFor("com.atakmap.android.takwerxmarket.plugin", VER, SHA_A));
        assertFalse(market.isCompatibleWith(RUNNING_59));
    }

    @Test
    public void otherFlavorIsNotProven() {
        MarketEntry e = plugin(PKG, VER, SHA_A, BUILT_58);
        MarketCatalog.applyProven(list(e), proofFor(PKG, VER, SHA_A));
        assertFalse(e.isProvenOffer("com.atakmap.app@5.9.0.MIL"));
        assertEquals(MarketEntry.Status.INCOMPATIBLE, e.status("com.atakmap.app@5.9.0.MIL"));
        assertFalse(e.isProvenOffer(null));
    }

    @Test
    public void atakItselfIsNeverProven() {
        MarketEntry atak = new MarketEntry("Android", "app", "com.atakmap.app.civ", "ATAK-CIV",
                "5.8.0.10 (x)", 1, "atak/a.apk", "", "", SHA_A, 21, "", 100);
        MarketCatalog.applyProven(list(atak), proofFor("com.atakmap.app.civ", "5.8.0.10 (x)", SHA_A));
        assertFalse(atak.proven);
    }

    @Test
    public void parseProvenSkipsBadLinesAndKeepsGoodOnes() {
        String text = "# proof list\n"
                + "\n"
                + PKG + "," + VER + "," + SHA_A + "\n"
                + "no.hash,1.0,short\n"
                + "too,many,columns," + SHA_A + "\n"
                + "," + VER + "," + SHA_A + "\n"
                + "upper.case,2.0," + SHA_A.toUpperCase(java.util.Locale.US) + "\n";
        Set<String> got = MarketCatalog.parseProven(text);
        assertEquals(2, got.size());
        assertTrue(got.contains(MarketCatalog.proofKey(PKG, VER, SHA_A)));
        assertTrue(got.contains(MarketCatalog.proofKey("upper.case", "2.0", SHA_A)));
    }

    @Test
    public void emptyOrMissingListMarksNothing() {
        MarketEntry e = plugin(PKG, VER, SHA_A, BUILT_58);
        MarketCatalog.applyProven(list(e), MarketCatalog.parseProven(null));
        assertFalse(e.proven);
        MarketCatalog.applyProven(list(e), MarketCatalog.parseProven(""));
        assertFalse(e.proven);
        assertEquals(MarketEntry.Status.INCOMPATIBLE, e.status(RUNNING_59));
    }

    @Test
    public void runningFiveEightNeverSeesAProvenOffer() {
        // On 5.8 the row is built for 5.8: ordinary, compatible, no proof involved.
        MarketEntry e = plugin(PKG, VER, SHA_A, BUILT_58);
        assertTrue(e.isCompatibleWith(BUILT_58));
        assertFalse(e.isProvenOffer(BUILT_58));
        assertEquals(MarketEntry.Status.NOT_INSTALLED, e.status(BUILT_58));
    }
}
