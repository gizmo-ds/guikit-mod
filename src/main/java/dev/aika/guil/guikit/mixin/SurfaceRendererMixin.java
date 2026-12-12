package dev.aika.guil.guikit.mixin;

//? if >=1.21.6 {
import com.mojang.blaze3d.pipeline.RenderTarget;
//? if >=26.3 {
import com.mojang.renderpearl.api.commands.RenderPass;
//?} else {
//import com.mojang.blaze3d.systems.RenderPass;
//?}
//? if <26.2 {
/*import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
*///?}
import dev.aika.guil.guikit.internal.SurfaceAtlas;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.List;

/** Render extracted panels just before the GUI that samples them. Only the atlas renderer changes targets. */
@Mixin(GuiRenderer.class)
public abstract class SurfaceRendererMixin {
    @Shadow @Final private FeatureRenderDispatcher featureRenderDispatcher;
    //? if <26.2 {
    /*@Shadow @Final private MultiBufferSource.BufferSource bufferSource;
    @Shadow @Final private SubmitNodeCollector submitNodeCollector;
    *///?}

    @Inject(method = "render", at = @At("HEAD"))
    //? if >=26.2 {
    private void guikit$prepare(CallbackInfo ci) {
        SurfaceAtlas.flush(state -> new GuiRenderer(state, featureRenderDispatcher, List.of()), GuiRenderer::render);
    //?} else {
    /*private void guikit$prepare(GpuBufferSlice fog, CallbackInfo ci) {
        SurfaceAtlas.flush(state -> new GuiRenderer(state, bufferSource, submitNodeCollector, featureRenderDispatcher, List.of()),
            renderer -> renderer.render(fog));
    *///?}
    }

    @ModifyVariable(method = "draw", at = @At("STORE"), ordinal = 0)
    private RenderTarget guikit$target(RenderTarget original) {
        var pass = SurfaceAtlas.current(this);
        return pass == null ? original : pass.target();
    }

    //? if >=26.1 {
    @ModifyArgs(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Projection;setupOrtho(FFFFZ)V"))
    //?} else {
    //@ModifyArgs(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CachedOrthoProjectionMatrixBuffer;getBuffer(FF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"))
    //?}
    private void guikit$projection(Args args) {
        var pass = SurfaceAtlas.current(this);
        if (pass == null) return;
        //? if >=26.1 {
        int index = 2;
        //?} else {
        //int index = 0;
        //?}
        args.set(index, (float) pass.target().width / pass.scale());
        args.set(index + 1, (float) pass.target().height / pass.scale());
    }

    @Inject(method = "enableScissor", at = @At("HEAD"), cancellable = true)
    private void guikit$scissor(ScreenRectangle rect, RenderPass renderPass, CallbackInfo ci) {
        var pass = SurfaceAtlas.current(this);
        if (pass == null) return;
        int scale = pass.scale();
        renderPass.enableScissor(rect.left() * scale, pass.target().height - rect.bottom() * scale,
            rect.width() * scale, rect.height() * scale);
        ci.cancel();
    }
}
//?}
