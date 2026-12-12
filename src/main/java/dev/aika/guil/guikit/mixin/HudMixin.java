package dev.aika.guil.guikit.mixin;

import dev.aika.guil.guikit.hud.HudRenderer;
//? if >=1.21.1 {
import net.minecraft.client.DeltaTracker;
//?}
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
//import net.minecraft.client.gui.Gui;
//?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else if !forge {
//import net.minecraft.client.gui.GuiGraphics;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.2 {
@Mixin(Hud.class)
//?} else {
//@Mixin(Gui.class)
//?}
public abstract class HudMixin {
    //? if >=26.1 {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void guikit$render(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        HudRenderer.render(graphics, delta);
    }
    //?} else if >=1.21.1 {
    /*@Inject(method = "render", at = @At("TAIL"))
    private void guikit$render(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        HudRenderer.render(graphics, delta);
    }
    *///?} else if fabric {
    /*@Inject(method = "render", at = @At("TAIL"))
    private void guikit$render(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        HudRenderer.render(graphics, partialTick);
    }
    *///?}

    @Inject(method = "onDisconnected", at = @At("HEAD"))
    private void guikit$onDisconnected(CallbackInfo ci) {
        HudRenderer.reset();
    }
}
