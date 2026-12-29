package me.aristhena.client.module.modules.combat;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.*;

public class AutoArmor extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public final SliderSetting speed = new SliderSetting("Speed", 200, 0, 1000, 10);
    private long lastEquip = 0;

    public AutoArmor() {
        super("AutoArmor", Category.COMBAT, 0);
        addSetting(speed);
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (System.currentTimeMillis() - lastEquip < speed.getValue()) return;

        for (int slot = 0; slot < 4; slot++) { // 0=boots,1=legs,2=chest,3=helm
            ItemStack current = mc.thePlayer.inventory.armorInventory[slot];
            ItemStack best = getBestArmor(slot);
            if (best == null) continue;
            if (current == null || getArmorValue(best) > getArmorValue(current)) {
                int invSlot = findInInventory(best);
                if (invSlot == -1) continue;
                mc.playerController.windowClick(
                        mc.thePlayer.inventoryContainer.windowId,
                        invSlot + 36, 0, 0, mc.thePlayer);
                mc.playerController.windowClick(
                        mc.thePlayer.inventoryContainer.windowId,
                        8 - slot, 0, 0, mc.thePlayer);
                mc.playerController.windowClick(
                        mc.thePlayer.inventoryContainer.windowId,
                        invSlot + 36, 0, 0, mc.thePlayer);
                lastEquip = System.currentTimeMillis();
                return;
            }
        }
    }

    private ItemStack getBestArmor(int slot) {
        ItemStack best = null;
        for (int i = 0; i < 36; i++) {
            ItemStack s = mc.thePlayer.inventory.mainInventory[i];
            if (s == null) continue;
            if (!isArmorForSlot(s.getItem(), slot)) continue;
            if (best == null || getArmorValue(s) > getArmorValue(best)) best = s;
        }
        return best;
    }

    private int findInInventory(ItemStack target) {
        for (int i = 0; i < 36; i++) {
            ItemStack s = mc.thePlayer.inventory.mainInventory[i];
            if (s != null && s == target) return i;
        }
        return -1;
    }

    private int getArmorValue(ItemStack s) {
        int prot = EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, s);
        if (s.getItem() instanceof ItemArmor)
            return ((ItemArmor) s.getItem()).damageReduceAmount + prot * 2;
        return 0;
    }

    private boolean isArmorForSlot(Item item, int slot) {
        if (!(item instanceof ItemArmor)) return false;
        int type = ((ItemArmor) item).armorType;
        return type == (3 - slot);
    }
}