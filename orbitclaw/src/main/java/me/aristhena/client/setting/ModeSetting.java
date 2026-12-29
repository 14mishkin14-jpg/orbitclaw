// ModeSetting.java
package me.aristhena.client.setting;
public class ModeSetting extends Setting {
    private String value;
    private final String[] modes;
    public ModeSetting(String name, String def, String... modes) {
        super(name); this.value = def; this.modes = modes;
    }
    public String   getValue()         { return value; }
    public String[] getModes()         { return modes; }
    public void     setValue(String v) { this.value = v; }
    public boolean  is(String m)       { return value.equalsIgnoreCase(m); }
}