// ChatEvent.java
package me.aristhena.client.event.events;
public class ChatEvent {
    private String message;
    private boolean cancelled;
    public ChatEvent(String m) { this.message = m; }
    public String getMessage()          { return message; }
    public boolean isCancelled()        { return cancelled; }
    public void setCancelled(boolean c) { this.cancelled = c; }
}