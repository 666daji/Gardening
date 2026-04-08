package org.gardening.plants;

import net.minecraft.item.Item;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.block.Block;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import org.gardening.registry.ModBlockTags;
import org.gardening.registry.ModItems;

public enum NormalCultivateSoil implements CultivateSoilType  {
    DIRT(ModItems.DIRT_SOIL, ModBlockTags.PLANTS_GRASS, "dirt", BlockSoundGroup.GRAVEL),
    SAND(ModItems.SAND_SOIL, ModBlockTags.PLANTS_SAND, "sand", BlockSoundGroup.SAND),
    MYCELIUM(ModItems.MYCELIUM_SOIL, ModBlockTags.PLANTS_MYCELIUM, "mycelium", BlockSoundGroup.GRAVEL),
    MUDDY(ModItems.MUDDY_SOIL, ModBlockTags.PLANTS_MUDDY, "muddy", BlockSoundGroup.MUD);

    private final Item soilItem;
    private final TagKey<Block> allowedPlantTag;
    private final String name;
    private final BlockSoundGroup soundGroup;

    NormalCultivateSoil(Item soilItem, TagKey<Block> allowedPlantTag, String name, BlockSoundGroup soundGroup) {
        this.soilItem = soilItem;
        this.allowedPlantTag = allowedPlantTag;
        this.name = name;
        this.soundGroup = soundGroup;
        SOIL_ITEM_MAP.put(soilItem, this);
    }

    @Override
    public Item getSoilItem() {
        return soilItem;
    }

    @Override
    public TagKey<Block> getAllowedPlantTag() {
        return allowedPlantTag;
    }

    @Override
    public SoundEvent getPlaceSound() {
        return soundGroup.getPlaceSound();
    }

    @Override
    public SoundEvent getTakeSound() {
        return soundGroup.getBreakSound();
    }

    @Override
    public String asString() {
        return name;
    }
}