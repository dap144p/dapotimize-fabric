package dev.dapdep.dapotimize.client.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.dapdep.dapotimize.Dapotimize;
import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.OptimizationProfile;
import dev.dapdep.dapotimize.core.PerformanceMonitor;
import dev.dapdep.dapotimize.core.ProfileManager;
import dev.dapdep.dapotimize.modules.blockentity.BlockEntityOptimizer;
import dev.dapdep.dapotimize.modules.compatibility.CompatibilityLayer;
import dev.dapdep.dapotimize.modules.loading.LoadingOptimizer;
import dev.dapdep.dapotimize.modules.memory.MemoryOptimizer;
import dev.dapdep.dapotimize.modules.world.FrustumVisibilityCache;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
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
                    .then(ClientCommandManager.literal("profile")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                            .suggests((context, builder) ->
                                CommandSource.suggestMatching(OptimizationProfile.commandNames(), builder))
                            .executes(context -> setProfile(
                                StringArgumentType.getString(context, "name")
                            ))))
                    .then(ClientCommandManager.literal("reload")
                        .executes(context -> reload()))
            )
        );
    }

    private static int setProfile(String name) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!ProfileManager.apply(client, name)) {
            feedback("Unknown profile. Use balanced, low_end, visual, stress_test, or off.");
            return 0;
        }
        feedback("Profile set to " + ConfigManager.get().activeProfile + ".");
        return 1;
    }

    private static int reload() {
        MinecraftClient client = MinecraftClient.getInstance();
        ConfigManager.reload(client);
        ProfileManager.applyStartupProfile(client);
        feedback("Dapotimize configuration reloaded.");
        return 1;
    }

    private static int status() {
        MinecraftClient client = MinecraftClient.getInstance();
        feedback("Dapotimize 0.1.0-alpha.7 | Profile: " + ConfigManager.get().activeProfile);
        feedback("Client tick: " + PerformanceMonitor.tickSummary());
        feedback("World render phase: " + PerformanceMonitor.worldRenderSummary());
        feedback(LoadingOptimizer.adaptiveStatus(client.options));
        feedback(FrustumVisibilityCache.status());
        feedback("Low-end block entities culled: " + BlockEntityOptimizer.culledThisSession());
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
