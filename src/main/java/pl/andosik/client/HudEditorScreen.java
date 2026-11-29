package pl.andosik.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Simple in-game editor for positioning the WASD/JUMP widget. */
public class HudEditorScreen extends Screen {
    private int widgetX;
    private int widgetY;
    private boolean dragging;
    private double dragOffsetX;
    private double dragOffsetY;

    public HudEditorScreen() {
        super(Text.literal("Andosik HUD Editor"));
    }

    @Override
    protected void init() {
        widgetX = AndosikConfig.keystrokesX < 0 ? Math.max(4, width - 86) : AndosikConfig.keystrokesX;
        widgetY = AndosikConfig.keystrokesY;
        clampPosition();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x99050A12);
        ctx.drawCenteredTextWithShadow(textRenderer, "EDYTOR HUD", width / 2, 22, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "PRZECIĄGNIJ MODUŁ WASD + JUMP W DOWOLNE MIEJSCE", width / 2, 40, 0xFF75B9FF);

        // A subtle grid makes alignment easier.
        for (int x = 0; x < width; x += 20) ctx.fill(x, 65, x + 1, height - 35, 0x182F80C8);
        for (int y = 65; y < height - 35; y += 20) ctx.fill(0, y, width, y + 1, 0x182F80C8);

        drawKey(ctx, "W", widgetX + 20, widgetY);
        drawKey(ctx, "A", widgetX, widgetY + 18);
        drawKey(ctx, "S", widgetX + 20, widgetY + 18);
        drawKey(ctx, "D", widgetX + 40, widgetY + 18);
        if (AndosikConfig.keystrokesJump) drawKey(ctx, "JUMP", widgetX, widgetY + 36);

        ctx.drawCenteredTextWithShadow(textRenderer, "ZŁAP I PRZECIĄGNIJ  •  ZAPIS AUTOMATYCZNY PO PUSZCZENIU", width / 2, height - 27, 0xFFE7EEF8);
        ctx.drawTextWithShadow(textRenderer, "ESC  •  ZAMKNIJ", 12, 12, 0xFFB8C7D9);
    }

    private void drawKey(DrawContext ctx, String label, int x, int y) {
        int w = label.length() > 1 ? 60 : 18;
        ctx.fill(x, y, x + w, y + 16, 0xE0172638);
        ctx.fill(x, y, x + w, y + 2, 0xFF2388E8);
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 4, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= widgetX - 4 && mouseX <= widgetX + 86
                && mouseY >= widgetY - 4 && mouseY <= widgetY + 56) {
            dragging = true;
            dragOffsetX = mouseX - widgetX;
            dragOffsetY = mouseY - widgetY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging && button == 0) {
            widgetX = (int) (mouseX - dragOffsetX);
            widgetY = (int) (mouseY - dragOffsetY);
            clampPosition();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && dragging) {
            dragging = false;
            AndosikConfig.keystrokesX = widgetX;
            AndosikConfig.keystrokesY = widgetY;
            AndosikConfig.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void clampPosition() {
        widgetX = Math.max(2, Math.min(widgetX, width - 84));
        widgetY = Math.max(2, Math.min(widgetY, height - 54));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
