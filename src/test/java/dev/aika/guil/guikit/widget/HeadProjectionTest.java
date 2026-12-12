package dev.aika.guil.guikit.widget;

import dev.aika.guil.ui.UiRect;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HeadProjectionTest {
    private static final UiRect BOX = new UiRect(13, 7, 93, 72);
    private final HeadProjection projection = new HeadProjection();
    private record Face(int u, int v, float x, float y, float ux, float uy, float vx, float vy, int color) { }

    private List<Face> faces(double yaw, double pitch, boolean hat) {
        var faces = new ArrayList<Face>();
        projection.paint(BOX, yaw, pitch, hat, 0.5, (u, v, x, y, ux, uy, vx, vy, color) ->
            faces.add(new Face(u, v, x, y, ux, uy, vx, vy, color)));
        return faces;
    }

    @Test
    void cardinalViewsUseTheVanillaSkinLayout() {
        int[][] views = {{0, 0, 8, 8}, {90, 0, 0, 8}, {-90, 0, 16, 8}, {180, 0, 24, 8},
            {0, 90, 8, 0}, {0, -90, 16, 0}};
        for (var view : views) {
            var faces = faces(view[0], view[1], true);
            assertEquals(2, faces.size());
            var base = faces.get(0);
            var hat = faces.get(1);
            assertEquals(view[2], base.u);
            assertEquals(view[3], base.v);
            assertEquals(base.u + 32, hat.u);
            assertEquals(base.v, hat.v);
            assertTrue(base.ux > 0 && base.vy > 0);
            assertEquals(8.5 / 8, hat.ux / base.ux, 1e-5);
            assertEquals(53, hat.x + hat.ux / 2, 1e-5);
            assertEquals(39.5, hat.y + hat.vy / 2, 1e-5);
        }
    }

    @Test
    void visibleFacesStayInsideTheWidgetAndHatIsPaintedLast() {
        for (int yaw = -180; yaw <= 180; yaw += 15) {
            for (int pitch = -90; pitch <= 90; pitch += 15) {
                var faces = faces(yaw, pitch, true);
                assertTrue(faces.size() >= 2 && faces.size() <= 6);
                for (int i = 0; i < faces.size(); i++) {
                    var f = faces.get(i);
                    assertEquals(i >= faces.size() / 2, f.u >= 32);
                    assertTrue(f.ux * f.vy - f.uy * f.vx > 0);
                    for (int corner = 0; corner < 4; corner++) {
                        int a = corner & 1, b = corner >> 1;
                        assertTrue(BOX.contains(f.x + a * f.ux + b * f.vx, f.y + a * f.uy + b * f.vy));
                    }
                }
            }
        }
    }

    @Test
    void lightingUsesViewSpaceNormalsAndPreservesAlpha() {
        projection.lightDirection(0, 0, 5);
        projection.ambient(0.2);
        projection.diffuse(0.6);
        assertEquals(0x80CCCCCC, faces(0, 0, false).get(0).color);
        assertEquals(0x80808080, faces(60, 0, false).get(0).color);
        projection.lightDirection(0, 0, -1);
        assertEquals(0x80333333, faces(0, 0, false).get(0).color);
        projection.lighting(false);
        var bare = faces(35, 25, false);
        assertEquals(3, bare.size());
        assertTrue(bare.stream().allMatch(f -> f.color == 0x80FFFFFF));
    }

    @Test
    void rejectsInvalidLightParameters() {
        assertThrows(IllegalArgumentException.class, () -> projection.lightDirection(0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> projection.lightDirection(1, Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> projection.diffuse(-0.1));
        assertThrows(IllegalArgumentException.class, () -> projection.ambient(1.1));
    }
}
