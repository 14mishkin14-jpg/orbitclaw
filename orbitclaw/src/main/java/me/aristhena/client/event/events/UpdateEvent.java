// UpdateEvent.java
package me.aristhena.client.event.events;
public class UpdateEvent {
    public enum State { PRE, POST }
    private State state;
    private double x, y, z;
    private float yaw, pitch;
    private boolean ground;
    private boolean cancelled;

    public UpdateEvent(State state, double x, double y, double z,
                       float yaw, float pitch, boolean ground) {
        this.state = state; this.x = x; this.y = y; this.z = z;
        this.yaw = yaw; this.pitch = pitch; this.ground = ground;
    }

    public State  getState()          { return state; }
    public double getX()              { return x; }
    public double getY()              { return y; }
    public double getZ()              { return z; }
    public float  getYaw()            { return yaw; }
    public float  getPitch()          { return pitch; }
    public boolean isGround()         { return ground; }
    public boolean isCancelled()      { return cancelled; }
    public void setY(double y)        { this.y = y; }
    public void setYaw(float yaw)     { this.yaw = yaw; }
    public void setPitch(float pitch) { this.pitch = pitch; }
    public void setGround(boolean g)  { this.ground = g; }
    public void setCancelled(boolean c){ this.cancelled = c; }
}