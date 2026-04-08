package org.gardening.registry;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.gardening.Gardening;

public class ModItemGroups {
    public static void registerAll() {
        Registry.register(
                Registries.ITEM_GROUP,
                new Identifier(Gardening.MOD_ID, "gardening_group"),
                ItemGroup.create(ItemGroup.Row.TOP, -1)
                        .displayName(Text.translatable("itemGroup.gardening"))
                        .icon(() -> new ItemStack(ModItems.POTTERY_TABLE))
                        .entries(((displayContext, entries) -> {
                            // 工作方块
                            entries.add(ModItems.POTTERY_TABLE);

                            // 花盆
                            entries.add(ModItems.DWARF_SQUARE_FLOWER_POT);
                            entries.add(ModItems.HIGH_SQUARE_FLOWER_POT);
                            entries.add(ModItems.CASCADE_FLOWER_POT);

                            // 花盆胚
                            entries.add(ModItems.DWARF_SQUARE_FLOWER_POT_BLANK);
                            entries.add(ModItems.HIGH_SQUARE_FLOWER_POT_BLANK);
                            entries.add(ModItems.CASCADE_FLOWER_POT_BLANK);

                            // 培土
                            entries.add(ModItems.DIRT_SOIL);
                            entries.add(ModItems.MUDDY_SOIL);
                            entries.add(ModItems.MYCELIUM_SOIL);
                            entries.add(ModItems.SAND_SOIL);
                        }))
                        .build()
        );
    }
}
