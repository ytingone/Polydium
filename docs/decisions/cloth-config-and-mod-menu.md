# Configuration with Cloth Config and Mod Menu

Polydium requires Cloth Config to build its settings screen. Mod Menu provides
the optional entry point. Polydium loads settings at startup and can save changes
from Sodium even when Mod Menu is absent.

## Sharing settings across Minecraft versions

[PolydiumConfig](../../src/main/kotlin/org/polyfrost/polydium/client/PolydiumConfig.kt)
uses the same list of boolean settings for the screen and the JSON file. Each
field name is a saved key, so changing a label leaves existing settings intact.
The Vulkan backport also saves `framesInFlight` on 1.21.11 and 26.1.x.

Each save rereads `config/polydium.json` and updates only the settings exposed
by that build and the format version. This preserves settings from other
versions, including explicit `null` values. Polydium writes a temporary file
in the same directory before replacing the original.

## OneConfig migration and recovery

Polydium treats a file without `configVersion` as a OneConfig file. It copies
the original to `polydium.json.bak` on first read or save and keeps any existing
regular backup file. The first successful save adds `configVersion`.

If the JSON cannot be read or the backup cannot be created, Polydium leaves the
original file in place. Check the log and close the game before repairing the
file or clearing an obstruction such as a directory named `polydium.json.bak`.
Polydium never restores a backup automatically.
