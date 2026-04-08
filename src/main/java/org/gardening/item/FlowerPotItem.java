package org.gardening.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.gardening.entity.AbstractFlowerPotEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 花盆物品，用于放置花盆实体。
 * <p>
 * 使用方式：
 * <ul>
 *     <li>对方块顶面右键放置第一个花盆（管理器）</li>
 *     <li>对已存在的花盆右键（手持同类型花盆）可增加堆叠</li>
 * </ul>
 */
public class FlowerPotItem extends Item {
    protected final FlowerPotCreator flowerPotFactory;

    /**
     * @param factory 创建花盆实体的工厂，参数依次为 World 和 附着方块位置（顶面）
     */
    public FlowerPotItem(Settings settings, FlowerPotCreator factory) {
        super(settings);
        this.flowerPotFactory = factory;
    }

    /**
     * 创建一个新的花盆实体（不自动加入世界）。
     *
     * @param world 世界
     * @param pos   附着方块位置（顶面坐标）
     * @return 新实例，或 null 如果创建失败
     */
    @Nullable
    public AbstractFlowerPotEntity createFlowerPot(World world, BlockPos pos) {
        return flowerPotFactory.create(world, pos);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getSide() != Direction.UP) {
            return ActionResult.PASS;
        }

        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        BlockPos attachPos = world.getBlockState(pos).isReplaceable()? pos: pos.up();

        // 检查该位置是否已有花盆实体
        List<AbstractFlowerPotEntity> existing = world.getEntitiesByClass(AbstractFlowerPotEntity.class,
                new Box(attachPos).expand(0.5), e -> e.getAttachmentPos().equals(attachPos));

        if (!existing.isEmpty()) {
            // 已有花盆，直接尝试交互
            return existing.get(0).interact(context.getPlayer(), context.getHand());
        }

        // 创建新花盆实体
        AbstractFlowerPotEntity newPot = createFlowerPot(world, attachPos);
        if (newPot == null) return ActionResult.FAIL;

        if (!world.getBlockState(attachPos).isAir()) {
            world.breakBlock(attachPos, true);
        }

        // 检查附着性
        if (!newPot.canStayAttached()) {
            return ActionResult.PASS;
        }

        if (context.getPlayer() != null) {
            newPot.setFacing(context.getPlayer().getHorizontalFacing());
        }

        newPot.playPlaceSound();

        // 服务端生成实体
        if (!world.isClient()) {
            newPot.setIndex(0); // 管理器
            newPot.onPlace();   // 初始化管理器列表并重新排列
            world.emitGameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, newPot.getPos());
            world.spawnEntity(newPot);
            world.breakBlock(attachPos, true);
        }

        // 消耗物品
        if (context.getPlayer() != null && !context.getPlayer().isCreative()) {
            context.getStack().decrement(1);
        }

        return ActionResult.success(world.isClient);
    }

    @FunctionalInterface
    public interface FlowerPotCreator {
        AbstractFlowerPotEntity create(World world, BlockPos pos);
    }
}