package dev.aika.guil.guikit.theme;

import dev.aika.guil.graph.Graph;
import dev.aika.guil.graph.GraphMetrics;
import dev.aika.guil.graph.GraphPaintContext;
import dev.aika.guil.graph.GraphTheme;
import dev.aika.guil.graph.NodeType;
import dev.aika.guil.graph.WirePath;
import dev.aika.guil.graph.WireStyle;
import dev.aika.guil.ui.UiRect;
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
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
//import net.minecraft.resources.ResourceLocation;
//?}

import static dev.aika.guil.guikit.theme.VanillaDraw.*;

/** Inventory-style node cards on the vanilla advancement background. */
public final class VanillaGraphTheme {
    private static final int HEADER = 0xFFD2D2D2;
    private static final int GROOVE = 0xFF767676;
    private static final int PARAMETERS = 0xFFB8B8B8;

    private VanillaGraphTheme() {}

    /** Use with GraphEditor.builder(graph).theme(...). Override individual painters with toBuilder(). */
    public static GraphTheme create() {
        return GraphTheme.builder()
            .metrics(GraphMetrics.builder().borderWidth(4).build())
            .canvasPainter(StoneBackground::paint)
            .nodePainter((ctx, node, collapsed) -> panel(ctx.canvas(), ctx.bounds()))
            .headerPainter(VanillaGraphTheme::header)
            .togglePainter(VanillaGraphTheme::toggle)
            .parametersPainter((ctx, node, collapsed) -> parameters(ctx))
            .portPainter(VanillaGraphTheme::port)
            .titleColor(TEXT).labelColor(TEXT).textShadow(false)
            .wire(WireStyle.builder().path(WirePath.ORTHOGONAL).outline(1, BORDER).build())
            .build();
    }

    private static boolean hasBody(NodeType type, boolean collapsed) {
        if (collapsed) return type.collapseMode() == NodeType.CollapseMode.PORTS && !type.ports().isEmpty();
        return !type.ports().isEmpty() || !type.parameters().isEmpty();
    }

    private static void header(GraphPaintContext ctx, Graph.Node node, boolean collapsed) {
        var c = ctx.canvas();
        var r = ctx.bounds();
        int bottom = r.bottom();
        if (hasBody(node.type(), collapsed)) {
            bottom -= 2;
            c.fillRect(r.left(), bottom, r.right(), bottom + 1, GROOVE);
            c.fillRect(r.left(), bottom + 1, r.right(), bottom + 2, WHITE);
        }
        int top = r.top();
        if (bottom > top && r.width() > 3) {
            c.fillRect(r.left() + 3, top, r.right(), bottom, ctx.hovered() ? HOVER : HEADER);
            c.fillRect(r.left(), top, r.left() + 3, bottom, node.type().color());
        }
    }

    private static void parameters(GraphPaintContext ctx) {
        var r = ctx.bounds();
        if (r.height() <= 3) return;
        well(ctx.canvas(), new UiRect(r.left(), r.top() + 3, r.right(), r.bottom()), PARAMETERS);
    }

    private static void toggle(GraphPaintContext ctx, Graph.Node node, boolean collapsed) {
        var c = ctx.canvas();
        var r = ctx.bounds();
        int x = r.left() + r.width() / 2;
        int y = r.top() + (r.height() - (hasBody(node.type(), collapsed) ? 2 : 0)) / 2;
        var button = new UiRect(x - 8, y - 8, x + 8, y + 8);
        if (ctx.pressed()) {
            bevel(c, button, PRESS, true, BORDER);
        } else if (ctx.hovered()) {
            bevel(c, button, HOVER, false, SLOT_DARK, WHITE, HOVER_SHADE);
        } else {
            bevel(c, button, FACE, false, SLOT_DARK);
        }
        if (ctx.focusVisible()) {
            dottedOutline(c, inset(button, 2), TEXT);
        }
        // Crisp 4px-deep solid pixel triangle (▶ when collapsed, ▼ when expanded)
        for (int i = 0; i < 4; i++) {
            int span = 3 - i;
            if (collapsed) {
                c.fillRect(x - 1 + i, y - span, x + i, y + span + 1, TEXT);
            } else {
                c.fillRect(x - span, y - 1 + i, x + span + 1, y + i, TEXT);
            }
        }
    }

    private static void port(GraphPaintContext ctx, NodeType.Port port, boolean connected) {
        var c = ctx.canvas();
        var r = ctx.bounds();
        int x = r.left() + r.width() / 2, y = r.top() + r.height() / 2;
        if (ctx.hovered()) {
            outline(c, new UiRect(x - 7, y - 7, x + 7, y + 7), WHITE);
        }
        var socket = new UiRect(x - 6, y - 6, x + 6, y + 6);
        bevel(c, socket, port.type().color(), !connected, BORDER);
        if (!connected) c.fillRect(x - 2, y - 2, x + 2, y + 2, TEXT);
    }

    private static final class StoneBackground {
        private static final String PATH = "textures/gui/advancements/backgrounds/stone.png";
        //? if >=1.21.11 {
        private static final Identifier STONE = Identifier.withDefaultNamespace(PATH);
        //?} else if >=1.21 {
        //private static final ResourceLocation STONE = ResourceLocation.withDefaultNamespace(PATH);
        //?} else {
        //private static final ResourceLocation STONE = java.util.Objects.requireNonNull(ResourceLocation.tryParse(PATH));
        //?}

        private static void paint(GraphPaintContext ctx, GraphTheme.Viewport view) {
            var box = ctx.bounds();
            //? if >=26.1 {
            var graphics = ctx.canvas().unwrap(GuiGraphicsExtractor.class);
            //?} else {
            //var graphics = ctx.canvas().unwrap(GuiGraphics.class);
            //?}
            if (graphics == null) {
                ctx.canvas().fillRect(box.left(), box.top(), box.right(), box.bottom(), 0xFF333333);
                return;
            }
            int tile = Math.max(1, (int) Math.round(16 * view.zoom()));
            float u = (float) (-view.panX() % tile), v = (float) (-view.panY() % tile);
            //? if >=1.21.2 {
            int tint = ((int) Math.round(ctx.opacity() * 255) << 24) | 0x666666;
            //?}
            //? if >=1.21.6 {
            graphics.blit(RenderPipelines.GUI_TEXTURED, STONE, box.left(), box.top(), u, v,
                box.width(), box.height(), tile, tile, tint);
            //?} else if >=1.21.2 {
            /*graphics.blit(RenderType::guiTextured, STONE, box.left(), box.top(), u, v,
                box.width(), box.height(), tile, tile, tint);
            *///?} else {
            /*graphics.setColor(0.4f, 0.4f, 0.4f, (float) ctx.opacity());
            try {
                graphics.blit(STONE, box.left(), box.top(), u, v, box.width(), box.height(), tile, tile);
            } finally {
                graphics.setColor(1, 1, 1, 1);
            }
            *///?}
        }
    }
}
