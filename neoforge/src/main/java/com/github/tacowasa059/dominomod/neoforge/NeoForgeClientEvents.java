package com.github.tacowasa059.dominomod.neoforge;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.client.DominoPlacementPreview;
import com.github.tacowasa059.dominomod.client.DominoTargeting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** Client-only NeoForge game-bus events (mirrors the Forge module). */
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeClientEvents {

    private NeoForgeClientEvents() {
    }

    @SubscribeEvent
    public static void onAfterSky(RenderLevelStageEvent.AfterSky event) {
        // 1.21.6+ removed getStage()/getPartialTick()/getCamera() from RenderLevelStageEvent; each stage is
        // now its own sub-event and the partial tick is pulled from the delta tracker. Re-point the pick at
        // the domino body before anything is drawn this frame.
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        DominoTargeting.overridePick(partialTick);
    }

    @SubscribeEvent
    public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        // 26.2 removed immediate-mode rendering (MultiBufferSource/ShapeRenderer); custom world geometry is
        // submitted to the SubmitNodeCollector this event provides (RenderLevelStageEvent redirects here for
        // submits). Its PoseStack is identity/camera-relative, like the old stage pose.
        Minecraft mc = Minecraft.getInstance();
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 cameraPos = event.getLevelRenderState().cameraRenderState.pos;
        DominoPlacementPreview.render(event.getPoseStack(), event.getSubmitNodeCollector(), cameraPos);
        DominoTargeting.renderOutline(event.getPoseStack(), event.getSubmitNodeCollector(), cameraPos, partialTick);
    }

    @SubscribeEvent
    public static void onExtractBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        // RenderHighlightEvent is gone in 1.21.11: outline suppression now happens at render-state extraction.
        // We drew our own oriented outline, so cancel the axis-aligned vanilla box.
        if (DominoTargeting.active()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClickInput(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isAttack() || event.isUseItem()) {
            DominoTargeting.overridePick(1.0F);
        }
    }
}
