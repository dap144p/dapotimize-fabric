package dev.dapdep.dapotimize.mixin.client;

import dev.dapdep.dapotimize.core.PerformanceMonitor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudTimingMixin {
    @Unique
    private long dapotimize$renderStartedAt;

    @Inject(
        method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
        at = @At("HEAD")
    )
    private void dapotimize$beginHudRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        dapotimize$renderStartedAt = PerformanceMonitor.beginHudRender();
    }

    @Inject(
        method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
        at = @At("RETURN")
    )
    private void dapotimize$endHudRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        PerformanceMonitor.endHudRender(dapotimize$renderStartedAt);
        dapotimize$renderStartedAt = 0L;
    }
}
