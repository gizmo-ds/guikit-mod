package dev.aika.guil.guikit.widget;

import dev.aika.guil.ui.CustomNode;
import dev.aika.guil.ui.CustomPainter;
import dev.aika.guil.ui.PaintContext;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
*///?}
//? if >=1.21.6 {
import net.minecraft.client.renderer.RenderPipelines;
//?} else if >=1.21.2 {
//import net.minecraft.client.renderer.RenderType;
//?} else {
//import com.mojang.blaze3d.systems.RenderSystem;
//?}
import net.minecraft.client.player.AbstractClientPlayer;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ResolvableProfile;
//?} else {
/*import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
*///?}

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

final class PlayerTextures {
    private PlayerTextures() { }

    //? if >=1.21.11 {
    static CustomNode face(Supplier<Identifier> texture, int size) {
    //?} else {
    //static CustomNode face(Supplier<ResourceLocation> texture, int size) {
    //?}
        if (size <= 0) throw new IllegalArgumentException("size must be positive");
        return MinecraftWidgets.sized(size, size, CustomPainter.clipped(context -> {
            var bounds = context.bounds();
            int side = Math.min(bounds.width(), bounds.height());
            int x = bounds.left() + (bounds.width() - side) / 2;
            int y = bounds.top() + (bounds.height() - side) / 2;
            //? if >=26.1 {
            var graphics = context.canvas().unwrap(GuiGraphicsExtractor.class);
            //?} else {
            //var graphics = context.canvas().unwrap(GuiGraphics.class);
            //?}
            if (graphics == null) return;
            //? if >=26.1 {
            PlayerFaceExtractor.extractRenderState(graphics, texture.get(), x, y, side, true, false, MinecraftWidgets.tint(context));
            //?} else if >=1.21.2 {
            //PlayerFaceRenderer.draw(graphics, texture.get(), x, y, side, true, false, MinecraftWidgets.tint(context));
            //?} else {
            //withTint(1, (float) context.opacity(), () -> PlayerFaceRenderer.draw(graphics, texture.get(), x, y, side));
            //?}
        }));
    }

    //? if >=1.21.11 {
    static PlayerHead head(Supplier<Identifier> texture, int size) {
    //?} else {
    //static PlayerHead head(Supplier<ResourceLocation> texture, int size) {
    //?}
        return new PlayerHead(size, (context, projection, yaw, pitch, hat) ->
            paintHead(context, texture.get(), projection, yaw, pitch, hat));
    }

    //? if >=1.21.11 {
    private static void paintHead(PaintContext context, Identifier texture, HeadProjection projection,
    //?} else {
    //private static void paintHead(PaintContext context, ResourceLocation texture, HeadProjection projection,
    //?}
                                  double yaw, double pitch, boolean hat) {
        //? if >=26.1 {
        var graphics = context.canvas().unwrap(GuiGraphicsExtractor.class);
        //?} else {
        //var graphics = context.canvas().unwrap(GuiGraphics.class);
        //?}
        if (graphics == null) return;
        var pose = graphics.pose();
        HeadProjection.Painter painter = (u, v, x, y, ux, uy, vx, vy, color) -> {
            // Map a unit GUI quad to the projected face, retaining the parent pose and scissor.
            //? if >=1.21.6 {
            pose.pushMatrix();
            try {
                pose.mul(new org.joml.Matrix3x2f(ux, uy, vx, vy, x, y));
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, u, v, 1, 1, 8, 8, 64, 64, color);
            } finally {
                pose.popMatrix();
            }
            //?} else {
            /*pose.pushPose();
            try {
                pose.last().pose().mul(new org.joml.Matrix4f().m00(ux).m01(uy).m10(vx).m11(vy).m30(x).m31(y));
                //? if >=1.21.2 {
                graphics.blit(RenderType::guiTextured, texture, 0, 0, u, v, 1, 1, 8, 8, 64, 64, color);
                //?} else {
                //float light = (color & 255) / 255f;
                //RenderSystem.setShaderColor(light, light, light, (float) context.opacity());
                //graphics.blit(texture, 0, 0, 1, 1, (float) u, (float) v, 8, 8, 64, 64);
                //?}
            } finally {
                pose.popPose();
            }
            *///?}
        };
        //? if >=1.21.2 {
        projection.paint(context.bounds(), yaw, pitch, hat, context.opacity(), painter);
        //?} else {
        //withTint(1, (float) context.opacity(), () -> projection.paint(context.bounds(), yaw, pitch, hat, context.opacity(), painter));
        //?}
    }

    //? if <1.21.2 {
    /*static void withTint(float light, float alpha, Runnable paint) {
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

    //? if >=1.21.11 {
    static Supplier<Identifier> of(AbstractClientPlayer player) {
    //?} else {
    //static Supplier<ResourceLocation> of(AbstractClientPlayer player) {
    //?}
        Objects.requireNonNull(player, "player must not be null");
        //? if >=1.21.11 {
        return () -> player.getSkin().body().texturePath();
        //?} else if >=1.21.1 {
        //return () -> player.getSkin().texture();
        //?} else {
        //return player::getSkinTextureLocation;
        //?}
    }

    //? if >=1.21.11 {
    static Supplier<Identifier> of(UUID uuid) {
    //?} else {
    //static Supplier<ResourceLocation> of(UUID uuid) {
    //?}
        Objects.requireNonNull(uuid, "uuid must not be null");
        //? if >=1.21.11 {
        var profile = ResolvableProfile.createUnresolved(uuid);
        //?}
        return () -> {
            var minecraft = Minecraft.getInstance();
            var connection = minecraft.getConnection();
            var info = connection == null ? null : connection.getPlayerInfo(uuid);
            //? if >=1.21.11 {
            var skin = info != null ? info.getSkin() : minecraft.playerSkinRenderCache().getOrDefault(profile).playerSkin();
            return skin.body().texturePath();
            //?} else if >=1.21.1 {
            //return (info != null ? info.getSkin() : DefaultPlayerSkin.get(uuid)).texture();
            //?} else {
            //return info != null ? info.getSkinLocation() : DefaultPlayerSkin.getDefaultSkin(uuid);
            //?}
        };
    }
}
