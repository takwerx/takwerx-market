package com.atakmap.android.takwerxmarket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * takwerx-market#34 (ops #2462): on a developer's own ATAK, the market offered
 * its tak.gov build over the developer's own plugin build, and the "remove it
 * first" step deleted the working copy and its data. The market now leaves the
 * developer's own build alone.
 */
public class OwnBuildGuardTest {

    private static final String RUNNING = "com.atakmap.app@5.9.0.CIV";

    private static MarketEntry plugin(String pkg, String version) {
        return new MarketEntry("Android", "plugin", pkg, "Map Depot", version,
                1, "https://example.org/m.apk", "", "", "a".repeat(64), 21, RUNNING, 100);
    }

    private static MarketEntry installedPlugin(String catalogVersion, String installedVersion) {
        return installedPlugin("com.example.mapdepot", catalogVersion, installedVersion);
    }

    private static MarketEntry installedPlugin(String pkg, String catalogVersion,
            String installedVersion) {
        MarketEntry e = plugin(pkg, catalogVersion);
        e.installed = true;
        e.installedVersion = installedVersion;
        return e;
    }

    private static List<MarketEntry> list(MarketEntry... e) {
        List<MarketEntry> l = new ArrayList<>();
        Collections.addAll(l, e);
        return l;
    }

    // ---- the decision -------------------------------------------------

    /** The reporter: dev-signed ATAK, own dev-signed Map Depot 1.16. */
    @Test
    public void devCopyOnADevHostIsAnOwnBuild() {
        assertTrue(OwnBuildGuard.isOwnBuild(true, true, true, false, false));
    }

    /** tak.gov ATAK: a dev-signed plugin cannot load, so the old offer to remove it stays. */
    @Test
    public void devCopyOnATakGovHostIsNotAnOwnBuild() {
        assertFalse(OwnBuildGuard.isOwnBuild(true, true, true, false, true));
    }

    /** Play Store ATAK is not tak.gov-signed, yet loads and updates tak.gov plugins. */
    @Test
    public void takGovCopyOnAPlayStoreHostIsNotAnOwnBuild() {
        assertFalse(OwnBuildGuard.isOwnBuild(true, true, true, true, false));
    }

    @Test
    public void takGovCopyOnATakGovHostIsNotAnOwnBuild() {
        assertFalse(OwnBuildGuard.isOwnBuild(true, true, true, true, true));
    }

    /** Unreadable signers: claim nothing, the old behavior applies. */
    @Test
    public void unreadableSignersAreNotAnOwnBuild() {
        assertFalse(OwnBuildGuard.isOwnBuild(true, true, false, false, false));
    }

    @Test
    public void notInstalledIsNotAnOwnBuild() {
        assertFalse(OwnBuildGuard.isOwnBuild(false, true, true, false, false));
    }

    /** ATAK itself and plain apps keep their own paths (upgrade, uninstall offer). */
    @Test
    public void nonPluginIsNotAnOwnBuild() {
        assertFalse(OwnBuildGuard.isOwnBuild(true, false, true, false, false));
    }

    // ---- the row ------------------------------------------------------

    /** An update is on offer but the copy is the developer's: no Update button. */
    @Test
    public void ownBuildWithNewerCatalogBuildIsNotAnUpdate() {
        MarketEntry e = installedPlugin("1.17 (abc) - [5.9.0]", "1.16 (dev) - [5.9.0]");
        assertEquals(MarketEntry.Status.UPDATE_AVAILABLE, e.status(RUNNING));
        e.ownBuild = true;
        assertEquals(MarketEntry.Status.OWN_BUILD, e.status(RUNNING));
    }

    /** Nothing newer on offer: the row reads as installed, as it always did. */
    @Test
    public void ownBuildWithNothingNewerStaysInstalled() {
        MarketEntry e = installedPlugin("1.16 (abc) - [5.9.0]", "1.16 (dev) - [5.9.0]");
        e.ownBuild = true;
        assertEquals(MarketEntry.Status.INSTALLED, e.status(RUNNING));
    }

    /** A normal tak.gov-signed copy still updates. */
    @Test
    public void takGovCopyStillUpdates() {
        MarketEntry e = installedPlugin("1.17 (abc) - [5.9.0]", "1.16 (abc) - [5.9.0]");
        assertFalse(e.ownBuild);
        assertEquals(MarketEntry.Status.UPDATE_AVAILABLE, e.status(RUNNING));
    }

    /** "Update all" counts UPDATE_AVAILABLE rows: an own build must not be one. */
    @Test
    public void ownBuildIsNotCountedAsAnUpdate() {
        MarketEntry own = installedPlugin("1.17 (abc) - [5.9.0]", "1.16 (dev) - [5.9.0]");
        own.ownBuild = true;
        MarketEntry normal = installedPlugin("com.example.other", "2.0 (abc) - [5.9.0]",
                "1.0 (abc) - [5.9.0]");
        assertEquals(1, MarketCatalog.countUpdates(list(own, normal), RUNNING));
    }

    // ---- the words ----------------------------------------------------

    @Test
    public void refusalSaysNothingWasChanged() {
        String s = OwnBuildGuard.refusal("Map Depot", "1.16 (dev) - [5.9.0]");
        assertTrue(s, s.contains("Map Depot"));
        assertTrue(s, s.contains("1.16"));
        assertTrue(s, s.contains("Nothing was changed"));
    }

    @Test
    public void rowNoteNamesTheVersion() {
        String s = OwnBuildGuard.rowNote("1.16 (dev) - [5.9.0]");
        assertTrue(s, s.contains("1.16"));
        assertTrue(s, s.contains("Your own build"));
    }
}
