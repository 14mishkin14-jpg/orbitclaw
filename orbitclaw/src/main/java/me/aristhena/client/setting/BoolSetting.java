// BoolSetting.java
package me.aristhena.client.setting;
public class BoolSetting extends Setting {
    private boolean value;
    public BoolSetting(String name, boolean def) {
        super(name); this.value = def;
    }
    public boolean getValue()          { return value; }
    public void setValue(boolean v)    { this.value = v; }
    public void toggle()               { value = !value; }
}