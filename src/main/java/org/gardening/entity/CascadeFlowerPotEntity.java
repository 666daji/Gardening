package org.gardening.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.world.World;
import org.gardening.item.FlowerPotItem;
import org.gardening.registry.ModEntities;
import org.gardening.registry.ModItems;

public class CascadeFlowerPotEntity extends AbstractFlowerPotEntity{
    public CascadeFlowerPotEntity(EntityType<? extends AbstractFlowerPotEntity> type, World world) {
        super(type, world);
    }

    public CascadeFlowerPotEntity(World world, BlockPos attachPos) {
        super(ModEntities.CASCADE_FLOWER_POT, world, attachPos);
    }

    @Override
    public int getMaxCount() {
        return 3;
    }

    @Override
    public FlowerPotItem getFlowerPotItem() {
        return (FlowerPotItem) ModItems.CASCADE_FLOWER_POT;
    }

    @Override
    protected Vec2f getBaseOffset(int totalCount) {
        Vec2f local;
        if (totalCount == 1) {
            local = new Vec2f(0, 0);
        } else if (totalCount == 2) {
            local = getIndex() == 0 ? new Vec2f(-0.3f, 0) : new Vec2f(0.3f, 0);
        } else { // totalCount == 3
            if (getIndex() == 0) local = new Vec2f(0, -0.3f);
            else if (getIndex() == 1) local = new Vec2f(-0.3f, 0.3f);
            else local = new Vec2f(0.3f, 0.3f);
        }

        return rotateOffset(local, facing);
    }
}
