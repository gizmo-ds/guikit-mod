package dev.aika.guil.guikit.theme;

import dev.aika.guil.Size;
import dev.aika.guil.ui.IndicatorLayout;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.Tabs;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiKey;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiRuntime;
import dev.aika.guil.ui.UiTheme;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VanillaThemeTest {
    private record Fill(UiRect bounds, int color) { }
    private record DrawnText(String text, int x, int color, boolean shadow, UiRect clip) { }

    private final List<Fill> fills = new ArrayList<>();
    private final List<DrawnText> texts = new ArrayList<>();
    private final PaintCanvas canvas = new PaintCanvas() {
        private final ArrayDeque<UiRect> clips = new ArrayDeque<>();

        public void fillRect(int l, int t, int r, int b, int color) {
            assertTrue(l < r && t < b, () -> "empty rect: " + l + "," + t + "," + r + "," + b);
            fills.add(new Fill(new UiRect(l, t, r, b), color));
        }
        public void drawText(String text, int x, int y, int color, boolean shadow) {
            texts.add(new DrawnText(text, x, color, shadow, clips.peek()));
        }
        public void pushClip(int l, int t, int r, int b) {
            var rect = new UiRect(l, t, r, b);
            clips.push(clips.isEmpty() ? rect : rect.intersect(clips.peek()));
        }
        public void popClip() { clips.pop(); }
    };

    @Test
    void solidHealthBarKeepsItsFillColorAndFraction() {
        assertNotNull(VanillaTheme.INSTANCE.progressBarPainter());
        var bar = Ui.progressBar().fillColor(0xFF63D471).value(0.25).style(s -> s.width(100));
        bar.theme(VanillaTheme.SOLID_BARS);
        try (var ui = new UiRuntime(scope -> Ui.column(bar), () -> text -> new Size(6, 9), 100, 8)) {
            ui.render(canvas);
            assertEquals(List.of(new Fill(new UiRect(0, 0, 100, 8), VanillaDraw.INPUT),
                new Fill(new UiRect(0, 0, 25, 8), 0xFF63D471)), fills);
        }
    }

    @Test
    void defaultProgressBarPaintsSegmentedExperienceMeterAndHonorsCustomFill() {
        var xp = Ui.progressBar().value(0.5).style(s -> s.size(102, 10));
        var custom = Ui.progressBar().value(0.5).fillColor(0xFF63D471).style(s -> s.size(102, 10));
        try (var ui = new UiRuntime(scope -> Ui.column(xp, custom), () -> text -> new Size(6, 9), 102, 20)) {
            ui.theme(VanillaTheme.INSTANCE);
            ui.render(canvas);
            assertTrue(fills.contains(new Fill(new UiRect(1, 1, 51, 2), VanillaDraw.XP_LIGHT)));
            assertTrue(fills.contains(new Fill(new UiRect(1, 2, 51, 8), VanillaDraw.XP_MID)));
            assertTrue(fills.contains(new Fill(new UiRect(1, 8, 51, 9), VanillaDraw.XP_DARK)));
            assertTrue(fills.contains(new Fill(new UiRect(1, 11, 51, 19), 0xFF63D471)));

            fills.clear();
            xp.fillColor(0);
            custom.fillColor(null);
            ui.render(canvas);
            assertTrue(fills.contains(new Fill(new UiRect(1, 1, 51, 9), 0)));
            assertTrue(fills.contains(new Fill(new UiRect(1, 11, 51, 12), VanillaDraw.XP_LIGHT)));
        }
    }

    @Test
    void panelBevelAndSlotPaintEachCoveredPixelOnce() {
        var panelBounds = new UiRect(4, 6, 44, 30);
        VanillaDraw.panel(canvas, panelBounds);
        checkPanelCoverage(panelBounds);
        fills.clear();

        var bevelBounds = new UiRect(10, 12, 70, 32);
        VanillaDraw.bevel(canvas, bevelBounds, VanillaDraw.FACE, false, VanillaDraw.SLOT_DARK);
        checkFullCoverage(bevelBounds);
        fills.clear();

        VanillaTheme.paintSlot(canvas, 7, 83);
        assertTrue(fills.contains(new Fill(new UiRect(8, 84, 24, 100), VanillaDraw.WELL)));
        checkFullCoverage(new UiRect(7, 83, 25, 101));
        fills.clear();

        var readout = new UiRect(2, 4, 36, 18);
        VanillaTheme.paintReadout(canvas, readout);
        assertTrue(fills.contains(new Fill(new UiRect(3, 5, 35, 17), VanillaDraw.INPUT)));
        checkFullCoverage(readout);
    }

    @Test
    void buttonReflectsHoverPressFocusAndDisable() {
        var button = Ui.button("OK").style(s -> s.size(80, 20));
        var theme = VanillaTheme.INSTANCE;
        try (var ui = new UiRuntime(scope -> Ui.column(button), () -> text -> new Size(12, 9), 80, 20)) {
            ui.theme(theme);
            var face = new UiRect(2, 2, 78, 18);
            ui.render(canvas, 40, 10);
            assertTrue(fills.contains(new Fill(face, theme.buttonHoverBackground())));
            fills.clear();
            assertTrue(ui.mouseDown(40, 10, 0));
            ui.render(canvas, 40, 10);
            assertTrue(fills.contains(new Fill(face, theme.buttonPressedBackground())));
            fills.clear();
            button.disabled(true);
            ui.render(canvas, 40, 10);
            assertTrue(fills.contains(new Fill(new UiRect(1, 1, 79, 19), theme.buttonDisabledBackground())));
        }
    }

    @Test
    void checkboxKeepsDefaultBorderOnFocusAndHover() {
        var box = Ui.checkbox("Show").checked(false);
        try (var ui = new UiRuntime(scope -> Ui.column(box), () -> text -> new Size(text.length() * 6, 9), 100, 20)) {
            ui.theme(VanillaTheme.INSTANCE);
            ui.layout();
            var indicator = box.indicatorBounds();
            assertTrue(ui.focus(box));
            ui.render(canvas);
            assertTrue(fills.stream().noneMatch(f -> f.color() == VanillaDraw.FOCUS));
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.SLOT_DARK));
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.SHADE));
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.WHITE));
            fills.clear();
            ui.render(canvas, indicator.left() + 2, indicator.top() + 2);
            assertTrue(fills.stream().noneMatch(f -> f.color() == VanillaDraw.FOCUS));
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.SLOT_DARK));
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.HOVER));
            fills.clear();
            box.checked(true);
            ui.render(canvas, indicator.left() + 2, indicator.top() + 2);
            assertTrue(fills.stream().noneMatch(f -> f.color() == VanillaDraw.FOCUS));
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.XP_MID));
            fills.clear();
            box.disabled(true);
            ui.render(canvas, indicator.left() + 2, indicator.top() + 2);
            assertTrue(fills.stream().noneMatch(f -> f.color() == VanillaDraw.FOCUS));
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.DISABLED));
        }
    }

    @Test
    void textFieldUsesLightTextOnDarkRecessAndKeepsBorderOnFocus() {
        var field = Ui.textField().text("Home").style(s -> s.size(120, 20));
        try (var ui = new UiRuntime(scope -> Ui.column(field), () -> text -> new Size(text.length() * 6, 9), 120, 20)) {
            ui.theme(VanillaTheme.INSTANCE);
            assertTrue(ui.focus(field));
            ui.render(canvas);
            assertTrue(fills.contains(new Fill(new UiRect(2, 2, 118, 18), VanillaDraw.INPUT)));
            assertTrue(fills.stream().noneMatch(f -> f.color() == VanillaDraw.FOCUS));
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.SLOT_DARK));
            assertTrue(texts.stream().anyMatch(t -> t.text().equals("Home")
                && t.color() == VanillaDraw.INPUT_TEXT && !t.shadow()));
        }
    }

    @Test
    void dropdownKeepsOneArrowAndAPlainLabelAcrossSelectionAndThemeChanges() {
        var step = Ui.dropdown(List.of(5, 10), Object::toString);
        step.button().style(s -> s.height(20).padding(3, 1));
        try (var ui = new UiRuntime(scope -> Ui.column(step).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 120, 60)) {
            ui.theme(VanillaTheme.INSTANCE);
            assertDropdown(ui, "5", VanillaDraw.TEXT, VanillaDraw.SHADE, VanillaDraw.WHITE);
            assertTrue(ui.mouseDown(110, 10, 0));
            assertTrue(ui.mouseUp(110, 10, 0));
            assertTrue(step.isOpen());
            assertTrue(ui.keyDown(UiKey.DOWN));
            assertTrue(ui.keyDown(UiKey.ENTER));
            assertEquals(10, step.selected());
            assertDropdown(ui, "10", VanillaDraw.TEXT, VanillaDraw.SHADE, VanillaDraw.WHITE);
            ui.theme(TerminalTheme.INSTANCE);
            assertDropdown(ui, "10", TerminalDraw.INK, 0xFF68687F, TerminalDraw.WHITE);
            step.selectedIndex(0);
            assertDropdown(ui, "5", TerminalDraw.INK, 0xFF68687F, TerminalDraw.WHITE);
            texts.clear();
            fills.clear();
            ui.theme(UiTheme.DEFAULT);
            ui.render(canvas);
            assertEquals(List.of("5", " ▾"), texts.stream().map(DrawnText::text).toList());
            assertTrue(fills.stream().noneMatch(f -> f.bounds().width() == 7 && f.bounds().height() == 1));
        }
    }

    private void assertDropdown(UiRuntime ui, String label, int ink, int dark, int light) {
        texts.clear();
        fills.clear();
        ui.render(canvas);
        assertEquals(List.of(label), texts.stream().map(DrawnText::text).toList());
        var text = texts.get(0);
        assertEquals(ink, text.color());
        assertFalse(text.shadow());
        int labelWidth = 6 * label.length();
        assertEquals(120, 2 * text.x() + labelWidth + 19, 1);
        assertTrue(fills.contains(new Fill(new UiRect(100, 3, 101, 17), dark)));
        assertTrue(fills.contains(new Fill(new UiRect(101, 3, 102, 17), light)));
        assertEquals(1, fills.stream().filter(f -> f.bounds().width() == 7 && f.bounds().height() == 1).count());
        for (int i = 0; i < 4; i++) {
            assertTrue(fills.contains(new Fill(new UiRect(107 + i, 8 + i, 114 - i, 9 + i), ink)));
        }
    }

    @Test
    void longDropdownLabelAndKeyboardFocusStayLeftOfTheFixedArrowCell() {
        String label = "An unusually long option";
        var step = Ui.dropdown(label);
        step.button().style(s -> s.height(20));
        try (var ui = new UiRuntime(scope -> Ui.column(step).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 96, 40)) {
            for (var theme : List.of(VanillaTheme.INSTANCE, TerminalTheme.INSTANCE)) {
                assertEquals(IndicatorLayout.END, theme.metrics().dropdownArrowLayout());
                assertEquals(19, theme.metrics().dropdownArrowWidth());
                ui.theme(theme);
                assertTrue(ui.focus(step.button(), true));
                fills.clear();
                texts.clear();
                ui.render(canvas);
                assertEquals(List.of(label), texts.stream().map(DrawnText::text).toList());
                var clip = texts.get(0).clip();
                assertNotNull(clip);
                assertEquals(69, clip.right());
                assertTrue(clip.width() > 0);
                int light = theme == VanillaTheme.INSTANCE ? VanillaDraw.WHITE : TerminalDraw.WHITE;
                assertTrue(fills.contains(new Fill(new UiRect(70, 4, 71, 16), light)));
                assertTrue(fills.contains(new Fill(new UiRect(76, 8, 83, 9), theme.textColor())));
                int focus = theme == VanillaTheme.INSTANCE ? VanillaDraw.TEXT : TerminalDraw.BLUE;
                assertTrue(fills.contains(new Fill(new UiRect(66, 4, 67, 5), focus)));
                var arrowTip = new UiRect(79, 11, 80, 12);
                assertFalse(fills.stream().anyMatch(f -> f.color() == focus && f.bounds().left() >= 67
                    && f.bounds().width() == 1 && f.bounds().height() == 1 && !f.bounds().equals(arrowTip)));
            }
        }
    }

    @Test
    void dropdownArrowFollowsSlotWidthAndResolvedTextColor() {
        var step = Ui.dropdown("5");
        step.button().style(s -> s.height(20).padding(3, 1).textColor(0xFF136493));
        var theme = VanillaTheme.INSTANCE.toBuilder().metrics(m -> m.dropdownArrowWidth(23)).build();
        try (var ui = new UiRuntime(scope -> Ui.column(step).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 120, 40)) {
            ui.theme(theme);
            ui.render(canvas);
            var arrow = new UiRect(105, 8, 112, 9);
            assertTrue(fills.contains(new Fill(new UiRect(96, 3, 97, 17), VanillaDraw.SHADE)));
            assertTrue(fills.contains(new Fill(arrow, 0xFF136493)));
            fills.clear();
            step.disabled(true);
            ui.render(canvas);
            assertTrue(fills.contains(new Fill(arrow, theme.disabledTextColor())));
            fills.clear();
            step.disabled(false);
            ui.theme(theme.toBuilder().metrics(m -> m.dropdownArrowWidth(0)).build());
            assertTrue(ui.focus(step.button(), true));
            ui.render(canvas);
            assertTrue(fills.contains(new Fill(new UiRect(116, 4, 117, 5), VanillaDraw.TEXT)));
            assertFalse(fills.stream().anyMatch(f -> f.bounds().width() == 7 && f.bounds().height() == 1));
        }
    }

    @Test
    void dropdownKeyboardTargetStaysLegibleAndDistinctFromCommittedChoice() {
        var theme = VanillaTheme.INSTANCE;
        var option = theme.dropdownOptionPainter();
        var bounds = new UiRect(10, 20, 110, 38);
        var context = new PaintContext(canvas, Ui.button("5"), bounds, bounds, true, false, false, false,
            50, 30, theme.dropdownHighlightedTextColor(), false, 0L, theme, 1.0, false);
        option.paint(context, 1, false, true);
        assertTrue(fills.contains(new Fill(new UiRect(11, 21, 109, 37), VanillaDraw.HOVER)));
        assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.HOVER_SHADE));
        fills.clear();
        option.paint(context, 1, true, true);
        assertTrue(fills.contains(new Fill(new UiRect(12, 22, 14, 36), VanillaDraw.XP_MID)));
    }

    @Test
    void joinedTabsTouchWithZeroGapAndRestoreDefaultSpacing() {
        var first = Ui.text("first");
        var second = Ui.text("second");
        var tabs = Ui.tabs(new Tabs.Tab("Progress", first), new Tabs.Tab("Waypoints", second));
        var headers = tabs.children().get(0).children();
        try (var ui = new UiRuntime(scope -> Ui.column(tabs).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 220, 80)) {
            ui.layout();
            int originalGap = headers.get(1).bounds().left() - headers.get(0).bounds().right();
            int originalTop = first.bounds().top();
            assertTrue(originalGap > 0);
            ui.theme(VanillaTheme.INSTANCE);
            ui.layout();
            assertEquals(headers.get(0).bounds().right(), headers.get(1).bounds().left());
            assertEquals(headers.get(0).bounds().bottom(), first.bounds().top());
            ui.theme(UiTheme.DEFAULT);
            ui.layout();
            assertEquals(originalGap, headers.get(1).bounds().left() - headers.get(0).bounds().right());
            assertEquals(originalTop, first.bounds().top());
        }
    }

    @Test
    void joinedTabsShareSingleBlackDividerBetweenAdjacentHeaders() {
        var tabs = Ui.tabs(
            new Tabs.Tab("One", Ui.text("1")),
            new Tabs.Tab("Two", Ui.text("2")),
            new Tabs.Tab("Three", Ui.text("3"))
        );
        var headers = tabs.children().get(0).children();
        try (var ui = new UiRuntime(scope -> Ui.column(tabs).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 220, 60)) {
            ui.theme(VanillaTheme.INSTANCE);
            for (int selected = 0; selected < 3; selected++) {
                tabs.selectedIndex(selected);
                fills.clear();
                ui.render(canvas);
                int midY = headers.get(0).bounds().top() + 8;
                for (int i = 0; i < 2; i++) {
                    int seam = headers.get(i).bounds().right();
                    boolean leftBlack = fills.stream().anyMatch(f -> f.color() == VanillaDraw.BORDER && f.bounds().contains(seam - 1, midY));
                    boolean rightBlack = fills.stream().anyMatch(f -> f.color() == VanillaDraw.BORDER && f.bounds().contains(seam, midY));
                    assertTrue(leftBlack ^ rightBlack,
                        "expected exactly one 1px black divider at seam " + i + " when selected=" + selected);
                    if (selected != i && selected != i + 1) {
                        int idleTop = headers.get(i).bounds().top() + 3;
                        assertFalse(fills.stream().anyMatch(f -> f.color() == VanillaDraw.BORDER && f.bounds().contains(seam - 1, idleTop)),
                            "expected 1px top notch above idle tab divider");
                    }
                }
            }
        }
    }

    @Test
    void keyboardFocusDrawsInnerDottedRingWithoutChangingOuterBorder() {
        var button = Ui.button("OK").style(s -> s.size(60, 20));
        try (var ui = new UiRuntime(scope -> Ui.column(button), () -> text -> new Size(12, 9), 60, 20)) {
            ui.theme(VanillaTheme.INSTANCE);
            assertTrue(ui.focus(button));
            ui.render(canvas);
            assertFalse(fills.stream().anyMatch(f -> f.color() == VanillaDraw.TEXT));
            fills.clear();
            assertTrue(ui.focus(button, true));
            ui.render(canvas);
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.SLOT_DARK));
            assertTrue(fills.stream().noneMatch(f -> f.color() == VanillaDraw.FOCUS));
            long dots = fills.stream()
                .filter(f -> f.color() == VanillaDraw.TEXT && f.bounds().width() == 1 && f.bounds().height() == 1)
                .count();
            assertTrue(dots > 20, "expected dotted inner focus ring pixels, got " + dots);
        }
    }

    @Test
    void tabsRenderOverflowArrowsAndSixPixelScrollbar() {
        var tabs = Ui.tabs(
            new Tabs.Tab("Progress", Ui.text("a")),
            new Tabs.Tab("Waypoints", Ui.text("b")),
            new Tabs.Tab("Advanced", Ui.text("c"))
        );
        assertEquals(6, VanillaTheme.INSTANCE.metrics().scrollbarThickness());
        assertNotNull(VanillaTheme.INSTANCE.tabArrowPainter());
        try (var ui = new UiRuntime(scope -> Ui.column(tabs).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 110, 60)) {
            ui.theme(VanillaTheme.INSTANCE);
            ui.render(canvas);
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.XP_MID));
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaDraw.TEXT));
        }
    }

    @Test
    void listRowPaintsZebraHoverSelectionAndDisjointFocusRing() {
        var theme = VanillaTheme.INSTANCE;
        var bounds = new UiRect(0, 0, 80, 18);
        var node = Ui.button("Row");
        // Even unselected row stays transparent; odd row gets zebra fill.
        VanillaTheme.paintListRow(new PaintContext(canvas, node, bounds, bounds, false, false, false, false,
            0, 0, theme.textColor(), false, 0L, theme, 1.0, false), 2, false);
        assertTrue(fills.isEmpty());
        VanillaTheme.paintListRow(new PaintContext(canvas, node, bounds, bounds, false, false, false, false,
            0, 0, theme.textColor(), false, 0L, theme, 1.0, false), 1, false);
        assertEquals(List.of(new Fill(bounds, 0xFFC4C4C4)), fills);
        fills.clear();
        // Selected + keyboard focused row paints focus ring, accent bar and tint with every pixel covered once.
        VanillaTheme.paintListRow(new PaintContext(canvas, node, bounds, bounds, false, true, false, false,
            0, 0, theme.textColor(), false, 0L, theme, 1.0, true), 2, true);
        assertTrue(fills.contains(new Fill(new UiRect(1, 1, 3, 17), VanillaDraw.XP_MID)));
        assertTrue(fills.contains(new Fill(new UiRect(3, 1, 79, 17), 0xFFD4E6CC)));
        checkFullCoverage(bounds);
    }

    private void checkFullCoverage(UiRect bounds) {
        for (int y = bounds.top(); y < bounds.bottom(); y++) {
            for (int x = bounds.left(); x < bounds.right(); x++) {
                int count = 0;
                for (var fill : fills) if (fill.bounds().contains(x, y)) count++;
                assertEquals(1, count, "pixel (" + x + "," + y + ") painted " + count + " times");
            }
        }
    }

    private void checkPanelCoverage(UiRect b) {
        for (int y = b.top(); y < b.bottom(); y++) {
            for (int x = b.left(); x < b.right(); x++) {
                int dx = Math.min(x - b.left(), b.right() - 1 - x);
                int dy = Math.min(y - b.top(), b.bottom() - 1 - y);
                int expected = dx + dy <= 1 ? 0 : 1;
                int count = 0;
                for (var fill : fills) if (fill.bounds().contains(x, y)) count++;
                assertEquals(expected, count, "panel pixel (" + x + "," + y + ") painted " + count + " times");
            }
        }
    }
}
