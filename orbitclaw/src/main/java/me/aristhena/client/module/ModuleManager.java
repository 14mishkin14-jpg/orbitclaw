package me.aristhena.client.module;

import me.aristhena.client.module.modules.combat.AKB;
import me.aristhena.client.module.modules.combat.AutoArmor;
import me.aristhena.client.module.modules.combat.AutoSword;
import me.aristhena.client.module.modules.combat.Criticals;
import me.aristhena.client.module.modules.combat.FastBow;
import me.aristhena.client.module.modules.combat.KillAura;
import me.aristhena.client.module.modules.combat.TickBase;
import me.aristhena.client.module.modules.misc.AutoGG;
import me.aristhena.client.module.modules.misc.AutoLeave;
import me.aristhena.client.module.modules.misc.NoPitchLimit;
import me.aristhena.client.module.modules.movement.AntiVoid;
import me.aristhena.client.module.modules.movement.AutoSprint;
import me.aristhena.client.module.modules.movement.Blink;
import me.aristhena.client.module.modules.movement.LongJump;
import me.aristhena.client.module.modules.movement.NoSlow;
import me.aristhena.client.module.modules.movement.Phase;
import me.aristhena.client.module.modules.movement.WaterFly;
import me.aristhena.client.module.modules.movement.WaterWalk;
import me.aristhena.client.module.modules.player.AntiCactus;
import me.aristhena.client.module.modules.player.AutoFish;
import me.aristhena.client.module.modules.player.FastUse;
import me.aristhena.client.module.modules.player.NoWeb;
import me.aristhena.client.module.modules.player.Zoot;
import me.aristhena.client.module.modules.render.BlockESP;
import me.aristhena.client.module.modules.render.FullBright;
import me.aristhena.client.module.modules.render.PlayerESP;
import me.aristhena.client.module.modules.render.WorldTime;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // COMBAT
        modules.add(new KillAura());
        modules.add(new AutoArmor());
        modules.add(new AutoSword());
        modules.add(new FastBow());
        modules.add(new AKB());
        modules.add(new Criticals());
        modules.add(new TickBase());
        // MOVEMENT
        modules.add(new AntiVoid());
        modules.add(new LongJump());
        modules.add(new Blink());
        modules.add(new WaterWalk());
        modules.add(new NoSlow());
        modules.add(new Phase());
        modules.add(new AutoSprint());
        modules.add(new WaterFly());
        // PLAYER
        modules.add(new NoWeb());
        modules.add(new AntiCactus());
        modules.add(new AutoFish());
        modules.add(new FastUse());
        modules.add(new Zoot());
        // RENDER
        modules.add(new BlockESP());
        modules.add(new PlayerESP());
        modules.add(new WorldTime());
        modules.add(new FullBright());
        // MISC
        modules.add(new NoPitchLimit());
        modules.add(new AutoLeave());
        modules.add(new AutoGG());
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getByCategory(Category c) {
        return modules.stream()
                .filter(m -> m.getCategory() == c)
                .collect(Collectors.toList());
    }

    public Module getByName(String name) {
        return modules.stream()
                .filter(m -> m.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> cls) {
        return modules.stream()
                .filter(m -> m.getClass() == cls)
                .map(m -> (T) m)
                .findFirst().orElse(null);
    }

    public void checkKeys() {
        for (Module m : modules) {
            if (m.getKey() == 0) continue;
            if (m.isHold()) {
                if (org.lwjgl.input.Keyboard.isKeyDown(m.getKey()) && !m.isEnabled())
                    m.enable();
                else if (!org.lwjgl.input.Keyboard.isKeyDown(m.getKey()) && m.isEnabled())
                    m.disable();
            }
        }
    }
}