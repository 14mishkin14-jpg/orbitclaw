package me.aristhena.client.module.modules.misc;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.PacketReceiveEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S02PacketChat;

public class AutoGG extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    // Текст можно настроить через GUI
    private String message = "{killed} был выебан {player} с читом orbitclaw";

    public AutoGG() { super("AutoGG", Category.MISC, 0); }

    public void setMessage(String msg) { this.message = msg; }
    public String getMessage()         { return message; }

    @EventTarget
    public void onPacket(PacketReceiveEvent event) {
        if (!(event.getPacket() instanceof S02PacketChat)) return;
        S02PacketChat chat = (S02PacketChat) event.getPacket();
        String msg = chat.getChatComponent().getUnformattedText();

        // Detect kill — check for player name + " died" / " was slain by " etc.
        if (mc.thePlayer == null) return;
        String myName = mc.thePlayer.getName();
        if (msg.contains(myName) && (msg.contains("slain") || msg.contains("killed")
                || msg.contains("was shot") || msg.contains("fell"))) {
            // Extract killed player name (first word before "was/fell/etc")
            String killed = msg.split(" ")[0];
            String formatted = message
                    .replace("{killed}", killed)
                    .replace("{player}", myName);
            mc.thePlayer.sendChatMessage(formatted);
        }
    }
}