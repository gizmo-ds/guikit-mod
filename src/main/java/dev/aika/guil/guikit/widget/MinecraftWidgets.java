package dev.aika.guil.guikit.widget;

import dev.aika.guil.ui.CustomNode;
import dev.aika.guil.ui.CustomPainter;
import dev.aika.guil.ui.HostTextNode;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.TooltipPainter;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiRect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else if >=1.21.6 {
//import net.minecraft.client.gui.Gui;
//?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
//import net.minecraft.client.gui.GuiGraphics;
//?}
//? if >=1.21.6 {
import net.minecraft.client.renderer.RenderPipelines;
//?}
//? if >=1.21.2 && <1.21.6 {
//import net.minecraft.client.renderer.RenderType;
//?}
//? if >=1.20.5 {
import net.minecraft.core.Holder;
//?}
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
//import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.UUID;

/** Small bridges between GUIL and Minecraft's native rendering. */
public final class MinecraftWidgets {
    private MinecraftWidgets() { }

    /** Creates text which retains component translation, styling, wrapping and vanilla font metrics. */
    public static HostTextNode text(Font font, Component component) {
        return Ui.hostText(new MinecraftText(font, component));
    }

    public static HostTextNode text(Component component) {
        return text(Minecraft.getInstance().font, component);
    }

    /** A flat player face including the outer skin layer. */
    public static CustomNode playerFace(AbstractClientPlayer player, int size) {
        return PlayerTextures.face(PlayerTextures.of(player), size);
    }

    /** Uses the client's current skin for this UUID, falling back to the default skin. */
    public static CustomNode playerFace(UUID uuid, int size) {
        return PlayerTextures.face(PlayerTextures.of(uuid), size);
    }

    /** Creates an orthographic head. Add {@link PlayerHead#node()} to the layout. */
    public static PlayerHead playerHead(AbstractClientPlayer player, int size) {
        return PlayerTextures.head(PlayerTextures.of(player), size);
    }

    /** Creates an orthographic head using the same skin lookup as {@link #playerFace(UUID, int)}. */
    public static PlayerHead playerHead(UUID uuid, int size) {
        return PlayerTextures.head(PlayerTextures.of(uuid), size);
    }

    /** Draws an ordinary texture region, scaled to the given size. */
    //? if >=1.21.11 {
    public static CustomNode texture(Identifier texture, int width, int height,
                                     float u, float v, int regionWidth, int regionHeight,
                                     int textureWidth, int textureHeight) {
    //?} else {
    /*public static CustomNode texture(ResourceLocation texture, int width, int height,
                                     float u, float v, int regionWidth, int regionHeight,
                                     int textureWidth, int textureHeight) {
    *///?}
        Objects.requireNonNull(texture, "texture must not be null");
        return sized(width, height, context -> {
            //? if >=26.1 {
            var graphics = context.canvas().unwrap(GuiGraphicsExtractor.class);
            //?} else {
            //var graphics = context.canvas().unwrap(GuiGraphics.class);
            //?}
            if (graphics == null) return;
            //? if >=1.21.6 {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, context.bounds().left(), context.bounds().top(),
                u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, tint(context));
            //?} else if >=1.21.2 {
            /*graphics.blit(RenderType::guiTextured, texture, context.bounds().left(), context.bounds().top(),
                u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, tint(context));
            *///?} else {
            /*graphics.blit(texture, context.bounds().left(), context.bounds().top(),
                width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
            *///?}
        });
    }

    /** Draws a texture whose file dimensions are used as its UV dimensions. */
    //? if >=1.21.11 {
    public static CustomNode texture(Identifier texture, int width, int height,
                                     float u, float v, int textureWidth, int textureHeight) {
    //?} else {
    /*public static CustomNode texture(ResourceLocation texture, int width, int height,
                                     float u, float v, int textureWidth, int textureHeight) {
    *///?}
        return texture(texture, width, height, u, v, width, height, textureWidth, textureHeight);
    }

    /** Draws the resource pack's effect icon without a frame, timer or visibility policy. */
    //? if >=1.20.5 {
    public static CustomNode effectIcon(Holder<MobEffect> effect, int size) {
    //?} else {
    //public static CustomNode effectIcon(MobEffect effect, int size) {
    //?}
        Objects.requireNonNull(effect, "effect must not be null");
        if (size <= 0) throw new IllegalArgumentException("size must be positive");
        return sized(size, size, context -> {
            //? if >=26.1 {
            var graphics = context.canvas().unwrap(GuiGraphicsExtractor.class);
            //?} else {
            //var graphics = context.canvas().unwrap(GuiGraphics.class);
            //?}
            if (graphics == null) return;
            UiRect box = context.bounds();
            //? if >=26.2 {
            var sprite = Hud.getMobEffectSprite(effect);
            //?} else if >=1.21.6 {
            //var sprite = Gui.getMobEffectSprite(effect);
            //?} else {
            //var sprite = Minecraft.getInstance().getMobEffectTextures().get(effect);
            //?}
            //? if >=1.21.6 {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, box.left(), box.top(), box.width(), box.height(), tint(context));
            //?} else if >=1.21.2 {
            //graphics.blitSprite(RenderType::guiTextured, sprite, box.left(), box.top(), box.width(), box.height());
            //?} else {
            //graphics.blit(box.left(), box.top(), 0, box.width(), box.height(), sprite);
            //?}
        });
    }

    /** A 16 by 16 item, including stack count, durability and cooldown decorations. */
    public static CustomNode item(ItemStack stack) {
        Objects.requireNonNull(stack, "stack must not be null");
        CustomNode item = sized(16, 16, context -> paintItem(context, stack));
        item.hostTooltip(tooltip(stack));
        return item;
    }

    /** Draws an item and all vanilla decorations into an existing custom painter. */
    public static void paintItem(PaintContext context, ItemStack stack) {
        UiRect bounds = context.bounds();
        Font font = Minecraft.getInstance().font;
        //? if >=26.1 {
        var graphics = context.canvas().unwrap(GuiGraphicsExtractor.class);
        if (graphics == null) return;
        graphics.item(stack, bounds.left(), bounds.top());
        graphics.itemDecorations(font, stack, bounds.left(), bounds.top());
        //?} else {
        /*var graphics = context.canvas().unwrap(GuiGraphics.class);
        if (graphics == null) return;
        graphics.renderItem(stack, bounds.left(), bounds.top());
        graphics.renderItemDecorations(font, stack, bounds.left(), bounds.top());
        *///?}
    }

    /** The full vanilla item tooltip, including tooltip images and component-provided styles. */
    public static TooltipPainter tooltip(ItemStack stack) {
        Objects.requireNonNull(stack, "stack must not be null");
        return (canvas, mouseX, mouseY) -> {
            Font font = Minecraft.getInstance().font;
            //? if >=26.1 {
            var graphics = canvas.unwrap(GuiGraphicsExtractor.class);
            //?} else {
            //var graphics = canvas.unwrap(GuiGraphics.class);
            //?}
            if (graphics == null) return;
            //? if >=1.21.6 {
            graphics.setTooltipForNextFrame(font, stack, mouseX, mouseY);
            //?} else {
            //graphics.renderTooltip(font, stack, mouseX, mouseY);
            //?}
        };
    }

    /** A vanilla text tooltip; use as {@code node.hostTooltip(MinecraftWidgets.tooltip(component))}. */
    public static TooltipPainter tooltip(Component component) {
        Objects.requireNonNull(component, "component must not be null");
        return (canvas, mouseX, mouseY) -> {
            Font font = Minecraft.getInstance().font;
            //? if >=26.1 {
            var graphics = canvas.unwrap(GuiGraphicsExtractor.class);
            //?} else {
            //var graphics = canvas.unwrap(GuiGraphics.class);
            //?}
            if (graphics == null) return;
            //? if >=1.21.6 {
            graphics.setTooltipForNextFrame(font, component, mouseX, mouseY);
            //?} else {
            //graphics.renderTooltip(font, component, mouseX, mouseY);
            //?}
        };
    }

    /** Wraps any native painter in a GUIL node with a fixed logical size. */
    public static CustomNode sized(int width, int height, CustomPainter painter) {
        return Ui.custom(painter).style(style -> style.size(width, height));
    }

    /** ARGB white tinted by GUIL's effective opacity, for native texture drawing. */
    public static int tint(PaintContext context) {
        return ((int) Math.round(Math.max(0.0, Math.min(1.0, context.opacity())) * 255.0) << 24) | 0x00FFFFFF;
    }
}
