package dev.dapdep.dapotimize.client.command;

import dev.dapdep.dapotimize.Dapotimize;
import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.PerformanceMonitor;
import dev.dapdep.dapotimize.modules.blockentity.BlockEntityOptimizer;
import dev.dapdep.dapotimize.modules.compatibility.CompatibilityLayer;
import dev.dapdep.dapotimize.modules.entity.EntityOcclusionOptimizer;
import dev.dapdep.dapotimize.modules.memory.MemoryOptimizer;
import dev.dapdep.dapotimize.modules.rendering.SkyColorCache;
import dev.dapdep.dapotimize.modules.world.FrustumVisibilityCache;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class DapotimizeCommands {
    private DapotimizeCommands() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(
                ClientCommandManager.literal("dapotimize")
                    .executes(context -> status())
                    .then(ClientCommandManager.literal("status")
                        .executes(context -> status()))
                    .then(ClientCommandManager.literal("reload")
                        .executes(context -> reload()))
            )
        );
    }

    private static int reload() {
        ConfigManager.reload();
        FrustumVisibilityCache.reset();
        SkyColorCache.reset();
        EntityOcclusionOptimizer.reset();
        feedback("Dapotimize configuration reloaded.");
        return 1;
    }

    private static int status() {
        feedback("Dapotimize 0.1.0-alpha.13 | Automatic optimizations");
        feedback("Client tick: " + PerformanceMonitor.tickSummary());
        feedback("World render phase: " + PerformanceMonitor.worldRenderSummary());
        feedback(FrustumVisibilityCache.status());
        feedback(SkyColorCache.status());
        feedback(EntityOcclusionOptimizer.status());
        feedback("Block entities culled: " + BlockEntityOptimizer.culledThisSession());
        feedback("Particle budget: " + ConfigManager.get().particleBudgetPerTick + " new particles/tick.");
        feedback("Heap: " + MemoryOptimizer.heapSummary());
        feedback("Compatibility: " + CompatibilityLayer.summary());
        return 1;
    }

    private static void feedback(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("[Dapotimize] " + message), false);
        } else {
            Dapotimize.LOGGER.info(message);
        }
    }
}
