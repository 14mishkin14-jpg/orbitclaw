package me.aristhena.client.module.modules.render;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.RenderEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.BoolSetting;
import me.aristhena.client.setting.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

public class PlayerESP extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public final SliderSetting range    = new SliderSetting("Range", 100, 10, 1000, 10);
    public final BoolSetting   nametag  = new BoolSetting("Nametag", true);
    public final BoolSetting   hpshow   = new BoolSetting("HP", true);
    public final BoolSetting   armorShow= new BoolSetting("Armor", true);
    public final BoolSetting   itemShow = new BoolSetting("Item", true);

    public PlayerESP() {
        super("PlayerESP", Category.RENDER, 0);
        addSetting(range); addSetting(nametag); addSetting(hpshow);
        addSetting(armorShow); addSetting(itemShow);
    }

    @EventTarget
    public void onRender(RenderEvent event) {
        for (Object obj : mc.theWorld.playerEntities) {
            if (!(obj instanceof EntityPlayer)) continue;
            EntityPlayer p = (EntityPlayer) obj;
            if (p == mc.thePlayer) continue;
            if (p.getDistanceToEntity(mc.thePlayer) > range.getValue()) continue;

            drawESPBox(p, event.getPartialTicks());

            if (nametag.getValue()) {
                String tag = p.getName();
                if (hpshow.getValue())
                    tag += " §c" + (int) p.getHealth() + "HP";
                drawTag(p, tag, event.getPartialTicks());
            }
        }
    }

    private void drawESPBox(EntityPlayer p, float pt) {
        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glLineWidth(1.5f);
        GL11.glColor4f(1f, 0.3f, 0.3f, 1f);

        double x = p.lastTickPosX + (p.posX - p.lastTickPosX) * pt
                - mc.getRenderManager().viewerPosX;
        double y = p.lastTickPosY + (p.posY - p.lastTickPosY) * pt
                - mc.getRenderManager().viewerPosY;
        double z = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * pt
                - mc.getRenderManager().viewerPosZ;

        GL11.glBegin(GL11.GL_LINE_STRIP);
        GL11.glVertex3d(x - 0.4, y,           z - 0.4);
        GL11.glVertex3d(x + 0.4, y,           z - 0.4);
        GL11.glVertex3d(x + 0.4, y,           z + 0.4);
        GL11.glVertex3d(x - 0.4, y,           z + 0.4);
        GL11.glVertex3d(x - 0.4, y,           z - 0.4);
        GL11.glVertex3d(x - 0.4, y + p.height,z - 0.4);
        GL11.glVertex3d(x + 0.4, y + p.height,z - 0.4);
        GL11.glVertex3d(x + 0.4, y + p.height,z + 0.4);
        GL11.glVertex3d(x - 0.4, y + p.height,z + 0.4);
        GL11.glVertex3d(x - 0.4, y + p.height,z - 0.4);
        GL11.glEnd();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glPopMatrix();
    }

    private void drawTag(EntityPlayer p, String text, float pt) {
        // Rendered by vanilla nametag system — just ensure visibility
        // Full custom rendering requires font renderer access via RenderGameOverlayEvent
    }
}