package org.gardening.plants;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.block.Block;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.StringIdentifiable;

import java.util.HashMap;
import java.util.Map;

/**
 * 培土类型接口。每种培土对应一个物品，并指定允许种植的植物标签。
 */
public interface CultivateSoilType extends StringIdentifiable {
    /**
     * 空培土（表示未放置）
     * @apiNote 这不应该变化
     */
    CultivateSoilType EMPTY = new CultivateSoilType() {
        @Override
        public Item getSoilItem() { return null; }

        @Override
        public TagKey<Block> getAllowedPlantTag() { return null; }

        @Override
        public SoundEvent getPlaceSound() { return null; }

        @Override
        public SoundEvent getTakeSound() { return null; }

        @Override
        public String asString() { return "empty"; }

        @Override
        public String toString() { return asString(); }
    };

    // 培土物品 -> 培土类型的映射
    Map<Item, CultivateSoilType> SOIL_ITEM_MAP = new HashMap<>();

    /** 获取该培土对应的物品（用于合成/放置） */
    Item getSoilItem();

    /** 获取允许种植的植物方块标签（植物必须属于该标签才能种在此培土上） */
    TagKey<Block> getAllowedPlantTag();

    /**
     * 获取放置声音
     */
    SoundEvent getPlaceSound();

    /**
     * 获取取出声音
     */
    SoundEvent getTakeSound();

    /**
     * 根据序列化名称还原培土类型。
     *
     * @return 对应的培土类型
     */
    static CultivateSoilType fromName(String name) {
        if ("empty".equals(name)) return EMPTY;
        for (CultivateSoilType soil : SOIL_ITEM_MAP.values()) {
            if (soil.asString().equals(name)) {
                return soil;
            }
        }
        return EMPTY;
    }

    /**
     * 判断是否为培土物品。
     *
     * @param stack 要检查的物品堆栈
     * @return 是否为培土物品
     */
    static boolean isSoilItem(ItemStack stack) {
        return SOIL_ITEM_MAP.containsKey(stack.getItem());
    }

    /**
     * 获取培土物品对应的培土类型。
     *
     * @param stack 要获取的物品堆栈
     * @return 对应的培土类型
     */
    static CultivateSoilType getSoilTypeFromItem(ItemStack stack) {
        return SOIL_ITEM_MAP.get(stack.getItem());
    }

    /**
     * 判断植物能否种在指定培土上。
     *
     * @param plant 要检查的物品堆栈
     * @return 是否可以种植
     */
    default boolean canPlantOnSoil(ItemStack plant) {
        Block plantBlock = Block.getBlockFromItem(plant.getItem());

        if (this == CultivateSoilType.EMPTY) return false;
        if (plantBlock == null) return false;

        return plantBlock.getDefaultState().isIn(this.getAllowedPlantTag());
    }

    /**
     * 判断是否为空培土。
     */
    default boolean isEmpty() {
        return this.equals(EMPTY);
    }
}