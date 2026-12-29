package me.aristhena.tweaker;

import me.aristhena.client.OrbitClaw;
import me.aristhena.client.event.events.PacketSendEvent;
import me.aristhena.client.event.events.UpdateEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;

public class OrbitHook {

    private static boolean initialized = false;

    public static void onGameLoop() {
        if (!initialized) {
            try {
                OrbitClaw.init();
                initialized = true;
                System.out.println("[OrbitClaw] Initialized!");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void onPlayerUpdate() {
        if (!initialized) return;
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.thePlayer == null || mc.theWorld == null) return;

            UpdateEvent pre = new UpdateEvent(
                    UpdateEvent.State.PRE,
                    mc.thePlayer.posX,
                    mc.thePlayer.posY,
                    mc.thePlayer.posZ,
                    mc.thePlayer.rotationYaw,
                    mc.thePlayer.rotationPitch,
                    mc.thePlayer.onGround);

            OrbitClaw.getInstance().getEventBus().post(pre);

            if (!pre.isCancelled()) {
                mc.thePlayer.rotationYaw   = pre.getYaw();
                mc.thePlayer.rotationPitch = pre.getPitch();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean onSendPacket(Packet<?> packet) {
        if (!initialized) return false;
        try {
            PacketSendEvent event = new PacketSendEvent(packet);
            OrbitClaw.getInstance().getEventBus().post(event);
            return event.isCancelled();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}