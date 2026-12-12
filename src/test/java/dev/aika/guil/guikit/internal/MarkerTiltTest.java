package dev.aika.guil.guikit.internal;

import dev.aika.guil.ui.UiRect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkerTiltTest {
    private static final UiRect VIEW = new UiRect(0, 0, 400, 240);

    @Test
    void centerIsFlatAndSidesTiltInOppositeDirections() {
        var center = MarkerTilt.at(200, 120, VIEW, true);
        assertEquals(1, center.width());
        assertEquals(1, center.height());
        assertEquals(0, center.slope(), 0);
        var left = MarkerTilt.at(70, 90, VIEW, true);
        var right = MarkerTilt.at(330, 90, VIEW, true);
        assertEquals(left.width(), right.width(), 1e-10);
        assertTrue(left.width() < 1 && left.slope() > 0);
        assertEquals(-left.slope(), right.slope(), 1e-10);
    }

    @Test
    void fractionalAnchorStaysFixedAsTheViewportChanges() {
        double x = 105.25, y = 48.5;
        for (var viewport : new UiRect[]{VIEW, new UiRect(0, 0, 120, 80)}) {
            var tilt = MarkerTilt.at(x, y, viewport, true);
            assertEquals(x, tilt.width() * x + tilt.dx(), 1e-10);
            assertEquals(y, tilt.slope() * x + tilt.height() * y + tilt.dy(), 1e-10);
        }
    }

    @Test
    void horizontalOnlyKeepsHeightAndBothSlopeSignsExpandTheClip() {
        var left = MarkerTilt.at(50, 12, VIEW, false);
        var right = MarkerTilt.at(350, 12, VIEW, false);
        assertEquals(1, left.height());
        assertTrue(MarkerTilt.at(50, 12, VIEW, true).height() < 1);
        assertEquals(new UiRect(32, 1, 68, 15), left.clip(30, 4, 70, 12));
        assertEquals(new UiRect(332, 1, 368, 15), right.clip(330, 4, 370, 12));
    }
}
