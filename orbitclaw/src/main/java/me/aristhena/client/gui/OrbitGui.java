package me.aristhena.client.gui;

import me.aristhena.client.OrbitClaw;
import me.aristhena.client.module.Category;
import me.aristhena.client.module.Module;
import me.aristhena.client.setting.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class OrbitGui extends GuiScreen {

    // Themes: name → {bg, panel, accent, text}
    private static final Map<String, int[]> THEMES = new LinkedHashMap<>();
    static {
        THEMES.put("Dark",   new int[]{0xCC0D0D0D, 0xCC161616, 0xFF8B5CF6, 0xFFFFFFFF});
        THEMES.put("Ocean",  new int[]{0xCC0A1628, 0xCC112240, 0xFF38BDF8, 0xFFFFFFFF});
        THEMES.put("Red",    new int[]{0xCC1A0000, 0xCC2A0000, 0xFFEF4444, 0xFFFFFFFF});
        THEMES.put("Green",  new int[]{0xCC001A0A, 0xCC002A10, 0xFF22C55E, 0xFFFFFFFF});
    }

    private String currentTheme = "Dark";
    private final List<String> themeNames = new ArrayList<>(THEMES.keySet());
    private int themeIndex = 0;

    // GUI state
    private float animY        = 0f;   // 0=hidden, 1=shown
    private boolean opening    = true;
    private Category activeTab = Category.COMBAT;
    private String searchQuery = "";
    private boolean searchFocused = false;

    // Settings panel
    private Module  settingsModule = null;
    private boolean showSettings   = false;

    // Scroll
    private float scrollOffset = 0f;
    private float targetScroll = 0f;

    // Keybind capture
    @SuppressWarnings("unused")
    private Module bindingModule = null;

    // Layout constants
    private static final int PANEL_W  = 380;
    private static final int PANEL_H  = 280;
    private static final int TAB_H    = 22;
    private static final int MOD_H    = 20;
    private static final int SIDEBAR  = 90;
    private static final int SETTINGS_W = 180;

    public void initGui() {
        opening = true;
        Keyboard.enableRepeatEvents(true);
    }

    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        OrbitClaw.getInstance().getConfigManager().saveDefault();
    }

        // Animation
        if (opening && animY < 1f) animY = Math.min(1f, animY + 0.08f);

        ScaledResolution sr = new ScaledResolution();
        int sw = sr.getScaledWidth(), sh = sr.getScaledHeight();

        int panelX = sw / 2 - PANEL_W / 2;
        int rawY   = sh / 2 - PANEL_H / 2;
        // Slide from bottom
        int panelY = rawY + (int)((1f - animY) * (sh / 2));

        int[] theme = THEMES.get(currentTheme);
        int bgCol      = theme[0];
        int panelCol   = theme[1];
        int accentCol  = theme[2];
        int textCol    = theme[3];

        // Background overlay
        void drawRect(0, 0, sw, sh, 0x88000000);

        // Main panel
        drawRect(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, bgCol);

        // Title bar
        drawRect(panelX, panelY, panelX + PANEL_W, panelY + 18, accentCol);
        drawCenteredString(fontRendererObj, "OrbitClaw", panelX + PANEL_W / 2, panelY + 5, textCol);

        // Theme toggle (top right)
        drawString(fontRendererObj, "< " + currentTheme + " >",
                panelX + PANEL_W - 60, panelY + 5, textCol);

        // Search bar
        int searchX = panelX + SIDEBAR + 5;
        int searchY = panelY + 20;
        drawRect(searchX, searchY, panelX + PANEL_W - 5, searchY + 12,
                searchFocused ? 0xFF333333 : 0xFF222222);
        String searchDisplay = searchQuery.isEmpty() && !searchFocused
                ? "§7Search (Ctrl+F)..." : searchQuery + (searchFocused ? "|" : "");
        drawString(fontRendererObj, searchDisplay, searchX + 3, searchY + 2, textCol);

        // Tab sidebar
        drawRect(panelX, panelY + 18, panelX + SIDEBAR, panelY + PANEL_H, panelCol);
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            Category c = cats[i];
            int ty = panelY + 22 + i * TAB_H;
            boolean active = c == activeTab;
            drawRect(panelX, ty, panelX + SIDEBAR, ty + TAB_H - 1,
                    active ? accentCol : 0x00000000);
            drawString(fontRendererObj, c.name(),
                    panelX + 5, ty + 6,
                    active ? 0xFFFFFFFF : 0xFFAAAAAA);
        }

        // Module list
        int listX = panelX + SIDEBAR;
        int listY = panelY + 34;
        int listH = PANEL_H - 36;
        drawRect(listX, listY, panelX + PANEL_W - (showSettings ? SETTINGS_W : 0),
                panelY + PANEL_H, bgCol);

        List<Module> modules = getDisplayModules();
        int totalH = modules.size() * MOD_H;
        if (totalH > listH) {
            int scroll = Mouse.getDWheel();
            if (scroll != 0) targetScroll += scroll > 0 ? 15 : -15;
            targetScroll = Math.max(Math.min(targetScroll, 0), -(totalH - listH));
            scrollOffset += (targetScroll - scrollOffset) * 0.2f;
        }

        // Scissor to list area
        int scx = (int)(listX * mc.displayWidth / (float)sw);
        int scy = (int)((sh - panelY - PANEL_H) * mc.displayHeight / (float)sh);
        int scw = (int)((PANEL_W - SIDEBAR - (showSettings ? SETTINGS_W : 0))
                * mc.displayWidth / (float)sw);
        int sch = (int)(listH * mc.displayHeight / (float)sh);

        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            int my = listY + i * MOD_H + (int) scrollOffset;
            if (my + MOD_H < listY || my > panelY + PANEL_H) continue;

            boolean hover = mouseX >= listX && mouseX < panelX + PANEL_W - (showSettings ? SETTINGS_W : 0)
                    && mouseY >= my && mouseY < my + MOD_H;

            drawRect(listX, my,
                    panelX + PANEL_W - (showSettings ? SETTINGS_W : 0), my + MOD_H - 1,
                    m.isEnabled() ? (accentCol & 0x44FFFFFF) : (hover ? 0x22FFFFFF : 0x00000000));

            // Enabled indicator
            if (m.isEnabled())
                drawRect(listX, my, listX + 2, my + MOD_H - 1, accentCol);

            drawString(fontRendererObj, m.getName(), listX + 6, my + 6, textCol);

            // Suffix
            if (!m.getSuffix().isEmpty())
                drawString(fontRendererObj, m.getSuffix(),
                        panelX + PANEL_W - (showSettings ? SETTINGS_W : 0) - 5
                                - fontRendererObj.getStringWidth(m.getSuffix()),
                        my + 6, 0xFFAAAAAA);

            // Gear icon (customable)
            if (!m.getSettings().isEmpty())
                drawString(fontRendererObj, "⚙",
                        panelX + PANEL_W - (showSettings ? SETTINGS_W : 0) - 12,
                        my + 6, hover ? accentCol : 0xFF555555);
        }

        // Settings panel
        if (showSettings && settingsModule != null) {
            int sx = panelX + PANEL_W - SETTINGS_W;
            drawRect(sx, panelY + 18, panelX + PANEL_W, panelY + PANEL_H, panelCol);
            drawRect(sx, panelY + 18, panelX + PANEL_W, panelY + 30, accentCol);
            drawString(fontRendererObj, settingsModule.getName(),
                    sx + 5, panelY + 22, textCol);
            drawString(fontRendererObj, "✕", panelX + PANEL_W - 10, panelY + 22, textCol);

            int sy = panelY + 34;
            for (Setting s : settingsModule.getSettings()) {
                drawString(fontRendererObj, s.getName(), sx + 5, sy, 0xFFCCCCCC);
                if (s instanceof BoolSetting) {
                    BoolSetting bs = (BoolSetting) s;
                    drawString(fontRendererObj, bs.getValue() ? "§aON" : "§cOFF",
                            panelX + PANEL_W - 20, sy, textCol);
                } else if (s instanceof SliderSetting) {
                    SliderSetting ss = (SliderSetting) s;
                    int barW = SETTINGS_W - 10;
                    int barX = sx + 5;
                    int barY = sy + 10;
                    drawRect(barX, barY, barX + barW, barY + 4, 0xFF333333);
                    float pct = (float)((ss.getValue() - ss.getMin()) / (ss.getMax() - ss.getMin()));
                    drawRect(barX, barY, barX + (int)(barW * pct), barY + 4, accentCol);
                    drawString(fontRendererObj,
                            String.format("%.1f", ss.getValue()),
                            barX + barW / 2 - 8, barY + 6, textCol);
                    sy += 10;
                } else if (s instanceof ModeSetting) {
                    ModeSetting ms = (ModeSetting) s;
                    drawString(fontRendererObj, "< " + ms.getValue() + " >",
                            sx + SETTINGS_W - 5 - fontRendererObj.getStringWidth("< " + ms.getValue() + " >"),
                            sy, accentCol);
                }
                sy += 16;
            }

            // Keybind row
            drawString(fontRendererObj, "Bind: " +
                    (settingsModule.getKey() == 0 ? "NONE" :
                            Keyboard.getKeyName(settingsModule.getKey())),
                    sx + 5, sy, 0xFF888888);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        ScaledResolution sr = new ScaledResolution(mc);
        int sw = sr.getScaledWidth(), sh = sr.getScaledHeight();
        int panelX = sw / 2 - PANEL_W / 2;
        int panelY = sh / 2 - PANEL_H / 2;

        int[] theme = THEMES.get(currentTheme);
        int accentCol = theme[2];

        // Theme toggle click
        if (mouseY >= panelY + 2 && mouseY <= panelY + 16
                && mouseX >= panelX + PANEL_W - 70 && mouseX <= panelX + PANEL_W) {
            if (button == 0) {
                themeIndex = (themeIndex + 1) % themeNames.size();
                currentTheme = themeNames.get(themeIndex);
            }
        }

        // Search click
        int searchX = panelX + SIDEBAR + 5;
        int searchY = panelY + 20;
        searchFocused = (mouseX >= searchX && mouseX <= panelX + PANEL_W - 5
                && mouseY >= searchY && mouseY <= searchY + 12);

        // Tab click
        if (mouseX >= panelX && mouseX < panelX + SIDEBAR) {
            Category[] cats = Category.values();
            for (int i = 0; i < cats.length; i++) {
                int ty = panelY + 22 + i * TAB_H;
                if (mouseY >= ty && mouseY < ty + TAB_H) {
                    activeTab = cats[i];
                    scrollOffset = 0; targetScroll = 0;
                    showSettings = false;
                    break;
                }
            }
        }

        // Module list clicks
        int listX = panelX + SIDEBAR;
        int listY = panelY + 34;
        List<Module> modules = getDisplayModules();
        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            int my = listY + i * MOD_H + (int) scrollOffset;
            if (mouseX >= listX && mouseX < panelX + PANEL_W - (showSettings ? SETTINGS_W : 0)
                    && mouseY >= my && mouseY < my + MOD_H) {

                // Gear icon (right click or gear click)
                if (button == 1 || (mouseX >= panelX + PANEL_W - (showSettings ? SETTINGS_W : 0) - 15)) {
                    if (settingsModule == m && showSettings) {
                        showSettings = false;
                    } else {
                        settingsModule = m;
                        showSettings = !m.getSettings().isEmpty();
                    }
                } else if (button == 0) {
                    m.toggle();
                }
                break;
            }
        }

        // Settings panel clicks
        if (showSettings && settingsModule != null) {
            int sx = panelX + PANEL_W - SETTINGS_W;
            // Close button
            if (mouseX >= panelX + PANEL_W - 15 && mouseX <= panelX + PANEL_W
                    && mouseY >= panelY + 18 && mouseY <= panelY + 30) {
                showSettings = false;
            }
            int sy = panelY + 34;
            for (Setting s : settingsModule.getSettings()) {
                if (s instanceof BoolSetting && button == 0
                        && mouseY >= sy && mouseY < sy + 14
                        && mouseX >= sx && mouseX <= panelX + PANEL_W) {
                    ((BoolSetting) s).toggle();
                }
                if (s instanceof ModeSetting && button == 0
                        && mouseY >= sy && mouseY < sy + 14
                        && mouseX >= sx + SETTINGS_W - 60) {
                    ModeSetting ms = (ModeSetting) s;
                    String[] modes = ms.getModes();
                    int cur = Arrays.asList(modes).indexOf(ms.getValue());
                    ms.setValue(modes[(cur + 1) % modes.length]);
                }
                sy += 16;
                if (s instanceof SliderSetting) sy += 10;
            }
        }

        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        // Slider drag
        if (showSettings && settingsModule != null) {
            ScaledResolution sr = new ScaledResolution(mc);
            int sw = sr.getScaledWidth(), sh = sr.getScaledHeight();
            int panelX = sw / 2 - PANEL_W / 2;
            int panelY = sh / 2 - PANEL_H / 2;
            int sx = panelX + PANEL_W - SETTINGS_W;
            int barW = SETTINGS_W - 10;
            int barX = sx + 5;
            int sy = panelY + 34;

            for (Setting s : settingsModule.getSettings()) {
                if (s instanceof SliderSetting) {
                    int barY = sy + 10;
                    if (mouseY >= barY - 4 && mouseY <= barY + 8
                            && mouseX >= barX && mouseX <= barX + barW) {
                        SliderSetting ss = (SliderSetting) s;
                        float pct = (float)(mouseX - barX) / barW;
                        double val = ss.getMin() + pct * (ss.getMax() - ss.getMin());
                        // Snap to increment
                        val = Math.round(val / ss.getIncrement()) * ss.getIncrement();
                        ss.setValue(val);
                    }
                    sy += 10;
                }
                sy += 16;
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(null);
            return;
        }
        // Ctrl+F for search
        if (keyCode == Keyboard.KEY_F && isCtrlKeyDown()) {
            searchFocused = true; return;
        }
        if (searchFocused) {
            if (keyCode == Keyboard.KEY_BACK && !searchQuery.isEmpty())
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
            else if (keyCode == Keyboard.KEY_ESCAPE) {
                searchFocused = false; searchQuery = "";
            } else if (typedChar >= 32)
                searchQuery += typedChar;
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private List<Module> getDisplayModules() {
        List<Module> base = OrbitClaw.getInstance().getModuleManager().getByCategory(activeTab);
        if (!searchQuery.isEmpty()) {
            String q = searchQuery.toLowerCase();
            return OrbitClaw.getInstance().getModuleManager().getModules().stream()
                    .filter(m -> m.getName().toLowerCase().contains(q))
                    .collect(Collectors.toList());
        }
        return base;
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}