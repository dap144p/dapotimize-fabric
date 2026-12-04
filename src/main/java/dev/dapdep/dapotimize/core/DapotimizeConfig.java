package dev.dapdep.dapotimize.core;

import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

public final class DapotimizeConfig {
    public String activeProfile = "balanced";
    public int particleBudgetPerTick = 450;
    public OptionsSnapshot originalOptions;

    public static final class OptionsSnapshot {
        public int viewDistance;
        public int simulationDistance;
        public int biomeBlendRadius;
        public double entityDistanceScaling;
        public String particleMode;
        public String cloudRenderMode;
        public String graphicsMode;
        public boolean entityShadows;

        public static OptionsSnapshot capture(GameOptions options) {
            OptionsSnapshot snapshot = new OptionsSnapshot();
            snapshot.viewDistance = options.getViewDistance().getValue();
            snapshot.simulationDistance = options.getSimulationDistance().getValue();
            snapshot.biomeBlendRadius = options.getBiomeBlendRadius().getValue();
            snapshot.entityDistanceScaling = options.getEntityDistanceScaling().getValue();
            snapshot.particleMode = options.getParticles().getValue().name();
            snapshot.cloudRenderMode = options.getCloudRenderMode().getValue().name();
            snapshot.graphicsMode = options.getGraphicsMode().getValue().name();
            snapshot.entityShadows = options.getEntityShadows().getValue();
            return snapshot;
        }

        public void restore(GameOptions options) {
            options.getViewDistance().setValue(viewDistance);
            options.getSimulationDistance().setValue(simulationDistance);
            options.getBiomeBlendRadius().setValue(biomeBlendRadius);
            options.getEntityDistanceScaling().setValue(entityDistanceScaling);
            options.getParticles().setValue(parse(ParticlesMode.class, particleMode, ParticlesMode.ALL));
            options.getCloudRenderMode().setValue(parse(CloudRenderMode.class, cloudRenderMode, CloudRenderMode.FANCY));
            options.getGraphicsMode().setValue(parse(GraphicsMode.class, graphicsMode, GraphicsMode.FANCY));
            options.getEntityShadows().setValue(entityShadows);
        }

        private static <T extends Enum<T>> T parse(Class<T> type, String value, T fallback) {
            if (value == null) {
                return fallback;
            }
            try {
                return Enum.valueOf(type, value);
            } catch (IllegalArgumentException exception) {
                return fallback;
            }
        }
    }
}
