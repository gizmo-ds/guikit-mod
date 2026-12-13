package example;

import dev.aika.guil.Align;
import dev.aika.guil.Justify;
import dev.aika.guil.guikit.screen.MinecraftScreen;
import dev.aika.guil.guikit.theme.TerminalTheme;
import dev.aika.guil.guikit.theme.VanillaTheme;
import dev.aika.guil.guikit.widget.MinecraftText;
import dev.aika.guil.guikit.widget.MinecraftWidgets;
import dev.aika.guil.ui.CustomPainter;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.ScrollView;
import dev.aika.guil.ui.State;
import dev.aika.guil.ui.Tabs;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiTheme;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** The examples share the theme choice. Widget values stay local to this screen. */
final class ControlsScreen extends MinecraftScreen {
    private static final int ROW_HEIGHT = 18, PAGE_HEIGHT = 5 * ROW_HEIGHT;
    private static UiTheme selectedTheme = VanillaTheme.INSTANCE;
    private final Screen parent;
    private final List<UiNode> waypointRows = new ArrayList<>();

    ControlsScreen(Screen parent) {
        super(Component.translatable("guikit_example.controls"));
        this.parent = parent;
    }

    static UiTheme selectedTheme() {
        return selectedTheme;
    }

    @Override
    protected UiTheme theme() {
        return selectedTheme;
    }

    @Override
    protected Element createContent(int width, int height) {
        return scope -> {
            var value = scope.state(65.0);
            var number = Ui.numberField(0, 100, value);
            var step = Ui.dropdown(List.of(1, 5, 10, 25), Object::toString).selectedIndex(1).onChange(number::step);
            number.step(step.selected());
            step.button().style(s -> s.height(20).padding(3, 1));
            var progress = Ui.column(
                row(text("value"), number),
                row(text("step"), step.style(s -> s.width(120))),
                Ui.slider(0, 100, value).step(1),
                meter(value)
            ).style(s -> s.height(PAGE_HEIGHT).justifyContent(Justify.SPACE_BETWEEN));
            var tabs = Ui.tabs(
                new Tabs.Tab(new MinecraftText(font, text("progress")), page(progress), ctx -> paintTabIcon(ctx, 0)),
                new Tabs.Tab(new MinecraftText(font, text("waypoints")), page(waypointList(scope.state(2))), ctx -> paintTabIcon(ctx, 1))
            );
            var settings = Ui.button(new MinecraftText(font, Component.translatable("guikit_example.title")))
                .onClick(() -> minecraft.gui.setScreen(new WaypointScreen(this)));
            var blueprint = Ui.button(new MinecraftText(font, Component.translatable("guikit_example.blueprint")))
                .onClick(() -> minecraft.gui.setScreen(new BlueprintScreen(this)));
            var back = Ui.button(new MinecraftText(font, CommonComponents.GUI_BACK)).onClick(this::onClose);
            var actions = Ui.row(settings, blueprint, back).style(s -> s.gap(4));
            for (var button : List.of(settings, blueprint, back)) button.style(s -> s.height(20).padding(0, 4).flexGrow(1));
            var panel = Ui.column(header(), tabs, Ui.divider(), actions).panelBackground(true)
                .style(s -> s.width(232).padding(10).gap(5));
            return Ui.column(panel).style(s -> s.fill().center());
        };
    }

    private static boolean isTerminal(UiTheme theme) {
        return theme == TerminalTheme.INSTANCE || theme == TerminalTheme.DARK;
    }

    private UiNode header() {
        var themes = List.of(VanillaTheme.INSTANCE, TerminalTheme.INSTANCE, TerminalTheme.DARK);
        var picker = Ui.cycleButtonContent(themes, theme -> new MinecraftText(font, text(
                theme == TerminalTheme.DARK ? "theme.terminal_dark"
                    : theme == TerminalTheme.INSTANCE ? "theme.terminal" : "theme.vanilla")))
            .selectedIndex(themes.indexOf(theme()))
            .onChange(theme -> {
                selectedTheme = theme;
                runtime().theme(theme);
            });
        picker.button().style(s -> s.size(128, 20).padding(0, 4));
        var icon = Ui.custom(ctx -> {
            var b = ctx.bounds();
            int knob = ctx.theme() == TerminalTheme.DARK ? 0xFF7BC4FF
                : ctx.theme() == TerminalTheme.INSTANCE ? 0xFF649BCE : 0xFF5EA832;
            for (int i = 0; i < 3; i++) {
                int y = b.top() + 4 * i, x = b.left() + (i == 1 ? 8 : 3);
                ctx.canvas().fillRect(b.left(), y + 1, b.right(), y + 2, ctx.textColor());
                ctx.canvas().fillRect(x, y, x + 4, y + 3, ctx.textColor());
                ctx.canvas().fillRect(x + 1, y + 1, x + 3, y + 2, knob);
            }
        }).style(s -> s.size(13, 11));
        return Ui.row(icon, MinecraftWidgets.text(getTitle()), Ui.spacer(), picker)
            .style(s -> s.alignItems(Align.CENTER).gap(5));
    }

    private static UiNode meter(State<Double> value) {
        var bar = Ui.progressBar(0, 100, value).style(s -> s.height(14).flexGrow(1));
        var readoutBg = Ui.custom(ctx -> {
            if (isTerminal(ctx.theme())) TerminalTheme.paintReadout(ctx.canvas(), ctx.bounds(), ctx.theme());
            else VanillaTheme.paintReadout(ctx.canvas(), ctx.bounds());
        }).style(s -> s.absolute().inset(0)).inputEnabled(false);
        var percent = Ui.column(readoutBg, Ui.text(value, v -> Math.round(v) + "%"))
            .style(s -> s.relative().size(34, 14).center().textColor(0xFFFFFFFF).textShadow(false));
        return Ui.row(bar, percent).hostTooltip(MinecraftWidgets.tooltip(text("hint")));
    }

    private static void paintTabIcon(PaintContext ctx, int index) {
        var b = ctx.bounds();
        boolean selected = ((Tabs) ctx.node()).selectedIndex() == index;
        int color = selected && !ctx.disabled() ? ctx.theme().focusOutlineColor() : ctx.theme().disabledTextColor();
        int top = b.top() + (b.height() - 9) / 2;
        for (int i = 0; i < 3; i++) {
            if (index == 0) {
                int x = b.left() + 4 * i;
                ctx.canvas().fillRect(x, top + 6 - 3 * i, x + 3, top + 9, color);
            } else {
                int y = top + 1 + 3 * i;
                ctx.canvas().fillRect(b.left() + 1, y, b.left() + 3, y + 2, color);
                ctx.canvas().fillRect(b.left() + 4, y, b.right(), y + 2, color);
            }
        }
    }

    private static UiNode page(UiNode content) {
        var inset = Ui.custom(ctx -> {
            if (isTerminal(ctx.theme())) TerminalTheme.paintTabPage(ctx);
            else VanillaTheme.paintTabPage(ctx);
        }).style(s -> s.absolute().inset(0)).inputEnabled(false);
        return Ui.column(inset, content).style(s -> s.relative().padding(6));
    }

    private ScrollView waypointList(State<Integer> selected) {
        waypointRows.clear();
        for (int i = 1; i <= 16; i++) {
            int index = i;
            waypointRows.add(Ui.button(MinecraftWidgets.text(text("waypoint", i)), Ui.spacer(),
                    MinecraftWidgets.text(text("distance", i * 32)))
                .painter(CustomPainter.clipped(ctx -> paintWaypoint(ctx, index, selected.get() == index)))
                .onClick(() -> selected.set(index))
                .style(s -> s.height(ROW_HEIGHT).flexShrink(0).padding(0, 7, 0, 21)));
        }
        return Ui.scroll(waypointRows.toArray(UiNode[]::new)).scrollStep(ROW_HEIGHT)
            .style(s -> s.height(PAGE_HEIGHT).paddingRight(8));
    }

    private static void paintWaypoint(PaintContext ctx, int index, boolean selected) {
        var theme = ctx.theme();
        boolean dark = theme == TerminalTheme.DARK;
        if (isTerminal(theme)) TerminalTheme.paintListRow(ctx, index, selected);
        else VanillaTheme.paintListRow(ctx, index, selected);
        var b = ctx.bounds();
        var canvas = ctx.canvas();
        int x = b.left() + 7, y = b.top() + 4;
        int pin = selected ? (isTerminal(theme) ? theme.focusOutlineColor() : 0xFF5EA832) : theme.disabledTextColor();
        canvas.fillRect(x + 1, y, x + 7, y + 7, pin);
        canvas.fillRect(x, y + 1, x + 8, y + 6, pin);
        canvas.fillRect(x + 2, y + 7, x + 6, y + 8, pin);
        canvas.fillRect(x + 3, y + 8, x + 5, y + 10, pin);
        canvas.fillRect(x + 2, y + 2, x + 6, y + 5, dark ? 0xFF151722 : 0xFFFFFFFF);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        var ui = runtime();
        if (ui != null && (event.isUp() || event.isDown())) {
            int current = waypointRows.indexOf(ui.focused());
            if (current >= 0) {
                int next = Math.clamp(current + (event.isUp() ? -1 : 1), 0, waypointRows.size() - 1);
                return ui.focusAndReveal(waypointRows.get(next), true);
            }
        }
        return super.keyPressed(event);
    }

    private static UiNode row(Component label, UiNode value) {
        return Ui.row(MinecraftWidgets.text(label), value)
            .style(s -> s.alignItems(Align.CENTER).justifyContent(Justify.SPACE_BETWEEN));
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("guikit_example.controls." + key, args);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
