package me.aristhena.client.module.modules.combat;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.client.Minecraft;

public class TickBase extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    private int buffer = 0;

    public TickBase() { super("TickBase", Category.COMBAT, 0); }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        // Buffer ticks to get hit advantage
        if (buffer < 3) {
            mc.timer.timerSpeed = 1.5f;
            buffer++;
        } else {
            mc.timer.timerSpeed = 1.0f;
            buffer = 0;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        mc.timer.timerSpeed = 1.0f;
        buffer = 0;
    }
}