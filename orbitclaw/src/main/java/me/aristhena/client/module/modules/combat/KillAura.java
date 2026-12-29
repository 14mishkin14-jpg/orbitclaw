package me.aristhena.client.module.modules.combat;

import me.aristhena.client.OrbitClaw;
import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.UpdateEvent;
import me.aristhena.client.friend.FriendManager;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.*;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import java.util.*;

public class KillAura extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    // Settings
    public final ModeSetting  modeSet     = new ModeSetting("Mode", "Switch", "Switch", "Single");
    public final SliderSetting range      = new SliderSetting("Range", 4.2, 1.0, 8.0, 0.1);
    public final SliderSetting cps        = new SliderSetting("CPS", 12.0, 1.0, 25.0, 1.0);
    public final SliderSetting degrees    = new SliderSetting("Degrees", 180.0, 60.0, 360.0, 5.0);
    public final BoolSetting   blockAura  = new BoolSetting("BlockAura", false);
    public final BoolSetting   players    = new BoolSetting("Players", true);
    public final BoolSetting   animals    = new BoolSetting("Animals", false);
    public final BoolSetting   smartBlock = new BoolSetting("SmartBlock", true);
    public final BoolSetting   criticals  = new BoolSetting("Criticals", true);

    private long lastAttack = 0;
    private EntityLivingBase singleTarget = null;
    private final Random random = new Random();

    public KillAura() {
        super("KillAura", Category.COMBAT, 0);
        addSetting(modeSet); addSetting(range);   addSetting(cps);
        addSetting(degrees); addSetting(blockAura); addSetting(players);
        addSetting(animals); addSetting(smartBlock); addSetting(criticals);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        singleTarget = null;
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (event.getState() != UpdateEvent.State.PRE) return;
        if (mc.theWorld == null || mc.thePlayer == null) return;

        List<EntityLivingBase> targets = getTargets();
        if (targets.isEmpty()) { setSuffix("no target"); return; }

        long attackDelay = (long)(1000.0 / cps.getValue());
        if (System.currentTimeMillis() - lastAttack < attackDelay) return;

        if (modeSet.is("Switch")) {
            setSuffix("Switch [" + targets.size() + "]");
            for (EntityLivingBase t : targets) {
                rotateToTarget(event, t);
                doAttack(t);
            }
        } else {
            // Single mode
            if (singleTarget == null || singleTarget.isDead || singleTarget.getHealth() <= 0
                    || !targets.contains(singleTarget)) {
                if (singleTarget != null && singleTarget.isDead && targets.size() > 0) {
                    singleTarget = targets.get(random.nextInt(targets.size()));
                } else if (targets.size() > 0) {
                    singleTarget = targets.get(0);
                }
            }
            if (singleTarget != null) {
                setSuffix("Single");
                rotateToTarget(event, singleTarget);
                doAttack(singleTarget);
            }
        }
    }

    private void rotateToTarget(UpdateEvent event, EntityLivingBase target) {
        double dx = target.posX - mc.thePlayer.posX;
        double dy = (target.posY + target.height * 0.5) - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double dz = target.posZ - mc.thePlayer.posZ;
        double dist = MathHelper.sqrt_double(dx * dx + dz * dz);

        float yaw   = (float)(Math.toDegrees(Math.atan2(dz, dx))) - 90f;
        float pitch = (float)(-Math.toDegrees(Math.atan2(dy, dist)));

        event.setYaw(yaw);
        event.setPitch(pitch);
    }

    private void doAttack(EntityLivingBase target) {
        // SmartBlock: unblock before hit
        if (smartBlock.getValue() && mc.thePlayer.isBlocking()) {
            mc.thePlayer.sendQueue.addToSendQueue(
                    new C07PacketPlayerDigging(
                            C07PacketPlayerDigging.Action.RELEASE_USE_ITEM,
                            BlockPos.ORIGIN, EnumFacing.DOWN));
        }

        // Criticals (packet based)
        if (criticals.getValue() && mc.thePlayer.onGround &&
                !mc.thePlayer.isInWater() && !mc.thePlayer.isOnLadder()) {
            double x = mc.thePlayer.posX;
            double y = mc.thePlayer.posY;
            double z = mc.thePlayer.posZ;
            mc.thePlayer.sendQueue.addToSendQueue(
                    new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.0625, z, false));
            mc.thePlayer.sendQueue.addToSendQueue(
                    new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.015, z, false));
            mc.thePlayer.sendQueue.addToSendQueue(
                    new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, false));
            mc.thePlayer.onCriticalHit(target);
        }

        mc.thePlayer.sendQueue.addToSendQueue(
                new C02PacketUseEntity(target, C02PacketUseEntity.Action.ATTACK));
        mc.thePlayer.swingItem();

        // SmartBlock: reblock after hit
        if (smartBlock.getValue() && mc.thePlayer.getCurrentEquippedItem() != null) {
            mc.thePlayer.sendQueue.addToSendQueue(
                    new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getCurrentItem()));
        }

        lastAttack = System.currentTimeMillis();
    }

    private List<EntityLivingBase> getTargets() {
        List<EntityLivingBase> list = new ArrayList<>();
        double deg = degrees.getValue();

        for (Object obj : mc.theWorld.loadedEntityList) {
            if (!(obj instanceof EntityLivingBase)) continue;
            EntityLivingBase e = (EntityLivingBase) obj;
            if (e == mc.thePlayer) continue;
            if (e instanceof EntityArmorStand) continue;
            if (!e.isEntityAlive() || e.isDead || e.getHealth() <= 0) continue;

            // Friends check
            if (e instanceof EntityPlayer) {
                String name = ((EntityPlayer) e).getName();
                if (FriendManager.isFriend(name)) continue;
                if (!players.getValue()) continue;
            } else if (e instanceof EntityAnimal) {
                if (!animals.getValue()) continue;
            } else if (e instanceof EntityGolem) {
                continue;
            }

            // Range check
            double maxRange = range.getValue();
            if (!blockAura.getValue()) {
                // Normal range — line of sight check
                if (!mc.thePlayer.canEntityBeSeen(e)) maxRange = 3.0;
            }
            if (e.getDistanceToEntity(mc.thePlayer) > maxRange) continue;

            // Degrees/angle check
            if (deg < 360.0) {
                float yaw = mc.thePlayer.rotationYaw;
                double dx = e.posX - mc.thePlayer.posX;
                double dz = e.posZ - mc.thePlayer.posZ;
                float targetYaw = (float)(Math.toDegrees(Math.atan2(dz, dx))) - 90f;
                float diff = Math.abs(MathHelper.wrapAngleTo180_float(targetYaw - yaw));
                if (diff > deg / 2.0) continue;
            }

            // Enemy priority — enemies go first
            if (FriendManager.isEnemy(e.getName())) {
                list.add(0, e);
            } else {
                list.add(e);
            }
        }

        // Sort by distance (closest first) but keep enemies at top
        list.sort((a, b) -> {
            boolean aE = FriendManager.isEnemy(a.getName());
            boolean bE = FriendManager.isEnemy(b.getName());
            if (aE && !bE) return -1;
            if (!aE && bE) return 1;
            return Double.compare(
                    a.getDistanceToEntity(mc.thePlayer),
                    b.getDistanceToEntity(mc.thePlayer));
        });
        return list;
    }
}