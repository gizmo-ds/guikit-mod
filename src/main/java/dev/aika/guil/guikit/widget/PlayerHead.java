package dev.aika.guil.guikit.widget;

import dev.aika.guil.guikit.screen.PointerCursor;
import dev.aika.guil.ui.CustomNode;
import dev.aika.guil.ui.CustomPainter;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.Ui;

/** One player head and its GUIL node. Enabling a movement mode replaces the previous one. */
public final class PlayerHead {
    @FunctionalInterface
    interface Renderer {
        void paint(PaintContext context, HeadProjection projection, double yaw, double pitch, boolean hat);
    }

    private final HeadProjection projection = new HeadProjection();
    private final CustomNode node;
    private boolean hat = true, follow;
    private double yaw, pitch, speed;
    private long lastFrame = Long.MIN_VALUE;

    PlayerHead(int size, Renderer renderer) {
        if (size <= 0) throw new IllegalArgumentException("size must be positive");
        node = Ui.custom(CustomPainter.clipped(context -> {
            updateAngles(context);
            renderer.paint(context, projection, yaw, pitch, hat);
        })).style(style -> style.size(size, size));
    }

    public CustomNode node() { return node; }
    public double yaw() { return yaw; }
    public double pitch() { return pitch; }

    /** Degrees. Zero faces the viewer, positive angles turn to screen right. */
    public PlayerHead yaw(double degrees) { yaw = finite(degrees) % 360; return this; }

    /** Degrees. Positive angles look down. */
    public PlayerHead pitch(double degrees) { pitch = finite(degrees) % 360; return this; }

    public PlayerHead hat(boolean visible) { hat = visible; return this; }
    public PlayerHead lighting(boolean enabled) { projection.lighting(enabled); return this; }
    public PlayerHead ambient(double intensity) { projection.ambient(intensity); return this; }
    public PlayerHead diffuse(double intensity) { projection.diffuse(intensity); return this; }

    /** Direction toward the light in view space. Positive axes point right, up and toward the viewer. */
    public PlayerHead lightDirection(double x, double y, double z) {
        projection.lightDirection(x, y, z);
        return this;
    }

    /** Rotate around the vertical axis at a signed speed, or use zero to stop. */
    public PlayerHead autoRotate(double degreesPerSecond) {
        speed = finite(degreesPerSecond);
        lastFrame = Long.MIN_VALUE;
        if (speed != 0) {
            follow = false;
            draggable(false);
        }
        return this;
    }

    public PlayerHead followMouse(boolean enabled) {
        follow = enabled;
        if (enabled) {
            speed = 0;
            draggable(false);
        }
        return this;
    }

    /** Drag with the primary button. One widget width turns the head 180 degrees. */
    public PlayerHead draggable(boolean enabled) {
        if (enabled) {
            follow = false;
            speed = 0;
            PointerCursor.set(node, PointerCursor.HAND, PointerCursor.MOVE);
        } else {
            PointerCursor.clear(node);
        }
        node.onDrag(0, enabled ? (x, y, dx, dy) -> {
            double scale = 180.0 / Math.max(1, node.bounds().width());
            yaw(yaw + dx * scale);
            pitch(Math.max(-90, Math.min(90, pitch + dy * scale)));
        } : null);
        return this;
    }

    private void updateAngles(PaintContext context) {
        if (speed != 0) {
            long now = context.nanoTime();
            if (lastFrame != Long.MIN_VALUE) yaw(yaw + speed * ((now - lastFrame) * 1e-9));
            lastFrame = now;
        } else if (follow && Double.isFinite(context.mouseX()) && Double.isFinite(context.mouseY())) {
            var box = context.bounds();
            double dx = context.mouseX() - box.left() - box.width() * 0.5;
            double dy = context.mouseY() - box.top() - box.height() * 0.5;
            yaw = Math.toDegrees(Math.atan2(dx, box.width()));
            pitch = Math.toDegrees(Math.atan2(dy, Math.hypot(dx, box.width())));
        }
    }

    private static double finite(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Expected finite degrees");
        return value;
    }
}
