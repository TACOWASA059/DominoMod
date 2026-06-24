package com.github.tacowasa059.dominomod.forge;

import com.github.tacowasa059.dominomod.Constants;
import com.github.tacowasa059.dominomod.block.DominoBlock;
import com.github.tacowasa059.dominomod.client.DominoPlacementPreview;
import com.github.tacowasa059.dominomod.client.DominoTargeting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only Forge game-bus events. */
@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeClientEvents {

    private ForgeClientEvents() {
    }

    @SubscribeEvent
    public static void onHighlightBlock(RenderHighlightEvent.Block event) {
        // Forge 61 has no RenderLevelStageEvent and the highlight event no longer carries a PoseStack:
        // it fires during render-state extraction (only for block targets). We re-point the pick here and
        // install a custom renderer that draws our outline/preview with the live PoseStack handed to it.
        Minecraft mc = Minecraft.getInstance();
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);

        // Re-point Minecraft.hitResult at the domino body the crosshair is visually over.
        DominoTargeting.overridePick(partialTick);

        boolean active = DominoTargeting.active();
        // Only take over the outline when we have something of our own to draw - otherwise let vanilla draw
        // its normal block box untouched (installing a custom renderer fully replaces vanilla rendering).
        if (!active && !isHoldingDomino(mc.player)) {
            return;
        }

        Vec3 cameraPos = event.getCamera().position();
        BlockHitResult target = event.getTarget();
        event.setCustomRenderer((source, stack, translucent, state) -> {
            // The callback runs once per pass (opaque + translucent); draw a single time in the opaque pass.
            if (translucent) {
                return;
            }
            DominoPlacementPreview.render(stack, cameraPos);
            if (active) {
                // Our oriented outline stands in for the (suppressed) vanilla box.
                DominoTargeting.renderOutline(stack, cameraPos, partialTick);
            } else {
                // We replaced vanilla's box by installing a custom renderer; redraw the normal block outline.
                renderVanillaBlockOutline(stack, cameraPos, target);
            }
        });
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

    /** True when the player holds a domino item in either hand (so the placement preview may apply). */
    private static boolean isHoldingDomino(Player player) {
        if (player == null) {
            return false;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof DominoBlock) {
                return true;
            }
        }
        return false;
    }

    /** Redraws the vanilla axis-aligned block outline (matching vanilla's colour/line width). */
    private static void renderVanillaBlockOutline(PoseStack pose, Vec3 cameraPos, BlockHitResult target) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        BlockPos pos = target.getBlockPos();
        BlockState state = mc.level.getBlockState(pos);
        if (state.isAir() || !mc.level.getWorldBorder().isWithinBounds(pos)) {
            return;
        }
        VoxelShape shape = state.getShape(mc.level, pos, CollisionContext.of(mc.player));
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderTypes.lines());
        float lineWidth = mc.getWindow().getAppropriateLineWidth();
        ShapeRenderer.renderShape(pose, lines, shape,
                pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z,
                ARGB.black(102), lineWidth);
        buffers.endBatch(RenderTypes.lines());
    }
}
