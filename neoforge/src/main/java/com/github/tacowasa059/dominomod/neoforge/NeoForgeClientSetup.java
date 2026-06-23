package com.github.tacowasa059.dominomod.neoforge;

import com.github.tacowasa059.dominomod.client.DominoRenderer;
import com.github.tacowasa059.dominomod.registry.ModContent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-only NeoForge hooks. Loaded only when {@code Dist.CLIENT}. */
public final class NeoForgeClientSetup {

    private NeoForgeClientSetup() {
    }

    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModContent.DOMINO_BLOCK_ENTITY.get(), DominoRenderer::new);
    }
}
