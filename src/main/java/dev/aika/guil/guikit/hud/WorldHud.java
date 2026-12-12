package dev.aika.guil.guikit.hud;

import dev.aika.guil.guikit.internal.MarkerTilt;
import dev.aika.guil.guikit.internal.MinecraftCanvas;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.UiNode;
import net.minecraft.world.phys.Vec3;

/** A HUD that can anchor nodes to world coordinates. Blocks do not occlude the markers. */
public abstract class WorldHud extends MinecraftHud {
    /** Screen-space approximations. Both tilted modes keep the bottom center fixed. */
    public enum Billboard {
        /** Keep the panel parallel to the screen. */
        SCREEN,
        /** Tilt towards the center and shorten the panel near the top and bottom. */
        CAMERA,
        /** Tilt based on horizontal position only, preserving vertical size. */
        CYLINDRICAL
    }

    private MinecraftCanvas frame;

    /** Applies to world markers in this layer, leaving ordinary HUD nodes flat. */
    protected Billboard billboard() { return Billboard.SCREEN; }

    @Override
    final void updateFrame(PaintCanvas canvas) {
        frame = canvas.unwrap(MinecraftCanvas.class);
        try {
            update();
        } finally {
            frame = null;
        }
    }

    final void orient(UiNode marker, ScreenPoint point) {
        var mode = billboard();
        if (mode != Billboard.SCREEN && frame != null) {
            frame.mark(marker, MarkerTilt.at(point.x(), point.y(), runtime().viewport(), mode == Billboard.CAMERA));
        }
    }

    /** Projects a position during update. Returns null before the camera is ready or outside its frustum. */
    protected final ScreenPoint project(Vec3 position) {
        var viewport = runtime().viewport();
        return HudRenderer.project(position, viewport.width(), viewport.height());
    }

    /** Anchors a marker's bottom center at a world position at its natural size. */
    protected final void place(UiNode marker, Vec3 position) {
        place(marker, project(position), 1);
    }

    /** Sets the marker's base visual. Use a direct child of the viewport. A null point hides it. */
    protected final void place(UiNode marker, ScreenPoint point, double scale) {
        if (point == null) {
            marker.visual(v -> v.opacity(0));
            return;
        }
        runtime().layout(); // Resolve pending resizes or content changes before reading the layout box.
        position(marker, point, scale);
        orient(marker, point);
    }

    static void position(UiNode marker, ScreenPoint point, double scale) {
        var box = marker.bounds();
        double x = point.x() - box.left() - box.width() * 0.5;
        double y = point.y() - box.bottom();
        marker.transformOrigin(0.5, 1).visual(v -> v.translateX(x).translateY(y).scale(scale));
    }
}
