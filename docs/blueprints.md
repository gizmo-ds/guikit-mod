# Blueprint editors

GUIKit bundles `guil-graph`. Use `Graph` to store nodes, parameter values and connections. Mount `GraphEditor` in a `MinecraftScreen` or `MinecraftUi` to edit them. Your mod decides how to interpret and save the graph.

```java
import dev.aika.guil.graph.Graph;
import dev.aika.guil.graph.GraphEditor;
import dev.aika.guil.graph.NodeType;
import dev.aika.guil.guikit.screen.MinecraftScreen;
import dev.aika.guil.guikit.theme.VanillaGraphTheme;
import dev.aika.guil.ui.Element;
import net.minecraft.network.chat.Component;

public final class BlueprintScreen extends MinecraftScreen {
    private final Graph graph = new Graph();

    public BlueprintScreen() {
        super(Component.literal("Blueprint"));
        var number = new NodeType.PortType("number", 0xFFFF5252);
        var player = NodeType.builder("player").title("Player").output("health", number).build();
        var bar = NodeType.builder("bar").title("Health bar").input("value", number).build();
        long source = graph.add(player, 16, 20);
        long target = graph.add(bar, 280, 76);
        graph.connect(graph.node(source).port("health"), graph.node(target).port("value"));
    }

    @Override
    protected Element createContent(int width, int height) {
        return GraphEditor.builder(graph).theme(VanillaGraphTheme.create()).build();
    }
}
```

Drag a title to move a node, drag empty space to pan and scroll to zoom. Drag between compatible ports to connect them. Drag a connected input to a different output to change its source. Escape cancels a pending connection. Right-click an input to disconnect it.

The theme applies to one editor. It draws the stone background, beveled cards, sockets and outlined right-angle wires. Use `VanillaGraphTheme.create().toBuilder()` to override individual styles. A painter supplied by a `PortType` takes precedence over the theme's socket painter. Embedded controls use the screen's `UiTheme`.

For light cards on a dark grid, pass `TerminalGraphTheme.create()` to the editor builder and return `TerminalTheme.INSTANCE` from the screen's `theme()` method; pair `TerminalGraphTheme.dark()` with `TerminalTheme.DARK` for dark cards on a deeper grid. Both classes live in `dev.aika.guil.guikit.theme`. The grid follows the canvas as you pan and zoom. A filled socket indicates a connection.

Give embedded editors a definite viewport. In a column with a toolbar, mount the editor with `editor.mount(scope).style(s -> s.grow(1).flexBasis(0))` inside a parent with a fixed or filled height.

Read `graph.snapshot()` for the current document. To follow edits, register `scope.onDispose(graph.onChange(listener))` during mounting. The listener receives a committed snapshot and must not mutate the graph during that callback. Keep the graph outside the screen if edits should survive creating a new screen.

The [Fabric example](../examples/fabric/src/main/java/example/BlueprintScreen.java) adds parameter sliders and context menus for adding and removing nodes.
