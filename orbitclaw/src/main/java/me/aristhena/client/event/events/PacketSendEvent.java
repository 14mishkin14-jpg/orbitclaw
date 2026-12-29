// PacketSendEvent.java
package me.aristhena.client.event.events;
import net.minecraft.network.Packet;
public class PacketSendEvent {
    private Packet<?> packet;
    private boolean cancelled;
    public PacketSendEvent(Packet<?> p) { this.packet = p; }
    public Packet<?> getPacket()          { return packet; }
    public boolean isCancelled()          { return cancelled; }
    public void setCancelled(boolean c)   { this.cancelled = c; }
}