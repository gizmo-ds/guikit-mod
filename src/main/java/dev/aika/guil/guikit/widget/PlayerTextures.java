package dev.aika.guil.guikit.widget;

import dev.aika.guil.ui.CustomNode;
import dev.aika.guil.ui.CustomPainter;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
*///?}
//? if <1.21.2 {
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
