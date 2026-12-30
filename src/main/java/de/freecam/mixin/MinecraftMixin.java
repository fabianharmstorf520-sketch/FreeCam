package de.freecam.mixin;

import de.freecam.Freecam;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Kein Abbauen, Schlagen oder Benutzen aus der Kamera heraus
@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void freecam$attack(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.active()) cir.setReturnValue(false);
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void freecam$mine(boolean down, CallbackInfo ci) {
        if (Freecam.active()) ci.cancel();
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void freecam$use(CallbackInfo ci) {
        if (Freecam.active()) ci.cancel();
    }
}
