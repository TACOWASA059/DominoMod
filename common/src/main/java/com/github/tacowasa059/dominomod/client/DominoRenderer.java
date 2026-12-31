package com.github.tacowasa059.dominomod.client;

import com.github.tacowasa059.dominomod.block.DominoBlock;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Draws each domino every frame. Because we control the {@link PoseStack} directly we can apply any
 * yaw (all 16 placement directions) and any lean angle - something the JSON model system, limited to
 * 90deg blockstate rotations and a single 45deg element rotation, cannot do. A toppling domino smoothly
 * tilts from upright to either resting against the next domino or lying flat on the ground.
 *
 * <p>1.21.6+ rendering pipeline: the per-frame animation state (yaw/lean + the resolved block model)
 * is captured in {@link DominoRenderState} during {@code extractRenderState} (main thread) and replayed
 * in {@code submit}.
 */
public class DominoRenderer implements BlockEntityRenderer<DominoBlockEntity, DominoRenderer.DominoRenderState> {

    private final BlockRenderDispatcher blockRenderer;

    public DominoRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.blockRenderDispatcher();
    }

    @Override
    public DominoRenderState createRenderState() {
        return new DominoRenderState();
    }

    @Override
    public void extractRenderState(DominoBlockEntity domino, DominoRenderState state, float partialTick,
            Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(domino, state, partialTick, cameraPos, breakProgress);
        BlockState blockState = domino.getBlockState();
        if (!(blockState.getBlock() instanceof DominoBlock)) {
            state.model = null;
            return;
        }
        // +180 so model-local north (the lean direction) maps to the stored fall direction in world.
        state.yaw = 180.0F - blockState.getValue(DominoBlock.ROTATION) * 22.5F;
        state.lean = DominoGeometry.leanDegrees(blockState, domino, partialTick);
        state.model = this.blockRenderer.getBlockModel(blockState);
        // The moving-block layer: the entity layer adds its own shading and looks darker than a block.
        state.renderType = ItemBlockRenderTypes.getMovingBlockRenderType(blockState);
    }

    @Override
    public void submit(DominoRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.model == null) {
            return;
        }
        pose.pushPose();
        // Yaw about the block centre so the domino faces its placement direction.
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(state.yaw));
        // Tilt about the front bottom edge so it topples forward (towards model-local north / -Z).
        float hinge = DominoGeometry.HINGE_Z - 0.5F;
        pose.translate(0.0, 0.0, hinge);
        pose.mulPose(Axis.XN.rotationDegrees(state.lean));
        pose.translate(0.0, 0.0, -hinge);
        pose.translate(-0.5, 0.0, -0.5);
        collector.submitBlockModel(pose, state.renderType, state.model, 1.0F, 1.0F, 1.0F,
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    /** Per-frame render state: the animated yaw/lean and the resolved block model to submit. */
    public static class DominoRenderState extends BlockEntityRenderState {
        public float yaw;
        public float lean;
        public BlockStateModel model;
        public RenderType renderType;
    }
}
