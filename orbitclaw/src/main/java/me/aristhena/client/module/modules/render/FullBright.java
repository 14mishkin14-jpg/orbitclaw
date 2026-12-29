package me.aristhena.client.module.modules.render;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.client.Minecraft;

public class FullBright extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    private float savedGamma = 1f;

    public FullBright() { super("FullBright", Category.RENDER, 0); }

    @Override
    public void onEnable() {
        super.onEnable();
        savedGamma = mc.gameSettings.gammaSetting;
        mc.gameSettings.gammaSetting = 10f;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        mc.gameSettings.gammaSetting = savedGamma;
    }
}