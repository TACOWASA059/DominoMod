package com.github.tacowasa059.dominomod.forge;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.client.DominoPlacementPreview;
import com.github.tacowasa059.dominomod.client.DominoTargeting;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only Forge game-bus events. */
@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeClientEvents {

    private ForgeClientEvents() {
    }

    @SubscribeEvent
    public static void onHighlightBlock(RenderHighlightEvent.Block event) {
        // Forge 1.21.4 removed RenderLevelStageEvent, so the per-frame pick override and our custom
        // outline both live on the block-highlight event. It fires during world rendering whenever the
        // crosshair is on a block - i.e. exactly when a domino can be targeted or placed.

        // Re-point Minecraft.hitResult at the domino body the crosshair is visually over before drawing.
        DominoTargeting.overridePick(event.getPartialTick());

        // event.getPoseStack() is vanilla's block-outline pose: the camera rotation is already on the
        // RenderSystem model-view stack, so it expects only a (blockPos - cameraPos) offset on top -
        // which is exactly what renderOutline / the placement preview add. (No camera rebuild needed.)
        DominoPlacementPreview.render(event.getPoseStack(), event.getCamera().getPosition());
        DominoTargeting.renderOutline(event.getPoseStack(), event.getCamera().getPosition(), event.getPartialTick());

        // We drew our own oriented outline, so suppress the axis-aligned vanilla box.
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
