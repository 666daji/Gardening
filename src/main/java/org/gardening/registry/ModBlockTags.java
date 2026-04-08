package org.gardening.registry;

import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import org.gardening.Gardening;

public class ModBlockTags {
    // 植物
    public static final TagKey<Block> ALL = create("all");

    // 泥土
    public static final TagKey<Block> PLANTS_GRASS = create("plants_grass");

    // 沙子
    public static final TagKey<Block> PLANTS_SAND = create("plants_sand");

    // 菌丝体/灰化土
    public static final TagKey<Block> PLANTS_MYCELIUM = create("plants_mycelium");

    // 泥巴
    public static final TagKey<Block> PLANTS_MUDDY = create("plants_muddy");

    private static TagKey<Block> create(String name) {
        return TagKey.of(RegistryKeys.BLOCK, new Identifier(Gardening.MOD_ID, name));
    }
}