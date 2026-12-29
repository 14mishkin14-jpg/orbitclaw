// Setting.java
package me.aristhena.client.setting;
public abstract class Setting {
    protected final String name;
    public Setting(String name) { this.name = name; }
    public String getName() { return name; }
}