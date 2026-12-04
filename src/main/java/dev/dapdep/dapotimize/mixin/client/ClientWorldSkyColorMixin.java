package dev.dapdep.dapotimize.mixin.client;

import dev.dapdep.dapotimize.modules.rendering.SkyColorCache;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public abstract class ClientWorldSkyColorMixin {
    @Inject(
        method = "getSkyColor(Lnet/minecraft/util/math/Vec3d;F)I",
        at = @At("HEAD"),
        cancellable = true
    )
    private void dapotimize$reuseSameFrameSkyColor(
        Vec3d cameraPos,
        float tickProgress,
        CallbackInfoReturnable<Integer> cir
    ) {
        if (SkyColorCache.lookup((ClientWorld) (Object) this, cameraPos, tickProgress)) {
            cir.setReturnValue(SkyColorCache.cachedColor());
        }
    }

    @Inject(
        method = "getSkyColor(Lnet/minecraft/util/math/Vec3d;F)I",
        at = @At("RETURN")
    )
    private void dapotimize$storeSameFrameSkyColor(
        Vec3d cameraPos,
        float tickProgress,
        CallbackInfoReturnable<Integer> cir
    ) {
        SkyColorCache.store(
            (ClientWorld) (Object) this,
            cameraPos,
            tickProgress,
            cir.getReturnValueI()
        );
    }
}
