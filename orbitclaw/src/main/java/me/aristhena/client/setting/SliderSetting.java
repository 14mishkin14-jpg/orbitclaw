// SliderSetting.java
package me.aristhena.client.setting;
public class SliderSetting extends Setting {
    private double value, min, max, increment;
    public SliderSetting(String name, double def, double min, double max, double inc) {
        super(name); this.value = def; this.min = min;
        this.max = max; this.increment = inc;
    }
    public double getValue()     { return value; }
    public double getMin()       { return min; }
    public double getMax()       { return max; }
    public double getIncrement() { return increment; }
    public void setValue(double v){ this.value = Math.max(min, Math.min(max, v)); }
    public int getInt()          { return (int) value; }
    public float getFloat()      { return (float) value; }
}