package com.kasper.mounthud.neoforge.mixin;

import com.kasper.mounthud.client.RidingHud;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * AppleSkin 3.0.9+ hides its hunger, saturation, exhaustion and health overlays whenever
 * {@code HUDOverlayHandler.isMountHealthShown} reports a mount with health. When Mount HUD keeps the hunger bar on
 * screen and moves the mount's hearts out of hunger's place, let AppleSkin draw its overlays as on foot.
 */
@Pseudo
@Mixin(targets = "squeek.appleskin.client.HUDOverlayHandler", remap = false)
abstract class AppleSkinMixin {
    @Dynamic
    @ModifyReturnValue(method = "isMountHealthShown(Lnet/minecraft/world/entity/player/Player;)Z",
            at = @At("RETURN"), remap = false, require = 0)
    private static boolean mounthud$mountHealthShown(boolean shown) {
        return shown && !RidingHud.drawsMountHearts(RidingHud.plan());
    }
}
