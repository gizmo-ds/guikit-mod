package dev.aika.guil.guikit.theme;

import dev.aika.guil.guikit.widget.MinecraftWidgets;
import dev.aika.guil.ui.Checkbox;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.Slider;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiTheme;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
//import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.6 {
import net.minecraft.client.renderer.RenderPipelines;
//?}
//? if >=1.21.2 && <1.21.6 {
//import net.minecraft.client.renderer.RenderType;
//?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
//import net.minecraft.resources.ResourceLocation;
//?}

/** A small vanilla resource-pack theme for GUIL's standard controls. */
public final class VanillaTheme {
    public static final UiTheme INSTANCE = UiTheme.DEFAULT.toBuilder()
        .textShadow(true)
        .disabledTextColor(0xFFA0A0A0)
        .controlBackground(0xFF000000)
        .controlBorder(0xFFA0A0A0)
        .controlFocusedBorder(0xFFFFFFFF)
        .focusOutlineColor(0xFFFFFFFF)
        .buttonPainter(VanillaTheme::paintButton)
        .checkboxPainter(VanillaTheme::paintCheckbox)
        .sliderPainter(VanillaTheme::paintSlider)
        .textAreaPainter(VanillaTheme::paintTextField)
        .dropdownButtonPainter(VanillaTheme::paintButton)
        .panelPainter(VanillaTheme::paintPanel)
        .build();

    //? if >=1.21 {
    //? if >=1.21.11 {
    private static final Identifier BUTTON = id("widget/button");
    private static final Identifier BUTTON_DISABLED = id("widget/button_disabled");
    private static final Identifier BUTTON_HIGHLIGHTED = id("widget/button_highlighted");
    private static final Identifier SLIDER = id("widget/slider");
    private static final Identifier SLIDER_HIGHLIGHTED = id("widget/slider_highlighted");
    private static final Identifier SLIDER_HANDLE = id("widget/slider_handle");
    private static final Identifier SLIDER_HANDLE_HIGHLIGHTED = id("widget/slider_handle_highlighted");
    private static final Identifier TEXT_FIELD = id("widget/text_field");
    private static final Identifier TEXT_FIELD_HIGHLIGHTED = id("widget/text_field_highlighted");
    private static final Identifier CHECKBOX = id("widget/checkbox");
    private static final Identifier CHECKBOX_HIGHLIGHTED = id("widget/checkbox_highlighted");
    private static final Identifier CHECKBOX_SELECTED = id("widget/checkbox_selected");
    private static final Identifier CHECKBOX_SELECTED_HIGHLIGHTED = id("widget/checkbox_selected_highlighted");
    //?} else {
    /*private static final ResourceLocation BUTTON = id("widget/button");
    private static final ResourceLocation BUTTON_DISABLED = id("widget/button_disabled");
    private static final ResourceLocation BUTTON_HIGHLIGHTED = id("widget/button_highlighted");
    private static final ResourceLocation SLIDER = id("widget/slider");
    private static final ResourceLocation SLIDER_HIGHLIGHTED = id("widget/slider_highlighted");
    private static final ResourceLocation SLIDER_HANDLE = id("widget/slider_handle");
    private static final ResourceLocation SLIDER_HANDLE_HIGHLIGHTED = id("widget/slider_handle_highlighted");
    private static final ResourceLocation TEXT_FIELD = id("widget/text_field");
    private static final ResourceLocation TEXT_FIELD_HIGHLIGHTED = id("widget/text_field_highlighted");
    private static final ResourceLocation CHECKBOX = id("widget/checkbox");
    private static final ResourceLocation CHECKBOX_HIGHLIGHTED = id("widget/checkbox_highlighted");
    private static final ResourceLocation CHECKBOX_SELECTED = id("widget/checkbox_selected");
    private static final ResourceLocation CHECKBOX_SELECTED_HIGHLIGHTED = id("widget/checkbox_selected_highlighted");
    *///?}
    //?}
    //? if <1.21 {
    /*private static final ResourceLocation LEGACY_CHECKBOX = java.util.Objects.requireNonNull(ResourceLocation.tryParse("textures/gui/checkbox.png"));
    private static final ResourceLocation LEGACY_SLIDER = java.util.Objects.requireNonNull(ResourceLocation.tryParse("textures/gui/slider.png"));
    *///?}

    private VanillaTheme() { }

    //? if >=1.21.11 {
    private static Identifier id(String path) {
        return Identifier.withDefaultNamespace(path);
    }
    //?} else if >=1.21 {
    /*private static ResourceLocation id(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }
    *///?}

    private static void paintButton(PaintContext context) {
        UiRect bounds = context.bounds();
        boolean highlighted = context.hovered() || context.focused();
        //? if >=1.21 {
        //? if >=1.21.11 {
        Identifier sprite;
        //?} else {
        /*ResourceLocation sprite;
        *///?}
        if (context.disabled()) sprite = BUTTON_DISABLED;
        else sprite = highlighted ? BUTTON_HIGHLIGHTED : BUTTON;
        sprite(context, sprite, bounds.left(), bounds.top(), bounds.width(), bounds.height());
        //?} else {
        /*legacyNineSlice(context, AbstractWidget.WIDGETS_LOCATION, bounds.left(), bounds.top(), bounds.width(), bounds.height(),
            20, 4, 200, 20, context.disabled() ? 46 : highlighted ? 86 : 66);
        *///?}
    }

    private static void paintTextField(PaintContext context) {
        UiRect bounds = context.bounds();
        //? if >=1.21 {
        sprite(context, context.focused() ? TEXT_FIELD_HIGHLIGHTED : TEXT_FIELD,
            bounds.left(), bounds.top(), bounds.width(), bounds.height());
        //?} else {
        /*int border = context.disabled() ? 0xFF3F3F3F : context.focused() ? 0xFFFFFFFF : 0xFFA0A0A0;
        context.canvas().fillRect(bounds.left(), bounds.top(), bounds.right(), bounds.bottom(), border);
        context.canvas().fillRect(bounds.left() + 1, bounds.top() + 1, bounds.right() - 1, bounds.bottom() - 1, 0xFF000000);
        *///?}
    }

    private static void paintSlider(PaintContext context) {
        if (!(context.node() instanceof Slider slider)) return;
        UiRect bounds = context.bounds();
        double ratio = slider.max() > slider.min()
            ? (slider.value() - slider.min()) / (slider.max() - slider.min()) : 0.0;
        int thumbX = bounds.left() + (int) (ratio * Math.max(0, bounds.width() - 8));
        //? if >=1.21 {
        sprite(context, context.focused() ? SLIDER_HIGHLIGHTED : SLIDER,
            bounds.left(), bounds.top(), bounds.width(), bounds.height());
        sprite(context, !context.disabled() && (context.hovered() || context.pressed()) ? SLIDER_HANDLE_HIGHLIGHTED : SLIDER_HANDLE,
            thumbX, bounds.top(), 8, bounds.height());
        //?} else {
        /*legacyNineSlice(context, LEGACY_SLIDER, bounds.left(), bounds.top(), bounds.width(), bounds.height(),
            20, 4, 200, 20, context.focused() ? 20 : 0);
        legacyNineSlice(context, LEGACY_SLIDER, thumbX, bounds.top(), 8, bounds.height(), 20, 4, 200, 20,
            !context.disabled() && (context.hovered() || context.pressed()) ? 60 : 40);
        *///?}
    }

    private static void paintCheckbox(PaintContext context) {
        if (!(context.node() instanceof Checkbox checkbox)) return;
        UiRect box = context.node().children().get(0).bounds();
        boolean checked = checkbox.checked();
        boolean highlighted = context.focused();
        //? if >=1.21 {
        //? if >=1.21.11 {
        Identifier sprite;
        //?} else {
        /*ResourceLocation sprite;
        *///?}
        if (checked) sprite = highlighted ? CHECKBOX_SELECTED_HIGHLIGHTED : CHECKBOX_SELECTED;
        else sprite = highlighted ? CHECKBOX_HIGHLIGHTED : CHECKBOX;
        sprite(context, sprite, box.left(), box.top(), box.width(), box.height());
        //?} else {
        /*legacyTexture(context, LEGACY_CHECKBOX, box.left(), box.top(), highlighted ? 20 : 0, checked ? 20 : 0,
            box.width(), box.height(), 64, 64);
        *///?}
    }

    private static void paintPanel(PaintContext context) {
        UiRect bounds = context.bounds();
        //? if >=26.1 {
        var graphics = context.canvas().unwrap(GuiGraphicsExtractor.class);
        //?} else {
        //var graphics = context.canvas().unwrap(GuiGraphics.class);
        //?}
        if (graphics == null) return;
        //? if >=1.21.6 {
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.MENU_BACKGROUND, bounds.left(), bounds.top(),
            0, 0, bounds.width(), bounds.height(), 32, 32, MinecraftWidgets.tint(context));
        //?} else if >=1.21.2 {
        /*graphics.blit(RenderType::guiTextured, Screen.MENU_BACKGROUND, bounds.left(), bounds.top(),
            0, 0, bounds.width(), bounds.height(), 32, 32);
        *///?} else if >=1.21 {
        /*graphics.blit(Screen.MENU_BACKGROUND, bounds.left(), bounds.top(), 0, 0, 0,
            bounds.width(), bounds.height(), 32, 32);
        *///?} else {
        /*graphics.blit(Screen.BACKGROUND_LOCATION, bounds.left(), bounds.top(), 0, 0, 0,
            bounds.width(), bounds.height(), 32, 32);
        *///?}
    }

    //? if >=1.21 {
    //? if >=1.21.11 {
    private static void sprite(PaintContext context, Identifier sprite, int x, int y, int width, int height) {
    //?} else {
    /*private static void sprite(PaintContext context, ResourceLocation sprite, int x, int y, int width, int height) {
    *///?}
        //? if >=26.1 {
        var graphics = context.canvas().unwrap(GuiGraphicsExtractor.class);
        //?} else {
        //var graphics = context.canvas().unwrap(GuiGraphics.class);
        //?}
        if (graphics == null) return;
        //? if >=1.21.6 {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, MinecraftWidgets.tint(context));
        //?} else if >=1.21.2 {
        /*graphics.blitSprite(RenderType::guiTextured, sprite, x, y, width, height, MinecraftWidgets.tint(context));
        *///?} else {
        /*graphics.setColor(1, 1, 1, (float) context.opacity());
        graphics.blitSprite(sprite, x, y, width, height);
        graphics.setColor(1, 1, 1, 1);
        *///?}
    }
    //?}

    //? if <1.21 {
    /*private static void legacyNineSlice(PaintContext context, ResourceLocation texture, int x, int y,
                                        int width, int height, int sliceWidth, int sliceHeight,
                                        int sourceWidth, int sourceHeight, int textureY) {
        var graphics = context.canvas().unwrap(GuiGraphics.class);
        if (graphics == null) return;
        graphics.setColor(1, 1, 1, (float) context.opacity());
        graphics.blitNineSliced(texture, x, y, width, height, sliceWidth, sliceHeight,
            sourceWidth, sourceHeight, 0, textureY);
        graphics.setColor(1, 1, 1, 1);
    }

    private static void legacyTexture(PaintContext context, ResourceLocation texture, int x, int y,
                                      float u, float v, int width, int height, int textureWidth, int textureHeight) {
        var graphics = context.canvas().unwrap(GuiGraphics.class);
        if (graphics == null) return;
        graphics.setColor(1, 1, 1, (float) context.opacity());
        graphics.blit(texture, x, y, width, height, u, v, 20, 20, textureWidth, textureHeight);
        graphics.setColor(1, 1, 1, 1);
    }
    *///?}
}
