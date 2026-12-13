package dev.aika.guil.guikit.theme;

import dev.aika.guil.Size;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiKey;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiRuntime;
import dev.aika.guil.ui.UiTheme;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class DropdownMenuTest implements PaintCanvas {
    private final ArrayDeque<UiRect> clips = new ArrayDeque<>();
    private UiRect menu;
    private boolean paintingOption;
    private int firstVisible;
    private Integer lastColor;

    @Test
    void vanillaMenu() { checkMenu(VanillaTheme.INSTANCE, 0xFF1E1E1E); }

    @Test
    void terminalMenu() { checkMenu(TerminalTheme.INSTANCE, 0xFF303247); }

    private void checkMenu(UiTheme base, int ink) {
        var theme = base.toBuilder().controlBackground(0xFF123456)
            .dropdownMenuPainter(ctx -> {
                menu = ctx.bounds();
                firstVisible = Integer.MAX_VALUE;
                lastColor = null;
                base.dropdownMenuPainter().paint(ctx);
            })
            .dropdownOptionPainter((ctx, index, selected, highlighted) -> {
                if (!ctx.visibleBounds().isEmpty()) {
                    firstVisible = Math.min(firstVisible, index);
                    assertInside(ctx.visibleBounds());
                }
                paintingOption = true;
                base.dropdownOptionPainter().paint(ctx, index, selected, highlighted);
                paintingOption = false;
            }).build();
        assertEquals(1, theme.metrics().dropdownMenuInset());
        assertEquals(ink, theme.dropdownHighlightedTextColor());
        var dropdown = Ui.dropdown(IntStream.range(0, 30).boxed().toList(), Object::toString);
        dropdown.button().style(s -> s.height(20));
        try (var ui = new UiRuntime(scope -> Ui.column(dropdown).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 120, 84)) {
            ui.theme(theme);
            ui.render(this);
            assertTrue(ui.mouseDown(50, 10, 0));
            assertTrue(ui.mouseUp(50, 10, 0));
            ui.render(this);
            assertEquals(0, firstVisible);
            assertTrue(ui.mouseScroll(menu.left() + 10, menu.top() + 10, 0, -2));
            ui.render(this);
            assertTrue(firstVisible > 0 && firstVisible < 29);
            ui.mouseDown(menu.left(), menu.top() + 10, 0);
            ui.mouseUp(menu.left(), menu.top() + 10, 0);
            assertTrue(dropdown.isOpen());
            assertEquals(0, dropdown.selectedIndex());
            assertTrue(ui.keyDown(UiKey.END));
            ui.render(this);
            assertEquals(ink, lastColor);
            assertTrue(ui.keyDown(UiKey.ENTER));
            assertEquals(29, dropdown.selectedIndex());
            assertFalse(dropdown.isOpen());
        }
    }

    private void assertInside(UiRect rect) {
        assertEquals(rect, rect.intersect(VanillaDraw.inset(menu, 1)));
    }

    public void fillRect(int l, int t, int r, int b, int color) {
        if (!paintingOption) return;
        var rect = new UiRect(l, t, r, b);
        if (!clips.isEmpty()) rect = rect.intersect(clips.peek());
        if (!rect.isEmpty()) assertInside(rect);
    }

    public void drawText(String text, int x, int y, int color, boolean shadow) {
        if (text.equals("29")) {
            assertInside(clips.element());
            lastColor = color;
        }
    }

    public void pushClip(int l, int t, int r, int b) {
        var rect = new UiRect(l, t, r, b);
        clips.push(clips.isEmpty() ? rect : rect.intersect(clips.peek()));
    }

    public void popClip() { clips.pop(); }
}
