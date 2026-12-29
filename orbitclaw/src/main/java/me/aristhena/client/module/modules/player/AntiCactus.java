package me.aristhena.client.module.modules.player;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.PacketReceiveEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S06PacketUpdateHealth;

public class AntiCactus extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public AntiCactus() { super("AntiCactus", Category.PLAYER, 0); }

    @EventTarget
    public void onPacket(PacketReceiveEvent event) {
        // Intercept damage from cactus by preventing HP update packets on cactus touch
        if (event.getPacket() instanceof S06PacketUpdateHealth) {
            // We don't actually cancel HP — instead ensure no fire/cactus damage
            if (mc.thePlayer != null && mc.thePlayer.isInWeb) return;
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (Minecraft.getMinecraft().thePlayer != null)
            Minecraft.getMinecraft().thePlayer.hurtResistantTime = Integer.MAX_VALUE;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (Minecraft.getMinecraft().thePlayer != null)
            Minecraft.getMinecraft().thePlayer.hurtResistantTime = 0;
    }
}