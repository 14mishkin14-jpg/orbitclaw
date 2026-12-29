package me.aristhena.client.module.modules.movement;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.MoveEvent;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.BlockPos;

public class Phase extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public final ModeSetting mode = new ModeSetting("Mode",
            "Vanilla", "Vanilla", "Skip", "Clip");
    private int clipState = 0;
    private int tickTimer = 0;

    public Phase() {
        super("Phase", Category.MOVEMENT, 0);
        addSetting(mode);
    }

    @Override
    public void onEnable() { super.onEnable(); clipState = 0; tickTimer = 0; }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        tickTimer++;
        double x = mc.thePlayer.posX, y = mc.thePlayer.posY, z = mc.thePlayer.posZ;
        double yawRad = Math.toRadians(mc.thePlayer.rotationYaw);

        if (mode.is("Vanilla") && mc.thePlayer.onGround && tickTimer >= 2) {
            send(x, y, z, true);
            send(0.5, 0, 0.5, true);
            send(x, y, z, true);
            send(x, y + 0.2, z, true);
            send(0.5, 0, 0.5, true);
            send(x + 0.5, y, z + 0.5, true);
            double ox = -Math.sin(yawRad) * 0.04, oz = Math.cos(yawRad) * 0.04;
            mc.thePlayer.setPositionAndUpdate(x + ox, y, z + oz);
            tickTimer = 0;
        }

        if (mode.is("Skip") && mc.thePlayer.onGround && tickTimer >= 2) {
            double dir = getDirection();
            double ox = -Math.sin(dir) * 0.3, oz = Math.cos(dir) * 0.3;
            for (int i = 0; i < 3; i++) {
                send(x, y + 0.06, z, true);
                send(x + ox * i, y, z + oz * i, true);
            }
            mc.thePlayer.setPositionAndUpdate(x + ox, y, z + oz);
            tickTimer = 0;
        }

        if (mode.is("Clip") && tickTimer >= 2) {
            for (int i = 1; i < 11; i++) {
                double nx = x - Math.sin(yawRad) * i;
                double nz = z + Math.cos(yawRad) * i;
                if (mc.theWorld.getBlockState(new BlockPos(nx, y, nz)).getBlock() == Blocks.air
                        && mc.theWorld.getBlockState(new BlockPos(nx, y + 1, nz)).getBlock() == Blocks.air) {
                    mc.thePlayer.setPositionAndUpdate(nx, y, nz);
                    break;
                }
            }
            tickTimer = 0;
        }
    }

    private void send(double x, double y, double z, boolean g) {
        mc.thePlayer.sendQueue.addToSendQueue(
                new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, g));
    }

    private double getDirection() {
        return Math.toRadians(mc.thePlayer.rotationYaw);
    }
}