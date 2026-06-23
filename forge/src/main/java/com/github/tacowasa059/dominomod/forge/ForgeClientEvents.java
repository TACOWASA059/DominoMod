package com.github.tacowasa059.dominomod.forge;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.client.DominoPlacementPreview;
import com.github.tacowasa059.dominomod.client.DominoTargeting;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only Forge game-bus events. */
@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeClientEvents {

    private ForgeClientEvents() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            // Runs after the vanilla pick (frame start), before the block outline is drawn.
            DominoTargeting.overridePick(event.getPartialTick());
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            // Forge 1.20.6 exposes the modelview as a Matrix4f. Apply it as the camera rotation via a
            // quaternion so BOTH the pose and the normal matrix are set (mulPose(Matrix4f) leaves the
            // normal matrix identity, which warps the RenderType.lines wireframe).
            PoseStack poseStack = new PoseStack();
            poseStack.mulPose(event.getPoseStack().getNormalizedRotation(new Quaternionf()));
            DominoPlacementPreview.render(poseStack, event.getCamera().getPosition());
            DominoTargeting.renderOutline(poseStack, event.getCamera().getPosition(), event.getPartialTick());
        }
    }

    @SubscribeEvent
    public static void onHighlightBlock(RenderHighlightEvent.Block event) {
        // We draw our own oriented outline, so suppress the axis-aligned vanilla box.
        if (DominoTargeting.active()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClickInput(InputEvent.InteractionKeyMappingTriggered event) {
        // Fires inside startAttack/startUseItem just before they read hitResult, so this is our
        // chance to re-point the click at the domino body (the per-frame render override above is
        // already overwritten by Minecraft.tick()'s own pick by the time the click is handled).
        if (event.isAttack() || event.isUseItem()) {
            DominoTargeting.overridePick(1.0F);
        }
    }
}
