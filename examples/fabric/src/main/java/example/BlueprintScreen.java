package example;

import dev.aika.guil.Align;
import dev.aika.guil.Justify;
import dev.aika.guil.graph.Graph;
import dev.aika.guil.graph.GraphEditor;
import dev.aika.guil.graph.NodeType;
import dev.aika.guil.graph.NodeType.Parameter;
import dev.aika.guil.graph.NodeType.PortType;
import dev.aika.guil.guikit.screen.MinecraftScreen;
import dev.aika.guil.guikit.theme.TerminalGraphTheme;
import dev.aika.guil.guikit.theme.TerminalTheme;
import dev.aika.guil.guikit.theme.VanillaGraphTheme;
import dev.aika.guil.guikit.widget.MinecraftWidgets;
import dev.aika.guil.ui.CustomPainter;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.TextNode;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiTheme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** An editable example graph. The nodes describe a low-health alert without running it. */
final class BlueprintScreen extends MinecraftScreen {
    private static final int HEADER = 32, FOOTER = 26;
    private static final int RED = 0xFFFF5252, GREEN = 0xFF55E879;
    private static final Identifier CONTAINER = Identifier.withDefaultNamespace("hud/heart/container");
    private static final Identifier HEART = Identifier.withDefaultNamespace("hud/heart/full");
    private static final PortType NUMBER = new PortType("number", RED, BlueprintScreen::heart);
    private static final PortType FLAG = new PortType("flag", GREEN);
    private static final CustomPainter APPLE = texture("item/apple");
    private static final CustomPainter COMPARATOR = texture("item/comparator");
    private static final CustomPainter BELL = texture("item/bell");

    private final Screen parent;
    private final Graph graph = new Graph();
    private final NodeType player = NodeType.builder("player").title(text("player")).color(RED).icon(APPLE)
        .output("hp", text("current_health"), NUMBER).parameter(slider("HP", 6)).build();
    private final NodeType compare = NodeType.builder("compare").title(text("compare")).color(0xFFFFB631).icon(COMPARATOR)
        .input("hp", text("health"), NUMBER, null).output("low", text("result"), FLAG)
        .parameter(slider("Limit", 8)).build();
    private final NodeType hud = NodeType.builder("hud").title(text("alert")).color(GREEN).icon(BELL)
        .input("show", text("show"), FLAG, null).build();
    private UiNode editor;
    private TextNode hints;

    BlueprintScreen(Screen parent) {
        super(Component.translatable("guikit_example.blueprint"));
        this.parent = parent;
        long source = graph.add(player, 30, 75);
        long test = graph.add(compare, 294, 145);
        long alert = graph.add(hud, 558, 102);
        graph.connect(graph.node(source).port("hp"), graph.node(test).port("hp"));
        graph.connect(graph.node(test).port("low"), graph.node(alert).port("show"));
    }

    @Override
    protected UiTheme theme() {
        return ControlsScreen.selectedTheme();
    }

    @Override
    protected Element createContent(int width, int height) {
        return scope -> {
            var state = scope.state(graph.snapshot());
            scope.onDispose(graph.onChange(state::set));
            var title = Ui.row(icon(texture("block/crafting_table_top")), Ui.text(getTitle().getString()))
                .style(s -> s.gap(6).alignItems(Align.CENTER));
            var counts = Ui.row(Ui.text(state, s -> text("nodes", s.nodes().size())),
                Ui.text(state, s -> text("wires", s.edges().size()))).style(s -> s.gap(12));
            var graphTheme = theme() == TerminalTheme.DARK ? TerminalGraphTheme.dark()
                : theme() == TerminalTheme.INSTANCE ? TerminalGraphTheme.create() : VanillaGraphTheme.create();
            editor = GraphEditor.builder(graph).theme(graphTheme)
                .onCanvasContextMenu(ctx -> ctx.showMenu(local -> menu(text("add"),
                    add(ctx, player, APPLE), add(ctx, compare, COMPARATOR), add(ctx, hud, BELL))))
                .onNodeContextMenu(ctx -> ctx.showMenu(local -> menu(ctx.node().type().title(),
                    action(texture("item/barrier"), text("delete"), () -> graph.remove(ctx.node().id())))))
                .build().mount(scope).transformOrigin(0, 0);
            var canvas = Ui.column(editor).style(s -> s.relative().grow(1).flexBasis(0).clip());
            hints = Ui.text("");
            return Ui.column(bar(HEADER, title, counts), canvas, bar(FOOTER, hints, Ui.text(text("back"))))
                .style(s -> s.fill().backgroundColor(0xFF10151E));
        };
    }

    @Override
    protected void init() {
        super.init();
        // Fit the starting layout without resetting the editor's pan or wheel zoom on resize.
        double scale = Math.clamp(Math.min(width / 800.0, (height - HEADER - FOOTER) / 320.0), 0.4, 1);
        float percent = (float) (100 / scale);
        editor.style(s -> s.absolute().left(0).top(0).widthPercent(percent).heightPercent(percent))
            .visual(v -> v.scale(scale));
        String full = text("controls");
        hints.text(font.width(full) + font.width(text("back")) + 32 <= width ? full : text("controls_short"));
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    private static String text(String key, Object... args) {
        return Component.translatable("guikit_example.blueprint." + key, args).getString();
    }

    // GUIL uses the parameter ID as its caption, so keep it stable across languages.
    private static Parameter<Double> slider(String id, double initial) {
        return new Parameter<>(id, initial, value -> scope -> Ui.row(
            Ui.slider(0, 20, value).step(1).style(s -> s.grow(1)),
            Ui.column(Ui.text(value, n -> Integer.toString(n.intValue())).style(s -> s.textColor(0xFFFFFFFF)))
                .style(s -> s.size(24, 18).flexShrink(0).center().backgroundColor(0xFF484848))
        ).style(s -> s.gap(4).alignItems(Align.CENTER)));
    }

    private static UiNode bar(int height, UiNode left, UiNode right) {
        return Ui.row(left, right).panelBackground(true).style(s -> s.height(height).flexShrink(0)
            .padding(0, 10).alignItems(Align.CENTER).justifyContent(Justify.SPACE_BETWEEN));
    }

    private static UiNode menu(String title, UiNode... actions) {
        return Ui.column(Ui.text(title)).add(actions).panelBackground(true)
            .style(s -> s.width(148).gap(3).padding(7));
    }

    private static UiNode action(CustomPainter painter, String name, Runnable run) {
        return Ui.button(icon(painter), Ui.text(name)).onClick(run)
            .style(s -> s.height(22).padding(0, 6).gap(6).justifyContent(Justify.START));
    }

    private UiNode add(GraphEditor.Context ctx, NodeType type, CustomPainter painter) {
        return action(painter, type.title(), () -> {
            ctx.closeMenu();
            graph.add(type, ctx.worldX(), ctx.worldY());
        });
    }

    private static UiNode icon(CustomPainter painter) {
        return Ui.custom(painter).style(s -> s.size(16, 16).flexShrink(0)).inputEnabled(false);
    }

    private static CustomPainter texture(String path) {
        var texture = Identifier.withDefaultNamespace("textures/" + path + ".png");
        return ctx -> {
            var graphics = ctx.canvas().unwrap(GuiGraphicsExtractor.class);
            var r = ctx.bounds();
            if (graphics != null) graphics.blit(RenderPipelines.GUI_TEXTURED, texture, r.left(), r.top(),
                0, 0, 16, 16, 16, 16, MinecraftWidgets.tint(ctx));
        };
    }

    private static void heart(PaintContext ctx) {
        var graphics = ctx.canvas().unwrap(GuiGraphicsExtractor.class);
        if (graphics == null) return;
        var r = ctx.bounds();
        int inset = ctx.hovered() ? 0 : 2;
        int x = r.left() + inset, y = r.top() + inset, size = r.width() - 2 * inset;
        int tint = MinecraftWidgets.tint(ctx);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, CONTAINER, x, y, size, size, tint);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HEART, x, y, size, size, tint);
    }
}
