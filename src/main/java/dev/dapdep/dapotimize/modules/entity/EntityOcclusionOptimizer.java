package dev.dapdep.dapotimize.modules.entity;

import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.DapotimizeConfig;
import dev.dapdep.dapotimize.modules.compatibility.CompatibilityLayer;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.Locale;

public final class EntityOcclusionOptimizer {
    private static final int CACHE_SIZE = 512;
    private static final int CACHE_MASK = CACHE_SIZE - 1;
    private static final int CACHE_TTL_TICKS = 10;
    private static final double MIN_DISTANCE_SQUARED = 36.0;
    private static final double POSITION_EPSILON = 0.04;

    private static final Entity[] CACHED_ENTITIES = new Entity[CACHE_SIZE];
    private static final World[] CACHED_WORLDS = new World[CACHE_SIZE];
    private static final long[] CHECKED_TICKS = new long[CACHE_SIZE];
    private static final double[] CAMERA_X = new double[CACHE_SIZE];
    private static final double[] CAMERA_Y = new double[CACHE_SIZE];
    private static final double[] CAMERA_Z = new double[CACHE_SIZE];
    private static final double[] BOX_MIN_X = new double[CACHE_SIZE];
    private static final double[] BOX_MIN_Y = new double[CACHE_SIZE];
    private static final double[] BOX_MIN_Z = new double[CACHE_SIZE];
    private static final double[] BOX_MAX_X = new double[CACHE_SIZE];
    private static final double[] BOX_MAX_Y = new double[CACHE_SIZE];
    private static final double[] BOX_MAX_Z = new double[CACHE_SIZE];
    private static final boolean[] OCCLUDED = new boolean[CACHE_SIZE];

    private static World currentWorld;
    private static long currentTick;
    private static int checksThisTick;
    private static long totalChecks;
    private static long totalCulled;

    private EntityOcclusionOptimizer() {
    }

    public static void beginClientTick(MinecraftClient client) {
        currentTick++;
        checksThisTick = 0;

        World world = client.world;
        if (world != currentWorld) {
            clearCache();
            currentWorld = world;
        }
    }

    public static boolean shouldRender(Entity entity) {
        DapotimizeConfig config = ConfigManager.get();
        if (!config.entityOcclusionCullingEnabled
            || !CompatibilityLayer.canUseEntityOcclusionCulling()) {
            return true;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null
            || client.player == null
            || entity == null
            || entity.getWorld() != client.world
            || entity instanceof PlayerEntity
            || !(entity instanceof LivingEntity)
            || entity.isRemoved()
            || entity.hasPassengers()) {
            return true;
        }

        Vec3d cameraPos = client.gameRenderer.getCamera().getPos();
        Box box = entity.getBoundingBox();
        double centerX = (box.minX + box.maxX) * 0.5;
        double centerY = (box.minY + box.maxY) * 0.5;
        double centerZ = (box.minZ + box.maxZ) * 0.5;
        double dx = centerX - cameraPos.x;
        double dy = centerY - cameraPos.y;
        double dz = centerZ - cameraPos.z;
        double distanceSquared = dx * dx + dy * dy + dz * dz;
        double maxDistance = config.entityOcclusionMaxDistance;

        if (distanceSquared <= MIN_DISTANCE_SQUARED
            || distanceSquared > maxDistance * maxDistance) {
            return true;
        }

        int slot = entity.getId() & CACHE_MASK;
        if (isCacheValid(slot, entity, client.world, cameraPos, box)) {
            if (OCCLUDED[slot]) {
                totalCulled++;
                return false;
            }
            return true;
        }

        int queryBudget = Math.max(1, Math.min(config.entityOcclusionChecksPerTick, 8));
        if (checksThisTick >= queryBudget) {
            return true;
        }

        checksThisTick++;
        totalChecks++;
        boolean occluded = isFullyOccluded(entity, cameraPos, box);
        store(slot, entity, client.world, cameraPos, box, occluded);

        if (occluded) {
            totalCulled++;
            return false;
        }
        return true;
    }

    public static String status() {
        if (!ConfigManager.get().entityOcclusionCullingEnabled) {
            return "Entity occlusion culling: disabled in Dapotimize settings.";
        }
        if (!CompatibilityLayer.canUseEntityOcclusionCulling()) {
            return "Entity occlusion culling: bypassed (Entity Culling mod detected).";
        }

        return String.format(
            Locale.ROOT,
            "Entity occlusion culling: enabled; %d checks, %d render calls skipped.",
            totalChecks,
            totalCulled
        );
    }

    public static void reset() {
        clearCache();
        currentTick = 0L;
        checksThisTick = 0;
        totalChecks = 0L;
        totalCulled = 0L;
    }

    private static boolean isFullyOccluded(Entity entity, Vec3d cameraPos, Box box) {
        World world = entity.getWorld();
        double centerX = (box.minX + box.maxX) * 0.5;
        double centerY = (box.minY + box.maxY) * 0.5;
        double centerZ = (box.minZ + box.maxZ) * 0.5;
        double insetX = Math.min(0.05, (box.maxX - box.minX) * 0.2);
        double insetY = Math.min(0.05, (box.maxY - box.minY) * 0.2);
        double insetZ = Math.min(0.05, (box.maxZ - box.minZ) * 0.2);

        return isBlockedByOpaqueFullCube(world, entity, cameraPos, new Vec3d(centerX, centerY, centerZ))
            && isBlockedByOpaqueFullCube(world, entity, cameraPos, new Vec3d(box.minX + insetX, centerY, centerZ))
            && isBlockedByOpaqueFullCube(world, entity, cameraPos, new Vec3d(box.maxX - insetX, centerY, centerZ))
            && isBlockedByOpaqueFullCube(world, entity, cameraPos, new Vec3d(centerX, box.minY + insetY, centerZ))
            && isBlockedByOpaqueFullCube(world, entity, cameraPos, new Vec3d(centerX, box.maxY - insetY, centerZ))
            && isBlockedByOpaqueFullCube(world, entity, cameraPos, new Vec3d(centerX, centerY, box.minZ + insetZ))
            && isBlockedByOpaqueFullCube(world, entity, cameraPos, new Vec3d(centerX, centerY, box.maxZ - insetZ));
    }

    private static boolean isBlockedByOpaqueFullCube(
        World world,
        Entity entity,
        Vec3d cameraPos,
        Vec3d targetPos
    ) {
        BlockHitResult hit = world.raycast(new RaycastContext(
            cameraPos,
            targetPos,
            RaycastContext.ShapeType.COLLIDER,
            RaycastContext.FluidHandling.NONE,
            entity
        ));

        if (hit.getType() == HitResult.Type.MISS) {
            return false;
        }

        BlockState state = world.getBlockState(hit.getBlockPos());
        return state.isOpaqueFullCube();
    }

    private static boolean isCacheValid(
        int slot,
        Entity entity,
        World world,
        Vec3d cameraPos,
        Box box
    ) {
        if (CACHED_ENTITIES[slot] != entity
            || CACHED_WORLDS[slot] != world
            || currentTick - CHECKED_TICKS[slot] > CACHE_TTL_TICKS) {
            return false;
        }

        return close(cameraPos.x, CAMERA_X[slot])
            && close(cameraPos.y, CAMERA_Y[slot])
            && close(cameraPos.z, CAMERA_Z[slot])
            && close(box.minX, BOX_MIN_X[slot])
            && close(box.minY, BOX_MIN_Y[slot])
            && close(box.minZ, BOX_MIN_Z[slot])
            && close(box.maxX, BOX_MAX_X[slot])
            && close(box.maxY, BOX_MAX_Y[slot])
            && close(box.maxZ, BOX_MAX_Z[slot]);
    }

    private static void store(
        int slot,
        Entity entity,
        World world,
        Vec3d cameraPos,
        Box box,
        boolean occluded
    ) {
        CACHED_ENTITIES[slot] = entity;
        CACHED_WORLDS[slot] = world;
        CHECKED_TICKS[slot] = currentTick;
        CAMERA_X[slot] = cameraPos.x;
        CAMERA_Y[slot] = cameraPos.y;
        CAMERA_Z[slot] = cameraPos.z;
        BOX_MIN_X[slot] = box.minX;
        BOX_MIN_Y[slot] = box.minY;
        BOX_MIN_Z[slot] = box.minZ;
        BOX_MAX_X[slot] = box.maxX;
        BOX_MAX_Y[slot] = box.maxY;
        BOX_MAX_Z[slot] = box.maxZ;
        OCCLUDED[slot] = occluded;
    }

    private static boolean close(double first, double second) {
        return Math.abs(first - second) <= POSITION_EPSILON;
    }

    private static void clearCache() {
        Arrays.fill(CACHED_ENTITIES, null);
        Arrays.fill(CACHED_WORLDS, null);
        Arrays.fill(CHECKED_TICKS, 0L);
    }
}
