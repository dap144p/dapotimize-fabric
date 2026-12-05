package dev.dapdep.dapotimize.mixin.client;

import dev.dapdep.dapotimize.modules.world.FrustumVisibilityCache;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Frustum.class)
public abstract class FrustumVisibilityMixin {
    @Inject(
        method = "isVisible(Lnet/minecraft/util/math/Box;)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    private void dapotimize$reuseVisibilityResult(
        Box box,
        CallbackInfoReturnable<Boolean> cir
    ) {
        int cached = FrustumVisibilityCache.lookup((Frustum) (Object) this, box);
        if (cached != -1) {
            cir.setReturnValue(cached == 1);
        }
    }

    @Inject(
        method = "isVisible(Lnet/minecraft/util/math/Box;)Z",
        at = @At("RETURN")
    )
    private void dapotimize$storeVisibilityResult(
        Box box,
        CallbackInfoReturnable<Boolean> cir
    ) {
        FrustumVisibilityCache.store((Frustum) (Object) this, box, cir.getReturnValue());
    }

    @Inject(method = "setPosition(DDD)V", at = @At("HEAD"))
    private void dapotimize$invalidateOnPositionChange(
        double cameraX,
        double cameraY,
        double cameraZ,
        CallbackInfo ci
    ) {
        FrustumVisibilityCache.invalidate((Frustum) (Object) this);
    }

    @Inject(
        method = "coverBoxAroundSetPosition(I)Lnet/minecraft/client/render/Frustum;",
        at = @At("HEAD")
    )
    private void dapotimize$invalidateOnFrustumCoverageChange(int boxSize, CallbackInfoReturnable<Frustum> cir) {
        FrustumVisibilityCache.invalidate((Frustum) (Object) this);
    }

    @Inject(
        method = "init(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
        at = @At("HEAD")
    )
    private void dapotimize$invalidateOnMatrixChange(
        Matrix4f positionMatrix,
        Matrix4f projectionMatrix,
        CallbackInfo ci
    ) {
        FrustumVisibilityCache.invalidate((Frustum) (Object) this);
    }
}
