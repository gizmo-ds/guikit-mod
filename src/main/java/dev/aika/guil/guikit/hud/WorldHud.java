package dev.aika.guil.guikit.hud;

import dev.aika.guil.ui.UiNode;
import net.minecraft.world.phys.Vec3;

/** A HUD that can anchor nodes to world coordinates. Blocks do not occlude the markers. */
public abstract class WorldHud extends MinecraftHud {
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
    }

    static void position(UiNode marker, ScreenPoint point, double scale) {
        var box = marker.bounds();
        double x = point.x() - box.left() - box.width() * 0.5;
        // GUIL zooms around the center. Keep the bottom edge fixed as the height changes.
        double y = point.y() - box.bottom() + box.height() * (1 - scale) * 0.5;
        marker.visual(v -> v.translateX(x).translateY(y).scale(scale));
    }
}
