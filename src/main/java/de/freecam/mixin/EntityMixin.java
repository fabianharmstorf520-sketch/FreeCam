package de.freecam.mixin;

import de.freecam.Freecam;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Mausbewegung dreht die Kamera statt der Spielfigur
@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void freecam$turn(double yaw, double pitch, CallbackInfo ci) {
        if (Freecam.active() && (Object) this == Minecraft.getInstance().player) {
            Freecam.camera.turn(yaw, pitch);
            Freecam.camera.setYHeadRot(Freecam.camera.getYRot());
            ci.cancel();
        }
    }
}
