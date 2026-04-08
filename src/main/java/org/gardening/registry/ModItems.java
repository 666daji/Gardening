package org.gardening.registry;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.gardening.Gardening;
import org.gardening.entity.CascadeFlowerPotEntity;
import org.gardening.entity.DwarfSquareFlowerPotEntity;
import org.gardening.entity.HighSquareFlowerPotEntity;
import org.gardening.item.FlowerPotItem;

import java.util.function.BiFunction;

public class ModItems {
    // 花盆
    public static final Item CASCADE_FLOWER_POT = register("cascade_flower_pot", new FlowerPotItem(new Item.Settings(), CascadeFlowerPotEntity::new));
    public static final Item DWARF_SQUARE_FLOWER_POT = register("dwarf_square_flower_pot", new FlowerPotItem(new Item.Settings(), DwarfSquareFlowerPotEntity::new));
    public static final Item HIGH_SQUARE_FLOWER_POT = register("high_square_flower_pot", new FlowerPotItem(new Item.Settings(), HighSquareFlowerPotEntity::new));

    // 花盆胚
    public static final Item CASCADE_FLOWER_POT_BLANK = register("cascade_flower_pot_blank", new Item(new Item.Settings()));
    public static final Item DWARF_SQUARE_FLOWER_POT_BLANK = register("dwarf_square_flower_pot_blank", new Item(new Item.Settings()));
    public static final Item HIGH_SQUARE_FLOWER_POT_BLANK = register("high_square_flower_pot_blank", new Item(new Item.Settings()));

    // 培土
    public static final Item MUDDY_SOIL = register("muddy_soil", new Item(new Item.Settings()));
    public static final Item MYCELIUM_SOIL = register("mycelium_soil", new Item(new Item.Settings()));
    public static final Item SAND_SOIL = register("sand_soil", new Item(new Item.Settings()));
    public static final Item DIRT_SOIL = register("dirt_soil", new Item(new Item.Settings()));

    public static final Item POTTERY_TABLE = register(ModBlocks.POTTERY_TABLE);

    private static Item register(Block block) {
        return register(block, BlockItem::new);
    }

    private static Item register(Block block, BiFunction<Block, Item.Settings, BlockItem> create) {
        return register(Registries.BLOCK.getId(block).getPath(), create.apply(block, new Item.Settings()));
    }

    private static Item register(String id, Item item) {
        if (item instanceof BlockItem) {
            ((BlockItem)item).appendBlocks(Item.BLOCK_ITEMS, item);
        }

        return Registry.register(Registries.ITEM, new Identifier(Gardening.MOD_ID, id), item);
    }

    public static void registerAll() {}
}
