package pl.andosik.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class AndosikScreen extends Screen {
    public AndosikScreen() {
        super(Text.literal("Andosik Client"));
    }

    @Override
    protected void init() {
        int panelWidth = 310;
        int panelHeight = 255;
        int x = (width - panelWidth) / 2;
        int y = (height - panelHeight) / 2;
        int buttonX = x + 12;
        int buttonWidth = panelWidth - 24;
        int buttonY = y + 48;

        addDrawableChild(toggleButton(buttonX, buttonY, buttonWidth, "FPS HUD", () -> AndosikConfig.showFps = !AndosikConfig.showFps));
        addDrawableChild(toggleButton(buttonX, buttonY + 27, buttonWidth, "Coordinates HUD", () -> AndosikConfig.showCoordinates = !AndosikConfig.showCoordinates));
        addDrawableChild(toggleButton(buttonX, buttonY + 54, buttonWidth, "CPS HUD", () -> AndosikConfig.showCps = !AndosikConfig.showCps));
        addDrawableChild(toggleButton(buttonX, buttonY + 81, buttonWidth, "Ping HUD", () -> AndosikConfig.showPing = !AndosikConfig.showPing));
        addDrawableChild(toggleButton(buttonX, buttonY + 108, buttonWidth, "Clock HUD", () -> AndosikConfig.showClock = !AndosikConfig.showClock));
        addDrawableChild(toggleButton(buttonX, buttonY + 135, buttonWidth, "Keystrokes HUD", () -> AndosikConfig.showKeystrokes = !AndosikConfig.showKeystrokes));
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button -> close())
                .dimensions(buttonX, buttonY + 174, buttonWidth, 20).build());
    }

    private ButtonWidget toggleButton(int x, int y, int width, String name, Runnable toggle) {
        return ButtonWidget.builder(toggleLabel(name), button -> {
            toggle.run();
            AndosikConfig.save();
            if (client != null) client.setScreen(new AndosikScreen());
        }).dimensions(x, y, width, 20).build();
    }

    private Text toggleLabel(String name) {
        boolean enabled = switch (name) {
            case "FPS HUD" -> AndosikConfig.showFps;
            case "Coordinates HUD" -> AndosikConfig.showCoordinates;
            case "CPS HUD" -> AndosikConfig.showCps;
            case "Ping HUD" -> AndosikConfig.showPing;
            case "Clock HUD" -> AndosikConfig.showClock;
            case "Keystrokes HUD" -> AndosikConfig.showKeystrokes;
            default -> false;
        };
        return Text.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        int w = 310;
        int h = 255;
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        ctx.fill(x, y, x + w, y + h, 0xE5101725);
        ctx.fill(x, y, x + w, y + 32, 0xFF1677D2);
        ctx.drawText(textRenderer, "ANDOSIK CLIENT", x + 12, y + 11, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "HUD SETTINGS", x + 12, y + 38, 0xFF75B9FF, true);
        super.render(ctx, mouseX, mouseY, delta);
    }
}