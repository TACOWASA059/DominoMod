package com.github.tacowasa059.dominomod.fabric;

import com.github.tacowasa059.dominomod.client.DominoPlacementPreview;
import com.github.tacowasa059.dominomod.client.DominoRenderer;
import com.github.tacowasa059.dominomod.client.DominoTargeting;
import com.github.tacowasa059.dominomod.registry.ModContent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public class DominoModFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockEntityRendererRegistry.register(ModContent.DOMINO_BLOCK_ENTITY.get(), DominoRenderer::new);

        // hitResult is re-pointed at the domino body from GameRendererMixin (covers both the
        // per-frame outline pick and the per-tick interaction pick).

        // We draw our own oriented outline, so suppress the axis-aligned vanilla box.
        WorldRenderEvents.BLOCK_OUTLINE.register((context, outline) -> !DominoTargeting.active());

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (context.matrixStack() != null && context.camera() != null) {
                DominoPlacementPreview.render(context.matrixStack(), context.camera().getPosition());
                DominoTargeting.renderOutline(context.matrixStack(), context.camera().getPosition(),
                        context.tickCounter().getGameTimeDeltaPartialTick(false));
            }
        });
    }
}
