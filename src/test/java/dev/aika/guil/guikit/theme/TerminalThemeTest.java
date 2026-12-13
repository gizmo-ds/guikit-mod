package dev.aika.guil.guikit.theme;

import dev.aika.guil.Size;
import dev.aika.guil.ui.CustomPainter;
import dev.aika.guil.ui.KeyModifiers;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.Tabs;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiKey;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiRuntime;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TerminalThemeTest {
    private record Fill(UiRect rect, int color) {}

    private final List<Fill> fills = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();
    private final PaintCanvas canvas = new PaintCanvas() {
        public void fillRect(int l, int t, int r, int b, int color) {
            assertTrue(l < r && t < b);
            fills.add(new Fill(new UiRect(l, t, r, b), color));
        }
        public void drawText(String text, int x, int y, int color, boolean shadow) { labels.add(text); }
        public void pushClip(int l, int t, int r, int b) {}
        public void popClip() {}
    };

    @Test
    void keyboardFocusMovesBetweenControlsWithoutRepaintingTheirBorders() {
        var button = Ui.button("Save").style(s -> s.size(80, 20));
        var slider = Ui.slider(0, 10).style(s -> s.size(80, 16));
        try (var ui = new UiRuntime(scope -> Ui.column(button, slider),
                () -> text -> new Size(24, 9), 80, 60)) {
            ui.theme(TerminalTheme.INSTANCE);
            ui.render(canvas, 40, 10);
            assertFalse(fills.stream().anyMatch(f -> f.color() == TerminalDraw.BLUE));
            assertTrue(ui.keyDown(UiKey.TAB));
            fills.clear();
            ui.render(canvas);
            assertTrue(fills.contains(new Fill(new UiRect(0, 0, 80, 1), TerminalDraw.INK)));
            var dot = new Fill(new UiRect(3, 3, 4, 4), TerminalDraw.BLUE);
            assertTrue(fills.contains(dot));
            assertFalse(fills.contains(new Fill(new UiRect(4, 3, 5, 4), TerminalDraw.BLUE)));
            assertTrue(ui.keyDown(UiKey.TAB));
            fills.clear();
            ui.render(canvas);
            assertFalse(fills.contains(dot));
            assertTrue(fills.contains(new Fill(new UiRect(0, 20, 1, 21), TerminalDraw.BLUE)));
            slider.disabled(true);
            fills.clear();
            ui.render(canvas);
            assertFalse(fills.stream().anyMatch(f -> f.color() == TerminalDraw.BLUE));
        }
    }

    @Test
    void invalidDraftInheritsTheCurrentThemeWithoutLosingTheCommittedValue() {
        var field = Ui.numberField(0, 10).value(5);
        try (var ui = new UiRuntime(scope -> Ui.column(field),
                () -> text -> new Size(text.length() * 6, 9), 160, 40)) {
            ui.theme(VanillaTheme.INSTANCE);
            assertTrue(ui.keyDown(UiKey.TAB));
            assertTrue(ui.keyDown(UiKey.A, KeyModifiers.CONTROL));
            assertTrue(ui.charTyped('9'));
            assertTrue(ui.charTyped('9'));
            assertFalse(field.valid());
            assertEquals(9.0, field.value());
            ui.render(canvas);
            assertTrue(fills.stream().anyMatch(f -> f.color() == VanillaTheme.ERROR_COLOR));
            fills.clear();
            field.invalidBorderColor(0);
            ui.theme(TerminalTheme.INSTANCE);
            ui.render(canvas);
            assertEquals(0, field.invalidBorderColor());
            assertTrue(fills.stream().anyMatch(f -> f.color() == 0));
            assertFalse(fills.stream().anyMatch(f -> f.color() == TerminalTheme.ERROR_COLOR));
            fills.clear();
            field.invalidBorderColor(null);
            assertNull(field.invalidBorderColor());
            ui.render(canvas);
            assertEquals("99", field.text());
            assertTrue(fills.stream().anyMatch(f -> f.color() == TerminalTheme.ERROR_COLOR));
            assertFalse(fills.stream().anyMatch(f -> f.color() == VanillaTheme.ERROR_COLOR));
            assertTrue(ui.keyDown(UiKey.ENTER));
            fills.clear();
            ui.render(canvas);
            assertTrue(field.valid());
            assertEquals("9", field.text());
            assertFalse(fills.stream().anyMatch(f -> f.color() == TerminalTheme.ERROR_COLOR));
        }
    }

    @Test
    void progressFrameLeavesTheInteriorUntouched() {
        TerminalTheme.paintProgressFrame(canvas, new UiRect(4, 7, 198, 21));
        assertTrue(fills.contains(new Fill(new UiRect(5, 8, 197, 9), TerminalDraw.INK)));
        assertTrue(fills.stream().noneMatch(f -> !f.rect().intersect(new UiRect(6, 9, 196, 19)).isEmpty()));
    }

    @Test
    void joinedTabsFitIconsAndLabelsAndLeaveTrailingSpaceInactive() {
        var first = Ui.text("first");
        var second = Ui.text("second");
        var icons = new ArrayList<UiRect>();
        CustomPainter icon = ctx -> icons.add(ctx.bounds());
        var tabs = Ui.tabs(new Tabs.Tab("A", first, icon), new Tabs.Tab("Waypoints", second, icon));
        var headers = tabs.children().get(0).children();
        try (var ui = new UiRuntime(scope -> Ui.column(tabs).style(s -> s.fill()), () -> text -> new Size(6 * text.length(), 9), 212, 90)) {
            ui.theme(VanillaTheme.INSTANCE);
            ui.render(canvas);
            assertTrue(icons.isEmpty());
            var original = headers.get(0).bounds();
            assertEquals(26, original.width());
            int originalTop = first.bounds().top();
            ui.theme(TerminalTheme.INSTANCE);
            ui.render(canvas);
            assertEquals(2, icons.size());
            for (int i = 0; i < 2; i++) {
                var header = headers.get(i).bounds();
                var label = headers.get(i).children().get(1).bounds();
                assertEquals(i == 0 ? new UiRect(0, 0, 41, 21) : new UiRect(41, 0, 130, 21), header);
                assertEquals(header.left() + 10, icons.get(i).left());
                assertEquals(11, icons.get(i).width());
                assertEquals(11, icons.get(i).height());
                assertEquals(header.right() - 10, label.right());
                assertEquals(header.bottom(), first.bounds().top());
                assertEquals(label.left() - 4, icons.get(i).right());
                assertEquals(header.left() + header.right(), icons.get(i).left() + label.right(), 1);
            }
            ui.mouseDown(211, 10, 0);
            ui.mouseUp(211, 10, 0);
            assertEquals(0, tabs.selectedIndex());
            assertTrue(ui.mouseDown(129, 10, 0));
            assertTrue(ui.mouseUp(129, 10, 0));
            assertEquals(1, tabs.selectedIndex());
            assertTrue(ui.keyDown(UiKey.LEFT));
            assertEquals(0, tabs.selectedIndex());
            icons.clear();
            ui.theme(VanillaTheme.INSTANCE);
            ui.render(canvas);
            assertTrue(icons.isEmpty());
            assertEquals(original, headers.get(0).bounds());
            assertEquals(originalTop, first.bounds().top());
        }
    }

    @Test
    void slotRimLeavesSixteenPixelsForTheItem() {
        TerminalTheme.paintSlot(canvas, 7, 83);
        assertTrue(fills.contains(new Fill(new UiRect(8, 84, 24, 100), TerminalDraw.WELL)));
        checkCoverage(new UiRect(7, 83, 25, 101));
    }

    @Test
    void translucentBevelPaintsEachPixelOnce() {
        var bounds = new UiRect(12, 10, 92, 30);
        TerminalDraw.bevel(canvas, bounds, TerminalDraw.FACE, false);
        checkCoverage(bounds);
    }

    private void checkCoverage(UiRect bounds) {
        for (int y = bounds.top(); y < bounds.bottom(); y++) {
            for (int x = bounds.left(); x < bounds.right(); x++) {
                int count = 0;
                for (var fill : fills) if (fill.rect().contains(x, y)) count++;
                assertEquals(1, count);
            }
        }
    }

    @Test
    void switchingThemePreservesEditorsFocusAndCustomBarFill() {
        var field = Ui.textField().text("draft");
        var area = Ui.textArea().text("notes").style(s -> s.height(36));
        var bar = Ui.progressBar().value(0.25).fillColor(0xFF63D471);
        try (var ui = new UiRuntime(scope -> Ui.column(field, area, bar),
                () -> text -> new Size(text.length() * 6, 9), 160, 100)) {
            assertTrue(ui.focus(field, true));
            ui.theme(TerminalTheme.INSTANCE);
            ui.render(canvas);
            assertSame(field, ui.focused());
            assertTrue(labels.containsAll(List.of("draft", "notes")));
            var b = bar.bounds();
            assertTrue(fills.contains(new Fill(new UiRect(b.left(), b.top(), b.left() + 40, b.bottom()), 0xFF63D471)));
            assertTrue(fills.stream().anyMatch(f -> f.color() == TerminalTheme.INSTANCE.focusOutlineColor()));
        }
    }

    @Test
    void buttonReflectsHoverPressAndDisable() {
        var button = Ui.button("OK").style(s -> s.size(80, 20));
        var theme = TerminalTheme.INSTANCE;
        try (var ui = new UiRuntime(scope -> Ui.column(button), () -> text -> new Size(12, 9), 80, 20)) {
            ui.theme(theme);
            var face = new UiRect(2, 2, 78, 18);
            ui.render(canvas, 40, 10);
            assertTrue(fills.contains(new Fill(face, theme.buttonHoverBackground())), fills::toString);
            fills.clear();
            assertTrue(ui.mouseDown(40, 10, 0));
            ui.render(canvas, 40, 10);
            assertTrue(fills.contains(new Fill(face, theme.buttonPressedBackground())));
            fills.clear();
            button.disabled(true);
            ui.render(canvas, 40, 10);
            assertTrue(fills.contains(new Fill(face, theme.buttonDisabledBackground())));
        }
    }
}
