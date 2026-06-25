package com.github.tacowasa059.dominomod.fabric;

import com.github.tacowasa059.dominomod.client.DominoPlacementPreview;
import com.github.tacowasa059.dominomod.client.DominoRenderer;
import com.github.tacowasa059.dominomod.client.DominoTargeting;
import com.github.tacowasa059.dominomod.registry.ModContent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class DominoModFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockEntityRendererRegistry.register(ModContent.DOMINO_BLOCK_ENTITY.get(), DominoRenderer::new);

        // hitResult is re-pointed at the domino body from GameRendererMixin (covers both the
        // per-frame outline pick and the per-tick interaction pick).

        // We draw our own oriented outline, so suppress the axis-aligned vanilla box (false = cancel).
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> !DominoTargeting.active());

        // 1.21.11's render pipeline split the contexts: matrices() is the camera-relative pose on the draw
        // context, but the camera/partial tick moved to the extraction context - so pull them from Minecraft.
        // END_MAIN is the phase the API recommends for custom world draws (avoids being overdrawn/cleared).
        LevelRenderEvents.END_MAIN.register(context -> {
            PoseStack pose = context.poseStack();
            if (pose == null) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            Vec3 cameraPos = mc.gameRenderer.getMainCamera().position();
            float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            DominoPlacementPreview.render(pose, cameraPos);
            DominoTargeting.renderOutline(pose, cameraPos, partialTick);
        });
    }
}
