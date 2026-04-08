package org.gardening.client.render.model;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.gardening.plants.CultivateSoilType;
import org.gardening.plants.NormalCultivateSoil;
import org.gardening.registry.ModItems;

import java.util.HashSet;
import java.util.Set;

public class ModModelLoader implements ModelLoadingPlugin {
    private static final Set<Identifier> MODELS_TO_LOAD = new HashSet<>();

    @Override
    public void onInitializeModelLoader(Context pluginContext) {
        registryAllPot();

        pluginContext.addModels(MODELS_TO_LOAD);
    }

    private static void registryAllPot() {
        registerPotModels(ModItems.CASCADE_FLOWER_POT, NormalCultivateSoil.values());
        registerPotModels(ModItems.HIGH_SQUARE_FLOWER_POT, NormalCultivateSoil.values());
        registerPotModels(ModItems.DWARF_SQUARE_FLOWER_POT, NormalCultivateSoil.values());
    }

    /**
     * 为指定的花盆物品及其支持的土壤类型注册所有需要的模型。
     * 包括花盆本体模型和每种土壤类型的培土模型。
     *
     * @param pot       花盆物品实例
     * @param soilTypes 该花盆支持的土壤类型（可变参数）
     */
    public static void registerPotModels(Item pot, CultivateSoilType... soilTypes) {
        Identifier itemId = Registries.ITEM.getId(pot);
        // 添加花盆本体模型: "block/物品路径"
        MODELS_TO_LOAD.add(Identifier.of(itemId.getNamespace(), "block/" + itemId.getPath()));

        // 添加每种土壤对应的培土模型: "soil/土壤类型_物品路径"
        for (CultivateSoilType soilType : soilTypes) {
            MODELS_TO_LOAD.add(Identifier.of(itemId.getNamespace(),
                    "soil/" + soilType.asString() + "_" + itemId.getPath()));
        }
    }
}
