package me.aristhena.client;

import me.aristhena.client.command.CommandManager;
import me.aristhena.client.config.ConfigManager;
import me.aristhena.client.event.EventBus;
import me.aristhena.client.friend.FriendManager;
import me.aristhena.client.module.ModuleManager;

public class OrbitClaw {

    public static final String NAME    = "OrbitClaw";
    public static final String VERSION = "1.0";

    private static OrbitClaw instance;

    private EventBus       eventBus;
    private ModuleManager  moduleManager;
    private CommandManager commandManager;
    private FriendManager  friendManager;
    private ConfigManager  configManager;

    public static void init() {
        if (instance != null) return;
        instance = new OrbitClaw();
        instance.start();
    }

    private void start() {
        System.out.println("[OrbitClaw] Starting...");
        eventBus       = new EventBus();
        friendManager  = new FriendManager();
        moduleManager  = new ModuleManager();
        commandManager = new CommandManager();
        configManager  = new ConfigManager();
        configManager.loadDefault();

        startKeyThread();
        System.out.println("[OrbitClaw] Loaded "
                + moduleManager.getModules().size() + " modules.");
    }

    private void startKeyThread() {
        Thread t = new Thread(() -> {
            while (true) {
                try {
                    net.minecraft.client.Minecraft mc =
                            net.minecraft.client.Minecraft.getMinecraft();
                    if (mc != null && mc.thePlayer != null
                            && mc.currentScreen == null) {
                        // RShift = открыть GUI
                        if (org.lwjgl.input.Keyboard.isKeyDown(
                                org.lwjgl.input.Keyboard.KEY_RSHIFT)) {
                            mc.addScheduledTask(() ->
                                    mc.displayGuiScreen(
                                            new me.aristhena.client.gui.OrbitGui()));
                            Thread.sleep(300);
                        }
                        // Проверка биндов
                        moduleManager.checkKeys();
                    }
                    Thread.sleep(10);
                } catch (Exception ignored) {}
            }
        }, "OrbitClaw-Keys");
        t.setDaemon(true);
        t.start();
    }

    public static OrbitClaw getInstance()    { return instance; }
    public EventBus       getEventBus()      { return eventBus; }
    public ModuleManager  getModuleManager() { return moduleManager; }
    public CommandManager getCommandManager(){ return commandManager; }
    public FriendManager  getFriendManager() { return friendManager; }
    public ConfigManager  getConfigManager() { return configManager; }
}