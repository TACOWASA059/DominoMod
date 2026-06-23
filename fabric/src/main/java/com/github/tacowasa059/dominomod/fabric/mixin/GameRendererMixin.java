package com.github.tacowasa059.dominomod.fabric.mixin;

import com.github.tacowasa059.dominomod.client.DominoTargeting;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla recomputes {@code Minecraft.hitResult} via {@code GameRenderer.pick} both every frame
 * (for the block outline) and every tick right before input is handled. Re-pointing our domino
 * pick at the tail of {@code pick} therefore corrects the highlight and the click target in one
 * place. (Forge has no pick event, so it overrides on the input event instead - see
 * {@code ForgeClientEvents}.)
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "pick(F)V", at = @At("TAIL"))
    private void dominomod$afterPick(float partialTick, CallbackInfo ci) {
        DominoTargeting.overridePick(partialTick);
    }
}
