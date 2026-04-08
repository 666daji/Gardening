package org.gardening.client.render.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.*;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.gardening.entity.AbstractFlowerPotEntity;
import org.gardening.entity.CascadeFlowerPotEntity;
import org.gardening.entity.HighSquareFlowerPotEntity;
import org.gardening.item.FlowerPotItem;
import org.gardening.plants.CultivateSoilType;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class FlowerPotEntityRenderer extends EntityRenderer<AbstractFlowerPotEntity> {
    private final BlockRenderManager blockRenderManager;
    private static final Map<Identifier, PlantRenderOverride> plantOverrides = new HashMap<>();

    /**
     * 特殊植物的渲染覆盖配置
     * @param customModelId 自定义模型路径（如 "mymod:block/special_plant"），为 null 则使用默认模型
     * @param extraTransform 在默认缩放/平移之后应用的额外矩阵变换（可为 null）
     */
    public record PlantRenderOverride(Identifier customModelId, Consumer<MatrixStack> extraTransform) {
        public static Consumer<MatrixStack> EMPTY = matrixStack -> {};

        public static PlantRenderOverride ofMatrixStack(Consumer<MatrixStack> extraTransform) {
            return new PlantRenderOverride(null, extraTransform);
        }
    }

    /**
     * 为特定植物注册渲染覆盖（自定义模型 + 可选矩阵变换）
     * @param plantId 植物的物品 ID
     * @param override 覆盖配置
     */
    public static void registerPlantOverride(Identifier plantId, PlantRenderOverride override) {
        plantOverrides.put(plantId, override);
    }

    public FlowerPotEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.blockRenderManager = ctx.getBlockRenderManager();
    }

    @Override
    public void render(AbstractFlowerPotEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();

        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw), 0, 0, 0);
        matrices.translate(-0.5, 0.0f, -0.5);

        BakedModelManager bakedModelManager = this.blockRenderManager.getModels().getModelManager();

        // 渲染花盆本体
        this.blockRenderManager
                .getModelRenderer()
                .render(
                        matrices.peek(),
                        vertexConsumers.getBuffer(TexturedRenderLayers.getEntitySolid()),
                        null,
                        bakedModelManager.getModel(getModelIdentifier(entity.getFlowerPotItem())),
                        1.0F, 1.0F, 1.0F,
                        light,
                        OverlayTexture.DEFAULT_UV
                );

        // 渲染培土
        if (!entity.getSoil().isEmpty()) {
            this.blockRenderManager
                    .getModelRenderer()
                    .render(
                            matrices.peek(),
                            vertexConsumers.getBuffer(TexturedRenderLayers.getEntitySolid()),
                            null,
                            bakedModelManager.getModel(getModelIdentifier(entity.getSoil(), entity.getFlowerPotItem())),
                            1.0F, 1.0F, 1.0F,
                            light,
                            OverlayTexture.DEFAULT_UV
                    );
        }

        matrices.pop();
        matrices.push();

        if (!entity.getPlant().isEmpty()) {
            Identifier plantId = Registries.ITEM.getId(entity.getPlant().getItem());
            PlantRenderOverride override = plantOverrides.get(plantId);

            matrices.scale(0.5F, 0.5F, 0.5F);
            // 应用额外矩阵变换
            if (override != null && override.extraTransform != null) {
                override.extraTransform.accept(matrices);
            }
            matrices.translate(-0.5, getPlantHigh(entity), -0.5);


            // 确定使用的模型
            BakedModel model;
            BlockState plantState = Block.getBlockFromItem(entity.getPlant().getItem()).getDefaultState();
            if (override != null && override.customModelId != null) {
                model = bakedModelManager.getModel(override.customModelId);
            } else {
                // 默认模型：从植物物品对应的方块获取
                model = blockRenderManager.getModel(plantState);
            }

            // 渲染植物（始终使用相同的渲染层，但可以视需要调整）
            this.blockRenderManager
                    .getModelRenderer()
                    .render(matrices.peek(),
                            vertexConsumers.getBuffer(RenderLayers.getBlockLayer(plantState)),
                            plantState,
                            model,
                            1.0F, 1.0F, 1.0F,
                            light,
                            OverlayTexture.DEFAULT_UV);
        }

        matrices.pop();
    }

    @Override
    public Identifier getTexture(AbstractFlowerPotEntity entity) {
        return null;
    }

    protected Identifier getModelIdentifier(FlowerPotItem item) {
        Identifier itemId = Registries.ITEM.getId(item);
        return new Identifier(itemId.getNamespace(), "block/" + itemId.getPath());
    }

    protected Identifier getModelIdentifier(CultivateSoilType soilType, FlowerPotItem item) {
        Identifier itemId = Registries.ITEM.getId(item);
        return new Identifier(itemId.getNamespace(), "soil/" + soilType.asString() + "_" + itemId.getPath());
    }

    protected static float getPlantHigh(AbstractFlowerPotEntity entity) {
        if (entity instanceof CascadeFlowerPotEntity) {
            return 0.7F;
        } else if (entity instanceof HighSquareFlowerPotEntity) {
            return 1.2F;
        } else {
            return 0.4F;
        }
    }

    static {
        registerPlantOverride(new Identifier("cactus"), PlantRenderOverride.ofMatrixStack(matrixStack ->
                matrixStack.scale(0.3F, 0.8F, 0.3F)));
    }
}