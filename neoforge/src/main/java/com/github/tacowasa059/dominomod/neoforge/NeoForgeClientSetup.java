package com.github.tacowasa059.dominomod.neoforge;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import com.github.tacowasa059.dominomod.client.DominoRenderer;
import com.github.tacowasa059.dominomod.registry.ModRegistry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Client-only NeoForge hooks. Loaded only when {@code Dist.CLIENT}. */
public final class NeoForgeClientSetup {

    private NeoForgeClientSetup() {
    }

    /** 26.4 made block entity renderers a client registry, keyed by the block entity type's id. */
    public static void register(IEventBus modBus) {
        DeferredRegister<BlockEntityRendererProvider<?, ?>> renderers =
                DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Constants.MOD_ID);
        renderers.register(ModRegistry.BLOCK_ENTITY_ID, () -> {
            BlockEntityRendererProvider<DominoBlockEntity, DominoRenderer.DominoRenderState> provider = DominoRenderer::new;
            return provider;
        });
        renderers.register(modBus);
    }
}
