package example;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.Identifier;

import java.util.List;

@JeiPlugin
public final class ExampleJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath("guikit_example", "panels");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(OffhandScreen.class, new IGuiContainerHandler<OffhandScreen>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(OffhandScreen screen) {
                return screen.getExclusionRects().stream()
                    .map(r -> new Rect2i(r.left(), r.top(), r.width(), r.height()))
                    .toList();
            }
        });
    }
}
