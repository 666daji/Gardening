package org.gardening.registry;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import org.gardening.Gardening;
import org.gardening.block.PotteryTableBlock;

public class ModBlocks {
    public static final Block POTTERY_TABLE = register("pottery_table",
            new PotteryTableBlock(AbstractBlock.Settings.create().requiresTool()
                    .sounds(BlockSoundGroup.STONE).strength(1.2F, 6.0F)
                    .nonOpaque().pistonBehavior(PistonBehavior.BLOCK)));

    private static Block register(String id, Block block) {
        return Registry.register(Registries.BLOCK, new Identifier(Gardening.MOD_ID, id), block);
    }
}
