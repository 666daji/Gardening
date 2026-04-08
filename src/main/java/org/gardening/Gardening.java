package org.gardening;

import net.fabricmc.api.ModInitializer;
import org.gardening.registry.RegistryInit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Gardening implements ModInitializer {
    public static String MOD_ID = "gardening";
    public static Logger LOGGER = LoggerFactory.getLogger("TW`s Gardening");

    @Override
    public void onInitialize() {
        RegistryInit.init();
        LOGGER.info("TW`s Gardening is initializing!");
    }
}
