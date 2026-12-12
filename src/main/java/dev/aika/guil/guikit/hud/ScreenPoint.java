package dev.aika.guil.guikit.hud;

/** A projected world position in logical GUI pixels, with camera distance in blocks. */
public record ScreenPoint(double x, double y, double distance) {
    static ScreenPoint fromClip(double x, double y, double z, double w, boolean zeroToOne,
                                int width, int height, double distanceSquared) {
        // Clip before dividing by w. Both normal and reversed depth use the same interval.
        if (!(w > 0 && Double.isFinite(w) && Math.abs(x) <= w && Math.abs(y) <= w
                && z >= (zeroToOne ? 0 : -w) && z <= w && width > 0 && height > 0)) return null;
        return new ScreenPoint((1 + x / w) * width * 0.5, (1 - y / w) * height * 0.5, Math.sqrt(distanceSquared));
    }

    /** Full size up to the given distance, then inverse-distance scaling down to the minimum. */
    public double scale(double fullSizeDistance, double minScale) {
        if (!(fullSizeDistance > 0 && Double.isFinite(fullSizeDistance) && minScale > 0 && minScale <= 1)) {
            throw new IllegalArgumentException("Expected a positive finite distance and a minimum scale in (0, 1]");
        }
        return distance <= fullSizeDistance ? 1 : Math.max(minScale, fullSizeDistance / distance);
    }
}
