package dev.aika.guil.guikit.internal;

//? if >=1.21.6 {
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
//? if >=26.3 {
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.FilterMode;
//?} else {
//import com.mojang.blaze3d.textures.FilterMode;
//?}
//? if >=26.2 && <26.3 {
//import com.mojang.blaze3d.GpuFormat;
//?}
import dev.aika.guil.guikit.mixin.SurfaceBlit;
import dev.aika.guil.ui.UiRect;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.GuiRenderState;
*///?}
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.RenderPipelines;

import java.util.function.Consumer;
import java.util.function.Function;

/** A batch per sampling rate. The main GUI holds references to the views until its draw pass. */
public final class SurfaceAtlas {
    private static final SurfaceAtlas[] BATCHES = new SurfaceAtlas[3];
    private static SurfaceAtlas active;
    private final GuiRenderState state = new GuiRenderState();
    private final SurfaceLayout layout;
    private final int density;
    private final TextureTarget color, half;
    private GuiRenderer renderer;
    private boolean queued;
    private int unusedFrames;
    private Pass pass;

    private SurfaceAtlas(int width, int height, int density, boolean reduce) {
        layout = new SurfaceLayout(width, height);
        this.density = density;
        color = texture(width * density, height * density);
        half = reduce ? texture(color.width / 2, color.height / 2) : null;
    }

    private static TextureTarget texture(int width, int height) {
        //? if >=26.3 {
        return new TextureTarget("GUIKit", width, height, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
        //?} else if >=26.2 {
        //return new TextureTarget("GUIKit", width, height, true, GpuFormat.RGBA8_UNORM);
        //?} else {
        //return new TextureTarget("GUIKit", width, height, true);
        //?}
    }

    static Slot reserve(SurfaceArea area, int screenWidth, int screenHeight) {
        int index = Integer.numberOfTrailingZeros(area.samples());
        int density = area.scale() * area.samples();
        // Vanilla bounds scissor stacks to the GUI viewport even on an independent extractor.
        int width = Math.min(SurfaceArea.LIMIT / density, screenWidth);
        int height = Math.min(SurfaceArea.LIMIT / density, screenHeight);
        if (area.width() > width || area.height() > height) return null;
        var atlas = BATCHES[index];
        if (atlas == null || atlas.density != density || atlas.layout.width != width || atlas.layout.height != height) {
            if (atlas != null) {
                if (atlas.queued) return null;
                atlas.close();
            }
            atlas = BATCHES[index] = new SurfaceAtlas(width, height, density, area.samples() == 4);
        }
        var slot = atlas.layout.reserve(area.width(), area.height());
        if (slot == null) return null;
        atlas.queued = true;
        return new Slot(atlas, slot);
    }

    record Slot(SurfaceAtlas atlas, UiRect rect) {
        //? if >=26.1 {
        GuiGraphicsExtractor graphics() {
            var graphics = new GuiGraphicsExtractor(Minecraft.getInstance(), atlas.state, 0, 0);
        //?} else {
        /*GuiGraphics graphics() {
            var graphics = new GuiGraphics(Minecraft.getInstance(), atlas.state, 0, 0);
        *///?}
            graphics.enableScissor(rect.left(), rect.top(), rect.right(), rect.bottom());
            return graphics;
        }

        void composite(SurfaceBlit output, SurfaceArea area) {
            var target = atlas.half == null ? atlas.color : atlas.half;
            float w = atlas.layout.width, h = atlas.layout.height;
            blit(output, target, area.left(), area.top(), area.left() + area.width(), area.top() + area.height(),
                rect.left() / w, rect.right() / w, 1 - rect.top() / h, 1 - rect.bottom() / h);
        }
    }

    private static void blit(SurfaceBlit output, TextureTarget source, int x0, int y0, int x1, int y1,
                             float u0, float u1, float v0, float v1) {
        output.guikit$blit(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, source.getColorTextureView(),
            RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR), x0, y0, x1, y1, u0, u1, v0, v1, -1);
    }

    public record Pass(TextureTarget target, int scale) { }

    public static Pass current(Object renderer) {
        return active != null && active.renderer == renderer ? active.pass : null;
    }

    public static void flush(Function<GuiRenderState, GuiRenderer> factory, Consumer<GuiRenderer> draw) {
        if (active != null) return;
        for (int i = 0; i < BATCHES.length; i++) {
            var batch = BATCHES[i];
            if (batch == null) continue;
            if (!batch.queued) {
                if (++batch.unusedFrames == 60) {
                    batch.close();
                    BATCHES[i] = null;
                }
                continue;
            }
            active = batch;
            RenderSystem.backupProjectionMatrix();
            try {
                if (batch.renderer == null) batch.renderer = factory.apply(batch.state);
                batch.draw(draw, batch.color, batch.density);
                if (batch.half != null) {
                    // A bilinear sample covers only 2x2 texels, even at 4x minification.
                    //? if >=26.1 {
                    var graphics = new GuiGraphicsExtractor(Minecraft.getInstance(), batch.state, 0, 0);
                    //?} else {
                    //var graphics = new GuiGraphics(Minecraft.getInstance(), batch.state, 0, 0);
                    //?}
                    blit((SurfaceBlit) graphics, batch.color, 0, 0, batch.layout.width, batch.layout.height, 0, 1, 1, 0);
                    batch.draw(draw, batch.half, batch.density / 2);
                }
            } finally {
                RenderSystem.restoreProjectionMatrix();
                active = null;
                batch.queued = false;
                batch.unusedFrames = 0;
                batch.layout.reset();
            }
        }
    }

    private void draw(Consumer<GuiRenderer> draw, TextureTarget target, int scale) {
        pass = new Pass(target, scale);
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(
            //? if >=26.2 {
            target.getColorTexture(), GuiRenderer.CLEAR_COLOR, target.getDepthTexture(), 0.0);
            //?} else {
            //target.getColorTexture(), 0, target.getDepthTexture(), 1.0);
            //?}
        draw.accept(renderer);
        //? if >=26.1 {
        renderer.endFrame();
        //?} else {
        //renderer.incrementFrameNumber();
        //?}
    }

    private void close() {
        if (renderer != null) renderer.close();
        color.destroyBuffers();
        if (half != null) half.destroyBuffers();
    }

    public static void closeAll() {
        for (int i = 0; i < BATCHES.length; i++) {
            if (BATCHES[i] != null) BATCHES[i].close();
            BATCHES[i] = null;
        }
    }
}
//?}
