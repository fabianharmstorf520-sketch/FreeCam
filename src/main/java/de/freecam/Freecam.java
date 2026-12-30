package de.freecam;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;

public class Freecam implements ClientModInitializer {
    public static ArmorStand camera;
    private static LocalPlayer owner;
    private static double speed = 0.5; // Bloecke pro Tick
    private static KeyMapping toggle, faster, slower;

    public static boolean active() {
        return camera != null;
    }

    @Override
    public void onInitializeClient() {
        toggle = Keys.register("key.freecam.toggle", InputConstants.KEY_F6);
        faster = Keys.register("key.freecam.faster", InputConstants.KEY_UP);
        slower = Keys.register("key.freecam.slower", InputConstants.KEY_DOWN);
        ClientTickEvents.END_CLIENT_TICK.register(Freecam::tick);
    }

    private static void tick(Minecraft mc) {
        // Tod, Dimensionswechsel oder Verlassen der Welt beendet die Freecam
        if (active() && (mc.player != owner || mc.level != camera.level() || !owner.isAlive())) stop(mc);

        while (toggle.consumeClick()) {
            if (active()) stop(mc);
            else if (mc.player != null) start(mc);
        }
        while (faster.consumeClick()) speed = Math.min(speed * 1.5, 5.0);
        while (slower.consumeClick()) speed = Math.max(speed / 1.5, 0.05);
        if (active()) move(mc);
    }

    private static void start(Minecraft mc) {
        owner = mc.player;
        camera = new ArmorStand(mc.level, owner.getX(), owner.getEyeY(), owner.getZ());
        camera.setPos(owner.getX(), owner.getEyeY() - camera.getEyeHeight(), owner.getZ());
        camera.setYRot(owner.getYRot());
        camera.setXRot(owner.getXRot());
        camera.setYHeadRot(owner.getYRot());
        camera.yHeadRotO = owner.getYRot();
        camera.setOldPosAndRot();
        mc.setCameraEntity(camera);
    }

    private static void stop(Minecraft mc) {
        camera = null;
        owner = null;
        if (mc.player != null) mc.setCameraEntity(mc.player);
    }

    private static void move(Minecraft mc) {
        camera.setOldPosAndRot();
        camera.yHeadRotO = camera.getYHeadRot();

        double forward = axis(mc.options.keyUp, mc.options.keyDown);
        double left = axis(mc.options.keyLeft, mc.options.keyRight);
        double up = axis(mc.options.keyJump, mc.options.keyShift);
        double yaw = Math.toRadians(camera.getYRot());
        double s = mc.options.keySprint.isDown() ? speed * 2 : speed;

        camera.setPos(
                camera.getX() + (-Math.sin(yaw) * forward + Math.cos(yaw) * left) * s,
                camera.getY() + up * s,
                camera.getZ() + (Math.cos(yaw) * forward + Math.sin(yaw) * left) * s);
    }

    private static double axis(KeyMapping positive, KeyMapping negative) {
        return (positive.isDown() ? 1 : 0) - (negative.isDown() ? 1 : 0);
    }
}
