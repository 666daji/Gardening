package org.gardening.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.gardening.Gardening;
import org.gardening.entity.*;

public class ModEntities {
    public static final EntityType<CascadeFlowerPotEntity> CASCADE_FLOWER_POT = register("cascade_flower_pot", FabricEntityTypeBuilder.<CascadeFlowerPotEntity>create(SpawnGroup.MISC, (CascadeFlowerPotEntity::new))
            .dimensions(EntityDimensions.fixed(0.3F, 0.3F))
            .trackedUpdateRate(1)
            .build());
    public static final EntityType<HighSquareFlowerPotEntity> HIGH_SQUARE_FLOWER_POT = register("high_square_flower_pot", FabricEntityTypeBuilder.<HighSquareFlowerPotEntity>create(SpawnGroup.MISC, (HighSquareFlowerPotEntity::new))
            .dimensions(EntityDimensions.fixed(0.3F, 0.7F))
            .trackedUpdateRate(1)
            .build());
    public static final EntityType<DwarfSquareFlowerPotEntity> DWARF_SQUARE_FLOWER_POT = register("dwarf_square_flower_pot", FabricEntityTypeBuilder.<DwarfSquareFlowerPotEntity>create(SpawnGroup.MISC, (DwarfSquareFlowerPotEntity::new))
            .dimensions(EntityDimensions.fixed(0.5F, 0.2F))
            .trackedUpdateRate(1)
            .build());

    private static <T extends Entity> EntityType<T> register(String id, EntityType<T> type) {
        return Registry.register(Registries.ENTITY_TYPE, new Identifier(Gardening.MOD_ID, id), type);
    }

    public static void registerAll() {}
}
