package pl.andosik.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Andosik's original dark client interface with a compact module browser. */
public class AndosikScreen extends Screen {
    private static final int BG = 0xFF171719;
    private static final int PANEL = 0xFF222225;
    private static final int CARD = 0xFF252528;
    private static final int HOVER = 0xFF303035;
    private static final int ACCENT = 0xFFE34242;
    private static final int ACCENT_SOFT = 0xFF432729;
    private static final int TEXT = 0xFFF5F5F6;
    private static final int MUTED = 0xFF9A9A9F;
    private static final int GREEN = 0xFFE35A5A;

    private String category = "HUD";
    private String search = "";
    private int panelX, panelY, panelW, panelH;
    private int searchX, searchY, searchW;

    public AndosikScreen() { super(Text.literal("Andosik Client")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xD9000000);
        panelW = Math.min(720, width - 28);
        panelH = Math.min(430, height - 28);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, BG);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 58, PANEL);
        ctx.fill(panelX, panelY, panelX + 3, panelY + panelH, ACCENT);
        drawBrand(ctx);
        ctx.drawText(textRenderer, "ANDOSIK CLIENT", panelX + 48, panelY + 17, TEXT, true);
        ctx.drawText(textRenderer, "FABRIC  •  1.21.4", panelX + 48, panelY + 33, MUTED, false);

        searchW = 164;
        searchX = panelX + panelW - searchW - 20;
        searchY = panelY + 17;
        boolean searchHover = mouseX >= searchX && mouseX <= searchX + searchW && mouseY >= searchY && mouseY <= searchY + 25;
        ctx.fill(searchX, searchY, searchX + searchW, searchY + 25, searchHover ? HOVER : 0xFF19191C);
        ctx.drawText(textRenderer, "⌕", searchX + 9, searchY + 7, MUTED, false);
        ctx.drawText(textRenderer, search.isEmpty() ? "Szukaj modułów..." : search, searchX + 25, searchY + 8, search.isEmpty() ? MUTED : TEXT, false);
        ctx.drawText(textRenderer, "ESC  ZAMKNIJ", panelX + panelW - 91, panelY + 45, MUTED, false);

        int sideX = panelX + 13;
        int sideY = panelY + 80;
        ctx.drawText(textRenderer, "NAWIGACJA", sideX + 9, sideY - 15, MUTED, false);
        drawNav(ctx, sideX, sideY, "HUD", "HUD", mouseX, mouseY);
        drawNav(ctx, sideX, sideY + 39, "MOVEMENT", "RUCH", mouseX, mouseY);
        drawNav(ctx, sideX, sideY + 78, "GENERAL", "OGÓLNE", mouseX, mouseY);
        drawNav(ctx, sideX, sideY + 117, "ABOUT", "O KLIENCIE", mouseX, mouseY);

        int dividerX = panelX + 151;
        ctx.fill(dividerX, panelY + 70, dividerX + 1, panelY + panelH - 43, 0xFF333337);
        int contentX = panelX + 171;
        int contentY = panelY + 81;

        String heading = switch (category) {
            case "HUD" -> "HUD & WIDGETS";
            case "MOVEMENT" -> "RUCH";
            case "GENERAL" -> "USTAWIENIA";
            default -> "O ANDOSIK CLIENT";
        };
        String sub = switch (category) {
            case "HUD" -> "Elementy wyświetlane na ekranie podczas gry.";
            case "MOVEMENT" -> "Skróty i funkcje ułatwiające poruszanie się.";
            case "GENERAL" -> "Podstawowe ustawienia klienta.";
            default -> "Niezależny projekt klienta Fabric.";
        };
        ctx.drawText(textRenderer, heading, contentX, contentY, TEXT, true);
        ctx.drawText(textRenderer, sub, contentX, contentY + 16, MUTED, false);

        if (category.startsWith("CONFIG_")) {
            drawModuleSettings(ctx, contentX, contentY);
        } else if (category.equals("HUD")) {
            int bx = panelX + panelW - 132, by = contentY - 4;
            boolean hover = mouseX >= bx && mouseX <= bx + 112 && mouseY >= by && mouseY <= by + 25;
            ctx.fill(bx, by, bx + 112, by + 25, hover ? 0xFFB93636 : ACCENT_SOFT);
            ctx.drawCenteredTextWithShadow(textRenderer, "EDYTOR HUD", bx + 56, by + 8, TEXT);
            drawHudCards(ctx, contentX, contentY + 45, mouseX, mouseY);
        } else if (category.equals("MOVEMENT")) {
            drawInfoCard(ctx, contentX, contentY + 48, "ZOOM", "Przytrzymaj C, aby przybliżyć obraz.", "KLAWISZ  C");
            drawInfoCard(ctx, contentX, contentY + 126, "TOGGLE SPRINT", "Naciśnij G, aby przełączać sprint.", "KLAWISZ  G");
        } else if (category.equals("GENERAL")) {
            drawInfoCard(ctx, contentX, contentY + 48, "OTWIERANIE MENU", "Klawisz możesz zmienić w Opcje → Sterowanie.", "DOMYŚLNIE  P");
            drawInfoCard(ctx, contentX, contentY + 126, "KONFIGURACJA", "Ustawienia HUD zapisują się automatycznie.", "AUTO-ZAPIS");
        } else {
            drawInfoCard(ctx, contentX, contentY + 48, "ANDOSIK CLIENT", "Wersja 0.1.0-alpha • Minecraft 1.21.4", "FABRIC");
            drawInfoCard(ctx, contentX, contentY + 126, "ROZWÓJ", "Dodajemy wyłącznie funkcje, które mają działające implementacje.", "W TRAKCIE");
        }

        ctx.fill(panelX + 14, panelY + panelH - 31, panelX + panelW - 14, panelY + panelH - 30, 0xFF38383C);
        ctx.drawText(textRenderer, "A  •  ANDOSIK", panelX + 19, panelY + panelH - 20, MUTED, false);
        ctx.drawText(textRenderer, category + "  /  CLIENT MENU", panelX + panelW - 145, panelY + panelH - 20, ACCENT, false);
    }

    private void drawBrand(DrawContext ctx) {
        int x = panelX + 17, y = panelY + 15;
        // Small custom crowned A mark.
        ctx.fill(x + 2, y + 4, x + 5, y + 9, ACCENT);
        ctx.fill(x + 7, y + 1, x + 10, y + 9, ACCENT);
        ctx.fill(x + 12, y + 4, x + 15, y + 9, ACCENT);
        ctx.fill(x + 4, y + 11, x + 13, y + 13, ACCENT);
        ctx.fill(x + 3, y - 3, x + 5, y + 1, ACCENT);
        ctx.fill(x + 8, y - 5, x + 10, y + 1, ACCENT);
        ctx.fill(x + 13, y - 3, x + 15, y + 1, ACCENT);
        ctx.fill(x + 3, y, x + 15, y + 2, ACCENT);
    }

    private void drawNav(DrawContext ctx, int x, int y, String id, String label, int mx, int my) {
        boolean selected = category.equals(id);
        boolean hover = mx >= x && mx <= x + 126 && my >= y && my <= y + 30;
        if (selected) ctx.fill(x, y, x + 126, y + 30, ACCENT_SOFT);
        else if (hover) ctx.fill(x, y, x + 126, y + 30, HOVER);
        if (selected) ctx.fill(x, y + 5, x + 3, y + 25, ACCENT);
        ctx.drawText(textRenderer, label, x + 13, y + 11, selected ? TEXT : MUTED, true);
    }

    private void drawHudCards(DrawContext ctx, int x, int y, int mx, int my) {
        String[] ids = {"FPS", "CPS", "COORDINATES", "PING", "CLOCK", "KEYSTROKES"};
        String[] names = {"FPS Counter", "CPS Counter", "Coordinates", "Ping", "Clock", "Keystrokes"};
        String[] desc = {"Liczba klatek na sekundę.", "Kliknięcia lewym przyciskiem myszy.", "Pozycja X, Y oraz Z gracza.", "Opóźnienie połączenia z serwerem.", "Aktualna godzina.", "Klawisze ruchu i skoku."};
        boolean[] enabled = {AndosikConfig.showFps, AndosikConfig.showCps, AndosikConfig.showCoordinates,
                AndosikConfig.showPing, AndosikConfig.showClock, AndosikConfig.showKeystrokes};
        int shown = 0;
        for (int i = 0; i < ids.length; i++) {
            if (!search.isEmpty() && !(names[i].toLowerCase().contains(search.toLowerCase())
                    || desc[i].toLowerCase().contains(search.toLowerCase()))) continue;
            int col = shown % 2, row = shown / 2;
            drawModule(ctx, x + col * 246, y + row * 77, names[i], desc[i], enabled[i], mx, my);
            shown++;
        }
        if (shown == 0) ctx.drawText(textRenderer, "Nie znaleziono modułów.", x, y + 12, MUTED, false);
    }

    private void drawModule(DrawContext ctx, int x, int y, String title, String description, boolean enabled, int mx, int my) {
        int w = 232, h = 67;
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + h;
        ctx.fill(x, y, x + w, y + h, hover ? HOVER : CARD);
        ctx.fill(x, y, x + 2, y + h, enabled ? ACCENT : 0xFF4A4A4E);
        ctx.drawText(textRenderer, title, x + 11, y + 10, TEXT, true);
        ctx.drawText(textRenderer, description, x + 11, y + 27, MUTED, false);
        ctx.drawText(textRenderer, "USTAWIENIA  ›", x + 11, y + 48, ACCENT, false);
        int sx = x + w - 49, sy = y + 39;
        ctx.fill(sx, sy, sx + 39, sy + 18, enabled ? 0xFF873333 : 0xFF454549);
        ctx.fill(enabled ? sx + 23 : sx + 3, sy + 3, enabled ? sx + 36 : sx + 16, sy + 15, enabled ? GREEN : 0xFFD8D8DA);
    }

    private void drawInfoCard(DrawContext ctx, int x, int y, String title, String description, String tag) {
        int right = panelX + panelW - 20;
        ctx.fill(x, y, right, y + 65, CARD);
        ctx.fill(x, y, x + 2, y + 65, ACCENT);
        ctx.drawText(textRenderer, title, x + 12, y + 11, TEXT, true);
        ctx.drawText(textRenderer, description, x + 12, y + 30, MUTED, false);
        ctx.drawText(textRenderer, tag, right - textRenderer.getWidth(tag) - 12, y + 11, ACCENT, true);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int sx = panelX + 13, sy = panelY + 80;
        if (mouseX >= sx && mouseX <= sx + 126) {
            if (mouseY >= sy && mouseY <= sy + 30) { category = "HUD"; return true; }
            if (mouseY >= sy + 39 && mouseY <= sy + 69) { category = "MOVEMENT"; return true; }
            if (mouseY >= sy + 78 && mouseY <= sy + 108) { category = "GENERAL"; return true; }
            if (mouseY >= sy + 117 && mouseY <= sy + 147) { category = "ABOUT"; return true; }
        }
        if (mouseX >= searchX && mouseX <= searchX + searchW && mouseY >= searchY && mouseY <= searchY + 25) return true;

        int contentX = panelX + 171, contentY = panelY + 81;
        if (category.equals("HUD")) {
            int bx = panelX + panelW - 132, by = contentY - 4;
            if (mouseX >= bx && mouseX <= bx + 112 && mouseY >= by && mouseY <= by + 25) {
                if (client != null) client.setScreen(new HudEditorScreen());
                return true;
            }
            String[] ids = {"FPS","CPS","COORDINATES","PING","CLOCK","KEYSTROKES"};
            boolean[] values = {AndosikConfig.showFps,AndosikConfig.showCps,AndosikConfig.showCoordinates,AndosikConfig.showPing,AndosikConfig.showClock,AndosikConfig.showKeystrokes};
            int shown = 0;
            for (int i = 0; i < ids.length; i++) {
                String[] names = {"FPS Counter","CPS Counter","Coordinates","Ping","Clock","Keystrokes"};
                String[] desc = {"Liczba klatek na sekundę.","Kliknięcia lewym przyciskiem myszy.","Pozycja X, Y oraz Z gracza.","Opóźnienie połączenia z serwerem.","Aktualna godzina.","Klawisze ruchu i skoku."};
                if (!search.isEmpty() && !(names[i].toLowerCase().contains(search.toLowerCase()) || desc[i].toLowerCase().contains(search.toLowerCase()))) continue;
                int x = contentX + (shown % 2) * 246, y = contentY + 45 + (shown / 2) * 77;
                shown++;
                if (mouseX < x || mouseX > x + 232 || mouseY < y || mouseY > y + 67) continue;
                if (mouseX < x + 174 && mouseY >= y + 42) { category = "CONFIG_" + ids[i]; return true; }
                switch (i) {
                    case 0 -> AndosikConfig.showFps = !values[i];
                    case 1 -> AndosikConfig.showCps = !values[i];
                    case 2 -> AndosikConfig.showCoordinates = !values[i];
                    case 3 -> AndosikConfig.showPing = !values[i];
                    case 4 -> AndosikConfig.showClock = !values[i];
                    case 5 -> AndosikConfig.showKeystrokes = !values[i];
                }
                AndosikConfig.save();
                return true;
            }
        }
        if (category.startsWith("CONFIG_")) {
            int x = contentX, y = contentY;
            if (mouseX >= x && mouseX <= x + 105 && mouseY >= y + 158 && mouseY <= y + 187) { category = "HUD"; return true; }
            if (mouseX >= x + 165 && mouseX <= x + 275 && mouseY >= y + 68 && mouseY <= y + 112) {
                switch (category.substring(7)) {
                    case "FPS" -> AndosikConfig.fpsLabel = !AndosikConfig.fpsLabel;
                    case "CPS" -> AndosikConfig.cpsLabel = !AndosikConfig.cpsLabel;
                    case "COORDINATES" -> AndosikConfig.coordinateDecimals = !AndosikConfig.coordinateDecimals;
                    case "PING" -> AndosikConfig.pingUnit = !AndosikConfig.pingUnit;
                    case "CLOCK" -> AndosikConfig.clock24Hour = !AndosikConfig.clock24Hour;
                    case "KEYSTROKES" -> AndosikConfig.keystrokesJump = !AndosikConfig.keystrokesJump;
                }
                AndosikConfig.save();
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (search.length() < 24 && !Character.isISOControl(chr)) { search += chr; return true; }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (!search.isEmpty()) { search = ""; return true; }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void drawModuleSettings(DrawContext ctx, int x, int y) {
        String id = category.substring(7);
        String title = switch (id) {
            case "FPS" -> "FPS COUNTER"; case "CPS" -> "CPS COUNTER";
            case "COORDINATES" -> "COORDINATES"; case "PING" -> "PING";
            case "CLOCK" -> "CLOCK"; case "KEYSTROKES" -> "KEYSTROKES";
            default -> "USTAWIENIA MODUŁU";
        };
        ctx.drawText(textRenderer, title, x, y, TEXT, true);
        ctx.fill(x, y + 34, panelX + panelW - 20, y + 145, CARD);
        ctx.drawText(textRenderer, "Ustawienia tego modułu", x + 12, y + 46, MUTED, false);
        String option = switch (id) {
            case "FPS" -> "Pokazuj etykietę FPS:"; case "CPS" -> "Pokazuj etykietę CPS:";
            case "COORDINATES" -> "Pokazuj miejsca po przecinku:"; case "PING" -> "Pokazuj jednostkę ms:";
            case "CLOCK" -> "Format 24-godzinny:"; case "KEYSTROKES" -> "Pokazuj klawisz skoku:";
            default -> "Brak dodatkowych opcji";
        };
        boolean value = switch (id) {
            case "FPS" -> AndosikConfig.fpsLabel; case "CPS" -> AndosikConfig.cpsLabel;
            case "COORDINATES" -> AndosikConfig.coordinateDecimals; case "PING" -> AndosikConfig.pingUnit;
            case "CLOCK" -> AndosikConfig.clock24Hour; case "KEYSTROKES" -> AndosikConfig.keystrokesJump;
            default -> false;
        };
        ctx.drawText(textRenderer, option, x + 12, y + 76, TEXT, false);
        ctx.drawText(textRenderer, value ? "WŁĄCZONE" : "WYŁĄCZONE", x + 12, y + 98, value ? GREEN : MUTED, true);
        ctx.fill(x + 170, y + 68, x + 265, y + 108, ACCENT_SOFT);
        ctx.drawText(textRenderer, value ? "ON  ✓" : "OFF", x + 190, y + 83, TEXT, true);
        ctx.fill(x, y + 158, x + 105, y + 187, ACCENT_SOFT);
        ctx.drawText(textRenderer, "<- WRÓĆ", x + 23, y + 169, TEXT, true);
        ctx.drawText(textRenderer, "Zmiany zapisują się automatycznie.", x + 118, y + 169, MUTED, false);
    }

    @Override
    public boolean shouldPause() { return false; }
}