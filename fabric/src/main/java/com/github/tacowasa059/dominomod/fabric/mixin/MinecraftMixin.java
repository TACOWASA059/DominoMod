package com.github.tacowasa059.dominomod.fabric.mixin;

import com.github.tacowasa059.dominomod.client.DominoTargeting;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Re-points {@code Minecraft.hitResult} at the leaning domino body so breaking/clicking targets the
 * rendered body, not its axis-aligned base cell.
 *
 * <p>26.x moved the pick from {@code GameRenderer.pick} to {@code Minecraft.pick(float)}, which runs
 * both every frame (outline) and every tick right before input is handled. Injecting at its TAIL
 * corrects the highlight and the click target in one place.
 */
@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "pick(F)V", at = @At("TAIL"))
    private void dominomod$afterPick(float partialTick, CallbackInfo ci) {
        DominoTargeting.overridePick(partialTick);
    }
}
