package dev.dapdep.dapotimize.modules.blockentity;

import dev.dapdep.dapotimize.core.ConfigManager;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class BlockEntityOptimizer {
    private static final double LOW_END_MAX_RENDER_DISTANCE = 40.0;
    private static final double LOW_END_MAX_RENDER_DISTANCE_SQUARED =
        LOW_END_MAX_RENDER_DISTANCE * LOW_END_MAX_RENDER_DISTANCE;

    private static long culledThisSession;

    private BlockEntityOptimizer() {
    }

    public static boolean shouldRender(BlockEntity blockEntity, Camera camera) {
        if (camera == null || !isLowEndProfile()) {
            return true;
        }

        BlockPos pos = blockEntity.getPos();
        Vec3d cameraPos = camera.getPos();
        double dx = pos.getX() + 0.5 - cameraPos.x;
        double dy = pos.getY() + 0.5 - cameraPos.y;
        double dz = pos.getZ() + 0.5 - cameraPos.z;

        if (dx * dx + dy * dy + dz * dz <= LOW_END_MAX_RENDER_DISTANCE_SQUARED) {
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

    private static boolean isLowEndProfile() {
        return "low_end".equalsIgnoreCase(ConfigManager.get().activeProfile);
    }
}
