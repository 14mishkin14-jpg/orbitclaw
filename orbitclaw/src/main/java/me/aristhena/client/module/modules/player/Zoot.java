package me.aristhena.client.module.modules.player;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.potion.Potion;

public class Zoot extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public Zoot() { super("Zoot", Category.PLAYER, 0); }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        // Remove visual effects: blindness, nausea
        mc.thePlayer.removePotionEffect(Potion.blindness.id);
        mc.thePlayer.removePotionEffect(Potion.confusion.id);
        mc.thePlayer.fire = 0;
    }
}