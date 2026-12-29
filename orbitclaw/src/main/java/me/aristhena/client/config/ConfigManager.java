package me.aristhena.client.config;

import com.google.gson.*;
import me.aristhena.client.OrbitClaw;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ConfigManager {
    private final File configDir;
    private String currentConfig = "default";

    public ConfigManager() {
        configDir = new File(
                net.minecraft.client.Minecraft.getMinecraft().mcDataDir,
                "orbitclaw/configs");
        configDir.mkdirs();
    }

    public void save(String name) {
        JsonObject root = new JsonObject();
        for (Module m : OrbitClaw.getInstance().getModuleManager().getModules()) {
            JsonObject mObj = new JsonObject();
            mObj.addProperty("enabled", m.isEnabled());
            mObj.addProperty("key", m.getKey());
            mObj.addProperty("hold", m.isHold());
            JsonArray settings = new JsonArray();
            for (Setting s : m.getSettings()) {
                JsonObject sObj = new JsonObject();
                sObj.addProperty("name", s.getName());
                if (s instanceof BoolSetting)
                    sObj.addProperty("value", ((BoolSetting) s).getValue());
                else if (s instanceof SliderSetting)
                    sObj.addProperty("value", ((SliderSetting) s).getValue());
                else if (s instanceof ModeSetting)
                    sObj.addProperty("value", ((ModeSetting) s).getValue());
                settings.add(sObj);
            }
            mObj.add("settings", settings);
            root.add(m.getName(), mObj);
        }
        try (Writer w = new FileWriter(new File(configDir, name + ".json"))) {
            new GsonBuilder().setPrettyPrinting().create().toJson(root, w);
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void load(String name) {
        File f = new File(configDir, name + ".json");
        if (!f.exists()) return;
        try (Reader r = new FileReader(f)) {
            JsonObject root = new JsonParser().parse(r).getAsJsonObject();
            for (Module m : OrbitClaw.getInstance().getModuleManager().getModules()) {
                if (!root.has(m.getName())) continue;
                JsonObject mObj = root.getAsJsonObject(m.getName());
                if (mObj.get("enabled").getAsBoolean() != m.isEnabled()) m.toggle();
                m.setKey(mObj.get("key").getAsInt());
                m.setHold(mObj.get("hold").getAsBoolean());
                JsonArray settings = mObj.getAsJsonArray("settings");
                for (JsonElement el : settings) {
                    JsonObject sObj = el.getAsJsonObject();
                    String sName = sObj.get("name").getAsString();
                    for (Setting s : m.getSettings()) {
                        if (!s.getName().equals(sName)) continue;
                        if (s instanceof BoolSetting)
                            ((BoolSetting) s).setValue(sObj.get("value").getAsBoolean());
                        else if (s instanceof SliderSetting)
                            ((SliderSetting) s).setValue(sObj.get("value").getAsDouble());
                        else if (s instanceof ModeSetting)
                            ((ModeSetting) s).setValue(sObj.get("value").getAsString());
                    }
                }
            }
            currentConfig = name;
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void loadDefault()           { load("default"); }
    public void saveDefault()           { save("default"); }
    public String getCurrentConfig()    { return currentConfig; }

    public List<String> getConfigs() {
        List<String> list = new ArrayList<>();
        File[] files = configDir.listFiles((d, n) -> n.endsWith(".json"));
        if (files != null) for (File f : files)
            list.add(f.getName().replace(".json", ""));
        return list;
    }

    public void delete(String name) {
        new File(configDir, name + ".json").delete();
    }
}