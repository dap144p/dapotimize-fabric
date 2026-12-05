package dev.dapdep.dapotimize.mixin.client;

import dev.dapdep.dapotimize.core.PerformanceMonitor;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientFrameMixin {
    @Inject(method = "render(Z)V", at = @At("HEAD"))
    private void dapotimize$beginFrame(boolean tick, CallbackInfo ci) {
        PerformanceMonitor.beginFrame();
    }

    @Inject(method = "render(Z)V", at = @At("RETURN"))
    private void dapotimize$endFrame(boolean tick, CallbackInfo ci) {
        PerformanceMonitor.endFrame();
    }
}
