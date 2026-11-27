package com.kasper.mounthud.neoforge.mixin;

import com.kasper.mounthud.client.RidingHud;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * AppleSkin 3.0.5 - 3.0.8 hides its exhaustion and estimated-health overlays whenever {@code player.getVehicle()} is a
 * {@code LivingEntity}. When Mount HUD keeps the hunger bar on screen, let both overlays draw as on foot.
 */
@Pseudo
@Mixin(targets = {
        "squeek.appleskin.client.HUDOverlayHandler$HealthOverlay",
        "squeek.appleskin.client.HUDOverlayHandler$ExhaustionOverlay"
}, remap = false)
abstract class AppleSkinOverlayMixin {
    @Dynamic
    @ModifyExpressionValue(method = "shouldRenderOverlay",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;getVehicle()Lnet/minecraft/world/entity/Entity;"),
            remap = false, require = 0)
    private Entity mounthud$vehicle(Entity vehicle) {
        return vehicle != null && RidingHud.drawsMountHearts(RidingHud.plan()) ? null : vehicle;
    }
}
