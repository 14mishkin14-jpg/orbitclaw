package me.aristhena.client.module.modules.movement;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

public class WaterFly extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    private int stage = 0;

    public WaterFly() { super("WaterFly", Category.MOVEMENT, 0); }

    @Override
    public void onEnable()  { super.onEnable(); stage = 0; }
    @Override
    public void onDisable() { super.onDisable(); mc.timer.timerSpeed = 1f; stage = 0; }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (mc.thePlayer.isInWater() && !mc.thePlayer.isSneaking() && isOnLiquid(0.001)) {
            mc.thePlayer.motionY = 0.09;
        }
        if (mc.thePlayer.onGround && isOnLiquid(0.001) && !mc.thePlayer.isInWater()) {
            stage = 1;
        }
        if (stage > 0) {
            if (mc.thePlayer.onGround && stage != 1) stage = -1;
            mc.thePlayer.motionX = 0;
            mc.thePlayer.motionZ = 0;
            double my = getMotionY(stage);
            if (my != -999) mc.thePlayer.motionY = my;
            stage++;
            if (stage > 34) stage = 0;
        }
    }

    private double getMotionY(int s) {
        double[] m = {0.5,0.484,0.468,0.436,0.404,0.372,0.34,0.308,0.276,0.244,
                0.212,0.18,0.166,0.166,0.156,0.123,0.135,0.111,0.086,0.098,
                0.073,0.048,0.06,0.036,0.0106,0.015,0.004,0.004,0.004,0.004,
                -0.013,-0.045,-0.077,-0.109};
        return (s-1 >= 0 && s-1 < m.length) ? m[s-1] : -999;
    }

    private boolean isOnLiquid(double d) {
        return mc.theWorld.getBlockState(new BlockPos(
                mc.thePlayer.posX, mc.thePlayer.posY - d, mc.thePlayer.posZ))
                .getBlock().getMaterial().isLiquid();
    }
}