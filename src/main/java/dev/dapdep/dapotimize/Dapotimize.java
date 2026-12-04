package dev.dapdep.dapotimize;

import dev.dapdep.dapotimize.core.OptimizationRegistry;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Dapotimize implements ModInitializer {
    public static final String MOD_ID = "dapotimize";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Dapotimize loaded with {} registered optimization subsystems.", OptimizationRegistry.all().size());
    }
}
