package pl.andosik.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Original Andosik module browser. The layout takes inspiration from modern
 * Minecraft client launchers, while all artwork and implementation are original.
 */
public class AndosikScreen extends Screen {
    private static final int BG = 0xFF17191F;
    private static final int PANEL = 0xFF111318;
    private static final int CARD = 0xFF20232B;
    private static final int CARD_HOVER = 0xFF2B303B;
    private static final int LINE = 0xFF343945;
    private static final int RED = 0xFF8B5CF6;
    private static final int RED_DARK = 0xFF382A55;
    private static final int WHITE = 0xFFF4F5F8;
    private static final int MUTED = 0xFF9AA1AE;
    private static final int GREEN = 0xFF43D18B;

    private record Module(String id, String name, String description, String category, String shortcut, boolean ready) {}
    private static final Module[] MODULES = {
        new Module("fps","FPS Counter","Pokazuje aktualną liczbę klatek na sekundę.","HUD","",true),
        new Module("cps","CPS Counter","Zlicza kliknięcia lewym przyciskiem myszy.","HUD","",true),
        new Module("coordinates","Coordinates","Wyświetla pozycję X, Y i Z gracza.","HUD","",true),
        new Module("ping","Ping","Pokazuje opóźnienie połączenia z serwerem.","HUD","",true),
        new Module("clock","Clock","Zegar z formatem 12 lub 24 godziny.","HUD","",true),
        new Module("keystrokes","Keystrokes","Wizualizacja WASD i klawisza skoku.","HUD","",true),
        new Module("armor","Armor Status","Pokazuje założone elementy zbroi i ich wytrzymałość.","HUD","",true),
        new Module("direction","Direction","Pokazuje kierunek patrzenia gracza.","HUD","",true),
        new Module("speed","Speedometer","Pokazuje aktualną prędkość poruszania się.","HUD","",true),
        new Module("durability","Durability","Wyświetla wytrzymałość trzymanego przedmiotu.","HUD","",true),
        new Module("itemcount","Item Counter","Pokazuje liczbę przedmiotów w ręce.","HUD","",true),
        new Module("crosshair","Custom Crosshair","Prosty, własny celownik ekranowy.","HUD","",true),
        new Module("brand","Andosik Brand","Napis Andosik Client na ekranie.","HUD","",true),
        new Module("zoom","Zoom","Przybliżenie obrazu podczas przytrzymania klawisza.","RUCH","C",true),
        new Module("togglesprint","Toggle Sprint","Przełączany sprint bez trzymania klawisza.","RUCH","G",true),
        new Module("perspective","Perspective","Szybkie przełączanie perspektywy kamery.","RUCH","",false),
        new Module("freelook","Freelook","Swobodne obracanie kamerą bez zmiany kierunku ruchu.","RUCH","",false),
        new Module("motionblur","Motion Blur","Efekt rozmycia ruchu kamery.","WYGLĄD","",false),
        new Module("fullbright","Fullbright","Rozjaśnienie ciemnych miejsc.","WYGLĄD","",false),
        new Module("timechanger","Time Changer","Lokalna zmiana pory dnia.","WYGLĄD","",false),
        new Module("clearwater","Clear Water","Lepsza widoczność pod wodą.","WYGLĄD","",false),
        new Module("waypoints","Waypoints","Zapisywanie i oznaczanie punktów na mapie.","NARZĘDZIA","",false),
        new Module("itemphysics","Item Physics","Zmiana wyglądu leżących przedmiotów.","WYGLĄD","",false),
        new Module("status","Status Effects","Czytelny panel aktywnych efektów mikstur.","HUD","",false),
        new Module("biome","Biome","Wyświetla nazwę aktualnego biomu.","HUD","",false),
        new Module("tab","Custom TAB","Konfiguracja wyglądu listy graczy.","HUD","",false),
        new Module("scoreboard","Scoreboard","Dodatkowe ustawienia tablicy wyników.","HUD","",false),
        new Module("chat","Chat","Ustawienia wyglądu i przezroczystości czatu.","NARZĘDZIA","",false),
        new Module("profiles","Profiles","Zapisywanie i wczytywanie konfiguracji klienta.","NARZĘDZIA","",false),
        new Module("modmanager","Mod Manager","Zarządzanie dodatkowymi modami Fabric.","NARZĘDZIA","",false),
        new Module("voice","Voice Chat","Komunikacja głosowa wymagająca usługi serwerowej.","SPOŁECZNOŚĆ","",false),
        new Module("friends","Friends","Lista znajomych i status online.","SPOŁECZNOŚĆ","",false)
    };
    private static final String[] NAV = {"START","HUD","RUCH","WYGLĄD","NARZĘDZIA","SPOŁECZNOŚĆ","USTAWIENIA"};
    private String page = "START";
    private String search = "";
    private String selectedId = "";
    private int panelX, panelY, panelW, panelH, sidebarW, contentX, contentY, contentW;
    private int scroll;
    private boolean searchFocused;

    public AndosikScreen() { super(Text.literal("Andosik Client")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xE9000000);
        panelW = Math.min(1120, width - 24);
        panelH = Math.min(680, height - 24);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        sidebarW = 190;
        contentX = panelX + sidebarW + 24;
        contentY = panelY + 82;
        contentW = panelW - sidebarW - 48;

        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, BG);
        ctx.fill(panelX, panelY, panelX + sidebarW, panelY + panelH, PANEL);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 3, RED);
        ctx.fill(panelX + sidebarW, panelY + 58, panelX + panelW, panelY + 59, LINE);
        drawLogo(ctx, panelX + 18, panelY + 16);
        ctx.drawText(textRenderer, "ANDOSIK", panelX + 51, panelY + 18, WHITE, true);
        ctx.drawText(textRenderer, "CLIENT  •  BLUE EDITION", panelX + 51, panelY + 32, MUTED, false);

        int searchW = Math.min(300, Math.max(170, contentW / 3));
        int searchX = panelX + panelW - searchW - 22;
        int searchY = panelY + 17;
        boolean searchHover = inside(mouseX, mouseY, searchX, searchY, searchW, 27);
        ctx.fill(searchX, searchY, searchX + searchW, searchY + 27, searchHover || searchFocused ? CARD_HOVER : CARD);
        ctx.drawText(textRenderer, "⌕", searchX + 9, searchY + 8, MUTED, false);
        ctx.drawText(textRenderer, search.isEmpty() ? "Szukaj modułów..." : search, searchX + 27, searchY + 9, search.isEmpty() ? MUTED : WHITE, false);
        ctx.drawText(textRenderer, "ESC  ZAMKNIJ", panelX + panelW - 104, panelY + 43, MUTED, false);

        ctx.drawText(textRenderer, "NAWIGACJA", panelX + 18, panelY + 76, MUTED, true);
        for (int i = 0; i < NAV.length; i++) drawNav(ctx, i, mouseX, mouseY);

        ctx.fill(panelX + 14, panelY + panelH - 54, panelX + sidebarW - 14, panelY + panelH - 53, LINE);
        ctx.fill(panelX + 18, panelY + panelH - 41, panelX + 30, panelY + panelH - 29, RED);
        ctx.drawText(textRenderer, "A", panelX + 20, panelY + panelH - 40, WHITE, true);
        ctx.drawText(textRenderer, "Andosik Client", panelX + 35, panelY + panelH - 40, WHITE, true);
        ctx.drawText(textRenderer, "Wersja 0.2.0-dev", panelX + 35, panelY + panelH - 27, MUTED, false);

        ctx.drawText(textRenderer, page.equals("START") ? "WITAJ W ANDOSIK CLIENT" : page, contentX, panelY + 76, WHITE, true);
        ctx.drawText(textRenderer, pageSubtitle(), contentX, panelY + 94, MUTED, false);

        if (!selectedId.isEmpty()) drawDetails(ctx, mouseX, mouseY);
        else if (page.equals("START")) drawDashboard(ctx, mouseX, mouseY);
        else if (page.equals("USTAWIENIA")) drawSettings(ctx);
        else drawModuleGrid(ctx, mouseX, mouseY);

        ctx.fill(panelX + sidebarW, panelY + panelH - 30, panelX + panelW, panelY + panelH - 29, LINE);
        ctx.drawText(textRenderer, "ANDOSIK CLIENT  /  BLUE EDITION", contentX, panelY + panelH - 19, MUTED, false);
        ctx.drawText(textRenderer, page + (selectedId.isEmpty() ? "" : "  /  USTAWIENIA"), panelX + panelW - 175, panelY + panelH - 19, RED, false);
    }

    private String pageSubtitle() {
        return switch (page) {
            case "START" -> "Twoje centrum sterowania klientem Minecraft.";
            case "HUD" -> "Włączaj moduły ekranowe i dopasuj je do własnego stylu.";
            case "RUCH" -> "Funkcje ułatwiające poruszanie się i kontrolę kamery.";
            case "WYGLĄD" -> "Ustawienia wizualne i efekty renderowania.";
            case "NARZĘDZIA" -> "Dodatkowe narzędzia, konfiguracje i zarządzanie.";
            case "SPOŁECZNOŚĆ" -> "Funkcje sieciowe wymagające odpowiedniej infrastruktury.";
            default -> "Ustawienia działania Andosik Client.";
        };
    }

    private void drawLogo(DrawContext ctx, int x, int y) {
        // Original crowned A mark made from simple geometric strokes.
        ctx.fill(x + 2, y + 8, x + 7, y + 25, RED);
        ctx.fill(x + 8, y + 2, x + 13, y + 25, RED);
        ctx.fill(x + 14, y + 8, x + 19, y + 25, RED);
        ctx.fill(x + 5, y + 18, x + 16, y + 22, RED);
        ctx.fill(x + 2, y + 2, x + 5, y + 8, RED);
        ctx.fill(x + 9, y - 2, x + 12, y + 3, RED);
        ctx.fill(x + 16, y + 2, x + 19, y + 8, RED);
        ctx.fill(x + 2, y + 6, x + 19, y + 9, RED);
    }

    private void drawNav(DrawContext ctx, int index, int mx, int my) {
        int x = panelX + 12, y = panelY + 91 + index * 39;
        boolean active = page.equals(NAV[index]);
        boolean hover = inside(mx, my, x, y, sidebarW - 24, 32);
        if (active) ctx.fill(x, y, x + sidebarW - 24, y + 32, RED_DARK);
        else if (hover) ctx.fill(x, y, x + sidebarW - 24, y + 32, CARD_HOVER);
        if (active) ctx.fill(x, y + 5, x + 3, y + 27, RED);
        String glyph = switch (index) { case 0 -> "⌂"; case 1 -> "▦"; case 2 -> "↗"; case 3 -> "◈"; case 4 -> "⚙"; case 5 -> "◎"; default -> "☷"; };
        ctx.drawText(textRenderer, glyph, x + 12, y + 10, active ? RED : MUTED, false);
        ctx.drawText(textRenderer, NAV[index], x + 34, y + 11, active ? WHITE : MUTED, true);
    }

    private void drawDashboard(DrawContext ctx, int mx, int my) {
        int y = contentY + 20;
        int gap = 12;
        int w = (contentW - gap) / 2;
        drawStat(ctx, contentX, y, w, 72, "MODUŁY GOTOWE", readyCount() + " działających funkcji", "✓");
        drawStat(ctx, contentX + w + gap, y, w, 72, "KATEGORIE", "HUD • Ruch • Wygląd • Narzędzia", "▦");
        ctx.drawText(textRenderer, "SZYBKI DOSTĘP", contentX, y + 94, MUTED, true);
        drawQuick(ctx, contentX, y + 116, w, "HUD", "Moduły ekranowe i edytor HUD", mx, my);
        drawQuick(ctx, contentX + w + gap, y + 116, w, "RUCH", "Zoom i Toggle Sprint", mx, my);
        drawQuick(ctx, contentX, y + 184, w, "WYGLĄD", "Efekty wizualne klienta", mx, my);
        drawQuick(ctx, contentX + w + gap, y + 184, w, "NARZĘDZIA", "Profile i dodatkowe narzędzia", mx, my);
        ctx.drawText(textRenderer, "Wszystkie moduły znajdziesz w menu po lewej stronie.", contentX, y + 270, MUTED, false);
    }

    private void drawStat(DrawContext ctx, int x, int y, int w, int h, String title, String value, String icon) {
        ctx.fill(x, y, x + w, y + h, CARD);\n        ctx.fill(x, y, x + w, y + 1, LINE);\n        ctx.fill(x, y + h - 1, x + w, y + h, LINE);
        ctx.fill(x, y, x + 3, y + h, RED);
        ctx.drawText(textRenderer, icon, x + 14, y + 15, RED, true);
        ctx.drawText(textRenderer, title, x + 34, y + 13, MUTED, true);
        ctx.drawText(textRenderer, value, x + 14, y + 39, WHITE, true);
    }

    private void drawQuick(DrawContext ctx, int x, int y, int w, String title, String subtitle, int mx, int my) {
        boolean hover = inside(mx, my, x, y, w, 56);
        ctx.fill(x, y, x + w, y + 56, hover ? CARD_HOVER : CARD);
        ctx.drawText(textRenderer, title, x + 13, y + 12, WHITE, true);
        ctx.drawText(textRenderer, subtitle, x + 13, y + 31, MUTED, false);
        ctx.drawText(textRenderer, "›", x + w - 18, y + 20, RED, true);
    }

    private void drawModuleGrid(DrawContext ctx, int mx, int my) {
        if (page.equals("HUD")) {
            int bx = contentX + contentW - 116, by = contentY - 8;
            boolean hover = inside(mx, my, bx, by, 112, 25);
            ctx.fill(bx, by, bx + 112, by + 25, hover ? 0xFF1976D2 : RED_DARK);
            ctx.drawCenteredTextWithShadow(textRenderer, "EDYTOR HUD", bx + 56, by + 8, WHITE);
        }
        List<Module> shown = visibleModules();
        int columns = contentW >= 560 ? 2 : 1;
        int gap = 10;
        int cardW = (contentW - gap * (columns - 1)) / columns;
        int cardH = 70;
        int startY = contentY + 29;
        int visibleRows = Math.max(1, (panelY + panelH - 45 - startY) / (cardH + 9));
        int maxScroll = Math.max(0, (int)Math.ceil((double)shown.size() / columns) - visibleRows);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        for (int i = scroll * columns; i < shown.size() && i < (scroll + visibleRows) * columns; i++) {
            Module m = shown.get(i);
            int local = i - scroll * columns;
            int x = contentX + (local % columns) * (cardW + gap);
            int y = startY + (local / columns) * (cardH + 9);
            drawModuleCard(ctx, m, x, y, cardW, cardH, mx, my);
        }
        if (shown.isEmpty()) ctx.drawText(textRenderer, "Nie znaleziono modułów.", contentX, startY + 12, MUTED, false);
        if (maxScroll > 0) ctx.drawText(textRenderer, "Użyj kółka myszy, aby przewijać listę  •  " + (scroll + 1) + "/" + (maxScroll + 1), contentX, panelY + panelH - 43, MUTED, false);
    }

    private List<Module> visibleModules() {
        List<Module> result = new ArrayList<>();
        for (Module m : MODULES) {
            if (!m.category().equals(page)) continue;
            if (!search.isEmpty() && !(m.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))
                    || m.description().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))) continue;
            result.add(m);
        }
        return result;
    }

    private void drawModuleCard(DrawContext ctx, Module m, int x, int y, int w, int h, int mx, int my) {
        boolean hover = inside(mx, my, x, y, w, h);
        boolean enabled = isEnabled(m.id());
        ctx.fill(x, y, x + w, y + h, hover ? CARD_HOVER : CARD);\n        ctx.fill(x, y, x + w, y + 1, hover ? RED : LINE);\n        ctx.fill(x, y + h - 1, x + w, y + h, LINE);
        ctx.fill(x, y, x + 2, y + h, m.ready() ? (enabled ? RED : LINE) : 0xFFB8C6D6);
        ctx.drawText(textRenderer, m.name(), x + 12, y + 10, WHITE, true);
        ctx.drawText(textRenderer, trim(m.description(), w - 24), x + 12, y + 27, MUTED, false);
        String status = m.ready() ? (m.shortcut().isEmpty() ? (enabled ? "WŁĄCZONY" : "WYŁĄCZONY") : "KLAWISZ  " + m.shortcut()) : "W PLANACH";
        int statusColor = m.ready() ? (enabled ? GREEN : MUTED) : 0xFFB27A31;
        ctx.drawText(textRenderer, status, x + 12, y + 49, statusColor, true);
        if (m.ready() && m.shortcut().isEmpty()) {
            int sx = x + w - 48, sy = y + 42;
            ctx.fill(sx, sy, sx + 36, sy + 17, enabled ? RED_DARK : 0xFF3A404C);
            ctx.fill(enabled ? sx + 21 : sx + 3, sy + 3, enabled ? sx + 33 : sx + 15, sy + 14, enabled ? RED : 0xFF818A99);
        } else {
            ctx.drawText(textRenderer, m.ready() ? "USTAWIENIA  ›" : "WKRÓTCE", x + w - 91, y + 50, m.ready() ? RED : MUTED, false);
        }
    }

    private void drawDetails(DrawContext ctx, int mx, int my) {
        Module m = find(selectedId);
        if (m == null) { selectedId = ""; return; }
        int x = contentX, y = contentY + 16, w = contentW;
        ctx.drawText(textRenderer, "‹  WRÓĆ DO MODUŁÓW", x, y, RED, true);
        ctx.fill(x, y + 29, x + w, y + 150, CARD);
        ctx.fill(x, y + 29, x + 3, y + 150, RED);
        ctx.drawText(textRenderer, m.name(), x + 16, y + 44, WHITE, true);
        ctx.drawText(textRenderer, m.description(), x + 16, y + 65, MUTED, false);
        if (!m.ready()) {
            ctx.drawText(textRenderer, "Ten moduł nie jest jeszcze zaimplementowany. Nie udajemy, że przełącznik już działa.", x + 16, y + 101, 0xFFB27A31, false);
            ctx.drawText(textRenderer, "STATUS: W PLANACH", x + 16, y + 125, MUTED, true);
            return;
        }
        if (!m.shortcut().isEmpty()) {
            ctx.drawText(textRenderer, "AKTYWACJA", x + 16, y + 99, MUTED, true);
            ctx.drawText(textRenderer, "Klawisz " + m.shortcut() + "  •  zmień w Opcje → Sterowanie", x + 16, y + 119, WHITE, false);
        } else {
            ctx.drawText(textRenderer, "MODUŁ", x + 16, y + 99, MUTED, true);
            ctx.drawText(textRenderer, isEnabled(m.id()) ? "WŁĄCZONY" : "WYŁĄCZONY", x + 16, y + 119, isEnabled(m.id()) ? GREEN : MUTED, true);
            int bx = x + w - 125, by = y + 104;
            ctx.fill(bx, by, bx + 105, by + 28, RED_DARK);
            ctx.drawCenteredTextWithShadow(textRenderer, isEnabled(m.id()) ? "WYŁĄCZ" : "WŁĄCZ", bx + 52, by + 10, WHITE);
        }
        ctx.drawText(textRenderer, "DODATKOWE OPCJE", x, y + 172, MUTED, true);
        String option = switch (m.id()) {
            case "fps" -> "Etykieta FPS: " + onOff(AndosikConfig.fpsLabel);
            case "cps" -> "Etykieta CPS: " + onOff(AndosikConfig.cpsLabel);
            case "coordinates" -> "Miejsca po przecinku: " + onOff(AndosikConfig.coordinateDecimals);
            case "ping" -> "Jednostka ms: " + onOff(AndosikConfig.pingUnit);
            case "clock" -> "Format 24-godzinny: " + onOff(AndosikConfig.clock24Hour);
            case "keystrokes" -> "Pokazuj skok: " + onOff(AndosikConfig.keystrokesJump);
            default -> "Ten moduł nie ma dodatkowych opcji.";
        };
        ctx.fill(x, y + 192, x + w, y + 230, CARD);
        ctx.drawText(textRenderer, option, x + 13, y + 207, WHITE, false);
        if (hasOption(m.id())) ctx.drawText(textRenderer, "KLIKNIJ, ABY ZMIENIĆ", x + w - 160, y + 207, RED, true);
    }

    private void drawSettings(DrawContext ctx) {
        int x = contentX, y = contentY + 20, w = contentW;
        drawStat(ctx, x, y, w, 70, "OTWIERANIE MENU", "Domyślnie P  •  zmień w Opcje → Sterowanie", "⌨");
        drawStat(ctx, x, y + 84, w, 70, "KONFIGURACJA", "Ustawienia HUD zapisują się automatycznie.", "✓");
        drawStat(ctx, x, y + 168, w, 70, "WERSJA", "Andosik Client 0.2.0-dev  •  Fabric 1.21.4", "A");
    }

    private int readyCount() { int n = 0; for (Module m : MODULES) if (m.ready()) n++; return n; }
    private Module find(String id) { for (Module m : MODULES) if (m.id().equals(id)) return m; return null; }
    private String trim(String s, int max) { while (textRenderer.getWidth(s) > max && s.length() > 4) s = s.substring(0, s.length() - 4) + "..."; return s; }
    private boolean inside(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx <= x + w && my >= y && my <= y + h; }
    private String onOff(boolean v) { return v ? "WŁĄCZONE" : "WYŁĄCZONE"; }
    private boolean hasOption(String id) { return List.of("fps","cps","coordinates","ping","clock","keystrokes").contains(id); }

    private boolean isEnabled(String id) {
        return switch (id) {
            case "fps" -> AndosikConfig.showFps; case "cps" -> AndosikConfig.showCps;
            case "coordinates" -> AndosikConfig.showCoordinates; case "ping" -> AndosikConfig.showPing;
            case "clock" -> AndosikConfig.showClock; case "keystrokes" -> AndosikConfig.showKeystrokes;
            case "armor" -> AndosikConfig.showArmor; case "direction" -> AndosikConfig.showDirection;
            case "speed" -> AndosikConfig.showSpeed; case "durability" -> AndosikConfig.showDurability;
            case "itemcount" -> AndosikConfig.showItemCount; case "crosshair" -> AndosikConfig.showCrosshair;
            default -> true;
        };
    }

    private void toggle(String id) {
        switch (id) {
            case "fps" -> AndosikConfig.showFps = !AndosikConfig.showFps;
            case "cps" -> AndosikConfig.showCps = !AndosikConfig.showCps;
            case "coordinates" -> AndosikConfig.showCoordinates = !AndosikConfig.showCoordinates;
            case "ping" -> AndosikConfig.showPing = !AndosikConfig.showPing;
            case "clock" -> AndosikConfig.showClock = !AndosikConfig.showClock;
            case "keystrokes" -> AndosikConfig.showKeystrokes = !AndosikConfig.showKeystrokes;
            case "armor" -> AndosikConfig.showArmor = !AndosikConfig.showArmor;
            case "direction" -> AndosikConfig.showDirection = !AndosikConfig.showDirection;
            case "speed" -> AndosikConfig.showSpeed = !AndosikConfig.showSpeed;
            case "durability" -> AndosikConfig.showDurability = !AndosikConfig.showDurability;
            case "itemcount" -> AndosikConfig.showItemCount = !AndosikConfig.showItemCount;
            case "crosshair" -> AndosikConfig.showCrosshair = !AndosikConfig.showCrosshair;
        }
        AndosikConfig.save();
    }

    private void toggleOption(String id) {
        switch (id) {
            case "fps" -> AndosikConfig.fpsLabel = !AndosikConfig.fpsLabel;
            case "cps" -> AndosikConfig.cpsLabel = !AndosikConfig.cpsLabel;
            case "coordinates" -> AndosikConfig.coordinateDecimals = !AndosikConfig.coordinateDecimals;
            case "ping" -> AndosikConfig.pingUnit = !AndosikConfig.pingUnit;
            case "clock" -> AndosikConfig.clock24Hour = !AndosikConfig.clock24Hour;
            case "keystrokes" -> AndosikConfig.keystrokesJump = !AndosikConfig.keystrokesJump;
        }
        AndosikConfig.save();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int searchW = Math.min(260, Math.max(150, contentW / 3));
        int searchX = panelX + panelW - searchW - 22, searchY = panelY + 17;
        if (inside(mouseX, mouseY, searchX, searchY, searchW, 27)) { searchFocused = true; return true; }
        searchFocused = false;

        for (int i = 0; i < NAV.length; i++) {
            int x = panelX + 12, y = panelY + 91 + i * 39;
            if (inside(mouseX, mouseY, x, y, sidebarW - 24, 32)) {
                page = NAV[i]; selectedId = ""; scroll = 0; return true;
            }
        }
        if (!selectedId.isEmpty()) {
            Module m = find(selectedId);
            int x = contentX, y = contentY + 16, w = contentW;
            if (mouseY >= y - 4 && mouseY <= y + 22 && mouseX >= x && mouseX <= x + 190) { selectedId = ""; return true; }
            if (m != null && m.ready() && m.shortcut().isEmpty() && inside(mouseX, mouseY, x + w - 125, y + 104, 105, 28)) { toggle(m.id()); return true; }
            if (m != null && hasOption(m.id()) && inside(mouseX, mouseY, x, y + 192, w, 38)) { toggleOption(m.id()); return true; }
            return true;
        }
        if (page.equals("START")) {
            int y = contentY + 136, gap = 12, w = (contentW - gap) / 2;
            if (inside(mouseX, mouseY, contentX, y, w, 56)) { page = "HUD"; scroll = 0; return true; }
            if (inside(mouseX, mouseY, contentX + w + gap, y, w, 56)) { page = "RUCH"; scroll = 0; return true; }
            if (inside(mouseX, mouseY, contentX, y + 68, w, 56)) { page = "WYGLĄD"; scroll = 0; return true; }
            if (inside(mouseX, mouseY, contentX + w + gap, y + 68, w, 56)) { page = "NARZĘDZIA"; scroll = 0; return true; }
        } else if (!page.equals("USTAWIENIA")) {
            if (page.equals("HUD") && inside(mouseX, mouseY, contentX + contentW - 116, contentY - 8, 112, 25)) {
                if (client != null) client.setScreen(new HudEditorScreen());
                return true;
            }
            List<Module> shown = visibleModules();
            int columns = contentW >= 560 ? 2 : 1, gap = 10, cardW = (contentW - gap * (columns - 1)) / columns, cardH = 70;
            int startY = contentY + 29;
            int visibleRows = Math.max(1, (panelY + panelH - 45 - startY) / (cardH + 9));
            for (int i = scroll * columns; i < shown.size() && i < (scroll + visibleRows) * columns; i++) {
                int local = i - scroll * columns;
                int x = contentX + (local % columns) * (cardW + gap), y = startY + (local / columns) * (cardH + 9);
                if (inside(mouseX, mouseY, x, y, cardW, cardH)) {
                    Module m = shown.get(i);
                    if (m.ready() && m.shortcut().isEmpty() && mouseX >= x + cardW - 55 && mouseY >= y + 40) toggle(m.id());
                    else selectedId = m.id();
                    return true;
                }
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!selectedId.isEmpty() || page.equals("START") || page.equals("USTAWIENIA")) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        scroll = Math.max(0, scroll - (int)Math.signum(verticalAmount));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && search.length() < 32 && !Character.isISOControl(chr)) { search += chr; scroll = 0; return true; }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && searchFocused && !search.isEmpty()) { search = search.substring(0, search.length() - 1); scroll = 0; return true; }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (!selectedId.isEmpty()) { selectedId = ""; return true; }
            if (searchFocused) { searchFocused = false; search = ""; return true; }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
