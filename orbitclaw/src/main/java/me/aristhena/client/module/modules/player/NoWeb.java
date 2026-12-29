package me.aristhena.client.module.modules.player;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.client.Minecraft;

public class NoWeb extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public NoWeb() { super("NoWeb", Category.PLAYER, 0); }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (mc.thePlayer.isInWeb) {
            mc.thePlayer.isInWeb = false;
            mc.thePlayer.motionX *= 1.0;
            mc.thePlayer.motionZ *= 1.0;
        }
    }
}