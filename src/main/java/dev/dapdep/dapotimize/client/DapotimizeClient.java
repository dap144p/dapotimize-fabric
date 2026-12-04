package dev.dapdep.dapotimize.client;

import dev.dapdep.dapotimize.Dapotimize;
import dev.dapdep.dapotimize.client.command.DapotimizeCommands;
import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.PerformanceMonitor;
import dev.dapdep.dapotimize.modules.compatibility.CompatibilityLayer;
import dev.dapdep.dapotimize.modules.entity.EntityOcclusionOptimizer;
import dev.dapdep.dapotimize.modules.particle.ParticleOptimizer;
import dev.dapdep.dapotimize.modules.rendering.SkyColorCache;
import dev.dapdep.dapotimize.modules.world.FrustumVisibilityCache;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public final class DapotimizeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DapotimizeCommands.register();

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            PerformanceMonitor.beginTick();
            ParticleOptimizer.beginClientTick();
            EntityOcclusionOptimizer.beginClientTick(client);
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> PerformanceMonitor.endTick());

        WorldRenderEvents.START.register(context -> {
            PerformanceMonitor.beginWorldRender();
            FrustumVisibilityCache.beginFrame();
            SkyColorCache.beginFrame();
        });
        WorldRenderEvents.END.register(context -> {
            SkyColorCache.endFrame();
            FrustumVisibilityCache.endFrame();
            PerformanceMonitor.endWorldRender();
        });

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            ConfigManager.load();
            CompatibilityLayer.initialize();
        });

        Dapotimize.LOGGER.info("Dapotimize client systems registered.");
    }
}
