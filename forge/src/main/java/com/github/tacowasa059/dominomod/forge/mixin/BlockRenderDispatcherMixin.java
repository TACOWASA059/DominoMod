package com.github.tacowasa059.dominomod.forge.mixin;

import com.github.tacowasa059.dominomod.client.DominoBreakingDecal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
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
 * <p>Forge's {@code renderBlockDestroyAnimation} calls the 6-arg overload (with {@code ModelData}).
 */
@Mixin(BlockRenderDispatcher.class)
public class BlockRenderDispatcherMixin {

    @Inject(
            method = "renderBreakingTexture(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraftforge/client/model/data/ModelData;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void dominomod$breakingDecal(BlockState state, BlockPos pos, BlockAndTintGetter level,
            PoseStack pose, VertexConsumer consumer, ModelData modelData, CallbackInfo ci) {
        if (DominoBreakingDecal.render((BlockRenderDispatcher) (Object) this, state, pos, level, pose, consumer)) {
            ci.cancel();
        }
    }
}
