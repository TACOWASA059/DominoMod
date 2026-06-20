package com.github.tacowasa059.dominomod.forge;

import com.github.tacowasa059.dominomod.client.DominoRenderer;
import com.github.tacowasa059.dominomod.registry.ModContent;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Client-only Forge hooks. Loaded only when {@code Dist.CLIENT}. */
public final class ForgeClientSetup {

    private ForgeClientSetup() {
    }

    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModContent.DOMINO_BLOCK_ENTITY.get(), DominoRenderer::new);
    }
}
