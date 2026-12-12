package dev.aika.guil.guikit.hud;

import dev.aika.guil.guikit.internal.MinecraftCanvas;
import dev.aika.guil.guikit.render.RenderQuality;
import dev.aika.guil.guikit.theme.VanillaTheme;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.UiHost;
import dev.aika.guil.ui.UiRuntime;
import dev.aika.guil.ui.UiTheme;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/** A passive, full-viewport GUIL layer. Register and close it on the client thread. */
public abstract class MinecraftHud implements AutoCloseable {
    // Registrations can change from an update or disposal callback, including during iteration.
    private static final List<MinecraftHud> LAYERS = new CopyOnWriteArrayList<>();
    private boolean registered;
    private UiRuntime runtime;

    /** Registers this instance once. Later registrations paint on top of earlier ones. */
    public final void register() {
        if (!registered) {
            registered = true;
            LAYERS.add(this);
        }
    }

    /** Builds a fresh tree on the first visible frame in each level. */
    protected abstract Element createContent();

    /** Filtering for bounded direct children of the viewport. */
    protected RenderQuality renderQuality() { return RenderQuality.NONE; }

    protected UiTheme theme() {
        return VanillaTheme.INSTANCE;
    }

    /** Hidden layers retain their state but skip updates and painting. */
    protected boolean isVisible() {
        return true;
    }

    /** Refresh bound state after mounting or resizing, before painting each visible frame. */
    protected void update() { }

    void updateFrame(PaintCanvas canvas) { update(); }

    /** The mounted tree, or null before the first visible frame and after disposal. */
    protected final UiRuntime runtime() {
        return runtime;
    }

    /** Unregisters this layer and releases its mounted tree. It may be registered again. */
    @Override
    public final void close() {
        if (registered) {
            registered = false;
            LAYERS.removeIf(layer -> layer == this);
            unmount();
        }
    }

    private void unmount() {
        UiRuntime previous = runtime;
        runtime = null;
        if (previous != null) previous.close();
    }

    static void reset() {
        Throwable failure = null;
        for (MinecraftHud layer : LAYERS) {
            try {
                layer.unmount();
            } catch (RuntimeException | Error ex) {
                if (failure == null) failure = ex;
                else if (failure != ex) failure.addSuppressed(ex);
            }
        }
        if (failure instanceof RuntimeException ex) throw ex;
        if (failure instanceof Error ex) throw ex;
    }

    static boolean hasLayers() {
        return !LAYERS.isEmpty();
    }

    static boolean hasWorldLayers() {
        for (MinecraftHud layer : LAYERS) {
            if (layer instanceof WorldHud) return true;
        }
        return false;
    }

    static void invalidateTextMetrics() {
        for (MinecraftHud layer : LAYERS) {
            if (layer.runtime != null) layer.runtime.invalidateTextMetrics();
        }
    }

    static void renderAll(PaintCanvas canvas, int width, int height, Function<UiTheme, UiHost> host) {
        for (MinecraftHud layer : LAYERS) {
            if (layer.registered && layer.isVisible()) layer.render(canvas, width, height, host);
        }
    }

    private void render(PaintCanvas canvas, int width, int height, Function<UiTheme, UiHost> host) {
        if (runtime == null) {
            runtime = new UiRuntime(createContent(), host.apply(theme()), width, height);
            if (!registered) {
                unmount();
                return;
            }
        } else {
            var viewport = runtime.viewport();
            if (viewport.width() != width || viewport.height() != height) runtime.resize(width, height);
        }
        if (canvas instanceof MinecraftCanvas backend) backend.quality(renderQuality());
        updateFrame(canvas);
        if (runtime != null) runtime.render(canvas);
    }
}
