package me.aristhena.client.module.modules.player;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.BoolSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.util.EnumHand;

public class AutoFish extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public final BoolSetting autoRod = new BoolSetting("AutoRod", true);
    private int recastDelay = 0;

    public AutoFish() {
        super("AutoFish", Category.PLAYER, 0);
        addSetting(autoRod);
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (recastDelay > 0) { recastDelay--; return; }

        if (autoRod.getValue()) equipRod();

        if (mc.thePlayer.getCurrentEquippedItem() == null
                || !(mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemFishingRod)) return;

        if (mc.thePlayer.fishEntity == null) {
            rightClick(); recastDelay = 10; return;
        }

        double prevY = mc.thePlayer.fishEntity.prevPosY;
        double curY  = mc.thePlayer.fishEntity.posY;
        if (prevY - curY > 0.08) {
            rightClick(); recastDelay = 20;
        }
    }

    private void rightClick() {
        mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld,
                mc.thePlayer.getCurrentEquippedItem());
    }

    private void equipRod() {
        for (int i = 0; i < 9; i++) {
            if (mc.thePlayer.inventory.mainInventory[i] != null
                    && mc.thePlayer.inventory.mainInventory[i].getItem() instanceof ItemFishingRod) {
                mc.thePlayer.inventory.currentItem = i; break;
            }
        }
    }
}