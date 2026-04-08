package org.gardening.registry;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import org.gardening.screen.PotteryTableScreenHandler;

public class ModScreenHandlerTypes {
    public static final ScreenHandlerType<PotteryTableScreenHandler> POTTERY_TABLE =
            register("pottery_table", PotteryTableScreenHandler::new);

    private static <T extends ScreenHandler> ScreenHandlerType<T> register(String id, ScreenHandlerType.Factory<T> factory) {
        return Registry.register(Registries.SCREEN_HANDLER, id, new ScreenHandlerType<>(factory, FeatureFlags.VANILLA_FEATURES));
    }

    public static void registerAll() {}
}
