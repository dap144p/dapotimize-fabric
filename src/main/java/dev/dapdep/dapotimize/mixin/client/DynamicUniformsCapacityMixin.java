package dev.dapdep.dapotimize.mixin.client;

import net.minecraft.client.gl.DynamicUniforms;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(DynamicUniforms.class)
public abstract class DynamicUniformsCapacityMixin {
    private static final int DAPOTIMIZE_INITIAL_CAPACITY = 256;

    @ModifyConstant(
        method = "<init>()V",
        constant = @Constant(intValue = 2)
    )
    private int dapotimize$preallocateDynamicTransforms(int vanillaCapacity) {
        return DAPOTIMIZE_INITIAL_CAPACITY;
    }
}
