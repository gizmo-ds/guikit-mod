package dev.aika.guil.guikit.hud;

import org.junit.jupiter.api.Test;

import static dev.aika.guil.guikit.hud.ScreenPoint.fromClip;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScreenPointTest {
    @Test
    void perspectiveDivideFlipsYAndPreservesFractionalGuiPixels() {
        assertEquals(new ScreenPoint(150.75, 25.25, 5), fromClip(1, 1, 0, 2, false, 201, 101, 25));
        assertEquals(new ScreenPoint(0, 101, 1), fromClip(-1, -1, 1, 1, true, 201, 101, 1));
    }

    @Test
    void rejectsPointsBehindTheCameraOutsideTheViewportOrAtInfinity() {
        for (double w : new double[]{-1, 0, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertNull(fromClip(0, 0, 0, w, false, 100, 80, 1));
        }
        for (double coordinate : new double[]{-1.01, 1.01, Double.NaN}) {
            assertNull(fromClip(coordinate, 0, 0, 1, false, 100, 80, 1));
            assertNull(fromClip(0, coordinate, 0, 1, false, 100, 80, 1));
            assertNull(fromClip(0, 0, coordinate, 1, false, 100, 80, 1));
        }
        assertNull(fromClip(0, 0, 0, 1, false, 0, 80, 1));
    }

    @Test
    void honorsBothDepthConventions() {
        assertNotNull(fromClip(0, 0, -1, 1, false, 100, 80, 1));
        assertNull(fromClip(0, 0, -0.01, 1, true, 100, 80, 1));
        assertNotNull(fromClip(0, 0, 0, 1, true, 100, 80, 1));
        assertNotNull(fromClip(0, 0, 1, 1, true, 100, 80, 1));
    }

    @Test
    void distanceScalingRespectsBothLimits() {
        var point = new ScreenPoint(0, 0, 16);
        assertEquals(1, point.scale(32, 0.25));
        assertEquals(0.5, point.scale(8, 0.25));
        assertEquals(0.25, point.scale(2, 0.25));
        assertThrows(IllegalArgumentException.class, () -> point.scale(0, 0.25));
        assertThrows(IllegalArgumentException.class, () -> point.scale(4, Double.NaN));
    }
}
