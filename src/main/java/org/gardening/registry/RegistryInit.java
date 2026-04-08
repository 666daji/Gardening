package org.gardening.registry;

public class RegistryInit {
    public static void init() {
        ModItems.registerAll();
        ModItemGroups.registerAll();
        ModScreenHandlerTypes.registerAll();
        ModRecipeTypes.registerAll();
        ModBlockEntityTypes.registerAll();
        ModEntities.registerAll();
        ModSounds.registerAll();
    }
}
