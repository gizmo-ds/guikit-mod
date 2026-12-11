package dev.aika.guil.guikit.internal;

import dev.aika.guil.ui.PaintCanvas;
import net.minecraft.client.gui.Font;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
//import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/** Draws GUIL in logical screen pixels. Custom painters can unwrap the native graphics object. */
public final class MinecraftCanvas implements PaintCanvas {
    //? if >=26.1 {
    private final GuiGraphicsExtractor graphics;
    //?} else {
    //private final GuiGraphics graphics;
    //?}
    private final Font font;
    private final Deque<Double> opacityStack = new ArrayDeque<>();
    private double opacity = 1.0;

    //? if >=26.1 {
    public MinecraftCanvas(GuiGraphicsExtractor graphics, Font font) {
    //?} else {
    //public MinecraftCanvas(GuiGraphics graphics, Font font) {
    //?}
        this.graphics = Objects.requireNonNull(graphics, "graphics must not be null");
        this.font = Objects.requireNonNull(font, "font must not be null");
    }

    @Override
    public <T> T unwrap(Class<T> type) {
        return type.isInstance(graphics) ? type.cast(graphics) : PaintCanvas.super.unwrap(type);
    }

    @Override
    public boolean supportsTransforms() {
        return true;
    }

    @Override
    public void fillRect(int left, int top, int right, int bottom, int argb) {
        int color = applyOpacity(argb);
        if ((color >>> 24) != 0) graphics.fill(left, top, right, bottom, color);
    }

    @Override
    public void drawText(String text, int x, int y, int argb) {
        drawText(text, x, y, argb, false);
    }

    @Override
    public void drawText(String text, int x, int y, int argb, boolean shadow) {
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
        // GUIL has already transformed clips into viewport coordinates. Newer clients apply the pose again.
        //? if >=1.21.6 {
        graphics.pose().pushMatrix();
        graphics.pose().identity();
        //?} else if >=1.21.2 {
        /*graphics.pose().pushPose();
        graphics.pose().setIdentity();
        *///?}
        graphics.enableScissor(left, top, right, bottom);
        //? if >=1.21.6 {
        graphics.pose().popMatrix();
        //?} else if >=1.21.2 {
        //graphics.pose().popPose();
        //?}
    }

    @Override
    public void popClip() {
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
