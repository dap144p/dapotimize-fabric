package dev.dapdep.dapotimize.mixin.client;

import dev.dapdep.dapotimize.core.PerformanceMonitor;
import dev.dapdep.dapotimize.modules.particle.ParticleOptimizer;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Unique
    private long dapotimize$renderStartedAt;

    @Inject(
        method = "addParticle(Lnet/minecraft/client/particle/Particle;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void dapotimize$enforceParticleBudget(Particle particle, CallbackInfo ci) {
        if (!ParticleOptimizer.allowSpawn()) {
            particle.markDead();
            ci.cancel();
        }
    }

    @Inject(
        method = "renderParticles(Lnet/minecraft/client/render/Camera;FLnet/minecraft/client/render/VertexConsumerProvider$Immediate;)V",
        at = @At("HEAD")
    )
    private void dapotimize$beginParticleRender(
        Camera camera,
        float tickProgress,
        VertexConsumerProvider.Immediate vertexConsumers,
        CallbackInfo ci
    ) {
        dapotimize$renderStartedAt = PerformanceMonitor.beginParticleRender();
    }

    @Inject(
        method = "renderParticles(Lnet/minecraft/client/render/Camera;FLnet/minecraft/client/render/VertexConsumerProvider$Immediate;)V",
        at = @At("RETURN")
    )
    private void dapotimize$endParticleRender(
        Camera camera,
        float tickProgress,
        VertexConsumerProvider.Immediate vertexConsumers,
        CallbackInfo ci
    ) {
        PerformanceMonitor.endParticleRender(dapotimize$renderStartedAt);
        dapotimize$renderStartedAt = 0L;
    }
}
