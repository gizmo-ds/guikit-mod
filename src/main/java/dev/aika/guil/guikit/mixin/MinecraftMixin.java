package dev.aika.guil.guikit.mixin;

import dev.aika.guil.guikit.Constants;
import dev.aika.guil.guikit.hud.HudRenderer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "run", at = @At("HEAD"))
    private void guikit$onRun(CallbackInfo ci) {
        Constants.LOG.info("GUIKit client mixin applied");
    }

    @Inject(method = {"setLevel", "close"}, at = @At("HEAD"))
    private void guikit$resetHud(CallbackInfo ci) {
        HudRenderer.reset();
    }
}
