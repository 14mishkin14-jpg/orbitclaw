package me.aristhena.client.module.modules.movement;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.PacketSendEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C03PacketPlayer;

public class NoSlow extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public NoSlow() { super("NoSlow", Category.MOVEMENT, 0); }

    @EventTarget
    public void onPacket(PacketSendEvent event) {
        if (!(event.getPacket() instanceof C03PacketPlayer)) return;
        if (mc.thePlayer.isUsingItem()) {
            mc.thePlayer.movementInput.moveForward =
                    mc.gameSettings.keyBindForward.isKeyDown() ? 1f : 0f;
        }
    }
}