package org.gardening.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.world.World;
import org.gardening.item.FlowerPotItem;
import org.gardening.registry.ModEntities;
import org.gardening.registry.ModItems;

public class DwarfSquareFlowerPotEntity extends AbstractFlowerPotEntity{
    public DwarfSquareFlowerPotEntity(EntityType<? extends AbstractFlowerPotEntity> type, World world) {
        super(type, world);
    }

    public DwarfSquareFlowerPotEntity(World world, BlockPos attachPos) {
        super(ModEntities.DWARF_SQUARE_FLOWER_POT, world, attachPos);
    }

    @Override
    public int getMaxCount() {
        return 2;
    }

    @Override
    public FlowerPotItem getFlowerPotItem() {
        return (FlowerPotItem) ModItems.DWARF_SQUARE_FLOWER_POT;
    }

    @Override
    protected Vec2f getBaseOffset(int totalCount) {
        Vec2f local;
        if (totalCount == 1) {
            local = new Vec2f(0, 0);
        } else {
            local = getIndex() == 0 ? new Vec2f(-0.35f, 0) : new Vec2f(0.35f, 0);
        }

        return rotateOffset(local, facing);
    }
}
