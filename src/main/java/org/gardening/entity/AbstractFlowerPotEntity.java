package org.gardening.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import org.gardening.item.FlowerPotItem;
import org.gardening.plants.CultivateSoilType;
import org.gardening.registry.ModBlockTags;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public abstract class AbstractFlowerPotEntity extends Entity {
    private static final TrackedData<ItemStack> PLANT = DataTracker.registerData(AbstractFlowerPotEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
    private static final TrackedData<String> SOIL = DataTracker.registerData(AbstractFlowerPotEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Integer> INDEX = DataTracker.registerData(AbstractFlowerPotEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private enum RearrangementType { NONE, REPOSITION, FULL }

    protected BlockPos attachmentPos;
    @Nullable
    private UUID managerUuid;
    private final List<UUID> allPotUuids = new ArrayList<>();
    private double offsetX, offsetZ;
    private float yaw;
    protected Direction facing = Direction.SOUTH;
    private static final double MAX_RANDOM_OFFSET = 0.08;
    private RearrangementType pendingRearrangement = RearrangementType.NONE;
    private boolean needsRepositionAfterLoad = false;

    public AbstractFlowerPotEntity(EntityType<? extends AbstractFlowerPotEntity> type, World world) {
        super(type, world);
    }

    public AbstractFlowerPotEntity(EntityType<? extends AbstractFlowerPotEntity> type, World world, BlockPos attachPos) {
        this(type, world);
        this.attachmentPos = attachPos.toImmutable();
        this.offsetX = 0;
        this.offsetZ = 0;
        this.yaw = 0;
    }

    // ========== 抽象方法 ==========
    public abstract int getMaxCount();
    public abstract FlowerPotItem getFlowerPotItem();
    protected abstract Vec2f getBaseOffset(int totalCount);

    protected Vec2f rotateOffset(Vec2f offset, Direction facing) {
        float x = offset.x;
        float z = offset.y;
        return switch (facing) {
            case NORTH -> new Vec2f(x, z);
            case EAST -> new Vec2f(-z, x);
            case SOUTH -> new Vec2f(-x, -z);
            case WEST -> new Vec2f(z, -x);
            default -> offset;
        };
    }

    // ========== 数据跟踪 ==========
    @Override
    protected void initDataTracker() {
        dataTracker.startTracking(PLANT, ItemStack.EMPTY);
        dataTracker.startTracking(SOIL, CultivateSoilType.EMPTY.asString());
        dataTracker.startTracking(INDEX, 0);
    }

    // ========== Getter / Setter ==========
    public ItemStack getPlant() { return dataTracker.get(PLANT); }
    public void setPlant(ItemStack stack) {
        stack.setCount(1);
        dataTracker.set(PLANT, stack.copy());
    }
    public CultivateSoilType getSoil() { return CultivateSoilType.fromName(dataTracker.get(SOIL)); }
    public void setSoil(CultivateSoilType soil) { dataTracker.set(SOIL, soil.asString()); }
    public int getIndex() { return dataTracker.get(INDEX); }
    public void setIndex(int idx) { dataTracker.set(INDEX, idx); }
    public boolean isManager() { return getIndex() == 0; }
    public BlockPos getAttachmentPos() {
        if (attachmentPos == null) return getBlockPos();
        return attachmentPos;
    }
    public int getTotalCount() {
        return isManager() ? allPotUuids.size() : (getManager() != null ? getManager().allPotUuids.size() : 1);
    }
    public void setFacing(Direction facing) { this.facing = facing; }
    public Direction getFacing() { return facing; }

    @Nullable
    public AbstractFlowerPotEntity getManager() {
        if (isManager()) return this;
        if (managerUuid == null) return null;
        return getFlowerPotFromUUID(managerUuid);
    }

    @Nullable
    private AbstractFlowerPotEntity getFlowerPotFromUUID(UUID uuid) {
        if (!(getWorld() instanceof ServerWorld serverWorld)) return null;
        Entity entity = serverWorld.getEntity(uuid);
        return entity instanceof AbstractFlowerPotEntity ? (AbstractFlowerPotEntity) entity : null;
    }

    // ========== 音效辅助方法 ==========
    private void playSound(BlockPos pos, SoundEvent sound) {
        getWorld().playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0f, 0.8f + getWorld().random.nextFloat() * 0.4f);
    }

    public void playPlaceSound() {
        playSound(getAttachmentPos(), SoundEvents.BLOCK_DECORATED_POT_PLACE);
    }

    public void playBreakSound() {
        playSound(getAttachmentPos(), SoundEvents.BLOCK_DECORATED_POT_BREAK);
    }

    // ========== 重新排列调度 ==========
    public void scheduleFullRearrangement() {
        if (getWorld().isClient) return;
        AbstractFlowerPotEntity manager = getManager();
        if (manager != null) manager.pendingRearrangement = RearrangementType.FULL;
    }

    public void scheduleReposition() {
        if (getWorld().isClient) return;
        AbstractFlowerPotEntity manager = getManager();
        if (manager != null && manager.pendingRearrangement != RearrangementType.FULL)
            manager.pendingRearrangement = RearrangementType.REPOSITION;
    }

    // ========== 位置与旋转管理 ==========
    private void fullRearrange() {
        if (!isManager()) return;
        List<AbstractFlowerPotEntity> pots = getAllPots();
        int total = pots.size();
        Random random = new Random();
        for (AbstractFlowerPotEntity pot : pots) {
            pot.offsetX = (random.nextDouble() - 0.5) * 2 * MAX_RANDOM_OFFSET;
            pot.offsetZ = (random.nextDouble() - 0.5) * 2 * MAX_RANDOM_OFFSET;
            pot.yaw = random.nextFloat() * 360.0f;
            pot.updatePosition(total);
        }
    }

    private void repositionAll() {
        if (!isManager()) return;
        List<AbstractFlowerPotEntity> pots = getAllPots();
        int total = pots.size();
        for (AbstractFlowerPotEntity pot : pots) pot.updatePosition(total);
    }

    private void updatePosition(int totalCount) {
        Vec2f base = getBaseOffset(totalCount);
        double centerX = attachmentPos.getX() + 0.5;
        double centerZ = attachmentPos.getZ() + 0.5;
        double finalX = centerX + base.x + offsetX;
        double finalZ = centerZ + base.y + offsetZ;
        double finalY = attachmentPos.getY();
        setPosition(finalX, finalY, finalZ);
        setYaw(yaw);
        setPitch(0);
    }

    // ========== 管理器辅助方法 ==========
    private List<AbstractFlowerPotEntity> getAllPots() {
        if (!isManager()) return Collections.emptyList();
        List<AbstractFlowerPotEntity> pots = new ArrayList<>();
        for (UUID uuid : allPotUuids) {
            AbstractFlowerPotEntity pot = getFlowerPotFromUUID(uuid);
            if (pot != null) pots.add(pot);
        }
        pots.sort(Comparator.comparingInt(AbstractFlowerPotEntity::getIndex));
        return pots;
    }

    private void removePotFromList(AbstractFlowerPotEntity pot) {
        if (!isManager()) return;
        if (allPotUuids.remove(pot.getUuid())) {
            List<AbstractFlowerPotEntity> remaining = getAllPots();
            for (int i = 0; i < remaining.size(); i++) remaining.get(i).setIndex(i);
            scheduleFullRearrangement();
        }
    }

    // ========== 交互逻辑 ==========
    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (getWorld().isClient) return ActionResult.SUCCESS;
        ItemStack handStack = player.getStackInHand(hand);

        // 1. 增加堆叠
        if (handStack.getItem() instanceof FlowerPotItem potItem && potItem == getFlowerPotItem()) {
            AbstractFlowerPotEntity manager = getManager();
            if (manager != null) return manager.requestAddPot(player, hand);
            return ActionResult.FAIL;
        }

        // 2. 添加培土/植物
        if (handlePlantSoilAddition(player, hand).isAccepted()) return ActionResult.SUCCESS;

        // 3. 取出植物/挖出培土
        if (handlePlantSoilRemoval(player).isAccepted()) return ActionResult.SUCCESS;

        return ActionResult.PASS;
    }

    private ActionResult handlePlantSoilAddition(PlayerEntity player, Hand hand) {
        ItemStack handStack = player.getStackInHand(hand);

        // 放培土
        if (CultivateSoilType.isSoilItem(handStack) && getSoil() == CultivateSoilType.EMPTY) {
            CultivateSoilType soil = CultivateSoilType.getSoilTypeFromItem(handStack);
            if (soil != null) {
                setSoil(soil);
                if (!player.isCreative()) handStack.decrement(1);
                // 使用培土定义的放置音效
                SoundEvent placeSound = soil.getPlaceSound();
                if (placeSound != null) playSound(getAttachmentPos(), placeSound);
                else playSound(getAttachmentPos(), SoundEvents.ITEM_CROP_PLANT); // 后备
                return ActionResult.SUCCESS;
            }
        }

        // 种植物
        if (getSoil() != CultivateSoilType.EMPTY && isPlantItem(handStack) && getPlant().isEmpty()
                && getSoil().canPlantOnSoil(handStack)) {
            setPlant(handStack.copy());
            if (!player.isCreative()) handStack.decrement(1);
            playSound(getAttachmentPos(), SoundEvents.ITEM_CROP_PLANT);  // 种植音效
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    private ActionResult handlePlantSoilRemoval(PlayerEntity player) {
        // 拔植物
        if (!getPlant().isEmpty()) {
            ItemStack plantStack = getPlant();
            if (!getWorld().isClient() && !player.giveItemStack(plantStack)) dropStack(plantStack);
            setPlant(ItemStack.EMPTY);
            playSound(getAttachmentPos(), SoundEvents.BLOCK_CROP_BREAK);  // 破坏植物音效
            return ActionResult.SUCCESS;
        }

        // 挖培土
        if (getSoil() != CultivateSoilType.EMPTY && getPlant().isEmpty()) {
            CultivateSoilType soil = getSoil();
            ItemStack soilStack = new ItemStack(soil.getSoilItem());
            if (!getWorld().isClient() && !player.giveItemStack(soilStack)) dropStack(soilStack);
            setSoil(CultivateSoilType.EMPTY);
            // 使用培土定义的取出音效
            SoundEvent takeSound = soil.getTakeSound();
            if (takeSound != null) playSound(getAttachmentPos(), takeSound);
            else playSound(getAttachmentPos(), SoundEvents.ITEM_CROP_PLANT); // 后备
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    private void requestRemoval(@Nullable Entity remover) {
        if (getWorld().isClient) return;
        AbstractFlowerPotEntity manager = getManager();
        if (manager == null) return;

        int total = manager.getTotalCount();
        int curIdx = getIndex();

        int targetIdx;
        if (curIdx == 0 && total > 1) targetIdx = 1;
        else if (curIdx > 0) targetIdx = curIdx;
        else {
            manager.destroyAllAndDrop(remover);
            return;
        }
        manager.removePotByIndex(targetIdx, true, remover);
    }

    private void removePotByIndex(int targetIndex, boolean dropItems, @Nullable Entity remover) {
        if (!isManager()) return;
        List<AbstractFlowerPotEntity> pots = getAllPots();
        if (targetIndex < 0 || targetIndex >= pots.size()) return;

        AbstractFlowerPotEntity targetPot = pots.get(targetIndex);
        boolean isTargetManager = (targetIndex == 0);

        if (isTargetManager && pots.size() > 1) {
            removePotByIndex(1, dropItems, remover);
            return;
        }
        if (pots.size() == 1) {
            destroyAllAndDrop(remover);
            return;
        }

        boolean specialTransfer = targetIndex == 1 && getIndex() == 0;

        if (dropItems) {
            if (specialTransfer) {
                // 管理器被请求移除，转移内容到索引1的花盆，然后移除索引1
                if (!getPlant().isEmpty()) dropStack(getPlant());
                if (getSoil() != CultivateSoilType.EMPTY) dropStack(new ItemStack(getSoil().getSoilItem()));
                setPlant(targetPot.getPlant());
                setSoil(targetPot.getSoil());
                targetPot.setPlant(ItemStack.EMPTY);
                targetPot.setSoil(CultivateSoilType.EMPTY);
                targetPot.dropStack(new ItemStack(getFlowerPotItem()));
                targetPot.playBreakSound();  // 播放破坏音效
            } else {
                targetPot.onBreak(remover);  // 内部会播放破坏音效
            }
        }

        allPotUuids.remove(targetPot.getUuid());
        targetPot.discard();

        List<AbstractFlowerPotEntity> remaining = getAllPots();
        for (int i = 0; i < remaining.size(); i++) remaining.get(i).setIndex(i);
        scheduleFullRearrangement();
    }

    private void destroyAllAndDrop(@Nullable Entity remover) {
        if (!isManager()) return;
        for (AbstractFlowerPotEntity pot : getAllPots()) {
            if (!pot.isRemoved()) {
                pot.onBreak(remover);
                pot.discard();
            }
        }
        allPotUuids.clear();
    }

    private ActionResult requestAddPot(PlayerEntity player, Hand hand) {
        if (!isManager()) return ActionResult.FAIL;
        if (getAllPots().size() >= getMaxCount()) return ActionResult.FAIL;

        ItemStack handStack = player.getStackInHand(hand);
        if (!(handStack.getItem() instanceof FlowerPotItem)) return ActionResult.FAIL;

        AbstractFlowerPotEntity newPot = getFlowerPotItem().createFlowerPot(getWorld(), attachmentPos);
        if (newPot == null) return ActionResult.FAIL;

        newPot.setIndex(getAllPots().size());
        newPot.managerUuid = getUuid();
        newPot.setPlant(ItemStack.EMPTY);
        newPot.setSoil(CultivateSoilType.EMPTY);
        newPot.setFacing(this.facing);

        if (newPot.canStayAttached()) {
            getWorld().spawnEntity(newPot);
            allPotUuids.add(newPot.getUuid());
            scheduleFullRearrangement();
            if (!player.isCreative()) handStack.decrement(1);
            playPlaceSound();  // 花盆放置音效
            return ActionResult.SUCCESS;
        }
        return ActionResult.FAIL;
    }

    private boolean isPlantItem(ItemStack stack) {
        Block block = Block.getBlockFromItem(stack.getItem());
        return block != null && block.getDefaultState().isIn(ModBlockTags.ALL);
    }

    // ========== 附着性检查 ==========
    public boolean canStayAttached() {
        if (getWorld().isClient) return true;
        BlockState currentState = getWorld().getBlockState(attachmentPos);
        if (!currentState.isAir()) return false;
        BlockState belowState = getWorld().getBlockState(attachmentPos.down());
        return !belowState.isReplaceable();
    }

    // ========== 生命周期 ==========
    @Override
    public void tick() {
        if (!getWorld().isClient) {
            if (needsRepositionAfterLoad) {
                scheduleReposition();
                needsRepositionAfterLoad = false;
            }
            if (isManager() && pendingRearrangement != RearrangementType.NONE) {
                if (pendingRearrangement == RearrangementType.FULL) fullRearrange();
                else if (pendingRearrangement == RearrangementType.REPOSITION) repositionAll();
                pendingRearrangement = RearrangementType.NONE;
            }
            if (!canStayAttached()) {
                onBreak(null);
                discard();
            }
        }
    }

    public void onPlace() {
        if (isManager() && allPotUuids.isEmpty()) {
            allPotUuids.add(getUuid());
            scheduleFullRearrangement();
        }
    }

    public void onBreak(@Nullable Entity breaker) {
        if (getWorld().isClient) return;
        playBreakSound();  // 播放破坏音效
        if (!getPlant().isEmpty()) dropStack(getPlant());
        if (getSoil() != CultivateSoilType.EMPTY) dropStack(new ItemStack(getSoil().getSoilItem()));
        dropStack(new ItemStack(getFlowerPotItem()));
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!getWorld().isClient && !isRemoved()) {
            if (isManager() && !allPotUuids.isEmpty()) {
                for (UUID uuid : new ArrayList<>(allPotUuids)) {
                    if (uuid.equals(getUuid())) continue;
                    AbstractFlowerPotEntity pot = getFlowerPotFromUUID(uuid);
                    if (pot != null && !pot.isRemoved()) {
                        pot.onBreak(null);
                        pot.discard();
                    }
                }
            }
        }
        super.remove(reason);
    }

    // ========== NBT 读写 ==========
    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("TileX", attachmentPos.getX());
        nbt.putInt("TileY", attachmentPos.getY());
        nbt.putInt("TileZ", attachmentPos.getZ());
        nbt.putInt("Index", getIndex());
        nbt.putInt("TotalCount", getTotalCount());
        nbt.putString("Facing", facing.asString());
        nbt.put("Plant", getPlant().writeNbt(new NbtCompound()));
        nbt.putString("Soil", getSoil().asString());
        if (managerUuid != null) nbt.putUuid("ManagerUuid", managerUuid);
        nbt.putDouble("OffsetX", offsetX);
        nbt.putDouble("OffsetZ", offsetZ);
        nbt.putFloat("Yaw", yaw);
        if (isManager() && !allPotUuids.isEmpty()) {
            NbtList list = new NbtList();
            for (UUID uuid : allPotUuids) list.add(NbtHelper.fromUuid(uuid));
            nbt.put("AllPotUuids", list);
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        int x = nbt.getInt("TileX");
        int y = nbt.getInt("TileY");
        int z = nbt.getInt("TileZ");
        this.attachmentPos = new BlockPos(x, y, z);
        setIndex(nbt.getInt("Index"));
        facing = Direction.byName(nbt.getString("Facing"));
        setPlant(ItemStack.fromNbt(nbt.getCompound("Plant")));
        setSoil(CultivateSoilType.fromName(nbt.getString("Soil")));
        if (nbt.containsUuid("ManagerUuid")) managerUuid = nbt.getUuid("ManagerUuid");
        offsetX = nbt.getDouble("OffsetX");
        offsetZ = nbt.getDouble("OffsetZ");
        yaw = nbt.getFloat("Yaw");
        if (isManager() && nbt.contains("AllPotUuids", NbtElement.LIST_TYPE)) {
            allPotUuids.clear();
            NbtList list = nbt.getList("AllPotUuids", NbtElement.INT_ARRAY_TYPE);
            for (NbtElement element : list) allPotUuids.add(NbtHelper.toUuid(element));
        }
        needsRepositionAfterLoad = true;
        setYaw(yaw);
    }

    // ========== 必要重写 ==========
    @Override
    public boolean canHit() { return true; }

    @Override
    public boolean handleAttack(Entity attacker) {
        if (attacker instanceof PlayerEntity player) {
            return damage(getDamageSources().playerAttack(player), 0.0F);
        }
        return false;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) return false;
        if (source.getAttacker() instanceof PlayerEntity player && isPlantItem(player.getStackInHand(Hand.MAIN_HAND))) {
            return false;
        }
        if (!getWorld().isClient && !isRemoved()) requestRemoval(source.getAttacker());
        return true;
    }

    @Override
    public void move(MovementType movementType, Vec3d movement) {
        if (!getWorld().isClient && !isRemoved() && movement.lengthSquared() > 0.0) requestRemoval(null);
    }

    @Override
    public void addVelocity(double deltaX, double deltaY, double deltaZ) {
        if (!getWorld().isClient && !isRemoved() && (deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ) > 0.0) requestRemoval(null);
    }

    @Override
    public boolean shouldRender(double distance) { return true; }

    @Override
    protected boolean shouldSetPositionOnLoad() { return false; }

    @Override
    public boolean isCollidable() { return true; }

    @Override
    public boolean collidesWith(Entity other) { return canCollide(this, other); }

    public static boolean canCollide(Entity entity, Entity other) {
        return (other.isCollidable() || other.isPushable()) && !entity.isConnectedThroughVehicle(other);
    }
}