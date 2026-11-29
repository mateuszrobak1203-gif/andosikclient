package pl.andosik.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class AndosikScreen extends Screen {
    public AndosikScreen() { super(Text.literal("Andosik Client")); }
    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        int w = 300, h = 210, x = (width-w)/2, y = (height-h)/2;
        ctx.fill(x, y, x+w, y+h, 0xE5101725);
        ctx.fill(x, y, x+w, y+28, 0xFF1677D2);
        ctx.drawText(textRenderer, "Andosik Client  |  A crowned logo planned", x+10, y+9, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "PvP", x+12, y+42, 0xFF75B9FF, true);
        ctx.drawText(textRenderer, "Player Health Indicator     [planned]", x+12, y+60, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "Combo Counter              [planned]", x+12, y+76, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "Hit Color                  [planned]", x+12, y+92, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "Damage Indicator           [planned]", x+12, y+108, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "Keystrokes / CPS           [planned]", x+12, y+124, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "HUD Editor / Voice Chat    [planned]", x+12, y+140, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "Starter GUI - Shift + P", x+12, y+178, 0xFF75B9FF, true);
        super.render(ctx, mouseX, mouseY, delta);
    }
}
