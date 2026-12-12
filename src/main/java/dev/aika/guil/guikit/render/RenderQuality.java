package dev.aika.guil.guikit.render;

/** Filtering for bounded GUIL panels. Supersampling factors are per axis, relative to physical pixels. */
public enum RenderQuality {
    /** Use Minecraft's normal GUI drawing path. */
    NONE(0),
    /** Rasterize at native resolution, then apply billboard tilt with bilinear filtering. */
    LINEAR(1),
    /** Average four samples per output pixel, including tilted edges. */
    SSAA_2X(2),
    /** Average sixteen samples per output pixel in two reduction passes. */
    SSAA_4X(4);

    private final int samples;

    RenderQuality(int samples) { this.samples = samples; }

    public int samples() { return samples; }
}
