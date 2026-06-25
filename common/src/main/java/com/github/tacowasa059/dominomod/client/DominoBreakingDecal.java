package com.github.tacowasa059.dominomod.client;

import com.github.tacowasa059.dominomod.block.DominoBlock;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders the block-breaking crack overlay for dominoes.
 *
 * <p>The domino is {@link net.minecraft.world.level.block.RenderShape#INVISIBLE} - it has no chunk
 * geometry, so vanilla's {@code BlockRenderDispatcher.renderBreakingTexture} draws nothing for it, and
 * since 1.21.5 the deferred submit pipeline only routes the crumbling buffer to {@code submitModel}
 * (entity {@code Model}s), never to {@code submitBlockModel} - which is how {@link DominoRenderer} draws.
 * So the crack overlay vanished on 1.21.11.
 *
 * <p>This re-creates it by mirroring vanilla's normal-block destroy path: a loader mixin redirects
 * {@code renderBreakingTexture} for dominoes here, where we apply the exact same yaw/lean transform
 * {@link DominoRenderer} uses and tesselate the block model into the destroy-stage decal consumer. The
 * decal therefore lands on the leaning body instead of the (invisible) upright base cell.
 */
public final class DominoBreakingDecal {

    private DominoBreakingDecal() {
    }

    /**
     * Draws the crack decal for a domino with the rendered body's orientation.
     *
     * @param consumer the destroy-stage {@code SheetedDecalTextureGenerator} vanilla already set up
     * @return {@code true} if the block was a domino and was handled (the caller should cancel the
     *         vanilla render); {@code false} to let vanilla proceed untouched.
     */
    public static boolean render(BlockRenderDispatcher dispatcher, BlockState state, BlockPos pos,
            BlockAndTintGetter level, PoseStack pose, VertexConsumer consumer) {
        if (!(state.getBlock() instanceof DominoBlock)) {
            return false;
        }

        float yaw = 180.0F - state.getValue(DominoBlock.ROTATION) * 22.5F;
        float lean = 0.0F;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            BlockEntity be = mc.level.getBlockEntity(pos);
            if (be instanceof DominoBlockEntity domino) {
                float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
                lean = DominoGeometry.leanDegrees(state, domino, partialTick);
            }
        }

        pose.pushPose();
        // Same transform as DominoRenderer#submit so the decal aligns with the visible body.
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        float hinge = DominoGeometry.HINGE_Z - 0.5F;
        pose.translate(0.0, 0.0, hinge);
        pose.mulPose(Axis.XN.rotationDegrees(lean));
        pose.translate(0.0, 0.0, -hinge);
        pose.translate(-0.5, 0.0, -0.5);

        BlockStateModel model = dispatcher.getBlockModel(state);
        RandomSource random = RandomSource.create();
        random.setSeed(state.getSeed(pos));
        List<BlockModelPart> parts = new ArrayList<>();
        model.collectParts(random, parts);
        dispatcher.getModelRenderer().tesselateBlock(level, parts, state, pos, pose, consumer, true,
                OverlayTexture.NO_OVERLAY);

        pose.popPose();
        return true;
    }
}
