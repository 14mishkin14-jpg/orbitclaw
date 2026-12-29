package me.aristhena.client.module.modules.render;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.RenderEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.BoolSetting;
import me.aristhena.client.setting.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.item.EntityItem;
import org.lwjgl.opengl.GL11;

public class BlockESP extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    public final SliderSetting range    = new SliderSetting("Range", 100, 10, 1000, 10);
    public final BoolSetting   nametag  = new BoolSetting("Nametag", true);
    public final BoolSetting   itemIcon = new BoolSetting("ItemIcon", true);

    public BlockESP() {
        super("BlockESP", Category.RENDER, 0);
        addSetting(range); addSetting(nametag); addSetting(itemIcon);
    }

    @EventTarget
    public void onRender(RenderEvent event) {
        for (Object obj : mc.theWorld.loadedEntityList) {
            if (!(obj instanceof EntityItem)) continue;
            EntityItem item = (EntityItem) obj;
            if (item.getDistanceToEntity(mc.thePlayer) > range.getValue()) continue;

            double x = item.lastTickPosX + (item.posX - item.lastTickPosX) * event.getPartialTicks()
                    - mc.getRenderManager().viewerPosX;
            double y = item.lastTickPosY + (item.posY - item.lastTickPosY) * event.getPartialTicks()
                    - mc.getRenderManager().viewerPosY;
            double z = item.lastTickPosZ + (item.posZ - item.lastTickPosZ) * event.getPartialTicks()
                    - mc.getRenderManager().viewerPosZ;

            GL11.glPushMatrix();
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glLineWidth(1f);
            GL11.glColor4f(0.3f, 1f, 0.3f, 1f);
            GL11.glBegin(GL11.GL_LINE_LOOP);
            GL11.glVertex3d(x - 0.2, y,       z - 0.2);
            GL11.glVertex3d(x + 0.2, y,       z - 0.2);
            GL11.glVertex3d(x + 0.2, y + 0.3, z + 0.2);
            GL11.glVertex3d(x - 0.2, y + 0.3, z + 0.2);
            GL11.glEnd();
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glPopMatrix();
        }
    }
}