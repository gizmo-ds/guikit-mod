package dev.aika.guil.guikit.widget;

import dev.aika.guil.ui.UiRect;

/** Orthographic projection in view space (+X right, +Y up, +Z toward the viewer). */
final class HeadProjection {
    @FunctionalInterface
    interface Painter {
        /** Paint an 8x8 skin region at the given origin with two projected edge vectors. */
        void face(int u, int v, float x, float y, float ux, float uy, float vx, float vy, int color);
    }

    private record Axis(double x, double y, double z) {
        Axis opposite() { return new Axis(-x, -y, -z); }
    }

    private Axis light = direction(-1, 1, 1);
    private double ambient = 0.65, diffuse = 0.35;
    private boolean lit = true;

    void lighting(boolean enabled) { lit = enabled; }
    void ambient(double value) { ambient = intensity(value); }
    void diffuse(double value) { diffuse = intensity(value); }
    void lightDirection(double x, double y, double z) { light = direction(x, y, z); }

    private static Axis direction(double x, double y, double z) {
        double length = Math.hypot(Math.hypot(x, y), z);
        if (!Double.isFinite(length) || length == 0) throw new IllegalArgumentException("Invalid light direction");
        return new Axis(x / length, y / length, z / length);
    }

    private static double intensity(double value) {
        if (!(value >= 0 && value <= 1)) throw new IllegalArgumentException("Intensity must be in [0, 1]");
        return value;
    }

    void paint(UiRect bounds, double yaw, double pitch, boolean hat, double opacity, Painter painter) {
        double a = Math.toRadians(yaw), b = Math.toRadians(pitch);
        double sa = Math.sin(a), ca = Math.cos(a), sb = Math.sin(b), cb = Math.cos(b);
        Axis right = new Axis(ca, sa * sb, -sa * cb);
        Axis up = new Axis(0, cb, sb);
        Axis front = new Axis(sa, -ca * sb, ca * cb);
        Axis left = right.opposite(), down = up.opposite(), back = front.opposite();
        // Keep the size constant as the cube turns. The outer layer extends 0.25 texel on each side.
        double size = Math.min(bounds.width(), bounds.height()) / Math.sqrt(3);
        double cx = bounds.left() + bounds.width() * 0.5, cy = bounds.top() + bounds.height() * 0.5;
        int alpha = (int) Math.round(opacity * 255) << 24;
        for (int offset = 0; offset <= (hat ? 32 : 0); offset += 32) {
            double half = size * (offset == 0 ? 4 / 8.5 : 0.5);
            face(painter, cx, cy, half, alpha, offset + 8, 8, front, right, down);
            face(painter, cx, cy, half, alpha, offset + 24, 8, back, left, down);
            face(painter, cx, cy, half, alpha, offset, 8, left, front, down);
            face(painter, cx, cy, half, alpha, offset + 16, 8, right, back, down);
            face(painter, cx, cy, half, alpha, offset + 8, 0, up, right, front);
            face(painter, cx, cy, half, alpha, offset + 16, 0, down, right, back);
        }
    }

    private void face(Painter painter, double cx, double cy, double half, int alpha,
                      int u, int v, Axis normal, Axis horizontal, Axis vertical) {
        if (normal.z <= 1e-8) return;
        double dot = normal.x * light.x + normal.y * light.y + normal.z * light.z;
        int level = lit ? (int) Math.round(255 * Math.min(1, ambient + diffuse * Math.max(0, dot))) : 255;
        painter.face(u, v,
            (float) (cx + half * (normal.x - horizontal.x - vertical.x)),
            (float) (cy - half * (normal.y - horizontal.y - vertical.y)),
            (float) (2 * half * horizontal.x), (float) (-2 * half * horizontal.y),
            (float) (2 * half * vertical.x), (float) (-2 * half * vertical.y), alpha | level * 0x010101);
    }
}
