package org.polyfrost.polydium.client;

import com.google.gson.annotations.Expose;

public class PolydiumToggles {
    // Draws the sky after terrain so hidden sky pixels are skipped.
    //? if >= 1.21.10
    @Expose
    public static boolean deferredSky = true;
    // Redraws animated GUI items only when their animation actually moves.
    //? if >= 1.21.8
    @Expose
    public static boolean guiItemBake = true;
    // Keeps enchanted GUI items cached, instead of redrawing them every frame. Needs GUI Item Baking.
    //? if >= 1.21.8
    @Expose
    public static boolean guiItemGlint = true;
    // Skips particles in chunk sections Sodium has culled.
    @Expose
    public static boolean particleSectionCull = true;
    // Keeps more copied chunk sections for meshing. Uses more memory.
    @Expose
    public static boolean sectionCacheSize = true;
    // Refreshes F3 debug entries on an interval instead of every frame.
    //? if >= 1.21.10
    @Expose
    public static boolean debugEntryCache = true;
    // Stops sending unchanged listener position updates to the sound thread.
    @Expose
    public static boolean soundListenerThrottle = true;
    // Replaces the vanilla FPS limiter with a more accurate one implemented in MC 26.1+.
    //? if < 26.1
    //@Expose
    public static boolean preciseFrameLimiter = true;
    // Closes the level loading screen as soon as the world is ready instead of waiting an extra half second on new worlds.
    //? if >= 1.21.10
    @Expose
    public static boolean hideLevelLoadingScreen = true;
    @Expose
    public static boolean hideReloadOverlay = true;
    @Expose
    public static boolean hideTitleFade = true;
    // Frees generated sprite mipmaps from the CPU once atlas is uploaded. Applies on next resource reload.
    @Expose
    public static boolean spriteMipRelease = true;
    // Draws each underlined or strikethrough run of text as one quad instead of one per character.
    @Expose
    public static boolean textEffectMerge = true;
    // Draws items whose textures have no semi-transparent pixels without blending, as MC 26.1+ does.
    //? if < 26.1
    //@Expose
    public static boolean opaqueItemCutout = false;
    // Draws text shadows in the same pass as the text, as MC 1.21.4+ does.
    //? if < 1.21.4
    //@Expose
    public static boolean singlePassTextShadow = true;
    // On Vulkan, draws the deferred sky inside the main render pass instead of closing and reopening it.
    //? if >= 26.3
    @Expose
    public static boolean skyMainPass = true;
    // On Windows with Vulkan and Cubes Without Borders, stops the driver from turning Borderless into exclusive fullscreen so Discord and other screen capture keep working. Turn on if your stream freezes in Borderless. Can add latency and can cost a lot of FPS on some GPUs (about 20% on an AMD integrated GPU). On OpenGL, use Compatibility Borderless instead.
    //? if >= 1.21.11
    @Expose
    public static boolean captureFriendlyBorderless = false;
    // Skips chunk sections hidden behind nearer terrain when the GPU is the bottleneck.
    //? if >= 1.21.8
    @Expose
    public static boolean occlusionCulling = true;
    public static boolean skipItemQuadStack = true;
    // Runs the glowing outline post passes only over the screen area the outlines can reach.
    @Expose
    public static boolean outlineScissor = true;
    // Skips client ticks of chests with resting lids and of spawners with no player nearby.
    @Expose
    public static boolean idleBlockEntityTicks = true;
    // With vsync off on Vulkan, takes the next screen image right after the GPU wait instead of after the client tick.
    //? if >= 1.21.11
    @Expose
    public static boolean earlyAcquire = true;
    // How many frames the CPU may queue ahead of the GPU on Vulkan. Higher can raise FPS at the cost of input latency. Applies after restarting the game.
    //? if >= 1.21.11 && < 26.2
    //@Expose
    public static int framesInFlight = 2;
    // Lets chunk meshing read LambDynamicLights' light sources without taking its shared lock for every block, falling back to the lock only when the sources changed during the read.
    @Expose
    public static boolean dynamicLightOptimisticRead = true;
    // Spreads ScalableLux's client light updates over a few frames instead of doing a whole burst of block changes in one frame, and keeps them out of frames that also ran a game tick.
    @Expose
    public static boolean clientLightBudget = true;
    // Stops ScalableLux from marking a newly loaded chunk's sections for a rebuild several times over; the chunk is still marked once, as in vanilla.
    @Expose
    public static boolean chunkLoadDirtyOnce = true;
    // Reads Particle Core's shared particle light cache without locking it, so particles at the same block on different threads no longer wait for each other's light lookup.
    @Expose
    public static boolean particleLightCacheRead = true;
    // Runs Particle Core's particle tick on its own high-priority threads and lets it keep running while the frame's other rendering work starts, collecting particles for drawing only when they are submitted.
    //? if >= 1.21.10
    @Expose
    public static boolean particleTickOverlap = true;
    // Collects large particle groups for drawing on several threads.
    //? if >= 1.21.10
    @Expose
    public static boolean particleParallelExtract = true;
    // Renders an entity model's child parts directly instead of through each part's full render call.
    @Expose
    public static boolean modelFastChildren = true;
    // Reads entity flags, custom names and display view ranges from plain copies instead of the synced entity data table.
    @Expose
    public static boolean syncedDataCopies = true;
    // Builds the shape and light caches of all block states on all cores at startup.
    @Expose
    public static boolean parallelBlockStateCache = true;
    // Builds the screens shown before the title screen without waiting for the session server profile.
    @Expose
    public static boolean initialScreensProfile = true;
    // Draws interpolated animated textures before frame-switching ones so each atlas pass binds each pipeline once. Applies from the next resource reload.
    //? if >= 1.21.11
    @Expose
    public static boolean animatedSpriteOrder = true;
    // With Sodium, draws each terrain face direction's quads nearest plane first so the GPU shades fewer hidden faces. Applies to sections built after the change.
    @Expose
    public static boolean nearestPlaneQuadOrder = true;
    // With Sodium on OpenGL, has the GPU read terrain draw commands from a buffer instead of passing each one through the driver.
    @Expose
    public static boolean glIndirectTerrain = true;
    // On OpenGL with an NVIDIA GPU, keeps the persistently mapped buffers vanilla turns off there, so per-draw data is written straight into GPU memory. Off by default: vanilla turned it off there for lag spikes (MC-307596). Applies after restarting the game.
    //? if >= 26.3
    @Expose
    public static boolean glNvidiaBufferStorage = false;
    // On OpenGL, stops clears and screenshots switching back to the screen's framebuffer when they finish; the next pass switches to its own anyway.
    //? if >= 1.21.11
    @Expose
    public static boolean glLazyFramebufferUnbind = true;
    // On Vulkan, copies the world's entity, text, item and particle vertices into GPU memory on a separate thread while terrain is prepared.
    //? if >= 26.2
    @Expose
    public static boolean backgroundVertexCopy = true;
    // Caches Xaero's Minimap and redraws it at most 60 times per second, or 20 while the camera is still.
    @Expose
    public static boolean xaeroMinimapHudCache = true;
    // Remembers each entity's radar icon for a second instead of looking it up on every minimap redraw.
    @Expose
    public static boolean xaeroRadarIconCache = true;
    // Checks map regions with nothing to upload every 8 frames instead of every frame.
    @Expose
    public static boolean xaeroWorldMapRegionThrottle = true;
}
