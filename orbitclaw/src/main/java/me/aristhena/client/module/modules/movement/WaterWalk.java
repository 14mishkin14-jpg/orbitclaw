package me.aristhena.client.module.modules.movement;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;

public class WaterWalk extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public WaterWalk() { super("WaterWalk", Category.MOVEMENT, 0); }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (mc.thePlayer.isInWater() && !mc.thePlayer.isSneaking()) {
            BlockPos below = new BlockPos(mc.thePlayer.posX,
                    mc.thePlayer.posY - 0.05, mc.thePlayer.posZ);
            if (mc.theWorld.getBlockState(below).getBlock() instanceof BlockLiquid) {
                mc.thePlayer.motionY = 0.04;
                mc.thePlayer.onGround = true;
            }
        }
    }
}