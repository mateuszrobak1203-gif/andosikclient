package pl.andosik.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class AndosikScreen extends Screen {
    private static final int BG = 0xFF171719;
    private static final int PANEL = 0xFF222225;
    private static final int PANEL_HOVER = 0xFF303034;
    private static final int BLUE = 0xFFE34242;
    private static final int TEXT = 0xFFF5F5F5;
    private static final int MUTED = 0xFF9A9A9E;
    private static final int GREEN = 0xFFE35A5A;
    private String category = "HUD";
    private int panelX, panelY, panelW, panelH;

    public AndosikScreen() {
        super(Text.literal("Andosik Client"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Draw a simple dim overlay instead of Minecraft's blurred screen background.
        // This keeps the client menu and every label perfectly sharp.
        ctx.fill(0, 0, width, height, 0xD9000000);
        panelW = Math.min(650, width - 32);
        panelH = Math.min(390, height - 32);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, BG);
        ctx.fill(panelX, panelY, panelX + 3, panelY + panelH, BLUE);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 52, PANEL);
        // Original crowned A brand mark.
        ctx.fill(panelX + 17, panelY + 19, panelX + 21, panelY + 23, BLUE);
        ctx.fill(panelX + 21, panelY + 15, panelX + 25, panelY + 23, BLUE);
        ctx.fill(panelX + 25, panelY + 19, panelX + 29, panelY + 23, BLUE);
        ctx.fill(panelX + 20, panelY + 26, panelX + 26, panelY + 29, BLUE);
        ctx.drawText(textRenderer, "A", panelX + 20, panelY + 22, TEXT, true);
        ctx.fill(panelX + 20, panelY + 8, panelX + 22, panelY + 13, BLUE);
        ctx.fill(panelX + 24, panelY + 6, panelX + 26, panelY + 13, BLUE);
        ctx.fill(panelX + 28, panelY + 8, panelX + 30, panelY + 13, BLUE);
        ctx.fill(panelX + 20, panelY + 12, panelX + 30, panelY + 14, BLUE);
        ctx.drawText(textRenderer, "ANDOSIK CLIENT", panelX + 38, panelY + 12, TEXT, true);
        ctx.drawText(textRenderer, "1.21.4  •  FABRIC", panelX + 38, panelY + 27, MUTED, false);
        ctx.drawText(textRenderer, "ESC  ZAMKNIJ", panelX + panelW - 88, panelY + 21, MUTED, false);

        int sideX = panelX + 12;
        int sideY = panelY + 68;
        ctx.drawText(textRenderer, "MENU", sideX + 10, sideY - 13, MUTED, false);
        drawNav(ctx, sideX, sideY, "HUD", "HUD", mouseX, mouseY);
        drawNav(ctx, sideX, sideY + 38, "GENERAL", "OGÓLNE", mouseX, mouseY);
        drawNav(ctx, sideX, sideY + 76, "ABOUT", "O KLIENCIE", mouseX, mouseY);

        int contentX = panelX + 158;
        int contentY = panelY + 70;
        ctx.drawText(textRenderer, category.equals("HUD") ? "HUD & WIDGETS" :
                category.equals("GENERAL") ? "USTAWIENIA" : "O ANDOSIK CLIENT", contentX, contentY, TEXT, true);
        ctx.drawText(textRenderer, category.equals("HUD") ? "Włączaj i wyłączaj elementy wyświetlane podczas gry." :
                category.equals("GENERAL") ? "Podstawowe ustawienia klienta." : "Niezależny klient Fabric dla Minecraft 1.21.4.",
                contentX, contentY + 16, MUTED, false);

        if (category.equals("HUD")) {
            int bx = panelX + panelW - 132;
            int by = contentY - 5;
            boolean hover = mouseX >= bx && mouseX <= bx + 112 && mouseY >= by && mouseY <= by + 24;
            ctx.fill(bx, by, bx + 112, by + 24, hover ? 0xFFB93636 : 0xFF3B2426);
            ctx.drawCenteredTextWithShadow(textRenderer, "EDYTOR HUD", bx + 56, by + 8, TEXT);
        }

        if (category.startsWith("CONFIG_")) {
            drawModuleSettings(ctx, contentX, contentY, mouseX, mouseY);
        } else if (category.equals("HUD")) {
            int cardY = contentY + 43;
            drawModule(ctx, contentX, cardY, "FPS Counter", "Wyświetla aktualną liczbę klatek na sekundę.", AndosikConfig.showFps, mouseX, mouseY);
            drawModule(ctx, contentX + 238, cardY, "CPS Counter", "Liczy kliknięcia lewym przyciskiem.", AndosikConfig.showCps, mouseX, mouseY);
            drawModule(ctx, contentX, cardY + 76, "Coordinates", "Pokazuje pozycję X, Y i Z.", AndosikConfig.showCoordinates, mouseX, mouseY);
            drawModule(ctx, contentX + 238, cardY + 76, "Ping", "Pokazuje opóźnienie połączenia.", AndosikConfig.showPing, mouseX, mouseY);
            drawModule(ctx, contentX, cardY + 152, "Clock", "Wyświetla lokalną godzinę.", AndosikConfig.showClock, mouseX, mouseY);
            drawModule(ctx, contentX + 238, cardY + 152, "Keystrokes", "Pokazuje klawisze WASD i skoku.", AndosikConfig.showKeystrokes, mouseX, mouseY);
        } else if (category.equals("GENERAL")) {
            ctx.fill(contentX, contentY + 45, panelX + panelW - 18, contentY + 108, PANEL);
            ctx.drawText(textRenderer, "Otwieranie menu", contentX + 12, contentY + 58, TEXT, true);
            ctx.drawText(textRenderer, "Zmień klawisz w Opcje → Sterowanie → Andosik Client.", contentX + 12, contentY + 77, MUTED, false);
            ctx.drawText(textRenderer, "Domyślny klawisz menu: P", contentX + 12, contentY + 93, BLUE, false);
            ctx.fill(contentX, contentY + 120, panelX + panelW - 18, contentY + 190, PANEL);
            ctx.drawText(textRenderer, "ZOOM", contentX + 12, contentY + 132, TEXT, true);
            ctx.drawText(textRenderer, "Przytrzymaj C, aby przybliżyć obraz.", contentX + 12, contentY + 149, MUTED, false);
            ctx.drawText(textRenderer, "TOGGLE SPRINT", contentX + 12, contentY + 169, TEXT, true);
            ctx.drawText(textRenderer, "Naciśnij G, aby włączyć lub wyłączyć sprint.", contentX + 12, contentY + 184, MUTED, false);
        } else {
            ctx.fill(contentX, contentY + 45, panelX + panelW - 18, contentY + 130, PANEL);
            ctx.drawText(textRenderer, "ANDOSIK CLIENT", contentX + 12, contentY + 58, TEXT, true);
            ctx.drawText(textRenderer, "Wersja 0.1.0-alpha", contentX + 12, contentY + 78, MUTED, false);
            ctx.drawText(textRenderer, "Projekt rozwijany na Fabric 1.21.4.", contentX + 12, contentY + 96, MUTED, false);
            ctx.drawText(textRenderer, "Moduły są dodawane po implementacji i testach.", contentX + 12, contentY + 113, MUTED, false);
        }

        ctx.fill(panelX + 12, panelY + panelH - 29, panelX + panelW - 12, panelY + panelH - 28, 0xFF38383C);
        ctx.drawText(textRenderer, "ANDOSIK  •  CLIENT", panelX + 18, panelY + panelH - 19, MUTED, false);
        ctx.drawText(textRenderer, "DARK  /  RED", panelX + panelW - 92, panelY + panelH - 19, BLUE, false);
        // Intentionally do not call super.render(): vanilla Screen rendering
        // draws the background blur over this custom menu in this Minecraft version.
    }

    private void drawNav(DrawContext ctx, int x, int y, String id, String label, int mx, int my) {
        boolean selected = category.equals(id);
        boolean hover = mx >= x && mx <= x + 130 && my >= y && my <= y + 29;
        if (selected) ctx.fill(x, y, x + 130, y + 29, 0xFF3B2426);
        else if (hover) ctx.fill(x, y, x + 130, y + 29, PANEL_HOVER);
        if (selected) ctx.fill(x, y + 4, x + 3, y + 25, BLUE);
        ctx.drawText(textRenderer, label, x + 12, y + 10, selected ? TEXT : MUTED, true);
    }

    private void drawModule(DrawContext ctx, int x, int y, String title, String description, boolean enabled, int mx, int my) {
        int w = 222, h = 65;
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + h;
        ctx.fill(x, y, x + w, y + h, hover ? PANEL_HOVER : PANEL);
        ctx.drawText(textRenderer, title, x + 10, y + 10, TEXT, true);
        ctx.drawText(textRenderer, description, x + 10, y + 27, MUTED, false);
        ctx.drawText(textRenderer, "USTAWIENIA  ->", x + 10, y + 47, BLUE, false);
        int sx = x + w - 52, sy = y + 42;
        ctx.fill(sx, sy, sx + 42, sy + 18, enabled ? 0xFF8F3030 : 0xFF454549);
        ctx.fill(enabled ? sx + 25 : sx + 3, sy + 3, enabled ? sx + 39 : sx + 17, sy + 15, enabled ? GREEN : 0xFFD8D8DA);
        ctx.drawText(textRenderer, enabled ? "ON" : "OFF", x + w - 88, y + 46, enabled ? GREEN : MUTED, true);
    }

    private void drawModuleSettings(DrawContext ctx, int x, int y, int mx, int my) {
        String id = category.substring("CONFIG_".length());
        String title = switch (id) {
            case "FPS" -> "FPS COUNTER"; case "CPS" -> "CPS COUNTER";
            case "COORDINATES" -> "COORDINATES"; case "PING" -> "PING";
            case "CLOCK" -> "CLOCK"; case "KEYSTROKES" -> "KEYSTROKES";
            default -> "USTAWIENIA MODUŁU";
        };
        ctx.drawText(textRenderer, title, x, y, TEXT, true);
        ctx.fill(x, y + 34, panelX + panelW - 18, y + 145, PANEL);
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
        ctx.fill(x + 170, y + 68, x + 265, y + 108, 0xFF3B2426);
        ctx.drawText(textRenderer, value ? "ON  ✓" : "OFF", x + 190, y + 83, TEXT, true);
        ctx.fill(x, y + 158, x + 105, y + 187, 0xFF3B2426);
        ctx.drawText(textRenderer, "<- WRÓĆ", x + 23, y + 169, TEXT, true);
        ctx.drawText(textRenderer, "Zmiany zapisują się automatycznie.", x + 118, y + 169, MUTED, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int sx = panelX + 12, sy = panelY + 68;
        if (mouseX >= sx && mouseX <= sx + 130) {
            if (mouseY >= sy && mouseY <= sy + 29) category = "HUD";
            else if (mouseY >= sy + 38 && mouseY <= sy + 67) category = "GENERAL";
            else if (mouseY >= sy + 76 && mouseY <= sy + 105) category = "ABOUT";
        }
        if (category.startsWith("CONFIG_")) {
            int x = panelX + 158, y = panelY + 70;
            if (mouseX >= x && mouseX <= x + 105 && mouseY >= y + 158 && mouseY <= y + 187) { category = "HUD"; return true; }
            if (mouseX >= x + 165 && mouseX <= x + 275 && mouseY >= y + 68 && mouseY <= y + 112) {
                switch (category.substring("CONFIG_".length())) {
                    case "FPS" -> AndosikConfig.fpsLabel = !AndosikConfig.fpsLabel;
                    case "CPS" -> AndosikConfig.cpsLabel = !AndosikConfig.cpsLabel;
                    case "COORDINATES" -> AndosikConfig.coordinateDecimals = !AndosikConfig.coordinateDecimals;
                    case "PING" -> AndosikConfig.pingUnit = !AndosikConfig.pingUnit;
                    case "CLOCK" -> AndosikConfig.clock24Hour = !AndosikConfig.clock24Hour;
                    case "KEYSTROKES" -> AndosikConfig.keystrokesJump = !AndosikConfig.keystrokesJump;
                }
                AndosikConfig.save(); return true;
            }
            return true;
        }
        if (category.equals("HUD")) {
            int bx = panelX + panelW - 132;
            int by = panelY + 70 - 5;
            if (mouseX >= bx && mouseX <= bx + 112 && mouseY >= by && mouseY <= by + 24) {
                if (client != null) client.setScreen(new HudEditorScreen());
                return true;
            }
            int x = panelX + 158, y = panelY + 70 + 43;
            String[] ids = {"FPS","CPS","COORDINATES","PING","CLOCK","KEYSTROKES"};
            int[] xs = {x,x+238,x,x+238,x,x+238};
            int[] ys = {y,y,y+76,y+76,y+152,y+152};
            boolean[] values = {AndosikConfig.showFps,AndosikConfig.showCps,AndosikConfig.showCoordinates,AndosikConfig.showPing,AndosikConfig.showClock,AndosikConfig.showKeystrokes};
            for (int i=0;i<ids.length;i++) {
                if (mouseX >= xs[i] && mouseX <= xs[i]+222 && mouseY >= ys[i] && mouseY <= ys[i]+65) {
                    if (mouseX < xs[i]+150 && mouseY >= ys[i]+40) { category = "CONFIG_" + ids[i]; return true; }
                    switch (i) {
                        case 0 -> AndosikConfig.showFps = !values[i]; case 1 -> AndosikConfig.showCps = !values[i];
                        case 2 -> AndosikConfig.showCoordinates = !values[i]; case 3 -> AndosikConfig.showPing = !values[i];
                        case 4 -> AndosikConfig.showClock = !values[i]; case 5 -> AndosikConfig.showKeystrokes = !values[i];
                    }
                    AndosikConfig.save(); return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
        return true;
    }

    private boolean hit(double mx, double my, int x, int y) {
        return mx >= x && mx <= x + 222 && my >= y && my <= y + 65;
    }
}