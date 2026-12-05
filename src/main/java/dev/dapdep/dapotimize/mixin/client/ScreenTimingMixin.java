package dev.dapdep.dapotimize.mixin.client;

import dev.dapdep.dapotimize.core.PerformanceMonitor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenTimingMixin {
    @Unique
    private long dapotimize$renderStartedAt;

    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"))
    private void dapotimize$beginScreenRender(
        DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci
    ) {
        dapotimize$renderStartedAt = PerformanceMonitor.beginScreenRender();
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("RETURN"))
    private void dapotimize$endScreenRender(
        DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci
    ) {
        PerformanceMonitor.endScreenRender(dapotimize$renderStartedAt);
        dapotimize$renderStartedAt = 0L;
    }
}
