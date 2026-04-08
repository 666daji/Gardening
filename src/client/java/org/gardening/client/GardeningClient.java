package org.gardening.client;

import net.fabricmc.api.ClientModInitializer;
import org.gardening.client.register.RenderRegistry;

public class GardeningClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        RenderRegistry.registryRender();
    }
}
