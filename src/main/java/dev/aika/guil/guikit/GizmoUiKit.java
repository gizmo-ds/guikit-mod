package dev.aika.guil.guikit;

//? if fabric {
import net.fabricmc.api.ModInitializer;

public final class GizmoUiKit implements ModInitializer {
    @Override
    public void onInitialize() {
    }
}
//?} else {
/*//? if forge {
/^import net.minecraftforge.fml.common.Mod;

@Mod("guikit")
^///?} else {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = "guikit", dist = Dist.CLIENT)
//?}
public final class GizmoUiKit {
}
*///?}
