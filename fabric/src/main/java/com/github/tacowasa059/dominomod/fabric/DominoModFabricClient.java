package com.github.tacowasa059.dominomod.fabric;

import com.github.tacowasa059.dominomod.client.DominoPlacementPreview;
import com.github.tacowasa059.dominomod.client.DominoRenderer;
import com.github.tacowasa059.dominomod.registry.ModContent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public class DominoModFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockEntityRendererRegistry.register(ModContent.DOMINO_BLOCK_ENTITY.get(), DominoRenderer::new);

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (context.matrixStack() != null && context.camera() != null) {
                DominoPlacementPreview.render(context.matrixStack(), context.camera().getPosition());
            }
        });
    }
}
