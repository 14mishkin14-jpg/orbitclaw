// RenderEvent.java
package me.aristhena.client.event.events;
public class RenderEvent {
    private final float partialTicks;
    public RenderEvent(float pt) { this.partialTicks = pt; }
    public float getPartialTicks() { return partialTicks; }
}