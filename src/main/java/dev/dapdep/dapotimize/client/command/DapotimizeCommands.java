package dev.dapdep.dapotimize.client.command;

import dev.dapdep.dapotimize.Dapotimize;
import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.PerformanceMonitor;
import dev.dapdep.dapotimize.modules.blockentity.BlockEntityOptimizer;
import dev.dapdep.dapotimize.modules.compatibility.CompatibilityLayer;
import dev.dapdep.dapotimize.modules.entity.EntityOcclusionOptimizer;
import dev.dapdep.dapotimize.modules.memory.MemoryOptimizer;
import dev.dapdep.dapotimize.modules.particle.ParticleOptimizer;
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
        EntityOcclusionOptimizer.reset();
        feedback("Dapotimize configuration reloaded.");
        return 1;
    }

    private static int status() {
        feedback("Dapotimize 0.1.0-alpha.17 | Automatic optimizations");
        feedback("Render loop: " + PerformanceMonitor.frameSummary());
        feedback("Game renderer: " + PerformanceMonitor.gameRendererSummary());
        feedback("Window swap: " + PerformanceMonitor.windowSwapSummary());
        feedback("Remaining frame work: " + PerformanceMonitor.remainingFrameSummary());
        feedback("World render phase: " + PerformanceMonitor.worldRenderSummary());
        feedback("Entity render: " + PerformanceMonitor.entityRenderSummary()
            + " | last frame calls: " + PerformanceMonitor.lastEntityRenderCalls());
        feedback("Block entity render: " + PerformanceMonitor.blockEntityRenderSummary()
            + " | last frame calls: " + PerformanceMonitor.lastBlockEntityRenderCalls());
        feedback("Particle render: " + PerformanceMonitor.particleRenderSummary()
            + " | last frame passes: " + PerformanceMonitor.lastParticleRenderPasses());
        feedback("HUD render: " + PerformanceMonitor.hudRenderSummary()
            + " | last frame calls: " + PerformanceMonitor.lastHudRenderCalls());
        feedback("Screen render: " + PerformanceMonitor.screenRenderSummary()
            + " | last frame calls: " + PerformanceMonitor.lastScreenRenderCalls());
        feedback("Client tick: " + PerformanceMonitor.tickSummary());
        feedback(EntityOcclusionOptimizer.status());
        feedback("Block entities culled this session: " + BlockEntityOptimizer.culledThisSession());
        feedback("Particle budget this tick: " + ParticleOptimizer.spawnedThisTick() + " accepted, "
            + ParticleOptimizer.rejectedThisTick() + " rejected (limit "
            + ConfigManager.get().particleBudgetPerTick + ").");
        feedback("Heap: " + MemoryOptimizer.heapSummary());
        feedback("Compatibility: " + CompatibilityLayer.summary());
        feedback("Note: render-loop timings are CPU-side wall time, not GPU time or direct FPS.");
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
