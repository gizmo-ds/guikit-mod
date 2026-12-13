package dev.aika.guil.guikit.screen;

import dev.aika.guil.Size;
import dev.aika.guil.ui.Tabs;
import dev.aika.guil.ui.TextMeasurer;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiHost;
import dev.aika.guil.ui.UiKey;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiRuntime;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TabFeedbackTest {
    private static UiHost host(AtomicInteger clicks) {
        return new UiHost() {
            @Override
            public TextMeasurer textMeasurer() {
                return text -> new Size(text.length() * 6, 9);
            }

            @Override
            public void onFeedback(Feedback feedback, UiNode node) {
                assertEquals(Feedback.TAB_SELECT, feedback);
                clicks.incrementAndGet();
            }
        };
    }

    @Test
    void pointerReleaseStillClicksWhenTabKeyMovedFocus() {
        var tabs = Ui.tabs(new Tabs.Tab("One", Ui.text("1")), new Tabs.Tab("Two", Ui.text("2")));
        var button = Ui.button("OK");
        var clicks = new AtomicInteger();
        try (var ui = new UiRuntime(scope -> Ui.column(tabs, button).style(s -> s.fill()),
                host(clicks), 180, 120)) {
            ui.layout();
            var second = tabs.children().get(0).children().get(1).bounds();
            int x = second.left() + 5, y = second.top() + 5;
            assertTrue(ui.mouseDown(x, y, 0));
            var pressed = ui.focused();
            assertSame(tabs, pressed);
            assertTrue(ui.keyDown(UiKey.TAB, 0));
            assertSame(button, ui.focused());
            assertTrue(ui.mouseUp(x, y, 0));
            assertEquals(1, tabs.selectedIndex());
            assertEquals(1, clicks.get());
        }
    }

    @Test
    void emitsClickFeedbackWhenSwitchingTabsByPointerOrKeyboard() {
        var tabs = Ui.tabs(new Tabs.Tab("One", Ui.text("1")), new Tabs.Tab("Two", Ui.text("2")));
        var headers = tabs.children().get(0).children();
        var clicks = new AtomicInteger();
        try (var ui = new UiRuntime(scope -> Ui.column(tabs).style(s -> s.fill()),
                host(clicks), 180, 60)) {
            ui.layout();
            var second = headers.get(1).bounds();
            int sx = (second.left() + second.right()) / 2;
            int sy = (second.top() + second.bottom()) / 2;

            // Click switches from tab 0 -> tab 1: fires once.
            assertTrue(ui.mouseDown(sx, sy, 0));
            assertTrue(ui.mouseUp(sx, sy, 0));
            assertEquals(1, tabs.selectedIndex());
            assertEquals(1, clicks.get());

            // Clicking the already selected tab does not replay the click sound.
            assertTrue(ui.mouseDown(sx, sy, 0));
            assertTrue(ui.mouseUp(sx, sy, 0));
            assertEquals(1, clicks.get());

            // Keyboard navigation switches tab 1 -> tab 0: fires once.
            assertTrue(ui.keyDown(UiKey.LEFT, 0));
            assertEquals(0, tabs.selectedIndex());
            assertEquals(2, clicks.get());

            tabs.selectedIndex(1);
            assertEquals(1, tabs.selectedIndex());
            assertEquals(2, clicks.get());

            // Disabled tabs do not emit feedback.
            tabs.disabled(true);
            assertFalse(ui.keyDown(UiKey.LEFT, 0));
            assertEquals(2, clicks.get());
        }
    }

    @Test
    void unhandledArrowDoesNotRevealKeyboardFocusOnClickedButton() {
        var button = Ui.button("OK");
        try (var ui = new UiRuntime(scope -> Ui.column(button, Ui.button("Next")).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 180, 80)) {
            ui.layout();
            assertTrue(ui.mouseDown(5, 5, 0));
            assertTrue(ui.mouseUp(5, 5, 0));
            assertSame(button, ui.focused());
            boolean handled = ui.keyDown(UiKey.LEFT, 0);
            assertFalse(handled);
            assertSame(button, ui.focused());
            assertFalse(ui.focusVisible());
            assertTrue(ui.keyDown(UiKey.TAB));
            assertTrue(ui.focusVisible());
        }
    }
}
