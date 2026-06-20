package com.github.tacowasa059.dominomod.client;

import com.github.tacowasa059.dominomod.block.DominoBlock;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws each domino every frame. Because we control the {@link PoseStack} directly we can apply any
 * yaw (all 16 placement directions) and any lean angle - something the JSON model system, limited to
 * 90deg blockstate rotations and a single 45deg element rotation, cannot do. A toppling domino smoothly
 * tilts from upright to either resting against the next domino or lying flat on the ground.
 */
public class DominoRenderer implements BlockEntityRenderer<DominoBlockEntity> {

    /** How long (ticks) the topple animation takes. */
    private static final float FALL_DURATION_TICKS = 4.0F;
    /** Lean from vertical when the domino comes to rest against the next domino. */
    private static final float REST_ANGLE = 74.0F;
    /** Lean from vertical when nothing is ahead and the domino falls flat. */
    private static final float FLAT_ANGLE = 90.0F;
    /** Model-local Z of the front (north) bottom edge the domino pivots on. */
    private static final float HINGE_Z = 6.0F / 16.0F;

    private final BlockRenderDispatcher blockRenderer;

    public DominoRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(DominoBlockEntity domino, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = domino.getBlockState();
        if (!(state.getBlock() instanceof DominoBlock)) {
            return;
        }

        // +180 so model-local north (the lean direction) maps to the stored fall direction in world.
        float yaw = 180.0F - state.getValue(DominoBlock.ROTATION) * 22.5F;
        float lean = leanAngle(domino, state, partialTick);

        BakedModel model = blockRenderer.getBlockModel(state);
        VertexConsumer buffer = buffers.getBuffer(RenderType.solid());

        pose.pushPose();
        // Yaw about the block centre so the domino faces its placement direction.
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        // Tilt about the front bottom edge so it topples forward (towards model-local north / -Z).
        float hinge = HINGE_Z - 0.5F;
        pose.translate(0.0, 0.0, hinge);
        pose.mulPose(Axis.XN.rotationDegrees(lean));
        pose.translate(0.0, 0.0, -hinge);
        pose.translate(-0.5, 0.0, -0.5);

        blockRenderer.getModelRenderer().renderModel(pose.last(), buffer, state, model, 1.0F, 1.0F, 1.0F, light, overlay);
        pose.popPose();
    }

    private static float leanAngle(DominoBlockEntity domino, BlockState state, float partialTick) {
        if (!state.getValue(DominoBlock.FALLEN)) {
            return 0.0F;
        }
        float target = domino.restsOnNeighbor() ? REST_ANGLE : FLAT_ANGLE;
        float progress = 1.0F;
        if (domino.isFalling() && domino.getLevel() != null) {
            long now = domino.getLevel().getGameTime();
            float t = (now - domino.getFallStartTime() + partialTick) / FALL_DURATION_TICKS;
            progress = easeOut(Mth.clamp(t, 0.0F, 1.0F));
        }
        return progress * target;
    }

    /** Decelerating ease so the domino settles instead of snapping. */
    private static float easeOut(float t) {
        float inv = 1.0F - t;
        return 1.0F - inv * inv;
    }
}
