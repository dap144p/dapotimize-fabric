package dev.dapdep.dapotimize.mixin.client;

import dev.dapdep.dapotimize.core.PerformanceMonitor;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public abstract class WindowSwapBuffersTimingMixin {
    @Unique
    private long dapotimize$swapStartedAt;

    @Inject(
        method = "swapBuffers(Lnet/minecraft/client/util/tracy/TracyFrameCapturer;)V",
        at = @At("HEAD")
    )
    private void dapotimize$beginWindowSwap(CallbackInfo ci) {
        dapotimize$swapStartedAt = PerformanceMonitor.beginWindowSwap();
    }

    @Inject(
        method = "swapBuffers(Lnet/minecraft/client/util/tracy/TracyFrameCapturer;)V",
        at = @At("RETURN")
    )
    private void dapotimize$endWindowSwap(CallbackInfo ci) {
        PerformanceMonitor.endWindowSwap(dapotimize$swapStartedAt);
        dapotimize$swapStartedAt = 0L;
    }
}
