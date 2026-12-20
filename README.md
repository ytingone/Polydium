# Polydium

[![Modrinth downloads](https://img.shields.io/modrinth/dt/hbSfT032?style=flat&logo=modrinth&label=Modrinth&color=1bd96a)](https://modrinth.com/mod/hbSfT032)
[![CurseForge downloads](https://img.shields.io/curseforge/dt/1740837?style=flat&logo=curseforge&label=CurseForge&color=f16436)](https://www.curseforge.com/minecraft/mc-mods/polydium)

Miscellaneous client-side optimization mod built by Polyfrost. On average, adding Polydium alongside the [OneClient modpack](https://modrinth.com/modpack/oneclient-modpack) **improves average FPS by 40%.**

The magic of this mod is how it works with other mods. Polydium works the best alongside Sodium, using its infrastructure to improve performance in mods such as 3D Skin Layers.

## Configuration

Install [Fabric API](https://modrinth.com/mod/fabric-api), [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin), and [Cloth Config](https://modrinth.com/mod/cloth-config). To edit settings in-game, install [Mod Menu](https://modrinth.com/mod/modmenu), select **Polydium** in the Mods list, and click **Configure**.

Settings persist across updates in `config/polydium.json`. Polydium reads the existing OneConfig settings from this file and keeps a copy in `config/polydium.json.bak`. If you used a named OneConfig profile, copy its `profiles/<profile>/polydium.json` into `config/` with the game closed, keeping a copy of any settings you want to retain.

If a save fails, your changes stay active for the session. Check the game log for the cause. See [how Polydium saves and backs up settings](docs/decisions/cloth-config-and-mod-menu.md) for details.

## Vulkan backend on 1.21.11-26.1.2
This mod brings Vulkan to 1.21.11-26.1.2 by backporting Mojang's Vulkan implementation to these older versions. Any mod which supports Vulkan on MC 26.2+ supports Polydium's Vulkan backend (including Sodium).

By pairing this alongside Polydium's own Vulkan optimizations, you can expect better FPS than VulkanMod whilst maintaining compatibility with every mod in your mods folder.

## Other notable features
- Batched particle rendering (works ALONGSIDE Particle Core), writing whole particle layers straight into the vertex buffer
- Particle section culling, skipping particles in chunk sections Sodium has already culled
- GUI item baking, redrawing animated items only when their animation actually moves
- Cached block entity lighting, entity cull boxes, and entity shadow lookups
- Faster startup and resource reloads through shader, pipeline, and resource pack caching
- Optimizations for the new Vulkan backend
- F3 debug screen caching, refreshing entries on an interval instead of every frame
