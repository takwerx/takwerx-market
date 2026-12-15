# Community plugins

The plugins from other developers that the TAKwerx Market lists. The hourly
catalog refresh reads `plugins.json` and `glyphs/` from `main` of this
repository, so a merged change reaches the Market within the hour. To get a
plugin listed, see [docs/LIST_YOUR_PLUGIN.md](../docs/LIST_YOUR_PLUGIN.md).

Each entry in `plugins.json`:

| Field | Required | What it is |
|---|---|---|
| `repo` | yes | `owner/repo` on GitHub, whose Releases carry the tak.gov-signed APKs |
| `description` | yes | One sentence for the list row: 160 characters at most, a capital to start, a full stop to end |
| `glyph` | yes | File name under `glyphs/`: lowercase letters, digits, `.`, `-` and `_`, ending `.png` |
| `listed` | no | Date the plugin was listed |
| `request` | no | The issue that asked for it |

The glyph is the plugin's white toolbar glyph on a transparent background,
square, 256 × 256 with the glyph filling the square, under 256 KB.

Before adding an entry, check every APK in the repository's newest release:
signed by a TAK Product Center plugin-release certificate (`apksigner verify
--print-certs`), and a `plugin-api` that matches its ATAK version. The refresh
checks the same things again on every run and refuses anything else.

Removing an entry removes the plugin from every phone's Market. The unattended
refresh refuses to remove a listed plugin, so after a removal is merged the
catalog has to be republished by hand.

## proven.json: builds checked on a newer ATAK

When a new ATAK comes out, a plugin built for the one before often still works.
`proven.json` lists the exact builds we checked on the new ATAK. The hourly
catalog refresh puts each listed build into that ATAK's catalog, and the Market
offers it there as "checked on this ATAK". A build that is not listed is not
offered on the new ATAK until it is checked. When a developer ships a build for
the new ATAK, that build replaces the row by itself.

Each entry:

| Field | What it is |
|---|---|
| `repo` | `owner/repo`, the same as in `plugins.json` |
| `package` | the plugin's package name |
| `version` | the version text exactly as the catalog row has it, e.g. `1.3.1 () - [5.8.0]` |
| `sha256` | SHA-256 of the exact APK that was checked |
| `checked` | date of the check |
| `checked_on` | the ATAK build it ran on |
| `atak` | optional: the ATAK catalogs it is offered in, e.g. `["5.7.0.CIV", "5.8.0.CIV", "5.9.0.CIV"]` for a 5.6-only build checked on all three. Without it, the file's own `atak` |

A build is "checked" only when all three are true on official ATAK of that
version: it loads, its main screen opens, and none of the ATAK calls it makes
is missing from the new ATAK. Loading alone is not enough (FOBS 0.7 loads on
5.9 and closes ATAK when a track is drawn). Our own plugins are not listed here:
each needs its own build for the new ATAK.

To take a build off the list, delete its entry. The Market stops offering it
within the hour; phones keep what they already installed.

