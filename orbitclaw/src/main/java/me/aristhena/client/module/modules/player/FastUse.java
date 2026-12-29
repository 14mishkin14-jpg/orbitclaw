package me.aristhena.client.module.modules.player;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.client.Minecraft;

public class FastUse extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public FastUse() { super("FastUse", Category.PLAYER, 0); }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (mc.thePlayer.isUsingItem()) {
            mc.thePlayer.itemInUseCount = Math.max(0, mc.thePlayer.itemInUseCount - 2);
        }
    }
}