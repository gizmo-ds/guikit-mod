package dev.aika.guil.guikit.internal;

import dev.aika.guil.guikit.render.RenderQuality;
import dev.aika.guil.ui.UiRect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SurfaceAreaTest {
    private static final UiRect PANEL = new UiRect(30, 4, 70, 12);

    @Test
    void onlySupersamplingBakesTiltIntoTheCapture() {
        var tilt = MarkerTilt.at(50, 12, new UiRect(0, 0, 200, 100), false);
        assertEquals(new SurfaceArea(28, 2, 44, 12, 3, 1), SurfaceArea.of(PANEL, tilt, 3, RenderQuality.LINEAR));
        var area = SurfaceArea.of(PANEL, tilt, 3, RenderQuality.SSAA_2X);
        assertEquals(2, area.samples());
        assertTrue(area.top() < 2 && area.top() + area.height() > 14);
    }

    @Test
    void emptyOrOversizedPanelsUseTheDirectPath() {
        assertNull(SurfaceArea.of(PANEL, null, 1, RenderQuality.NONE));
        assertNull(SurfaceArea.of(UiRect.EMPTY, null, 2, RenderQuality.LINEAR));
        assertNotNull(SurfaceArea.of(new UiRect(0, 0, 252, 10), null, 2, RenderQuality.SSAA_4X));
        assertNull(SurfaceArea.of(new UiRect(0, 0, 253, 10), null, 2, RenderQuality.SSAA_4X));
    }

    @Test
    void rejectedSlotsDoNotOverwriteQueuedPanelsOrWasteTheRestOfARow() {
        var layout = new SurfaceLayout(50, 30);
        var first = layout.reserve(32, 12);
        assertEquals(new UiRect(0, 0, 32, 12), first);
        assertNull(layout.reserve(24, 19));
        assertEquals(new UiRect(32, 0, 50, 15), layout.reserve(18, 15));
        assertEquals(new UiRect(0, 15, 50, 30), layout.reserve(50, 15));
        assertNull(layout.reserve(1, 1));
        layout.reset();
        assertEquals(first, layout.reserve(32, 12));
    }
}
