package com.github.tacowasa059.dominomod.forge.mixin;

import com.github.tacowasa059.dominomod.client.DominoTargeting;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Forge counterpart of the Fabric mixin. {@code Minecraft.tick()} calls {@code GameRenderer.pick(1.0F)}
 * every tick and {@code continueAttack} reads {@code hitResult} before the input event fires, so the
 * event-based override ran too late for continuous breaking - mining a leaning fallen domino hit its
 * axis-aligned base cell. Re-pointing the pick at the TAIL of {@code pick} fixes the break target.
 * (Forge runs on SRG-mapped Minecraft, so a named->SRG refmap is generated via the mixin AP.)
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "pick(F)V", at = @At("TAIL"))
    private void dominomod$afterPick(float partialTick, CallbackInfo ci) {
        DominoTargeting.overridePick(partialTick);
    }
}
