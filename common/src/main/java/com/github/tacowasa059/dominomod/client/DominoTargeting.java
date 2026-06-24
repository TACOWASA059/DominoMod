package com.github.tacowasa059.dominomod.client;

import com.github.tacowasa059.dominomod.block.DominoBlock;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * Makes clicks land on the domino the crosshair is visually over, not the block cell its base sits
 * in. A fallen domino pivots forward about its front edge, so its body lies up to a cell ahead of
 * its {@link BlockPos} - vanilla's per-cell pick therefore selects the wrong domino in a chain.
 *
 * <p>Each frame we raycast the player's look against the oriented bounding boxes of nearby fallen
 * dominoes (see {@link DominoGeometry#body}) and, when one is hit closer than vanilla's result,
 * rewrite {@link Minecraft#hitResult}. The existing right-click / left-click / break flow then
 * targets the correct block with no extra networking. The matching outline is drawn by
 * {@link #renderOutline} and the (mismatched) vanilla box is suppressed via {@link #active}.
 */
public final class DominoTargeting {

    /** Body of the domino currently grabbed by our pick, or null when vanilla's result stands. */
    private static BlockPos active;

    private DominoTargeting() {
    }

    /** Recomputes the pick for this frame and overrides {@link Minecraft#hitResult} if a body wins. */
    public static void overridePick(float partialTick) {
        active = null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gameMode == null) {
            return;
        }
        Vec3 eye = mc.player.getEyePosition(partialTick);
        Vec3 look = mc.player.getViewVector(partialTick).normalize();
        double maxReach = mc.player.blockInteractionRange();
        Vec3 end = eye.add(look.scale(maxReach));

        // Disregard vanilla's own result when it already points at a domino - our oriented box is
        // the accurate shape and fully replaces it. A non-domino hit, though, is a real competitor
        // we must not steal focus from unless our domino is genuinely in front of it.
        boolean vanillaIsDomino = mc.hitResult instanceof BlockHitResult vanillaHit
                && mc.level.getBlockState(vanillaHit.getBlockPos()).getBlock() instanceof DominoBlock;
        double competing = vanillaIsDomino || mc.hitResult == null || mc.hitResult.getType() == HitResult.Type.MISS
                ? maxReach : mc.hitResult.getLocation().distanceTo(eye);

        // A flat body reaches up to 1.5 cells beyond its base, so widen the ray's box accordingly.
        AABB region = new AABB(eye, end).inflate(2.0);
        BlockPos min = BlockPos.containing(region.minX, region.minY, region.minZ);
        BlockPos max = BlockPos.containing(region.maxX, region.maxY, region.maxZ);

        double bestT = Double.MAX_VALUE;
        BlockPos best = null;
        DominoGeometry.Obb bestObb = null;
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = mc.level.getBlockState(pos);
            if (!(state.getBlock() instanceof DominoBlock)) {
                continue;
            }
            DominoBlockEntity domino = mc.level.getBlockEntity(pos) instanceof DominoBlockEntity d ? d : null;
            DominoGeometry.Obb obb = DominoGeometry.body(pos, state, domino, partialTick);
            double t = obb.clip(eye, look);
            if (!Double.isNaN(t) && t <= maxReach && t < bestT) {
                bestT = t;
                best = pos.immutable();
                bestObb = obb;
            }
        }

        if (best != null && bestT <= competing + 1.0e-3) {
            // The body can lie a cell or more from its base; the server rejects a hit location more
            // than ~1 block from the block centre, so anchor the location at the block itself.
            Vec3 hitLoc = Vec3.atCenterOf(best);
            Direction face = bestObb.faceFor(eye.add(look.scale(bestT)));
            mc.hitResult = new BlockHitResult(hitLoc, face, best, false);
            active = best;
        }
    }

    /** True while our pick has replaced vanilla's, so loaders can cancel the vanilla block outline. */
    public static boolean active() {
        return active != null;
    }

    /** Draws a wireframe matching the rendered body of the currently picked domino. */
    public static void renderOutline(PoseStack pose, Vec3 cameraPos, float partialTick) {
        if (active == null || pose == null || cameraPos == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        BlockState state = mc.level.getBlockState(active);
        if (!(state.getBlock() instanceof DominoBlock)) {
            active = null;
            return;
        }
        DominoBlockEntity domino = mc.level.getBlockEntity(active) instanceof DominoBlockEntity d ? d : null;
        float yaw = 180.0F - state.getValue(DominoBlock.ROTATION) * 22.5F;
        float lean = DominoGeometry.leanDegrees(state, domino, partialTick);

        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderTypes.lines());
        float lineWidth = mc.getWindow().getAppropriateLineWidth();

        pose.pushPose();
        pose.translate(active.getX() - cameraPos.x, active.getY() - cameraPos.y, active.getZ() - cameraPos.z);
        // Same transform the renderer uses, so the box hugs the model.
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        float hinge = DominoGeometry.HINGE_Z - 0.5F;
        pose.translate(0.0, 0.0, hinge);
        pose.mulPose(Axis.XN.rotationDegrees(lean));
        pose.translate(0.0, 0.0, -hinge);
        pose.translate(-0.5, 0.0, -0.5);
        // Bright, slightly inflated box so the highlight reads clearly against any domino colour
        // and sits just outside the model instead of z-fighting its edges.
        double e = 0.02;
        ShapeRenderer.renderShape(pose, lines,
                Shapes.box(2.0 / 16.0 - e, 0.0 - e, 6.0 / 16.0 - e,
                        14.0 / 16.0 + e, 24.0 / 16.0 + e, 10.0 / 16.0 + e),
                0.0, 0.0, 0.0, ARGB.colorFromFloat(0.95F, 1.0F, 0.85F, 0.05F), lineWidth);
        pose.popPose();

        buffers.endBatch(RenderTypes.lines());
    }
}
