package com.github.tacowasa059.dominomod.neoforge.mixin;

import com.github.tacowasa059.dominomod.client.DominoTargeting;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Re-points {@code Minecraft.hitResult} at the leaning domino body so breaking/clicking targets the
 * rendered body, not its axis-aligned base cell. NeoForge's event-based override runs too late for
 * continuous breaking (the per-tick pick resets hitResult first), so we mirror Fabric with a mixin.
 *
 * <p>26.x moved the pick from {@code GameRenderer.pick} to {@code Minecraft.pick(float)}; injecting at
 * its TAIL corrects both the per-frame outline and the per-tick interaction target.
 */
@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "pick(F)V", at = @At("TAIL"))
    private void dominomod$afterPick(float partialTick, CallbackInfo ci) {
        DominoTargeting.overridePick(partialTick);
    }
}
