// JumpEvent.java
package me.aristhena.client.event.events;
public class JumpEvent {
    private boolean cancelled;
    public boolean isCancelled()        { return cancelled; }
    public void setCancelled(boolean c) { this.cancelled = c; }
}