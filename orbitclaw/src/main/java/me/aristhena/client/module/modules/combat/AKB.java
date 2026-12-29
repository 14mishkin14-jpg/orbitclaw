package me.aristhena.client.module.modules.combat;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.PacketReceiveEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;

public class AKB extends Module {
    public AKB() { super("AKB", Category.COMBAT, 0); }

    @EventTarget
    public void onPacket(PacketReceiveEvent event) {
        if (event.getPacket() instanceof S12PacketEntityVelocity) {
            S12PacketEntityVelocity p = (S12PacketEntityVelocity) event.getPacket();
            if (p.func_149412_c() == net.minecraft.client.Minecraft.getMinecraft().thePlayer.getEntityId())
                event.setCancelled(true);
        }
        if (event.getPacket() instanceof S27PacketExplosion) {
            event.setCancelled(true);
        }
    }
}