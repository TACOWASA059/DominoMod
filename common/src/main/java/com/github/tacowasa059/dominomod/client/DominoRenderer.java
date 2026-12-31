package com.github.tacowasa059.dominomod.client;

import com.github.tacowasa059.dominomod.block.DominoBlock;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws each domino every frame with a custom yaw/lean pose the JSON model system can't express
 * (all 16 placement directions plus a smooth topple from upright to resting/flat).
 *
 * <p>26.1.2 pipeline: animation state (yaw/lean + the resolved block model + breaking seed) is
 * captured in {@link DominoRenderState} during {@code extractRenderState} and replayed in
 * {@code submit}. The block-breaking crack overlay is emitted here too via
 * {@link SubmitNodeCollector#submitBreakingBlockModel}, which (unlike the vanilla destroy path)
 * draws for INVISIBLE blocks and honours our pose - so the old mixin/decal helper is gone.
 */
public class DominoRenderer implements BlockEntityRenderer<DominoBlockEntity, DominoRenderer.DominoRenderState> {

    // Material-flag bit 1 == "has translucency" (see BlockFeatureRenderer / LevelRenderer in 26.1.2).
    private static final int FLAG_TRANSLUCENT = 1;
    private static final int[] NO_TINTS = new int[0];

    private final RandomSource random = RandomSource.create();

    public DominoRenderer(BlockEntityRendererProvider.Context context) {
        // Context no longer exposes a BlockRenderDispatcher; models are resolved via the ModelManager.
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

        BlockPos pos = domino.getBlockPos();
        state.model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(blockState);
        state.renderType = state.model.hasMaterialFlag(FLAG_TRANSLUCENT)
                ? RenderTypes.translucentMovingBlock()
                : RenderTypes.cutoutMovingBlock(); // the block sheets add entity shading and look darker
        state.modelSeed = blockState.getSeed(pos);
        // state.breakProgress (the CrumblingOverlay) was set by the super call above.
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

        // Resolve the model into parts for the body submit (submitBlockModel no longer takes a model).
        this.random.setSeed(state.modelSeed);
        List<BlockStateModelPart> parts = new ArrayList<>();
        state.model.collectParts(this.random, parts);
        if (!parts.isEmpty()) {
            collector.submitBlockModel(pose, state.renderType, parts, NO_TINTS,
                    state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }

        // Block-breaking crack overlay, aligned to the leaning body. Vanilla skips INVISIBLE blocks,
        // so we emit it ourselves; submitBreakingBlockModel re-collects parts from the seed internally.
        if (state.breakProgress != null) {
            collector.submitBreakingBlockModel(pose, state.model, state.modelSeed, state.breakProgress.progress());
        }
        pose.popPose();
    }

    /** Per-frame render state: the animated yaw/lean, the resolved model, its render type, and seed. */
    public static class DominoRenderState extends BlockEntityRenderState {
        public float yaw;
        public float lean;
        public BlockStateModel model;
        public RenderType renderType;
        public long modelSeed;
    }
}
