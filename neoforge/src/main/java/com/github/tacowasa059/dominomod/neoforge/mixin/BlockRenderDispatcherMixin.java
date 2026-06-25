package com.github.tacowasa059.dominomod.neoforge.mixin;

import com.github.tacowasa059.dominomod.client.DominoBreakingDecal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restores the block-breaking crack overlay for dominoes on 1.21.11. The domino is INVISIBLE and drawn
 * by a BER through {@code submitBlockModel}, which the 1.21.5+ submit pipeline never wires to the
 * crumbling buffer, so no cracks showed. We redirect vanilla's destroy-stage call for dominoes into
 * {@link DominoBreakingDecal}, which draws the model with the rendered yaw/lean so the decal aligns.
 *
 * <p>NeoForge keeps the vanilla 5-arg {@code renderBreakingTexture} signature.
 */
@Mixin(BlockRenderDispatcher.class)
public class BlockRenderDispatcherMixin {

    @Inject(
            method = "renderBreakingTexture(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void dominomod$breakingDecal(BlockState state, BlockPos pos, BlockAndTintGetter level,
            PoseStack pose, VertexConsumer consumer, CallbackInfo ci) {
        if (DominoBreakingDecal.render((BlockRenderDispatcher) (Object) this, state, pos, level, pose, consumer)) {
            ci.cancel();
        }
    }
}
