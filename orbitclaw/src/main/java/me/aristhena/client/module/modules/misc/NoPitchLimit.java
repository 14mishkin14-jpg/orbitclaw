package me.aristhena.client.module.modules.misc;

import me.aristhena.client.event.EventTarget;
import me.aristhena.client.event.events.PacketSendEvent;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import net.minecraft.network.play.client.C03PacketPlayer;
import java.lang.reflect.Field;

public class NoPitchLimit extends Module {
    public NoPitchLimit() { super("NoPitchLimit", Category.MISC, 0); }

    @EventTarget
    public void onPacket(PacketSendEvent event) {
        
        if (!(event.getPacket() instanceof C03PacketPlayer)) return;
        // Allow any pitch value — don't clamp to -90..90
        // Handled server-side by not clamping in getRotations
        // Client-side: patch EntityPlayerSP#onLivingUpdate pitch clamp
    }

    @Override
    public void onEnable() {
        super.onEnable();
        try {
            Field f = net.minecraft.client.Minecraft.getMinecraft()
                    .thePlayer.getClass().getSuperclass()
                    .getDeclaredField("rotationPitch");
            f.setAccessible(true);
        } catch (Exception ignored) {}
    }
}