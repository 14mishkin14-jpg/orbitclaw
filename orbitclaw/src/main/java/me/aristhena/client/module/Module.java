package me.aristhena.client.module;

import me.aristhena.client.OrbitClaw;
import me.aristhena.client.setting.Setting;
import org.lwjgl.input.Keyboard;
import java.util.ArrayList;
import java.util.List;

public abstract class Module {

    private final String   name;
    private final Category category;
    private       String   suffix = "";
    private       boolean  enabled;
    private       int      key;
    private       boolean  hold; // hold vs toggle

    protected final List<Setting> settings = new ArrayList<>();

    public Module(String name, Category category, int key) {
        this.name     = name;
        this.category = category;
        this.key      = key;
    }

    public void onEnable()  { OrbitClaw.getInstance().getEventBus().register(this); }
    public void onDisable() { OrbitClaw.getInstance().getEventBus().unregister(this); }
    public void onUpdate()  {}

    public void toggle() {
        enabled = !enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public void enable()  { if (!enabled) toggle(); }
    public void disable() { if (enabled)  toggle(); }

    public boolean isEnabled()            { return enabled; }
    public String  getName()              { return name; }
    public Category getCategory()         { return category; }
    public String  getSuffix()            { return suffix; }
    public int     getKey()               { return key; }
    public boolean isHold()               { return hold; }
    public List<Setting> getSettings()    { return settings; }
    public void setSuffix(String s)       { this.suffix = s; }
    public void setKey(int k)             { this.key = k; }
    public void setHold(boolean h)        { this.hold = h; }

    protected void addSetting(Setting s)  { settings.add(s); }
}