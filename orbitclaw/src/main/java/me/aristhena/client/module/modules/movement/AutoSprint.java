package me.aristhena.client.module.modules.movement;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.client.Minecraft;

public class AutoSprint extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public AutoSprint() { super("AutoSprint", Category.MOVEMENT, 0); }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (mc.thePlayer.moveForward > 0 && !mc.thePlayer.isSprinting()
                && !mc.thePlayer.isUsingItem() && !mc.thePlayer.isSneaking()
                && mc.thePlayer.getFoodStats().getFoodLevel() > 6) {
            mc.thePlayer.setSprinting(true);
        }
    }
}