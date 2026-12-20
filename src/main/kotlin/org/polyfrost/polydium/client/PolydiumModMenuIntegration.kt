package org.polyfrost.polydium.client

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import me.shedaniel.clothconfig2.api.ConfigBuilder
import net.minecraft.network.chat.Component.literal
//? if >= 1.21.11
import org.polyfrost.polydium.compat.CwbBorderlessPresent

class PolydiumModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*> = ConfigScreenFactory { parent ->
        //? if >= 1.21.11
        val borderless = PolydiumToggles.captureFriendlyBorderless
        val builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(literal("Polydium"))
            .setSavingRunnable {
                PolydiumConfig.save()
                //? if >= 1.21.11
                if (borderless != PolydiumToggles.captureFriendlyBorderless) CwbBorderlessPresent.invalidateSurface()
            }
        val entries = builder.entryBuilder()
        for ((name, toggles) in PolydiumConfig.categories) {
            if (toggles.isEmpty()) continue
            val tab = builder.getOrCreateCategory(literal(name))
            for (toggle in toggles) {
                val entry = entries.startBooleanToggle(literal(toggle.title), toggle.field.get())
                    .setDefaultValue(toggle.default)
                    .setSaveConsumer(toggle.field::set)
                if (toggle.tooltip.isNotEmpty()) entry.setTooltip(literal(toggle.tooltip))
                tab.addEntry(entry.build())
            }
        }
        //? if >= 1.21.11 && < 26.2 {
        /*builder.getOrCreateCategory(literal("Graphics API")).addEntry(
            entries.startIntSlider(literal("Vulkan Frames In Flight"), PolydiumToggles.framesInFlight, 2, 4)
                .setDefaultValue(2)
                .setSaveConsumer { PolydiumToggles.framesInFlight = it }
                .setTooltip(literal("How many frames the CPU may queue ahead of the GPU on Vulkan. Higher can raise FPS at the cost of input latency. Applies after restarting the game."))
                .requireRestart().build(),
        )
        *///?}
        builder.build()
    }
}
