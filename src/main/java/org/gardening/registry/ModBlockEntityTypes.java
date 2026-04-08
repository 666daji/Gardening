package org.gardening.registry;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.gardening.Gardening;
import org.gardening.block.entity.PotteryTableBlockEntity;

public class ModBlockEntityTypes {
    public static final BlockEntityType<PotteryTableBlockEntity> POTTERY_TABLE = create("pottery_table",
            BlockEntityType.Builder.create(
                    PotteryTableBlockEntity::new,
                    ModBlocks.POTTERY_TABLE
            )
    );

    private static <T extends BlockEntity> BlockEntityType<T> create(String id, BlockEntityType.Builder<T> builder) {
        return Registry.register(Registries.BLOCK_ENTITY_TYPE, new Identifier(Gardening.MOD_ID, id), builder.build(null));
    }

    public static void registerAll() {}
}
