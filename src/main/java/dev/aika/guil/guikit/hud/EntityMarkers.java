package dev.aika.guil.guikit.hud;

import dev.aika.guil.ui.ReadOnlyState;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiRuntime;
import dev.aika.guil.ui.UiScope;

import java.util.IdentityHashMap;
import java.util.function.BiFunction;

/** Keep the same subtree while an entity is visible, even if its position or content changes. */
final class EntityMarkers<T> {
    final UiNode root = Ui.column().style(s -> s.fill());
    private final IdentityHashMap<T, Entry> entries = new IdentityHashMap<>();
    private final ReadOnlyState<BiFunction<T, UiScope, EntityHud.Marker>> factory;

    EntityMarkers(UiScope scope, BiFunction<T, UiScope, EntityHud.Marker> factory) {
        this.factory = scope.state(factory);
    }

    void show(T entity, ScreenPoint point, double scale) {
        Entry entry = entries.computeIfAbsent(entity, Entry::new);
        entry.point = point;
        entry.scale = scale;
        entry.update.run();
    }

    void finishFrame(UiRuntime runtime) {
        var iterator = entries.values().iterator();
        while (iterator.hasNext()) {
            Entry entry = iterator.next();
            if (entry.point == null) {
                iterator.remove();
                root.remove(entry.anchor);
            }
        }
        // Resolve every content change together. Moving a node dirties geometry for the entire tree.
        runtime.layout();
        for (Entry entry : entries.values()) {
            WorldHud.position(entry.anchor, entry.point, entry.scale);
            entry.point = null;
        }
    }

    private final class Entry {
        final UiNode anchor;
        Runnable update;
        ScreenPoint point;
        double scale;

        Entry(T entity) {
            // switchOn gives each marker a child scope that GUIL disposes when the anchor detaches.
            anchor = Ui.switchOn(factory, create -> scope -> {
                var marker = create.apply(entity, scope);
                update = marker.update();
                return marker.content();
            }).style(s -> s.absolute().left(0).top(0));
            root.add(anchor);
        }
    }
}
