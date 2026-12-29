package me.aristhena.client.module.modules.combat;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.PacketSendEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.item.ItemBow;
import net.minecraft.network.play.client.C03PacketPlayer;

public class FastBow extends Module {
    public FastBow() { super("FastBow", Category.COMBAT, 0); }

    @EventTarget
    public void onPacket(PacketSendEvent event) {
        if (!(Minecraft.getMinecraft().thePlayer.getCurrentEquippedItem() != null
                && Minecraft.getMinecraft().thePlayer.getCurrentEquippedItem().getItem() instanceof ItemBow)) return;
        if (event.getPacket() instanceof C03PacketPlayer) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.thePlayer.isUsingItem()) {
                int useTime = mc.thePlayer.getItemInUseDuration();
                // Force full power draw
                if (useTime < 20) {
                    // reflect or patch use ticks — force immediate release
                    mc.thePlayer.itemInUseCount = 0;
                }
            }
        }
    }
}