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

    // RenderStateShard.MAIN_TARGET rebinds the framebuffer at each batch on 1.21.4.
    //? if >=1.21.2 && <1.21.6 {
    /*@Inject(method = "getMainRenderTarget", at = @At("HEAD"), cancellable = true)
    private void guikit$panelTarget(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<com.mojang.blaze3d.pipeline.RenderTarget> ci) {
        var target = dev.aika.guil.guikit.internal.LegacySurface.current();
        if (target != null) ci.setReturnValue(target);
    }
    *///?}

    @Inject(method = "close", at = @At("HEAD"))
    private void guikit$closeSurfaces(CallbackInfo ci) {
        dev.aika.guil.guikit.internal.MinecraftCanvas.closeSurfaces();
    }

    @Inject(method = {"setLevel", "close"}, at = @At("HEAD"))
    private void guikit$resetHud(CallbackInfo ci) {
        HudRenderer.reset();
    }
}
