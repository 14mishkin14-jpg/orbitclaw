package me.aristhena.client.module.modules.movement;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.MoveEvent;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.BoolSetting;
import net.minecraft.client.Minecraft;

public class LongJump extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public final BoolSetting autoDisable = new BoolSetting("AutoDisable", true);
    private static final double SPEED_BASE = 0.2873;
    private double moveSpeed, lastDist;
    private int stage;
    private static int setupTicks;

    public LongJump() {
        super("LongJump", Category.MOVEMENT, 0);
        addSetting(autoDisable);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        stage = 0; setupTicks = 2;
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        double xd = mc.thePlayer.posX - mc.thePlayer.prevPosX;
        double zd = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
        lastDist = Math.sqrt(xd * xd + zd * zd);

        if (autoDisable.getValue() && mc.thePlayer.onGround && stage > 5) {
            disable();
        }
    }

    @EventTarget
    public void onMove(MoveEvent event) {
        if (mc.thePlayer.isCollidedHorizontally) { stage = 0; setupTicks = 5; return; }

        boolean moving = mc.thePlayer.moveForward != 0 || mc.thePlayer.moveStrafing != 0;
        if (!moving) return;

        if (setupTicks > 0 && moving) {
            moveSpeed = 0.09; setupTicks--;
        } else if (stage == 1 && mc.thePlayer.onGround && moving) {
            moveSpeed = 1.0 + SPEED_BASE - 0.05;
        } else if (stage == 2 && mc.thePlayer.onGround && moving) {
            mc.thePlayer.motionY = 0.415;
            event.setY(0.415);
            moveSpeed *= 2.13;
        } else if (stage == 3) {
            moveSpeed = lastDist - 0.66 * (lastDist - SPEED_BASE);
        } else {
            moveSpeed = lastDist - lastDist / 159.0;
        }

        setMoveSpeed(event, moveSpeed);
        if (setupTicks <= 0 && moving) stage++;
    }

    private void setMoveSpeed(MoveEvent event, double speed) {
        double f = mc.thePlayer.moveForward, s = mc.thePlayer.moveStrafing;
        float yaw = mc.thePlayer.rotationYaw;
        if (f == 0 && s == 0) { event.setX(0); event.setZ(0); return; }
        if (f != 0 && s > 0)  yaw += (f > 0 ? -45 : 45);
        if (f != 0 && s < 0)  yaw += (f > 0 ? 45 : -45);
        if (f != 0) s = 0;
        if (f > 0) f = 1; else if (f < 0) f = -1;
        event.setX(f * speed * Math.cos(Math.toRadians(yaw + 90)) + s * speed * Math.sin(Math.toRadians(yaw + 90)));
        event.setZ(f * speed * Math.sin(Math.toRadians(yaw + 90)) - s * speed * Math.cos(Math.toRadians(yaw + 90)));
    }
}