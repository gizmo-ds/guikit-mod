package dev.aika.guil.guikit.internal;

//? if <1.21.6 {
/*import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.aika.guil.ui.UiRect;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix4f;

import java.util.ArrayDeque;
import java.util.Deque;

import static org.lwjgl.opengl.GL30.*;

// Immediate-mode clients reuse a scratch texture as soon as a panel has been composited.
public final class LegacySurface {
    private static final float[] CLEAR_COLOR = {0, 0, 0, 0};
    private static final float[] CLEAR_DEPTH = {1};
    private static TextureTarget color, half;
    private static final Deque<UiRect> clips = new ArrayDeque<>();
    private static SurfaceArea active;

    //? if >=1.21.2 {
    public static TextureTarget current() {
        return active == null ? null : color;
    }
    //?}

    static void draw(GuiGraphics graphics, SurfaceArea area, MarkerTilt composite, Runnable paint) {
        graphics.flush();
        int density = area.scale() * area.samples();
        int w = area.width() * density, h = area.height() * density;
        int output = glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
        int input = glGetInteger(GL_READ_FRAMEBUFFER_BINDING);
        int[] viewport = new int[4];
        glGetIntegerv(GL_VIEWPORT, viewport);
        var projection = RenderSystem.getProjectionMatrix();
        //? if >=1.21.2 {
        var sorting = RenderSystem.getProjectionType();
        //?} else {
        //var sorting = RenderSystem.getVertexSorting();
        //?}
        // Push once so popping restores the caller's scissor, including the GUI viewport clip.
        graphics.enableScissor(0, 0, graphics.guiWidth(), graphics.guiHeight());
        try {
            RenderSystem.disableScissor();
            color = ensure(color, w, h);
            if (area.samples() == 4) half = ensure(half, w / 2, h / 2);
            color.bindWrite(false);
            RenderSystem.viewport(0, 0, w, h);
            RenderSystem.enableScissor(0, 0, w, h);
            glClearBufferfv(GL_COLOR, 0, CLEAR_COLOR);
            glClearBufferfv(GL_DEPTH, 0, CLEAR_DEPTH);
            // Preserve the caller's depth range and map the panel's GUI coordinates to this viewport.
            var crop = new Matrix4f(projection).m00(2f / area.width()).m11(-2f / area.height())
                .m30(-1 - 2f * area.left() / area.width()).m31(1 + 2f * area.top() / area.height());
            RenderSystem.setProjectionMatrix(crop, sorting);
            active = area;
            clips.push(new UiRect(area.left(), area.top(), area.left() + area.width(), area.top() + area.height()));
            try {
                paint.run();
            } finally {
                graphics.flush();
            }
            if (area.samples() == 4) {
                RenderSystem.disableScissor();
                GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, half.frameBufferId);
                GlStateManager._glBlitFrameBuffer(0, 0, w, h, 0, 0, w / 2, h / 2, GL_COLOR_BUFFER_BIT, GL_LINEAR);
            }
        } finally {
            active = null;
            clips.clear();
            RenderSystem.setProjectionMatrix(projection, sorting);
            GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, input);
            GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, output);
            RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
            graphics.disableScissor();
        }
        if (area.samples() == 4) blit(half, area, null, w / 2, h / 2);
        else blit(color, area, composite, w, h);
    }

    static boolean clip(GuiGraphics graphics, UiRect rect) {
        if (active == null) return false;
        graphics.flush();
        if (rect == null) clips.pop();
        else clips.push(clips.element().intersect(rect));
        var bounds = clips.element();
        int density = active.scale() * active.samples();
        RenderSystem.enableScissor((bounds.left() - active.left()) * density,
            (active.top() + active.height() - bounds.bottom()) * density,
            bounds.width() * density, bounds.height() * density);
        return true;
    }

    private static TextureTarget ensure(TextureTarget old, int width, int height) {
        if (old != null) {
            if (old.width >= width && old.height >= height) return old;
            width = Math.max(width, old.width);
            height = Math.max(height, old.height);
            old.destroyBuffers();
        }
        //? if >=1.21.2 {
        var target = new TextureTarget(width, height, true);
        //?} else {
        //var target = new TextureTarget(width, height, true, net.minecraft.client.Minecraft.ON_OSX);
        //?}
        target.setFilterMode(GL_LINEAR);
        return target;
    }

    private static void blit(TextureTarget target, SurfaceArea area, MarkerTilt tilt, int width, int height) {
        int left = area.left(), top = area.top(), right = left + area.width(), bottom = top + area.height();
        float u = (float) width / target.width, v = (float) height / target.height;
        var pose = new Matrix4f();
        if (tilt != null) pose.m00((float) tilt.width()).m01((float) tilt.slope()).m11((float) tilt.height())
            .m30((float) tilt.dx()).m31((float) tilt.dy());
        int previous = RenderSystem.getShaderTexture(0);
        var shader = RenderSystem.getShader();
        boolean depth = glIsEnabled(GL_DEPTH_TEST), blend = glIsEnabled(GL_BLEND);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GL_ONE, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
        try {
            RenderSystem.setShaderTexture(0, target.getColorTextureId());
            //? if >=1.21.2 {
            RenderSystem.setShader(net.minecraft.client.renderer.CoreShaders.POSITION_TEX);
            //?} else {
            //RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexShader);
            //?}
            //? if >=1.21.1 {
            var buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            buffer.addVertex(pose, left, top, 0).setUv(0, v);
            buffer.addVertex(pose, left, bottom, 0).setUv(0, 0);
            buffer.addVertex(pose, right, bottom, 0).setUv(u, 0);
            buffer.addVertex(pose, right, top, 0).setUv(u, v);
            BufferUploader.drawWithShader(buffer.buildOrThrow());
            //?} else {
            //var buffer = Tesselator.getInstance().getBuilder();
            //buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            //buffer.vertex(pose, left, top, 0).uv(0, v).endVertex();
            //buffer.vertex(pose, left, bottom, 0).uv(0, 0).endVertex();
            //buffer.vertex(pose, right, bottom, 0).uv(u, 0).endVertex();
            //buffer.vertex(pose, right, top, 0).uv(u, v).endVertex();
            //BufferUploader.drawWithShader(buffer.end());
            //?}
        } finally {
            //? if >=1.21.2 {
            RenderSystem.setShader(shader);
            //?} else {
            //RenderSystem.setShader(() -> shader);
            //?}
            RenderSystem.setShaderTexture(0, previous);
            RenderSystem.defaultBlendFunc();
            if (!blend) RenderSystem.disableBlend();
            if (depth) RenderSystem.enableDepthTest();
        }
    }

    static void close() {
        if (color != null) color.destroyBuffers();
        if (half != null) half.destroyBuffers();
        color = half = null;
    }
}
*///?}
