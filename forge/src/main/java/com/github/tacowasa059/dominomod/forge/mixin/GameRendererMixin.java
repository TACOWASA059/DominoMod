package com.github.tacowasa059.dominomod.forge.mixin;

import com.github.tacowasa059.dominomod.client.DominoTargeting;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Forge counterpart of the Fabric mixin. Vanilla calls {@code GameRenderer.pick} both every frame
 * (block outline) AND every game tick from {@code Minecraft.tick()} right before {@code continueAttack}
 * reads {@link net.minecraft.client.Minecraft#hitResult}. The Forge {@code RenderLevelStageEvent}
 * override only runs during rendering, so the per-tick pick clobbers it before a break is handled -
 * continuous breaking then targets the axis-aligned base cell instead of the oriented domino body.
 * Re-pointing our pick at the TAIL of {@code pick} (after both pick calls) fixes the break target,
 * exactly like the Fabric module.
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "pick(F)V", at = @At("TAIL"))
    private void dominomod$afterPick(float partialTick, CallbackInfo ci) {
        DominoTargeting.overridePick(partialTick);
    }
}
