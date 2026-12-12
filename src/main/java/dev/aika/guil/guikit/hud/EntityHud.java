package dev.aika.guil.guikit.hud;

import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiScope;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

/** A retained marker above each visible entity of a given type within camera range. */
public abstract class EntityHud<T extends Entity> extends WorldHud {
    private final Class<T> type;
    private final double range;
    private EntityMarkers<T> markers;

    protected EntityHud(Class<T> type, double range) {
        this.type = Objects.requireNonNull(type);
        if (!(range > 0 && Double.isFinite(range))) throw new IllegalArgumentException("Expected a positive finite range");
        this.range = range;
    }

    /** Content and its refresh callback, run before layout on every visible frame including the first. */
    public record Marker(UiNode content, Runnable update) {
        public Marker {
            Objects.requireNonNull(content);
            Objects.requireNonNull(update);
        }

        public Marker(UiNode content) {
            this(content, () -> { });
        }
    }

    /** Called once per uninterrupted appearance. Use scope.onDispose for per-entity cleanup. */
    protected abstract Marker createMarker(T entity, UiScope scope);

    /** Additional filter for living, visible candidates other than the camera entity. */
    protected boolean shouldShow(T entity) { return true; }

    /** Vertical gap in blocks above the entity's bounding box. */
    protected double offset(T entity) { return 0.25; }

    protected double scale(T entity, ScreenPoint point) { return point.scale(12, 0.65); }

    /** By default a block's visual shape can obscure the line from the camera to the entity's eyes. */
    protected boolean showThroughWalls(T entity) { return false; }

    @Override
    protected final Element createContent() {
        return scope -> {
            markers = new EntityMarkers<>(this::createMarker);
            scope.onDispose(() -> markers = null);
            return markers.root;
        };
    }

    @Override
    protected final void update() {
        var client = Minecraft.getInstance();
        var camera = HudRenderer.cameraPosition();
        if (camera != null) {
            for (Entity candidate : client.level.entitiesForRendering()) {
                if (!type.isInstance(candidate) || candidate == client.getCameraEntity() || !candidate.isAlive()
                        || candidate.isSpectator() || candidate.isInvisibleTo(client.player)) continue;
                T entity = type.cast(candidate);
                if (!shouldShow(entity)) continue;
                var feet = entity.getPosition(HudRenderer.partialTick(entity));
                var anchor = feet.add(0, entity.getBbHeight() + offset(entity), 0);
                if (camera.distanceToSqr(anchor) > range * range) continue;
                var point = project(anchor);
                if (point == null || !showThroughWalls(entity) && occluded(entity, camera, feet)) continue;
                var marker = markers.show(entity, point, scale(entity, point));
                if (markers == null) return; // A marker callback closed the layer.
                orient(marker, point);
            }
        }
        markers.finishFrame(runtime());
    }

    private static boolean occluded(Entity entity, Vec3 camera, Vec3 feet) {
        var eyes = feet.add(0, entity.getEyeHeight(), 0);
        var ray = new ClipContext(camera, eyes, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity);
        return entity.level().clip(ray).getType() != HitResult.Type.MISS;
    }
}
