package me.aristhena.client.module.modules.misc;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.SliderSetting;
import net.minecraft.client.Minecraft;

public class AutoLeave extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public final SliderSetting hp = new SliderSetting("HP", 5, 0, 10, 1);

    public AutoLeave() {
        super("AutoLeave", Category.MISC, 0);
        addSetting(hp);
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (mc.thePlayer == null) return;
        float health = mc.thePlayer.getHealth();
        if (health <= hp.getValue() && health > 0) {
            mc.thePlayer.sendQueue.getNetworkManager().closeChannel(
                    new net.minecraft.util.IChatComponent() {
                        public String getFormattedText() { return "AutoLeave"; }
                        public java.util.Iterator<net.minecraft.util.IChatComponent> iterator() {
                            return java.util.Collections.<net.minecraft.util.IChatComponent>emptyList().iterator();
                        }
                        public net.minecraft.util.IChatComponent appendText(String s) { return this; }
                        public net.minecraft.util.IChatComponent appendSibling(net.minecraft.util.IChatComponent c) { return this; }
                        public net.minecraft.util.ChatStyle getChatStyle() { return new net.minecraft.util.ChatStyle(); }
                        public net.minecraft.util.IChatComponent setChatStyle(net.minecraft.util.ChatStyle s) { return this; }
                        public java.util.List<net.minecraft.util.IChatComponent> getSiblings() { return new java.util.ArrayList<>(); }
                        public net.minecraft.util.IChatComponent createCopy() { return this; }
                        public String getUnformattedTextForChat() { return "AutoLeave"; }
                        public String getUnformattedText() { return "AutoLeave"; }
                    }
            );
        }
    }
}