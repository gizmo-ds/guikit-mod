package dev.aika.guil.guikit.hud;

import dev.aika.guil.guikit.internal.MinecraftCanvas;
import dev.aika.guil.guikit.screen.MinecraftUiHost;
//? if >=1.21.1 {
import net.minecraft.client.DeltaTracker;
//?}
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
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
    private static Vec3 camera;
    private static Matrix4f viewProjection;
    private static boolean zeroToOne;
    //? if >=1.21.1 {
    private static DeltaTracker ticks;
    //?} else {
    //private static float ticks;
    //?}

    private HudRenderer() { }

    static Vec3 cameraPosition() {
        return viewProjection == null ? null : camera;
    }

    static float partialTick(Entity entity) {
        //? if >=1.21.1 {
        return ticks.getGameTimeDeltaPartialTick(!entity.level().tickRateManager().isEntityFrozen(entity));
        //?} else {
        //return ticks;
        //?}
    }

    public static boolean needsProjection() {
        return MinecraftHud.hasWorldLayers();
    }

    public static void capture(Vec3 position, Matrix4f matrix, boolean zeroToOneDepth) {
        camera = position;
        // Older clients can start a level with a zero FOV until the first game tick.
        viewProjection = matrix.isFinite() ? matrix : null;
        zeroToOne = zeroToOneDepth;
    }

    static ScreenPoint project(Vec3 position, int width, int height) {
        if (viewProjection == null) return null;
        // Subtract in double precision before converting to the renderer's float matrix.
        double x = position.x - camera.x;
        double y = position.y - camera.y;
        double z = position.z - camera.z;
        var clip = viewProjection.transform(new Vector4f((float) x, (float) y, (float) z, 1));
        return ScreenPoint.fromClip(clip.x, clip.y, clip.z, clip.w, zeroToOne, width, height, x * x + y * y + z * z);
    }

    //? if forge {
    /*// ForgeGui replaces Gui.render without calling super.
    @SubscribeEvent
    public static void afterHud(RenderGuiEvent.Post event) {
        render(event.getGuiGraphics(), event.getPartialTick());
    }
    *///?}

    //? if >=26.1 {
    public static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
    //?} else if >=1.21.1 {
    //public static void render(GuiGraphics graphics, DeltaTracker delta) {
    //?} else {
    //public static void render(GuiGraphics graphics, float delta) {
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
        ticks = delta;
        MinecraftHud.renderAll(new MinecraftCanvas(graphics, client.font), graphics.guiWidth(), graphics.guiHeight(),
            theme -> new MinecraftUiHost(client, theme));
    }

    public static void reset() {
        language = null;
        camera = null;
        viewProjection = null;
        MinecraftHud.reset();
    }
}
