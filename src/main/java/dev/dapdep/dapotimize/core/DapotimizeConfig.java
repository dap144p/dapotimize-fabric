package dev.dapdep.dapotimize.core;

public final class DapotimizeConfig {
    public static final int DEFAULT_PARTICLE_BUDGET_PER_TICK = 450;
    public static final int DEFAULT_BLOCK_ENTITY_RENDER_DISTANCE = 40;

    public boolean blockEntityCullingEnabled = true;
    public int blockEntityRenderDistance = DEFAULT_BLOCK_ENTITY_RENDER_DISTANCE;
    public boolean frustumCacheEnabled = true;
    public boolean skyColorCacheEnabled = true;
    public boolean particleBudgetEnabled = true;
    public int particleBudgetPerTick = DEFAULT_PARTICLE_BUDGET_PER_TICK;
}
