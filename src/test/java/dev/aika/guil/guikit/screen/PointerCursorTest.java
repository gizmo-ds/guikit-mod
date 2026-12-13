package dev.aika.guil.guikit.screen;

import dev.aika.guil.Size;
import dev.aika.guil.ui.Tabs;
import dev.aika.guil.ui.TextField;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiRuntime;
import org.junit.jupiter.api.Test;

import static dev.aika.guil.guikit.screen.PointerCursor.*;
import static org.junit.jupiter.api.Assertions.*;

class PointerCursorTest {
    private static UiRuntime mount(UiNode... nodes) {
        var ui = new UiRuntime(scope -> Ui.column(nodes).style(s -> s.fill()),
                () -> text -> new Size(text.length() * 6, 9), 200, 220);
        ui.layout();
        return ui;
    }

    private static PointerCursor center(UiRuntime ui, UiNode node) {
        var b = node.visibleBounds();
        assertFalse(b.isEmpty());
        return at(ui, b.left() + b.width() / 2, b.top() + b.height() / 2);
    }

    @Test
    void sliderCursorTracksOnlyTheTransformedThumb() {
        var slider = Ui.slider(0, 10).value(5);
        slider.visual(v -> v.scale(0.5));
        try (var ui = mount(slider)) {
            var thumb = slider.thumbBounds();
            int left = (int) Math.ceil(slider.hostX(thumb.left()));
            int right = (int) Math.ceil(slider.hostX(thumb.right()));
            int y = (int) slider.hostY(thumb.top() + thumb.height() / 2);
            assertEquals(DEFAULT, at(ui, left - 1, y));
            assertEquals(RESIZE_EW, at(ui, left, y));
            assertEquals(RESIZE_EW, at(ui, right - 1, y));
            assertEquals(DEFAULT, at(ui, right, y));
            assertTrue(ui.mouseDown(left, y, 0));
            assertTrue(ui.mouseDrag(right + 20, y, 0, right + 20 - left, 0));
            assertEquals(DEFAULT, at(ui, left, y));
            var moved = slider.thumbBounds();
            int x = (int) slider.hostX(moved.left() + moved.width() / 2);
            assertEquals(RESIZE_EW, at(ui, x, y));
            assertEquals(DEFAULT, at(ui, x, (int) Math.ceil(slider.hostY(moved.bottom()))));
            assertTrue(ui.mouseUp(right + 20, y, 0));
        }
    }

    @Test
    void customCursorFollowsActiveDragAndResetsToNormalHitTesting() {
        var label = Ui.text("Drag me");
        var handle = Ui.column(label);
        var field = Ui.textField();
        handle.onDrag(0, (x, y, dx, dy) -> {});
        set(handle, HAND, MOVE);
        try (var ui = mount(handle, field)) {
            assertEquals(HAND, center(ui, label));
            var box = field.bounds();
            int x = box.left() + 2, y = box.top() + 2;
            assertTrue(ui.mouseDown(2, 2, 0));
            assertTrue(ui.mouseDrag(x, y, 0, x - 2, y - 2));
            assertEquals(MOVE, at(ui, x, y));
            ui.mouseUp(x, y, 0);
            assertEquals(TEXT, at(ui, x, y));
            clear(handle);
            assertEquals(DEFAULT, center(ui, label));
        }
    }

    @Test
    void overridesRespectDisabledStateAndCanBeCleared() {
        var slider = Ui.slider(0, 10).value(5);
        var custom = Ui.custom().style(s -> s.size(20, 20));
        try (var ui = mount(slider, custom)) {
            set(slider, HAND);
            assertEquals(HAND, center(ui, slider));
            slider.disabled(true);
            assertEquals(DISABLED, center(ui, slider));
            clear(slider);
            slider.disabled(false);
            assertEquals(RESIZE_EW, center(ui, slider));
            set(custom, RESIZE_NS);
            assertEquals(RESIZE_NS, center(ui, custom));
            set(custom, HAND, MOVE);
            custom.disabled(true);
            assertEquals(DISABLED, center(ui, custom));
            custom.inputEnabled(false);
            assertEquals(DEFAULT, center(ui, custom));
        }
    }

    @Test
    void followsLabelsAndStateWithoutMovingTheMouse() {
        var label = Ui.text("Save");
        var button = Ui.button(label);
        var box = Ui.checkbox("Enabled");
        var slider = Ui.slider(0, 10).value(5);
        try (var ui = mount(button, box, slider)) {
            assertEquals(HAND, center(ui, label));
            assertEquals(HAND, center(ui, box));
            assertEquals(RESIZE_EW, center(ui, slider));
            button.disabled(true);
            assertEquals(DISABLED, center(ui, label));
            button.inputEnabled(false);
            assertEquals(DEFAULT, center(ui, label));
            assertEquals(DEFAULT, at(ui, 10, 210));
        }
    }

    @Test
    void distinguishesEditorsFromStepperButtons() {
        var number = Ui.numberField(0, 100);
        var area = Ui.textArea();
        try (var ui = mount(number, area)) {
            for (var child : number.children()) {
                assertEquals(child instanceof TextField ? TEXT : HAND, center(ui, child));
            }
            assertEquals(TEXT, center(ui, area));
            area.disabled(true);
            assertEquals(DISABLED, center(ui, area));
        }
    }

    @Test
    void modalBlocksUnderlyingButtonUntilClosed() {
        var button = Ui.button("Save");
        var field = Ui.textField();
        try (var ui = mount(button)) {
            var modal = ui.showModal(field, 0, 100);
            ui.layout();
            assertEquals(DEFAULT, center(ui, button));
            assertEquals(TEXT, center(ui, field));
            modal.close();
            assertEquals(HAND, center(ui, button));
        }
    }

    @Test
    void onlyTabHeadersAndOverflowArrowsAreClickable() {
        var page = Ui.text("Page");
        var tabs = Ui.tabs(new Tabs.Tab("First", page), new Tabs.Tab("Second", Ui.text("Other")));
        try (var ui = mount(tabs)) {
            var row = tabs.children().get(0);
            var first = row.children().get(0);
            assertEquals(HAND, center(ui, first));
            assertEquals(DEFAULT, at(ui, first.bounds().right(), 5));
            assertEquals(DEFAULT, center(ui, page));
            ui.resize(80, 220);
            ui.layout();
            assertEquals(DEFAULT, at(ui, 2, 5));
            assertEquals(HAND, at(ui, 78, 5));
        }
    }
}
