package dev.aika.guil.guikit.theme;

import dev.aika.guil.Size;
import dev.aika.guil.ui.Tabs;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiKey;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiRuntime;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TerminalTabsTest {
    @Test
    void overflowScrollsWithoutSelectingAndRevealsKeyboardSelection() {
        var changes = new ArrayList<Integer>();
        var tabs = Ui.tabs(iconTab("One"), iconTab("Two"), iconTab("Tri"),
            iconTab("For"), iconTab("Fiv"), iconTab("Six")).onChange(changes::add);
        var headers = tabs.children().get(0).children();
        try (var ui = new UiRuntime(scope -> Ui.column(tabs).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 203, 80)) {
            ui.theme(TerminalTheme.INSTANCE);
            ui.layout();
            assertEquals(17, headers.get(0).bounds().left());
            assertFullyVisible(headers.get(2));
            assertEquals(10, headers.get(3).visibleBounds().width());
            assertTrue(headers.get(4).visibleBounds().isEmpty());
            for (int i = 0; i < 3; i++) {
                click(ui, 195);
                ui.layout();
                assertFullyVisible(headers.get(3 + i));
            }
            assertTrue(changes.isEmpty());
            assertEquals(0, tabs.selectedIndex());
            assertEquals(186, headers.get(5).bounds().right());
            click(ui, 177);
            assertEquals(List.of(5), changes);
            assertTrue(ui.keyDown(UiKey.RIGHT));
            ui.layout();
            assertFullyVisible(headers.get(0));
            assertTrue(ui.keyDown(UiKey.END));
            ui.layout();
            assertFullyVisible(headers.get(5));
            click(ui, 8);
            ui.layout();
            assertFullyVisible(headers.get(2));
            assertEquals(10, headers.get(5).visibleBounds().width());
            ui.resize(330, 80);
            ui.layout();
            headers.forEach(TerminalTabsTest::assertFullyVisible);
            assertEquals(0, headers.get(0).bounds().left());
            assertEquals(318, headers.get(5).bounds().right());
            ui.resize(203, 80);
            ui.layout();
            assertFullyVisible(headers.get(5));
            assertEquals(List.of(5, 0, 5), changes);
        }
    }

    @Test
    void oversizedLabelDoesNotBlockTheNextTab() {
        var tabs = Ui.tabs(new Tabs.Tab("An unusually long title", Ui.text("first")),
            new Tabs.Tab("Next", Ui.text("second")));
        var headers = tabs.children().get(0).children();
        try (var ui = new UiRuntime(scope -> Ui.column(tabs).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 100, 80)) {
            ui.theme(TerminalTheme.INSTANCE);
            ui.layout();
            for (int i = 0; i < 3; i++) {
                click(ui, 90);
                ui.layout();
            }
            assertFullyVisible(headers.get(1));
            click(ui, 52);
            assertEquals(1, tabs.selectedIndex());
            ui.layout();
            tabs.selectedIndex(0);
            ui.layout();
            assertEquals(17, headers.get(0).bounds().left());
        }
    }

    @Test
    void oversizedSingleTabScrollsToBothEnds() {
        var tabs = Ui.tabs(new Tabs.Tab("An unusually long title", Ui.text("first")));
        var header = tabs.children().get(0).children().get(0);
        try (var ui = new UiRuntime(scope -> Ui.column(tabs).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 100, 80)) {
            ui.theme(TerminalTheme.INSTANCE);
            ui.layout();
            assertEquals(17, header.bounds().left());
            assertEquals(66, header.visibleBounds().width());
            tabs.disabled(true);
            ui.mouseDown(90, 10, 0);
            ui.mouseUp(90, 10, 0);
            ui.layout();
            assertEquals(17, header.bounds().left());
            tabs.disabled(false);
            click(ui, 90);
            ui.layout();
            assertEquals(17 - 66, header.bounds().left());
            click(ui, 90);
            ui.layout();
            assertEquals(83, header.bounds().right());
            assertEquals(66, header.visibleBounds().width());
            click(ui, 8);
            ui.layout();
            click(ui, 8);
            ui.layout();
            assertEquals(17, header.bounds().left());
            assertEquals(0, tabs.selectedIndex());
        }
    }

    private static Tabs.Tab iconTab(String label) {
        return new Tabs.Tab(label, Ui.text(""), ctx -> {});
    }

    private static void assertFullyVisible(UiNode header) {
        assertFalse(header.visibleBounds().isEmpty());
        assertEquals(header.bounds(), header.visibleBounds());
    }

    private static void click(UiRuntime ui, int x) {
        assertTrue(ui.mouseDown(x, 10, 0));
        assertTrue(ui.mouseUp(x, 10, 0));
    }
}
