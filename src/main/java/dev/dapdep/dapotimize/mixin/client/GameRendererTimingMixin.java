package dev.dapdep.dapotimize.mixin.client;

import dev.dapdep.dapotimize.core.PerformanceMonitor;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererTimingMixin {
    @Unique
    private long dapotimize$renderStartedAt;

    @Inject(
        method = "render(Lnet/minecraft/client/render/RenderTickCounter;Z)V",
        at = @At("HEAD")
    )
    private void dapotimize$beginGameRenderer(CallbackInfo ci) {
        dapotimize$renderStartedAt = PerformanceMonitor.beginGameRenderer();
    }

    @Inject(
        method = "render(Lnet/minecraft/client/render/RenderTickCounter;Z)V",
        at = @At("RETURN")
    )
    private void dapotimize$endGameRenderer(CallbackInfo ci) {
        PerformanceMonitor.endGameRenderer(dapotimize$renderStartedAt);
        dapotimize$renderStartedAt = 0L;
    }
}
