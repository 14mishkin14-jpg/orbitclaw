package me.aristhena.client.module.modules.movement;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;

public class AntiVoid extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public final SliderSetting canfall = new SliderSetting("CanFall", 5, 0, 20, 1);
    private double[] savedPos = null;

    public AntiVoid() {
        super("AntiVoid", Category.MOVEMENT, 0);
        addSetting(canfall);
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (mc.thePlayer.onGround) {
            savedPos = new double[]{mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ};
            return;
        }
        if (savedPos == null) return;

        double fallDist = mc.thePlayer.fallDistance;
        if (fallDist > canfall.getValue()) {
            // Check if void below
            boolean voidBelow = true;
            for (int dy = 1; dy <= 10; dy++) {
                BlockPos check = new BlockPos(mc.thePlayer.posX,
                        mc.thePlayer.posY - dy, mc.thePlayer.posZ);
                if (!mc.theWorld.getBlockState(check).getBlock().isAir(mc.theWorld, check)) {
                    voidBelow = false; break;
                }
            }
            if (voidBelow) {
                mc.thePlayer.setPositionAndUpdate(savedPos[0], savedPos[1], savedPos[2]);
                mc.thePlayer.motionY = 0;
            }
        }
    }

    @Override
    public void onDisable() { super.onDisable(); savedPos = null; }
}