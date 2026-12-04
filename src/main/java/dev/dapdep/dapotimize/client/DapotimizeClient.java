package dev.dapdep.dapotimize.client;

import dev.dapdep.dapotimize.Dapotimize;
import dev.dapdep.dapotimize.client.command.DapotimizeCommands;
import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.PerformanceMonitor;
import dev.dapdep.dapotimize.core.ProfileManager;
import dev.dapdep.dapotimize.modules.compatibility.CompatibilityLayer;
import dev.dapdep.dapotimize.modules.loading.LoadingOptimizer;
import dev.dapdep.dapotimize.modules.particle.ParticleOptimizer;
import dev.dapdep.dapotimize.modules.world.FrustumVisibilityCache;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public final class DapotimizeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DapotimizeCommands.register();

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            PerformanceMonitor.beginTick();
            ParticleOptimizer.beginClientTick();
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            PerformanceMonitor.endTick();
            LoadingOptimizer.onClientTick(client);
        });

        WorldRenderEvents.START.register(context -> {
            PerformanceMonitor.beginWorldRender();
            FrustumVisibilityCache.beginFrame();
        });
        WorldRenderEvents.END.register(context -> {
            FrustumVisibilityCache.endFrame();
            PerformanceMonitor.endWorldRender();
        });

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            ConfigManager.load(client);
            CompatibilityLayer.initialize();
            LoadingOptimizer.onClientStarted();
            ProfileManager.applyStartupProfile(client);
        });

        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register(
            (client, world) -> LoadingOptimizer.onWorldChanged()
        );

        Dapotimize.LOGGER.info("Dapotimize client systems registered.");
    }
}
