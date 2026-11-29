package pl.andosik.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Drag-and-drop editor for every built-in Andosik HUD widget. */
public class HudEditorScreen extends Screen {
    private static final String[] IDS = {"BRAND", "FPS", "CPS", "COORDINATES", "PING", "CLOCK", "KEYSTROKES"};
    private static final String[] LABELS = {"ANDOSIK CLIENT", "FPS: 144", "CPS: 8", "XYZ: 120 / 64 / -230", "PING: 24 ms", "TIME: 21:34", "WASD + JUMP"};
    private final int[] xs = new int[IDS.length];
    private final int[] ys = new int[IDS.length];
    private int selected = -1;
    private double offsetX, offsetY;

    public HudEditorScreen() { super(Text.literal("Andosik HUD Editor")); }

    @Override
    protected void init() {
        int right = Math.max(8, width - 104);
        int[] defaultX = {8, 8, 8, 8, 8, 8, right};
        int[] defaultY = {8, 21, 33, 45, 57, 69, 18};
        int[] savedX = {AndosikConfig.brandX, AndosikConfig.fpsX, AndosikConfig.cpsX,
                AndosikConfig.coordinatesX, AndosikConfig.pingX, AndosikConfig.clockX, AndosikConfig.keystrokesX};
        int[] savedY = {AndosikConfig.brandY, AndosikConfig.fpsY, AndosikConfig.cpsY,
                AndosikConfig.coordinatesY, AndosikConfig.pingY, AndosikConfig.clockY, AndosikConfig.keystrokesY};
        for (int i = 0; i < IDS.length; i++) {
            xs[i] = savedX[i] < 0 ? defaultX[i] : savedX[i];
            ys[i] = savedY[i] < 0 ? defaultY[i] : savedY[i];
            clamp(i);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xE6050A12);
        ctx.drawCenteredTextWithShadow(textRenderer, "ANDOSIK  •  HUD EDITOR", width / 2, 18, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "PRZECIĄGAJ KAŻDY ELEMENT OSOBNO — POZYCJE ZAPISUJĄ SIĘ AUTOMATYCZNIE", width / 2, 36, 0xFFFF7777);
        for (int x = 0; x < width; x += 20) ctx.fill(x, 60, x + 1, height - 34, 0x183E3030);
        for (int y = 60; y < height - 34; y += 20) ctx.fill(0, y, width, y + 1, 0x183E3030);

        for (int i = 0; i < IDS.length; i++) {
            if (i == 6) drawKeysPreview(ctx, i);
            else drawWidget(ctx, i);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "ZŁAP ELEMENT LEWYM PRZYCISKIEM MYSZY I PRZENIEŚ W DOWOLNE MIEJSCE", width / 2, height - 24, 0xFFF0F0F0);
        ctx.drawTextWithShadow(textRenderer, "ESC  •  POWRÓT DO GRY", 12, 12, 0xFFB8B8BC);
        if (selected >= 0) ctx.drawCenteredTextWithShadow(textRenderer, "Przesuwasz: " + LABELS[selected], width / 2, 53, 0xFFFF7777);
    }

    private void drawWidget(DrawContext ctx, int i) {
        String label = LABELS[i];
        int w = Math.max(58, textRenderer.getWidth(label) + 12);
        int h = 20;
        boolean active = i == selected;
        ctx.fill(xs[i], ys[i], xs[i] + w, ys[i] + h, active ? 0xFF793333 : 0xE0222225);
        ctx.fill(xs[i], ys[i], xs[i] + w, ys[i] + 2, 0xFFE34242);
        ctx.drawTextWithShadow(textRenderer, label, xs[i] + 6, ys[i] + 6, i == 0 ? 0xFFFF7777 : 0xFFFFFFFF);
    }

    private void drawKeysPreview(DrawContext ctx, int i) {
        int x = xs[i], y = ys[i];
        drawKey(ctx, "W", x + 20, y);
        drawKey(ctx, "A", x, y + 18);
        drawKey(ctx, "S", x + 20, y + 18);
        drawKey(ctx, "D", x + 40, y + 18);
        if (AndosikConfig.keystrokesJump) drawKey(ctx, "JUMP", x, y + 36);
        if (i == selected) ctx.drawTextWithShadow(textRenderer, "WASD + JUMP", x, y + 54, 0xFFFF7777);
    }

    private void drawKey(DrawContext ctx, String label, int x, int y) {
        int w = label.length() > 1 ? 60 : 18;
        ctx.fill(x, y, x + w, y + 16, 0xE0222225);
        ctx.fill(x, y, x + w, y + 2, 0xFFE34242);
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 4, 0xFFFFFFFF);
    }

    private int widgetWidth(int i) {
        if (i == 6) return 80;
        return Math.max(58, textRenderer.getWidth(LABELS[i]) + 12);
    }

    private int widgetHeight(int i) { return i == 6 ? (AndosikConfig.keystrokesJump ? 52 : 34) : 20; }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = IDS.length - 1; i >= 0; i--) {
                if (mouseX >= xs[i] && mouseX <= xs[i] + widgetWidth(i)
                        && mouseY >= ys[i] && mouseY <= ys[i] + widgetHeight(i)) {
                    selected = i;
                    offsetX = mouseX - xs[i];
                    offsetY = mouseY - ys[i];
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (selected >= 0 && button == 0) {
            xs[selected] = (int) (mouseX - offsetX);
            ys[selected] = (int) (mouseY - offsetY);
            clamp(selected);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && selected >= 0) {
            savePosition(selected);
            selected = -1;
            AndosikConfig.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void savePosition(int i) {
        switch (i) {
            case 0 -> { AndosikConfig.brandX = xs[i]; AndosikConfig.brandY = ys[i]; }
            case 1 -> { AndosikConfig.fpsX = xs[i]; AndosikConfig.fpsY = ys[i]; }
            case 2 -> { AndosikConfig.cpsX = xs[i]; AndosikConfig.cpsY = ys[i]; }
            case 3 -> { AndosikConfig.coordinatesX = xs[i]; AndosikConfig.coordinatesY = ys[i]; }
            case 4 -> { AndosikConfig.pingX = xs[i]; AndosikConfig.pingY = ys[i]; }
            case 5 -> { AndosikConfig.clockX = xs[i]; AndosikConfig.clockY = ys[i]; }
            case 6 -> { AndosikConfig.keystrokesX = xs[i]; AndosikConfig.keystrokesY = ys[i]; }
        }
    }

    private void clamp(int i) {
        xs[i] = Math.max(2, Math.min(xs[i], Math.max(2, width - widgetWidth(i) - 2)));
        ys[i] = Math.max(62, Math.min(ys[i], Math.max(62, height - widgetHeight(i) - 36)));
    }

    @Override
    public boolean shouldPause() { return false; }
}
