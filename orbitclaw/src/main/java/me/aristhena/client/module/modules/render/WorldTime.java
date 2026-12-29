package me.aristhena.client.module.modules.render;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.SliderSetting;
import net.minecraft.client.Minecraft;

public class WorldTime extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public final SliderSetting time = new SliderSetting("Time", 6000, 0, 24000, 100);

    public WorldTime() {
        super("WorldTime", Category.RENDER, 0);
        addSetting(time);
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (mc.theWorld != null) mc.theWorld.setWorldTime((long) time.getValue());
    }
}