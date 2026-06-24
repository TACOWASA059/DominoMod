package com.github.tacowasa059.dominomod.client;

import com.github.tacowasa059.dominomod.block.DominoBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * While the player is holding a domino and aiming at a surface, draws a wireframe box at the exact
 * position and facing the domino would be placed in - so a line of dominoes can be lined up before
 * committing. The box is oriented with the same yaw the renderer uses, so the thin side shows the
 * fall axis.
 */
public final class DominoPlacementPreview {

    private DominoPlacementPreview() {
    }

    public static void render(PoseStack pose, Vec3 cameraPos) {
        Minecraft mc = Minecraft.getInstance();
        if (pose == null || cameraPos == null || mc.player == null || mc.level == null) {
            return;
        }
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        InteractionHand hand = null;
        DominoBlock block = null;
        for (InteractionHand candidate : InteractionHand.values()) {
            ItemStack stack = mc.player.getItemInHand(candidate);
            if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof DominoBlock domino) {
                hand = candidate;
                block = domino;
                break;
            }
        }
        if (hand == null) {
            return;
        }

        BlockPlaceContext context = new BlockPlaceContext(new UseOnContext(mc.player, hand, hit));
        if (!context.canPlace()) {
            return;
        }
        BlockState state = block.getStateForPlacement(context);
        if (state == null) {
            return;
        }
        BlockPos pos = context.getClickedPos();
        float yaw = 180.0F - state.getValue(DominoBlock.ROTATION) * 22.5F;

        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderTypes.lines());
        float lineWidth = mc.getWindow().getAppropriateLineWidth();

        pose.pushPose();
        pose.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.translate(-0.5, 0.0, -0.5);
        // The standing domino silhouette (same box the model uses).
        ShapeRenderer.renderShape(pose, lines,
                Shapes.box(2.0 / 16.0, 0.0, 6.0 / 16.0, 14.0 / 16.0, 24.0 / 16.0, 10.0 / 16.0),
                0.0, 0.0, 0.0, ARGB.colorFromFloat(0.9F, 0.25F, 1.0F, 0.55F), lineWidth);
        pose.popPose();

        buffers.endBatch(RenderTypes.lines());
    }
}
