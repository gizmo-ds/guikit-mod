package dev.aika.guil.guikit.hud;

import dev.aika.guil.guikit.internal.MinecraftCanvas;
import dev.aika.guil.guikit.screen.MinecraftUiHost;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
//import net.minecraft.client.gui.GuiGraphics;
//?}
//? if forge {
/*import dev.aika.guil.guikit.Constants;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
*///?}

/** Internal entry points for the client hooks. Mods register a {@link MinecraftHud} instead. */
//? if forge {
//@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
//?}
public final class HudRenderer {
    private static Language language;

    private HudRenderer() { }

    //? if forge {
    /*// ForgeGui replaces Gui.render without calling super.
    @SubscribeEvent
    public static void afterHud(RenderGuiEvent.Post event) {
        render(event.getGuiGraphics());
    }
    *///?}

    //? if >=26.1 {
    public static void render(GuiGraphicsExtractor graphics) {
    //?} else {
    //public static void render(GuiGraphics graphics) {
    //?}
        if (!MinecraftHud.hasLayers()) return;
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        //? if >=26.2 {
        if (client.gui.hud.isHidden()) return;
        //?} else {
        //if (client.options.hideGui) return;
        //?}
        // Resource reloads replace the language even when the viewport stays the same size.
        if (language != Language.getInstance()) {
            language = Language.getInstance();
            MinecraftHud.invalidateTextMetrics();
        }
        MinecraftHud.renderAll(new MinecraftCanvas(graphics, client.font), graphics.guiWidth(), graphics.guiHeight(),
            theme -> new MinecraftUiHost(client, theme));
    }

    public static void reset() {
        language = null;
        MinecraftHud.reset();
    }
}
