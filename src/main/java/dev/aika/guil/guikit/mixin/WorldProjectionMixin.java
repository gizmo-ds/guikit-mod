package dev.aika.guil.guikit.mixin;

import dev.aika.guil.guikit.hud.HudRenderer;
//? if >=26.1 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//?} else {
/*import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
*///?}
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.1 {
@Mixin(GameRenderer.class)
//?} else {
//@Mixin(LevelRenderer.class)
//?}
public abstract class WorldProjectionMixin {
    //? if >=26.1 {
    @Shadow @Final private GameRenderState gameRenderState;
    @Shadow protected abstract void bobHurt(CameraRenderState camera, PoseStack pose);
    @Shadow protected abstract void bobView(CameraRenderState camera, PoseStack pose);

    // GUI extraction precedes level rendering. Apply the same camera bob to a private copy.
    @Inject(method = "extractCamera", at = @At("TAIL"))
    private void guikit$capture(CallbackInfo ci) {
        if (!HudRenderer.needsProjection()) return;
        var camera = gameRenderState.levelRenderState.cameraRenderState;
        var bob = new PoseStack();
        bobHurt(camera, bob);
        if (gameRenderState.optionsRenderState.bobView) bobView(camera, bob);
        var matrix = new Matrix4f(camera.projectionMatrix).mul(bob.last().pose()).mul(camera.viewRotationMatrix);
        //? if >=26.2 {
        boolean zeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
        //?} else {
        //boolean zeroToOne = RenderSystem.getDevice().isZZeroToOne();
        //?}
        HudRenderer.capture(camera.pos, matrix, zeroToOne);
    }
    //?}
    //? if <26.1 {
    //@Inject(method = "renderLevel", at = @At("HEAD"))
    //?}
    //? if >=1.21.11 && <26.1 {
    /*private void guikit$capture(com.mojang.blaze3d.resource.GraphicsResourceAllocator allocator,
            net.minecraft.client.DeltaTracker ticks, boolean outline, Camera camera, Matrix4f view, Matrix4f projection,
            Matrix4f culling, com.mojang.blaze3d.buffers.GpuBufferSlice fog, org.joml.Vector4f color, boolean sky, CallbackInfo ci) {
    *///?} else if >=1.21.4 && <1.21.11 {
    /*private void guikit$capture(com.mojang.blaze3d.resource.GraphicsResourceAllocator allocator,
            net.minecraft.client.DeltaTracker ticks, boolean outline, Camera camera, net.minecraft.client.renderer.GameRenderer renderer,
            Matrix4f view, Matrix4f projection, CallbackInfo ci) {
    *///?} else if >=1.21.1 && <1.21.4 {
    /*private void guikit$capture(net.minecraft.client.DeltaTracker ticks, boolean outline, Camera camera,
            net.minecraft.client.renderer.GameRenderer renderer, net.minecraft.client.renderer.LightTexture light,
            Matrix4f view, Matrix4f projection, CallbackInfo ci) {
    *///?} else if <1.21.1 {
    /*private void guikit$capture(com.mojang.blaze3d.vertex.PoseStack pose, float ticks, long time, boolean outline,
            Camera camera, net.minecraft.client.renderer.GameRenderer renderer, net.minecraft.client.renderer.LightTexture light,
            Matrix4f projection, CallbackInfo ci) {
        Matrix4f view = pose.last().pose();
    *///?}
        //? if >=1.21.11 && <26.1 {
        //if (HudRenderer.needsProjection()) HudRenderer.capture(camera.position(), new Matrix4f(projection).mul(view), false);
        //?} else if <1.21.11 {
        //if (HudRenderer.needsProjection()) HudRenderer.capture(camera.getPosition(), new Matrix4f(projection).mul(view), false);
        //?}
    //? if <26.1 {
    //}
    //?}
}
