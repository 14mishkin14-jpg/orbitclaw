package me.aristhena.client.module.modules.combat;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

public class AutoSword extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public final ModeSetting slot = new ModeSetting("Slot", "1",
            "1","2","3","4","5","6","7","8","9");

    public AutoSword() {
        super("AutoSword", Category.COMBAT, 0);
        addSetting(slot);
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        int targetSlot = Integer.parseInt(slot.getValue()) - 1;
        ItemStack best = null;
        int bestSlot = -1;

        for (int i = 0; i < 36; i++) {
            ItemStack s = mc.thePlayer.inventory.mainInventory[i];
            if (s == null || !(s.getItem() instanceof ItemSword)) continue;
            if (best == null || getSwordValue(s) > getSwordValue(best)) {
                best = s; bestSlot = i;
            }
        }

        if (bestSlot == -1) return;
        // Move best sword to target slot via inventory click
        if (bestSlot != targetSlot) {
            mc.playerController.windowClick(
                    mc.thePlayer.inventoryContainer.windowId,
                    bestSlot + 36, 0, 0, mc.thePlayer);
            mc.playerController.windowClick(
                    mc.thePlayer.inventoryContainer.windowId,
                    targetSlot + 36, 0, 0, mc.thePlayer);
            mc.playerController.windowClick(
                    mc.thePlayer.inventoryContainer.windowId,
                    bestSlot + 36, 0, 0, mc.thePlayer);
        }
        mc.thePlayer.inventory.currentItem = targetSlot;
    }

    private int getSwordValue(ItemStack s) {
        int sharp = EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, s);
        int fire  = EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, s);
        return sharp * 3 + fire;
    }
}