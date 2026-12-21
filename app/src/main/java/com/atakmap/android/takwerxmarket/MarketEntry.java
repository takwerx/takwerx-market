package com.atakmap.android.takwerxmarket;

/**
 * One line of the market catalog, plus what we learned about it from the device.
 *
 * The catalog is ATAK's own product.inf format, so the same file also works if a
 * user pastes the market URL into ATAK's Update Server setting. Columns, from
 * ATAK's own assets/apks/product.inf header:
 *
 *   platform, type, full package name, display/label, version, revision code,
 *   relative path to APK, relative path to icon, description, apk hash,
 *   os requirement, tak prereq (plugin-api), apk size
 */
public class MarketEntry {

    public enum Status {
        /** Built for a different ATAK; offered grayed out with the reason. */
        INCOMPATIBLE,
        NOT_INSTALLED,
        INSTALLED,
        UPDATE_AVAILABLE,
        /**
         * The catalog has a newer build, but the installed copy is the
         * developer's own (signed with another key, on an ATAK that is not
         * tak.gov's). Not an update: the market cannot replace it and would
         * remove it (ops #2462, takwerx-market#34).
         */
        OWN_BUILD
    }

    public final String platform;
    public final String type;
    public final String packageName;
    public final String label;
    public final String version;
    public final int revision;
    public final String apkPath;
    public final String iconPath;
    public final String description;
    public final String hash;
    public final int osRequirement;
    public final String takRequirement;
    public final long size;

    public boolean installed;

    /**
     * The installed copy is the developer's own build; see {@link OwnBuildGuard}.
     * Set by {@link MarketCatalog#resolveOwnBuilds}, which needs the host
     * context, so it is not part of {@link MarketCatalog#resolveInstalled}.
     */
    public boolean ownBuild;

    /**
     * True when the catalog's proof list (the "proven.inf" next to the
     * running ATAK's catalog) names exactly this file: package, version and
     * SHA-256. It means the build is made for another ATAK and was checked on
     * the running one: loaded, main screen opened, no missing ATAK call
     * (ops #1959). Set only by {@link MarketCatalog#fetch}, never from the row
     * itself, so a row cannot vouch for itself.
     */
    public boolean proven;

    /**
     * Whether ATAK currently has this plugin loaded. TRUE, FALSE, or null when
     * ATAK's registry could not be reached — null is "do not claim", not "no".
     * Set by the view rather than the catalog, so the catalog layer stays free
     * of ATAK internals.
     */
    public Boolean loaded;
    /** Kept for the record; not used to detect updates. See {@link PluginVersion}. */
    public int installedRevision = -1;
    public String installedVersion;

    /**
     * The plugin-api the INSTALLED APK declares, e.g. "com.atakmap.app@5.7.0.CIV",
     * or null when it could not be read. Distinct from takRequirement, which is
     * what the catalog's build declares.
     */
    public String installedPluginApi;

    /**
     * For ATAK's row only: the other ATAK releases the catalog carries, newest
     * first, folded under this (the newest) one so the pane shows one ATAK row
     * and the operator picks a version when more than one is newer than what
     * is running. Empty for plugins.
     */
    public final java.util.List<MarketEntry> alternatives = new java.util.ArrayList<>();

    /**
     * Installed, but built for an ATAK other than the one running. Such a
     * plugin cannot load here whatever its version number says, and ATAK's own
     * package manager marks it incompatible. The version comparison alone
     * cannot see this: after an ATAK upgrade from 5.7 to 5.8, PLSS 0.5 built
     * for 5.7 and the catalog's 0.5 built for 5.8 are the same number, and the
     * row would go green over a plugin that will never load again.
     */
    public boolean installedForOtherAtak(String runningPluginApi) {
        String target = installTarget(runningPluginApi);
        return installed && installedPluginApi != null && target != null
                && !installedPluginApi.equalsIgnoreCase(target);
    }

    /**
     * The ATAK the build this row offers was made for. For an ordinary row that
     * is the running ATAK. For a proven row it is the ATAK named in the row
     * itself (5.8) while the phone runs another (5.9): comparing the installed
     * build with the running ATAK instead would leave every proven plugin on
     * "Update available" for ever, because the offered file can never be built
     * for the running one.
     */
    private String installTarget(String runningPluginApi) {
        return isProvenOffer(runningPluginApi) ? takRequirement : runningPluginApi;
    }

    /**
     * The catalog row for ATAK itself: type "app", ATAK's own package. It carries
     * no plugin-api requirement; it is offered to an ATAK of its own flavor only
     * (see {@link #isCompatibleWith}), and its installed version is whatever ATAK
     * this code is running inside.
     */
    public boolean isAtak() {
        return !isPlugin() && packageName != null && packageName.startsWith("com.atakmap.app");
    }

    /** "com.atakmap.app.civ" -> "civ"; "com.atakmap.app" or null -> "". */
    static String flavorOfPackage(String packageName) {
        String prefix = "com.atakmap.app.";
        if (packageName == null || !packageName.startsWith(prefix))
            return "";
        String flavor = packageName.substring(prefix.length());
        return flavor.matches("[A-Za-z]+") ? flavor : "";
    }

    /** "com.atakmap.app@5.7.0.CIV" -> "5.7.0.CIV"; null -> null. */
    public static String atakOf(String pluginApi) {
        if (pluginApi == null)
            return null;
        int at = pluginApi.indexOf('@');
        return at < 0 ? pluginApi : pluginApi.substring(at + 1);
    }

    public MarketEntry(String platform, String type, String packageName, String label,
            String version, int revision, String apkPath, String iconPath,
            String description, String hash, int osRequirement, String takRequirement,
            long size) {
        this.platform = platform;
        this.type = type;
        this.packageName = packageName;
        this.label = label;
        this.version = version;
        this.revision = revision;
        this.apkPath = apkPath;
        this.iconPath = iconPath;
        this.description = description;
        this.hash = hash;
        this.osRequirement = osRequirement;
        this.takRequirement = takRequirement;
        this.size = size;
    }

    public boolean isPlugin() {
        return "plugin".equalsIgnoreCase(type) || "systemplugin".equalsIgnoreCase(type);
    }

    /**
     * A plugin is offered only when it was built for exactly the ATAK we are
     * running. ATAK's own matcher is looser in places, but "we know this loads"
     * is the only claim worth putting in front of an operator.
     */
    public boolean isCompatibleWith(String runningPluginApi) {
        if (isAtak())
            // The catalog's ATAK is ATAK-CIV. On ATAK-MIL or ATAK-GOV that row
            // would put a second ATAK beside the one running, and the upgrade
            // path refuses it anyway as a package this code is not inside. So
            // it is offered to an ATAK of its own flavor only, and elsewhere
            // the row says what was detected instead of showing an Update
            // button that cannot be used.
            return flavorOfPackage(packageName).equalsIgnoreCase(
                    AtakTarget.flavorOf(runningPluginApi));
        if (!isPlugin())
            return true;                 // plain apps carry no plugin-api requirement
        if (takRequirement == null || takRequirement.length() == 0)
            return false;
        return takRequirement.equalsIgnoreCase(runningPluginApi);
    }

    /**
     * A proven row on offer: not built for the running ATAK, but checked on it
     * (see {@link #proven}). Plugins only, never ATAK itself, and only for the
     * same flavor: a build made for CIV is not proven on MIL or GOV.
     */
    public boolean isProvenOffer(String runningPluginApi) {
        if (!proven || !isPlugin() || isCompatibleWith(runningPluginApi))
            return false;
        if (takRequirement == null || takRequirement.length() == 0 || runningPluginApi == null)
            return false;
        String built = AtakTarget.flavorOf(takRequirement);
        return built.length() > 0 && built.equalsIgnoreCase(AtakTarget.flavorOf(runningPluginApi));
    }

    /**
     * Note that this compares version NAMES, not revision codes. Every
     * tak.gov-signed release reports versionCode 1, so a revision comparison can
     * never see an update. See {@link PluginVersion}.
     */
    public Status status(String runningPluginApi) {
        if (!isCompatibleWith(runningPluginApi) && !isProvenOffer(runningPluginApi))
            return Status.INCOMPATIBLE;
        if (!installed)
            return Status.NOT_INSTALLED;
        // The catalog's build for THIS ATAK replaces a build for another one,
        // whatever the numbers say. Android accepts the replace: same package,
        // same signer, and tak.gov builds all carry versionCode 1.
        boolean update = installedForOtherAtak(runningPluginApi)
                || PluginVersion.isNewer(version, installedVersion);
        if (!update)
            return Status.INSTALLED;
        // An update the market cannot make: it would remove the developer's
        // own build, not replace it.
        return ownBuild && isPlugin() ? Status.OWN_BUILD : Status.UPDATE_AVAILABLE;
    }

    /** The ATAK release this entry was built for, e.g. "5.7.0", for display. */
    public String builtForAtak() {
        if (takRequirement == null)
            return null;
        int at = takRequirement.indexOf('@');
        return at < 0 ? takRequirement : takRequirement.substring(at + 1);
    }
}
