package dev.dapdep.dapotimize.modules.blockentity;

import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.DapotimizeConfig;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class BlockEntityOptimizer {
    private static long culledThisSession;

    private BlockEntityOptimizer() {
    }

    public static boolean shouldRender(BlockEntity blockEntity, Camera camera) {
        if (camera == null) {
            return true;
        }

        DapotimizeConfig config = ConfigManager.get();
        if (!config.blockEntityCullingEnabled) {
            return true;
        }

        double maxDistance = config.blockEntityRenderDistance;
        double maxDistanceSquared = maxDistance * maxDistance;

        BlockPos pos = blockEntity.getPos();
        Vec3d cameraPos = camera.getPos();
        double dx = pos.getX() + 0.5 - cameraPos.x;
        double dy = pos.getY() + 0.5 - cameraPos.y;
        double dz = pos.getZ() + 0.5 - cameraPos.z;

        if (dx * dx + dy * dy + dz * dz <= maxDistanceSquared) {
            return true;
        }

        culledThisSession++;
        return false;
    }

    public static long culledThisSession() {
        return culledThisSession;
    }

    public static void resetCounters() {
        culledThisSession = 0L;
    }
}
