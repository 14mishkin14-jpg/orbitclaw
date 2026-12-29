package me.aristhena.client.module.modules.movement;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.PacketSendEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.network.play.client.C03PacketPlayer;
import java.util.ArrayList;
import java.util.List;

public class Blink extends Module {
    private final List<C03PacketPlayer> packets = new ArrayList<>();

    public Blink() { super("Blink", Category.MOVEMENT, 0); }

    @EventTarget
    public void onPacket(PacketSendEvent event) {
        if (event.getPacket() instanceof C03PacketPlayer) {
            packets.add((C03PacketPlayer) event.getPacket());
            event.setCancelled(true);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        // Flush all buffered packets on disable = teleport
        for (C03PacketPlayer p : packets)
            net.minecraft.client.Minecraft.getMinecraft().thePlayer.sendQueue.addToSendQueue(p);
        packets.clear();
    }
}