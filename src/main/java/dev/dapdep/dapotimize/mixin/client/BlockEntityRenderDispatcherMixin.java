package dev.dapdep.dapotimize.mixin.client;

import dev.dapdep.dapotimize.core.PerformanceMonitor;
import dev.dapdep.dapotimize.modules.blockentity.BlockEntityOptimizer;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @Shadow
    public Camera camera;

    @Unique
    private long dapotimize$renderStartedAt;

    @Inject(
        method = "render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void dapotimize$limitDistantBlockEntityRender(
        BlockEntity blockEntity,
        float tickProgress,
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        CallbackInfo ci
    ) {
        if (!BlockEntityOptimizer.shouldRender(blockEntity, camera)) {
            ci.cancel();
            return;
        }
        dapotimize$renderStartedAt = PerformanceMonitor.beginBlockEntityRender();
    }

    @Inject(
        method = "render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
        at = @At("RETURN")
    )
    private void dapotimize$endBlockEntityRender(
        BlockEntity blockEntity,
        float tickProgress,
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        CallbackInfo ci
    ) {
        PerformanceMonitor.endBlockEntityRender(dapotimize$renderStartedAt);
        dapotimize$renderStartedAt = 0L;
    }
}
