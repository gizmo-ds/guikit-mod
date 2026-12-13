package dev.aika.guil.guikit.internal;

//? if <1.21.2 {
//import com.mojang.blaze3d.systems.RenderSystem;
//?}
import dev.aika.guil.guikit.render.RenderQuality;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.UiNode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
//import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Objects;

/** Draws GUIL in logical screen pixels. Custom painters can unwrap the native graphics object. */
public final class MinecraftCanvas implements PaintCanvas {
    //? if >=26.1 {
    private GuiGraphicsExtractor graphics;
    //?} else {
    //private GuiGraphics graphics;
    //?}
    private final Font font;
    private final Deque<Double> opacityStack = new ArrayDeque<>();
    private double opacity = 1.0;
    private IdentityHashMap<UiNode, MarkerTilt> markers;
    private MarkerTilt tilt;
    private RenderQuality quality = RenderQuality.NONE;
    private int offsetX, offsetY;
    private int textOffsetY;

    //? if >=26.1 {
    public MinecraftCanvas(GuiGraphicsExtractor graphics, Font font) {
    //?} else {
    //public MinecraftCanvas(GuiGraphics graphics, Font font) {
    //?}
        this.graphics = Objects.requireNonNull(graphics, "graphics must not be null");
        this.font = Objects.requireNonNull(font, "font must not be null");
    }

    //? if <1.21.2 {
    /*public static void withTint(float light, float alpha, Runnable paint) {
        float[] color = RenderSystem.getShaderColor().clone();
        boolean blend = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_BLEND);
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(light, light, light, alpha);
        try {
            paint.run();
        } finally {
            RenderSystem.setShaderColor(color[0], color[1], color[2], color[3]);
            if (blend) RenderSystem.enableBlend();
            else RenderSystem.disableBlend();
        }
    }
    *///?}

    @Override
    public <T> T unwrap(Class<T> type) {
        return type.isInstance(graphics) ? type.cast(graphics) : PaintCanvas.super.unwrap(type);
    }

    @Override
    public boolean supportsTransforms() {
        return true;
    }

    /** The HUD canvas lives for one frame. Only explicitly placed markers get a transform. */
    public void mark(UiNode node, MarkerTilt transform) {
        if (markers == null) markers = new IdentityHashMap<>();
        markers.put(node, transform);
    }

    public static void closeSurfaces() {
        //? if >=1.21.6 {
        SurfaceAtlas.closeAll();
        //?} else {
        //LegacySurface.close();
        //?}
    }

    /** Align shadowless glyphs without changing line spacing or the layout of controls. */
    public void textOffsetY(int pixels) { textOffsetY = pixels; }

    public int textOffsetY(boolean shadow) { return shadow ? 0 : textOffsetY; }

    public void quality(RenderQuality quality) {
        this.quality = Objects.requireNonNull(quality);
    }

    @Override
    public boolean interceptsSubtree(UiNode node) {
        return (quality != RenderQuality.NONE && node.parent().parent() == null && opacityStack.isEmpty())
            || (markers != null && tilt == null && markers.containsKey(node));
    }

    @Override
    public void paintSubtree(UiNode node, Runnable paint) {
        MarkerTilt transform = markers == null ? null : markers.get(node);
        if (quality != RenderQuality.NONE) {
            int scale = (int) Minecraft.getInstance().getWindow().getGuiScale();
            var area = SurfaceArea.of(node.visibleBounds(), transform, scale, quality);
            if (area != null) {
                MarkerTilt composite = quality == RenderQuality.LINEAR ? transform : null;
                MarkerTilt capture = quality == RenderQuality.LINEAR ? null : transform;
                //? if >=1.21.6 {
                var slot = SurfaceAtlas.reserve(area, graphics.guiWidth(), graphics.guiHeight());
                if (slot != null) {
                    var parent = graphics;
                    graphics = slot.graphics();
                    offsetX = slot.rect().left() - area.left();
                    offsetY = slot.rect().top() - area.top();
                    try {
                        graphics.pose().translate(offsetX, offsetY);
                        withTilt(capture, paint);
                    } finally {
                        graphics = parent;
                        offsetX = offsetY = 0;
                    }
                    withTilt(composite, () -> slot.composite((dev.aika.guil.guikit.mixin.SurfaceBlit) parent, area));
                    return;
                }
                //?} else {
                /*LegacySurface.draw(graphics, area, composite, () -> withTilt(capture, paint));
                return;
                *///?}
            }
        }
        withTilt(transform, paint);
    }

    private void withTilt(MarkerTilt transform, Runnable paint) {
        if (transform == null) {
            paint.run();
            return;
        }
        tilt = transform;
        // Apply this before GUIL's local translation and scale, in logical viewport pixels.
        //? if >=1.21.6 {
        graphics.pose().pushMatrix();
        graphics.pose().mul(new org.joml.Matrix3x2f((float) tilt.width(), (float) tilt.slope(),
            0, (float) tilt.height(), (float) tilt.dx(), (float) tilt.dy()));
        //?} else {
        /*graphics.pose().pushPose();
        graphics.pose().last().pose().mul(new org.joml.Matrix4f()
            .m00((float) tilt.width()).m01((float) tilt.slope()).m11((float) tilt.height())
            .m30((float) tilt.dx()).m31((float) tilt.dy()));
        *///?}
        try {
            paint.run();
        } finally {
            //? if >=1.21.6 {
            graphics.pose().popMatrix();
            //?} else {
            //graphics.pose().popPose();
            //?}
            tilt = null;
        }
    }

    @Override
    public void fillRect(int left, int top, int right, int bottom, int argb) {
        int color = applyOpacity(argb);
        if ((color >>> 24) != 0) graphics.fill(left, top, right, bottom, color);
    }

    @Override
    public void drawText(String text, int x, int y, int argb, boolean shadow) {
        y += textOffsetY(shadow);
        int color = textColor(argb);
        if ((color >>> 24) < 4) return;
        //? if >=26.1 {
        graphics.text(font, text, x, y, color, shadow);
        //?} else {
        //graphics.drawString(font, text, x, y, color, shadow);
        //?}
    }

    /** Draws a pre-ordered vanilla text run with the font used to measure it. */
    public void drawText(Font textFont, FormattedCharSequence text, int x, int y, int argb, boolean shadow) {
        int color = textColor(argb);
        if ((color >>> 24) < 4) return;
        //? if >=26.1 {
        graphics.text(textFont, text, x, y, color, shadow);
        //?} else {
        //graphics.drawString(textFont, text, x, y, color, shadow);
        //?}
    }

    @Override
    public void pushClip(int left, int top, int right, int bottom) {
        //? if <1.21.6 {
        /*var rect = tilt == null ? new dev.aika.guil.ui.UiRect(left, top, right, bottom) : tilt.clip(left, top, right, bottom);
        if (LegacySurface.clip(graphics, rect)) return;
        *///?}
        // GUIL has already transformed clips into viewport coordinates. Newer clients apply the pose again.
        //? if >=1.21.6 {
        graphics.pose().pushMatrix();
        graphics.pose().identity().translate(offsetX, offsetY);
        //?} else if >=1.21.2 {
        /*graphics.pose().pushPose();
        graphics.pose().setIdentity();
        *///?}
        if (tilt == null) {
            graphics.enableScissor(left, top, right, bottom);
        } else {
            var clip = tilt.clip(left, top, right, bottom);
            graphics.enableScissor(clip.left(), clip.top(), clip.right(), clip.bottom());
        }
        //? if >=1.21.6 {
        graphics.pose().popMatrix();
        //?} else if >=1.21.2 {
        //graphics.pose().popPose();
        //?}
    }

    @Override
    public void popClip() {
        //? if <1.21.6 {
        //if (LegacySurface.clip(graphics, null)) return;
        //?}
        graphics.disableScissor();
    }

    @Override
    public void pushLayer(int index, int count) {
        //? if >=1.21.6 {
        graphics.nextStratum();
        //?} else {
        /*graphics.flush();
        graphics.pose().pushPose();
        // Vanilla tooltips use z=400. Compress each depth interval in very deep stacks.
        double spacing = Math.min(512.0, 8192.0 / count);
        graphics.pose().translate(0, 0, 512.0 + (index - 1) * spacing);
        if (spacing < 512.0) graphics.pose().scale(1.0F, 1.0F, (float) (spacing / 512.0));
        *///?}
    }

    @Override
    public void popLayer() {
        //? if <1.21.6 {
        /*try {
            graphics.flush();
        } finally {
            graphics.pose().popPose();
        }
        *///?}
    }

    @Override
    public void pushTransform(double translateX, double translateY, double scale, double opacity) {
        //? if >=1.21.6 {
        graphics.pose().pushMatrix();
        graphics.pose().translate((float) translateX, (float) translateY);
        graphics.pose().scale((float) scale);
        //?} else {
        /*graphics.pose().pushPose();
        graphics.pose().translate(translateX, translateY, 0);
        graphics.pose().scale((float) scale, (float) scale, 1.0F);
        *///?}
        opacityStack.push(this.opacity);
        this.opacity = Math.max(0.0, Math.min(1.0, this.opacity * opacity));
    }

    @Override
    public void popTransform() {
        //? if >=1.21.6 {
        graphics.pose().popMatrix();
        //?} else {
        //graphics.pose().popPose();
        //?}
        opacity = opacityStack.pop();
    }

    private int textColor(int argb) {
        // Vanilla Font interprets alpha below 4 as an implicit opaque color.
        if ((argb >>> 24) < 4) argb |= 0xFF000000;
        return applyOpacity(argb);
    }

    private int applyOpacity(int argb) {
        int scaled = (int) Math.round((argb >>> 24) * opacity);
        return (scaled << 24) | (argb & 0x00FFFFFF);
    }
}
