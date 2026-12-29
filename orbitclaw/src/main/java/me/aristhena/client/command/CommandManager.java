package me.aristhena.client.command;

import me.aristhena.client.OrbitClaw;
import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.ChatEvent;
import me.aristhena.client.friend.FriendManager;
import me.aristhena.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;

public class CommandManager {
    private final Minecraft mc = Minecraft.getMinecraft();

    public CommandManager() {
        OrbitClaw.getInstance().getEventBus().register(this);
    }

    @EventTarget
    public void onChat(ChatEvent event) {
        String msg = event.getMessage();
        if (!msg.startsWith(".")) return;
        event.setCancelled(true);
        String[] args = msg.substring(1).split(" ");
        String cmd = args[0].toLowerCase();

        switch (cmd) {
            case "friend":
                if (args.length < 3) { send("§cUsage: .friend add|del <name>"); return; }
                if (args[1].equalsIgnoreCase("add"))    { FriendManager.addFriend(args[2]); send("§aAdded friend: " + args[2]); }
                else if (args[1].equalsIgnoreCase("del")){ FriendManager.removeFriend(args[2]); send("§cRemoved friend: " + args[2]); }
                break;

            case "enemy":
                if (args.length < 3) { send("§cUsage: .enemy add|del <name>"); return; }
                if (args[1].equalsIgnoreCase("add"))    { FriendManager.addEnemy(args[2]); send("§aAdded enemy: " + args[2]); }
                else if (args[1].equalsIgnoreCase("del")){ FriendManager.removeEnemy(args[2]); send("§cRemoved enemy: " + args[2]); }
                break;

            case "bind":
                handleBind(args);
                break;

            case "help":
                send("§6Commands: .friend add|del <name>, .enemy add|del <name>, " +
                     ".bind add|del <module> toggle|hold <key>, .help");
                break;

            default:
                send("§cUnknown command. Use .help");
        }
    }

    private void handleBind(String[] args) {
        // .bind add killaura toggle r
        // .bind del killaura
        if (args.length < 3) { send("§cUsage: .bind add|del <module> [toggle|hold] [key]"); return; }
        String action = args[1].toLowerCase();
        String modName = args[2];
        Module mod = OrbitClaw.getInstance().getModuleManager().getByName(modName);
        if (mod == null) { send("§cModule not found: " + modName); return; }

        if (action.equals("del")) {
            mod.setKey(0);
            send("§aCleared bind for " + mod.getName());
            return;
        }

        if (args.length < 5) { send("§cUsage: .bind add <module> toggle|hold <key>"); return; }
        boolean hold = args[3].equalsIgnoreCase("hold");
        String keyName = args[4].toUpperCase();
        int keyCode = org.lwjgl.input.Keyboard.getKeyIndex(keyName);
        if (keyCode == org.lwjgl.input.Keyboard.KEY_NONE) {
            send("§cInvalid key: " + keyName); return;
        }
        mod.setKey(keyCode);
        mod.setHold(hold);
        send("§aBound " + mod.getName() + " to " + keyName + " (" + args[3] + ")");
    }

    private void send(String text) {
        mc.thePlayer.addChatMessage(new ChatComponentText(text));
    }
}