package com.atakmap.android.takwerxmarket;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import com.atakmap.coremap.log.Log;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Fetches and parses the market catalog.
 *
 * The catalog is ATAK's own product.inf format so that one hosted tree serves
 * both this plugin and anyone who pastes the market URL into ATAK's built-in
 * Update Server setting.
 */
public final class MarketCatalog {

    private static final String TAG = "TakwerxMarket.Catalog";

    /** Minimum column count ATAK itself accepts for a full entry. */
    private static final int MIN_COLUMNS = 12;

    private MarketCatalog() {
    }

    /**
     * Ask for the catalog built for this exact ATAK first, then the catalog that
     * carries everything. The per-version path is how one URL serves a fleet on
     * mixed ATAK releases; ATAK's own remote provider looks in the same place.
     */
    public static List<MarketEntry> fetch(String baseUrl, String pluginApi) throws IOException {
        String base = stripTrailingSlash(baseUrl);
        IOException first = null;

        String versionDir = versionDirectory(pluginApi);
        if (versionDir != null) {
            try {
                List<MarketEntry> entries =
                        parse(MarketHttp.getText(base + "/" + versionDir + "/product.inf"));
                markProven(base, versionDir, entries);
                return entries;
            } catch (IOException e) {
                first = e;
                Log.d(TAG, "no per-version catalog at " + versionDir + ", falling back");
            }
        }

        try {
            return parse(MarketHttp.getText(base + "/product.inf"));
        } catch (IOException e) {
            throw first != null ? first : e;
        }
    }

    /**
     * The catalog for exactly this plugin-api, with no fallback to the combined
     * one. Used when the caller must know what is published for a SPECIFIC
     * ATAK -- the one about to be installed -- and a wrong answer would leave
     * the device without a market.
     */
    public static List<MarketEntry> fetchExact(String baseUrl, String pluginApi) throws IOException {
        String versionDir = versionDirectory(pluginApi);
        if (versionDir == null)
            throw new IOException("no catalog directory for " + pluginApi);
        return parse(MarketHttp.getText(stripTrailingSlash(baseUrl) + "/" + versionDir + "/product.inf"));
    }

    /**
     * Read the proof list that sits beside this ATAK's catalog and mark the rows
     * it names. The list is optional and fails safe: a missing, unreadable or
     * empty file marks nothing, and the pane looks as it did before the list
     * existed. Only the per-version catalog is ever marked, never the combined
     * fallback, and {@link #fetchExact} never is: the ATAK update path needs a
     * build made for the new ATAK, and a proof must not stand in for one.
     */
    private static void markProven(String base, String versionDir, List<MarketEntry> entries) {
        try {
            applyProven(entries, parseProven(MarketHttp.getText(base + "/" + versionDir + "/proven.inf")));
        } catch (IOException e) {
            Log.d(TAG, "no proof list at " + versionDir + ": " + e.getMessage());
        }
    }

    /**
     * One line per proven build: {@code package,version,sha256}. A line that
     * does not have those three parts, or whose hash is not 64 hex characters,
     * is skipped; so is a comment. The version is kept as written, spaces and
     * all ("1.3.1 (a1b2c3) - [5.8.0]"), because it must equal the catalog row's.
     */
    static java.util.Set<String> parseProven(String text) {
        java.util.Set<String> out = new java.util.HashSet<>();
        if (text == null)
            return out;
        for (String raw : text.split("\n")) {
            String line = raw.trim();
            if (line.length() == 0 || line.startsWith("#"))
                continue;
            String[] c = line.split(",", -1);
            if (c.length != 3)
                continue;
            String pkg = unescape(c[0]);
            String version = unescape(c[1]);
            String sha = unescape(c[2]).toLowerCase(java.util.Locale.US);
            if (pkg.length() == 0 || version.length() == 0 || !sha.matches("[0-9a-f]{64}"))
                continue;
            out.add(proofKey(pkg, version, sha));
        }
        return out;
    }

    static String proofKey(String pkg, String version, String sha256) {
        return pkg + "|" + version + "|" + sha256;
    }

    /** Mark each plugin row the proof list names, by package, version and file hash. */
    static void applyProven(List<MarketEntry> entries, java.util.Set<String> proven) {
        for (MarketEntry e : entries) {
            e.proven = e.isPlugin() && e.hash != null && e.hash.length() > 0
                    && proven.contains(proofKey(e.packageName, e.version, e.hash));
        }
    }

    /** "com.atakmap.app@5.8.0.CIV" -> "5.8.0.CIV" */
    static String versionDirectory(String pluginApi) {
        if (pluginApi == null)
            return null;
        int at = pluginApi.indexOf('@');
        if (at < 0 || at == pluginApi.length() - 1)
            return null;
        String dir = pluginApi.substring(at + 1);
        // Belt and braces: this becomes part of a URL path, so allow nothing that
        // could climb out of it.
        return dir.matches("[A-Za-z0-9._]+") && !dir.contains("..") ? dir : null;
    }

    public static List<MarketEntry> parse(String text) {
        List<MarketEntry> out = new ArrayList<>();
        if (text == null)
            return out;

        for (String raw : text.split("\n")) {
            String line = raw.trim();
            if (line.length() == 0 || line.startsWith("#"))
                continue;

            MarketEntry e = parseLine(line);
            if (e != null)
                out.add(e);
            else
                Log.w(TAG, "unable to parse a catalog line");
        }
        return collapseAtak(out);
    }

    /**
     * The catalog may list several ATAK releases (5.8.0.4 and 5.7.0.14, say),
     * so that a phone can choose a target -- 5.7 being the safe one while 5.8
     * has its vector-tile problem. The pane still shows ONE ATAK row: the
     * newest, with the others folded under it as alternatives. Two rows for
     * one package would also count as two updates on the badge.
     */
    static List<MarketEntry> collapseAtak(List<MarketEntry> in) {
        List<MarketEntry> ataks = new ArrayList<>();
        for (MarketEntry e : in)
            if (e.isAtak())
                ataks.add(e);
        if (ataks.size() < 2)
            return in;
        Collections.sort(ataks, new Comparator<MarketEntry>() {
            @Override
            public int compare(MarketEntry a, MarketEntry b) {
                return PluginVersion.compare(b.version, a.version);   // newest first
            }
        });
        // Fold only rows of the SAME package under the newest of that package.
        // A row for some other "com.atakmap.app.*" package must not become the
        // front for the real one: it would carry no installed version, and the
        // rollback check downstream compares against that.
        MarketEntry newest = ataks.get(0);
        List<MarketEntry> out = new ArrayList<>();
        for (MarketEntry e : in) {
            if (!e.isAtak() || e == newest) {
                out.add(e);
            } else if (e.packageName.equals(newest.packageName)) {
                newest.alternatives.add(e);
            } else {
                out.add(e);                     // different package: its own row
            }
        }
        return out;
    }

    static MarketEntry parseLine(String line) {
        String[] c = line.split(",", -1);
        if (c.length < MIN_COLUMNS)
            return null;

        try {
            String platform = unescape(c[0]);
            if (!"Android".equalsIgnoreCase(platform))
                return null;

            return new MarketEntry(
                    platform,
                    unescape(c[1]),
                    unescape(c[2]),
                    unescape(c[3]),
                    unescape(c[4]),
                    parseInt(c[5], -1),
                    unescape(c[6]),
                    unescape(c[7]),
                    unescape(c[8]),
                    unescape(c[9]).toLowerCase(java.util.Locale.US),
                    parseInt(c[10], 21),
                    unescape(c[11]),
                    c.length > 12 ? parseLong(c[12], -1) : -1);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * The format is comma separated with no quoting, so a comma inside a field is
     * carried as a backslash-u-002c escape and a line break as a backslash-n.
     * ATAK's own writer does the same, so a catalog we generate stays readable by
     * ATAK's native update-server path.
     */
    static String unescape(String s) {
        if (s == null)
            return "";
        return s.trim()
                .replace("\\u002c", ",")
                .replace("\\n", "\n");
    }

    private static int parseInt(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static long parseLong(String s, long fallback) {
        try {
            return Long.parseLong(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static String stripTrailingSlash(String s) {
        while (s != null && s.endsWith("/"))
            s = s.substring(0, s.length() - 1);
        return s;
    }

    /** Fill in what is installed on this device, then order the list for display. */
    public static void resolveInstalled(Context context, List<MarketEntry> entries) {
        PackageManager pm = context.getPackageManager();
        for (MarketEntry e : entries) {
            e.installed = false;
            e.installedRevision = -1;
            e.installedVersion = null;
            e.installedPluginApi = null;
            try {
                PackageInfo pi = pm.getPackageInfo(e.packageName, 0);
                e.installed = true;
                e.installedRevision = pi.versionCode;
                e.installedVersion = pi.versionName;
                // Which ATAK the installed build was made for. Same manifest
                // meta-data ATAK itself reads to decide whether a plugin loads.
                try {
                    android.content.pm.ApplicationInfo ai = pm.getApplicationInfo(
                            e.packageName, PackageManager.GET_META_DATA);
                    if (ai.metaData != null)
                        e.installedPluginApi = ai.metaData.getString("plugin-api");
                } catch (Exception meta) {
                    // Unknown target is treated as matching; the version
                    // comparison still applies.
                }
            } catch (PackageManager.NameNotFoundException nf) {
                // not installed; the default already says so
            }
        }
    }

    /**
     * Mark the plugins whose installed copy is the developer's own build (ops
     * #2462). Takes the HOST context: the host's signing key is what is being
     * asked about, and the plugin's own context would answer for the market.
     * Call after {@link #resolveInstalled}.
     */
    public static void resolveOwnBuilds(Context hostContext, List<MarketEntry> entries) {
        boolean hostTak = Signers.hostIsTakSigned(hostContext);
        for (MarketEntry e : entries) {
            e.ownBuild = false;
            if (!e.installed || !e.isPlugin())
                continue;
            java.util.Set<String> signers = Signers.ofInstalled(hostContext, e.packageName);
            e.ownBuild = OwnBuildGuard.isOwnBuild(true, true, !signers.isEmpty(),
                    Signers.isTakSigned(signers), hostTak);
        }
    }

    /** Updates first, then things you could install, then what is already current. */
    public static void sortForDisplay(List<MarketEntry> entries, final String pluginApi) {
        Collections.sort(entries, new Comparator<MarketEntry>() {
            @Override
            public int compare(MarketEntry a, MarketEntry b) {
                int rank = rank(a) - rank(b);
                if (rank != 0)
                    return rank;
                // ATAK itself above the plugins in the same group, so an ATAK
                // update is the first thing seen rather than found by scrolling.
                if (a.isAtak() != b.isAtak())
                    return a.isAtak() ? -1 : 1;
                return a.label.compareToIgnoreCase(b.label);
            }

            private int rank(MarketEntry e) {
                switch (e.status(pluginApi)) {
                    case UPDATE_AVAILABLE:
                        return 0;
                    case NOT_INSTALLED:
                        return 1;
                    case INSTALLED:
                    case OWN_BUILD:
                        return 2;
                    default:
                        return 3;
                }
            }
        });
    }

    public static int countUpdates(List<MarketEntry> entries, String pluginApi) {
        int n = 0;
        for (MarketEntry e : entries) {
            if (e.status(pluginApi) == MarketEntry.Status.UPDATE_AVAILABLE)
                n++;
        }
        return n;
    }
}
