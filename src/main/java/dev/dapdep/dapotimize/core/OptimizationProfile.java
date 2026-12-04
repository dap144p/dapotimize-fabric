package dev.dapdep.dapotimize.core;

import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.particle.ParticlesMode;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public enum OptimizationProfile {
    BALANCED(
        "balanced",
        10,
        6,
        2,
        0.75,
        ParticlesMode.DECREASED,
        CloudRenderMode.FAST,
        GraphicsMode.FAST,
        false,
        450
    ),
    LOW_END(
        "low_end",
        6,
        4,
        0,
        0.5,
        ParticlesMode.MINIMAL,
        CloudRenderMode.OFF,
        GraphicsMode.FAST,
        false,
        128
    ),
    VISUAL(
        "visual",
        14,
        8,
        5,
        1.0,
        ParticlesMode.ALL,
        CloudRenderMode.FANCY,
        GraphicsMode.FANCY,
        true,
        2000
    ),
    STRESS_TEST(
        "stress_test",
        12,
        8,
        5,
        1.5,
        ParticlesMode.ALL,
        CloudRenderMode.FANCY,
        GraphicsMode.FANCY,
        true,
        2500
    );

    private final String id;
    private final int viewDistance;
    private final int simulationDistance;
    private final int biomeBlendRadius;
    private final double entityDistanceScaling;
    private final ParticlesMode particleMode;
    private final CloudRenderMode cloudMode;
    private final GraphicsMode graphicsMode;
    private final boolean entityShadows;
    private final int particleBudgetPerTick;

    OptimizationProfile(
        String id,
        int viewDistance,
        int simulationDistance,
        int biomeBlendRadius,
        double entityDistanceScaling,
        ParticlesMode particleMode,
        CloudRenderMode cloudMode,
        GraphicsMode graphicsMode,
        boolean entityShadows,
        int particleBudgetPerTick
    ) {
        this.id = id;
        this.viewDistance = viewDistance;
        this.simulationDistance = simulationDistance;
        this.biomeBlendRadius = biomeBlendRadius;
        this.entityDistanceScaling = entityDistanceScaling;
        this.particleMode = particleMode;
        this.cloudMode = cloudMode;
        this.graphicsMode = graphicsMode;
        this.entityShadows = entityShadows;
        this.particleBudgetPerTick = particleBudgetPerTick;
    }

    public String id() {
        return id;
    }

    public int viewDistance() {
        return viewDistance;
    }

    public int simulationDistance() {
        return simulationDistance;
    }

    public int biomeBlendRadius() {
        return biomeBlendRadius;
    }

    public double entityDistanceScaling() {
        return entityDistanceScaling;
    }

    public ParticlesMode particleMode() {
        return particleMode;
    }

    public CloudRenderMode cloudMode() {
        return cloudMode;
    }

    public GraphicsMode graphicsMode() {
        return graphicsMode;
    }

    public boolean entityShadows() {
        return entityShadows;
    }

    public int particleBudgetPerTick() {
        return particleBudgetPerTick;
    }

    public static Optional<OptimizationProfile> find(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String normalized = id.toLowerCase(Locale.ROOT);
        for (OptimizationProfile profile : values()) {
            if (profile.id.equals(normalized)) {
                return Optional.of(profile);
            }
        }
        return Optional.empty();
    }

    public static List<String> commandNames() {
        return List.of("balanced", "low_end", "visual", "stress_test", "off");
    }
}
