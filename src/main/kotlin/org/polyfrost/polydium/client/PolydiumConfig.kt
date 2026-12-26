package org.polyfrost.polydium.client

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.toasts.SystemToast
import net.minecraft.network.chat.Component.translatable
import org.slf4j.LoggerFactory
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.reflect.KMutableProperty0

object PolydiumConfig {
    private val logger = LoggerFactory.getLogger("polydium/config")
    private val saveFailedToast = SystemToast.SystemToastId(10_000L)
    private val gson = GsonBuilder().setPrettyPrinting().serializeNulls().create()
    private val path get() = FabricLoader.getInstance().configDir.resolve("polydium.json")

    internal class Toggle(val field: KMutableProperty0<Boolean>, val title: String, val tooltip: String = "") {
        val default = field.get()
    }

    internal val categories = linkedMapOf(
        "General" to listOf(
            Toggle(PolydiumToggles::soundListenerThrottle, "Sound Listener Throttle", "Stops sending unchanged listener position updates to the sound thread."),
            //? if < 26.1
            //Toggle(PolydiumToggles::preciseFrameLimiter, "Precise Frame Limiter", "Replaces the vanilla FPS limiter with a more accurate one implemented in MC 26.1+."),
            //? if >= 1.21.10
            Toggle(PolydiumToggles::hideLevelLoadingScreen, "Skip Level Loading Delay", "Closes the level loading screen as soon as the world is ready instead of waiting an extra half second on new worlds."),
            Toggle(PolydiumToggles::hideReloadOverlay, "Hide Reload Overlay"),
            Toggle(PolydiumToggles::hideTitleFade, "Hide Title Fade"),
            Toggle(PolydiumToggles::initialScreensProfile, "No Profile Wait Before Title", "Builds the screens shown before the title screen without waiting for the session server profile."),
            //? if >= 1.21.10
            Toggle(PolydiumToggles::debugEntryCache, "Debug Entry Cache", "Refreshes F3 debug entries on an interval instead of every frame."),
            Toggle(PolydiumToggles::idleBlockEntityTicks, "Idle Block Entity Ticks", "Skips client ticks of chests with resting lids and of spawners with no player nearby."),
            Toggle(PolydiumToggles::syncedDataCopies, "Synced Data Copies", "Reads entity flags, custom names and display view ranges from plain copies instead of the synced entity data table."),
            Toggle(PolydiumToggles::parallelBlockStateCache, "Parallel Block State Caches", "Builds the shape and light caches of all block states on all cores at startup."),
        ),
        "Rendering" to listOf(
            //? if >= 1.21.10
            Toggle(PolydiumToggles::deferredSky, "Deferred Sky", "Draws the sky after terrain so hidden sky pixels are skipped."),
            //? if >= 1.21.8
            Toggle(PolydiumToggles::guiItemBake, "GUI Item Baking", "Redraws animated GUI items only when their animation actually moves."),
            //? if >= 1.21.8
            Toggle(PolydiumToggles::guiItemGlint, "GUI Item Glint Overlay", "Keeps enchanted GUI items cached, instead of redrawing them every frame. Needs GUI Item Baking."),
            Toggle(PolydiumToggles::sectionCacheSize, "Larger Section Copy Cache", "Keeps more copied chunk sections for meshing. Uses more memory."),
            Toggle(PolydiumToggles::spriteMipRelease, "Free Sprite Mipmaps", "Frees generated sprite mipmaps from the CPU once atlas is uploaded. Applies on next resource reload."),
            Toggle(PolydiumToggles::textEffectMerge, "Merge Text Decorations", "Draws each underlined or strikethrough run of text as one quad instead of one per character."),
            //? if < 26.1
            //Toggle(PolydiumToggles::opaqueItemCutout, "Cutout Opaque Items", "Draws items whose textures have no semi-transparent pixels without blending, as MC 26.1+ does."),
            //? if < 1.21.4
            //Toggle(PolydiumToggles::singlePassTextShadow, "Single-Pass Text Shadows", "Draws text shadows in the same pass as the text, as MC 1.21.4+ does."),
            //? if >= 1.21.8
            Toggle(PolydiumToggles::occlusionCulling, "Occlusion Culling", "Skips chunk sections hidden behind nearer terrain when the GPU is the bottleneck."),
            Toggle(PolydiumToggles::outlineScissor, "Entity Outline Scissor", "Runs the glowing outline post passes only over the screen area the outlines can reach."),
            Toggle(PolydiumToggles::modelFastChildren, "Direct Model Part Rendering", "Renders an entity model's child parts directly instead of through each part's full render call."),
            //? if >= 26.2
            Toggle(PolydiumToggles::modelInstancing, "Mob Model Instancing", "Keeps mob models on the GPU and sends one small matrix per body part each frame instead of every vertex. Mobs with translucent, glinting or custom layers are drawn as before."),
            //? if >= 1.21.11
            Toggle(PolydiumToggles::animatedSpriteOrder, "Animated Sprite Order", "Draws interpolated animated textures before frame-switching ones so each atlas pass binds each pipeline once. Applies from the next resource reload."),
        ),
        "Particles" to listOf(
            Toggle(PolydiumToggles::particleSectionCull, "Particle Section Culling", "Skips particles in chunk sections Sodium has culled."),
            Toggle(PolydiumToggles::particleLightCacheRead, "Lock-Free Particle Light Cache", "Reads Particle Core's shared particle light cache without locking it, so particles at the same block on different threads no longer wait for each other's light lookup."),
            //? if >= 1.21.10
            Toggle(PolydiumToggles::particleTickOverlap, "Overlapped Particle Ticking", "Runs Particle Core's particle tick on its own high-priority threads and lets it keep running while the frame's other rendering work starts, collecting particles for drawing only when they are submitted."),
            //? if >= 1.21.10
            Toggle(PolydiumToggles::particleParallelExtract, "Parallel Particle Extraction", "Collects large particle groups for drawing on several threads."),
        ),
        "Graphics API" to listOf<Toggle>(
            //? if >= 26.3
            Toggle(PolydiumToggles::skyMainPass, "Sky In Main Pass", "On Vulkan, draws the deferred sky inside the main render pass instead of closing and reopening it."),
            //? if >= 1.21.11
            Toggle(PolydiumToggles::captureFriendlyBorderless, "Capture-Friendly Borderless", "On Windows with Vulkan and Cubes Without Borders, stops the driver from turning Borderless into exclusive fullscreen so Discord and other screen capture keep working. Turn on if your stream freezes in Borderless. Can add latency and can cost a lot of FPS on some GPUs (about 20% on an AMD integrated GPU). On OpenGL, use Compatibility instead."),
            //? if >= 1.21.11
            Toggle(PolydiumToggles::earlyAcquire, "Early Swapchain Acquire", "With vsync off on Vulkan, takes the next screen image right after the GPU wait instead of after the client tick."),
            //? if >= 26.3
            Toggle(PolydiumToggles::glNvidiaBufferStorage, "NVIDIA Persistent Buffers", "On OpenGL with an NVIDIA GPU, keeps the persistently mapped buffers vanilla turns off there, so per-draw data is written straight into GPU memory. Off by default: vanilla turned it off there for lag spikes (MC-307596). Applies after restarting the game."),
            //? if >= 1.21.11
            Toggle(PolydiumToggles::glLazyFramebufferUnbind, "Fewer Framebuffer Switches", "On OpenGL, stops clears and screenshots switching back to the screen's framebuffer when they finish; the next pass switches to its own anyway."),
            //? if >= 26.2
            Toggle(PolydiumToggles::backgroundVertexCopy, "Background Vertex Copy", "On Vulkan, copies the world's entity, text, item and particle vertices into GPU memory on a separate thread while terrain is prepared."),
        ),
        "Mod Support" to listOf(
            Toggle(PolydiumToggles::dynamicLightOptimisticRead, "Lock-free Dynamic Light Reads", "Lets chunk meshing read LambDynamicLights' light sources without taking its shared lock for every block, falling back to the lock only when the sources changed during the read."),
            Toggle(PolydiumToggles::clientLightBudget, "Spread Light Updates", "Spreads ScalableLux's client light updates over a few frames instead of doing a whole burst of block changes in one frame, and keeps them out of frames that also ran a game tick."),
            Toggle(PolydiumToggles::chunkLoadDirtyOnce, "Mark Loaded Chunks Dirty Once", "Stops ScalableLux from marking a newly loaded chunk's sections for a rebuild several times over; the chunk is still marked once, as in vanilla."),
            Toggle(PolydiumToggles::nearestPlaneQuadOrder, "Nearest Plane Quad Order", "With Sodium, draws each terrain face direction's quads nearest plane first so the GPU shades fewer hidden faces. Applies to sections built after the change."),
            Toggle(PolydiumToggles::glIndirectTerrain, "Indirect Terrain Draws", "With Sodium on OpenGL, has the GPU read terrain draw commands from a buffer instead of passing each one through the driver."),
            Toggle(PolydiumToggles::xaeroMinimapHudCache, "Xaero's Minimap HUD Caching", "Caches Xaero's Minimap and redraws it at most 60 times per second, or 20 while the camera is still."),
            Toggle(PolydiumToggles::xaeroRadarIconCache, "Xaero's Radar Icon Caching", "Remembers each entity's radar icon for a second instead of looking it up on every minimap redraw."),
            Toggle(PolydiumToggles::xaeroWorldMapRegionThrottle, "Xaero's World Map Region Throttling", "Checks map regions with nothing to upload every 8 frames instead of every frame."),
        ),
    )

    private val toggles = categories.values.flatten()

    fun load() {
        try {
            read(path)
        } catch (e: Exception) {
            logger.error("Could not load Polydium settings, using defaults", e)
        }
    }

    fun save() {
        try {
            write(path)
        } catch (e: Exception) {
            logger.error("Could not save Polydium settings", e)
            val client = Minecraft.getInstance()
            //? if >= 26.2 {
            val toasts = client.gui.toastManager()
            //?} else if >= 1.21.11 {
            /*val toasts = client.toastManager
            *///?} else {
            /*val toasts = client.toasts
            *///?}
            SystemToast.addOrUpdate(
                toasts, saveFailedToast,
                translatable("polydium.saveFailed.title"),
                translatable("polydium.saveFailed.message"),
            )
        }
    }

    private fun settings(file: Path): JsonObject {
        if (Files.notExists(file)) return JsonObject()
        val root = JsonParser.parseString(Files.readString(file)).asJsonObject
        // OneConfig used the same file and flat keys. Keep the original before the first save.
        if (!root.has("configVersion")) {
            val backup = file.resolveSibling("${file.fileName}.bak")
            if (!Files.isRegularFile(backup)) Files.copy(file, backup)
        }
        return root
    }

    internal fun read(file: Path) {
        val root = settings(file)
        for (toggle in toggles) {
            val value = root[toggle.field.name]
            toggle.field.set(if (value != null && value.isJsonPrimitive && value.asJsonPrimitive.isBoolean) value.asBoolean else toggle.default)
        }
        //? if >= 1.21.11 && < 26.2 {
        /*val frames = root["framesInFlight"]
        PolydiumToggles.framesInFlight = if (frames != null && frames.isJsonPrimitive && frames.asJsonPrimitive.isNumber) {
            frames.asString.toIntOrNull()?.coerceIn(2, 4) ?: 2
        } else 2
        *///?}
        if (Files.notExists(file)) write(file)
    }

    internal fun write(file: Path) {
        // Other Minecraft versions expose different settings in this same file.
        val root = settings(file)
        root.addProperty("configVersion", 1)
        for (toggle in toggles) root.addProperty(toggle.field.name, toggle.field.get())
        //? if >= 1.21.11 && < 26.2
        //root.addProperty("framesInFlight", PolydiumToggles.framesInFlight)
        val temp = Files.createTempFile(file.parent, "polydium-", ".tmp")
        try {
            Files.writeString(temp, gson.toJson(root) + "\n")
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            Files.deleteIfExists(temp)
        }
    }
}
