package com.github.tacowasa059.dominomod.fabric;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import com.github.tacowasa059.dominomod.client.DominoPlacementPreview;
import com.github.tacowasa059.dominomod.client.DominoRenderer;
import com.github.tacowasa059.dominomod.client.DominoTargeting;
import com.github.tacowasa059.dominomod.registry.ModRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

public class DominoModFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // 26.4 made block entity renderers a client registry, keyed by the block entity type's id.
        BlockEntityRendererProvider<DominoBlockEntity, DominoRenderer.DominoRenderState> renderer = DominoRenderer::new;
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, ModRegistry.BLOCK_ENTITY_ID), renderer);

        // hitResult is re-pointed at the domino body from GameRendererMixin (covers both the
        // per-frame outline pick and the per-tick interaction pick).

        // We draw our own oriented outline, so suppress the axis-aligned vanilla box (false = cancel).
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> !DominoTargeting.active());

        // 26.2 removed immediate-mode line rendering (MultiBufferSource/ShapeRenderer); custom world
        // geometry is now submitted to the SubmitNodeCollector that COLLECT_SUBMITS exposes (END_MAIN only
        // gives a PoseStack, no collector). The collector honours the camera-relative PoseStack.
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            PoseStack pose = context.poseStack();
            SubmitNodeCollector collector = context.submitNodeCollector();
            if (pose == null || collector == null) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            Vec3 cameraPos = context.levelState().cameraRenderState.pos;
            float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            DominoPlacementPreview.render(pose, collector, cameraPos);
            DominoTargeting.renderOutline(pose, collector, cameraPos, partialTick);
        });
    }
}
