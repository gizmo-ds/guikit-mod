package dev.aika.guil.guikit.mixin;

//? if >=1.21.6 {
//? if >=26.3 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
//?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The public blit overload hardcodes straight alpha. Offscreen GUI colors are premultiplied. */
//? if >=26.1 {
@Mixin(net.minecraft.client.gui.GuiGraphicsExtractor.class)
//?} else {
//@Mixin(net.minecraft.client.gui.GuiGraphics.class)
//?}
public interface SurfaceBlit {
    //? if >=26.1 {
    @Invoker("innerBlit")
    //?} else {
    //@Invoker("submitBlit")
    //?}
    void guikit$blit(RenderPipeline pipeline, GpuTextureView view, GpuSampler sampler,
        int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int color);
}
//?}
