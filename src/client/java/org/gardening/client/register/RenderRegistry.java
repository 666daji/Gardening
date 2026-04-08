package org.gardening.client.register;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import org.gardening.client.render.entity.FlowerPotEntityRenderer;
import org.gardening.client.render.item.ItemRenderers;
import org.gardening.client.render.model.ModModelLayers;
import org.gardening.client.render.model.ModModelLoader;
import org.gardening.client.render.screen.PotteryTableScreen;
import org.gardening.registry.ModEntities;
import org.gardening.registry.ModScreenHandlerTypes;

public class RenderRegistry {
    public static void registryRender() {
        ModModelLayers.register();
        EntityRendererRegistry.register(ModEntities.CASCADE_FLOWER_POT, FlowerPotEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.DWARF_SQUARE_FLOWER_POT, FlowerPotEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.HIGH_SQUARE_FLOWER_POT, FlowerPotEntityRenderer::new);
        ModelLoadingPlugin.register(new ModModelLoader());
        ItemRenderers.registry();
        HandledScreens.register(ModScreenHandlerTypes.POTTERY_TABLE, PotteryTableScreen::new);
    }
}
