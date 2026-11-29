package pl.andosik.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AndosikClient implements ClientModInitializer {
    private static KeyBinding openMenu;
    private static KeyBinding zoomKey;
    private static KeyBinding toggleSprintKey;
    private static boolean toggleSprintEnabled;
    private static boolean zoomWasActive;
    private static int previousFov = 70;
    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static boolean leftMouseWasDown;

    @Override
    public void onInitializeClient() {
        AndosikConfig.load();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.andosikclient.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, "category.andosikclient"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.andosikclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.andosikclient"));
        toggleSprintKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.andosikclient.togglesprint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.andosikclient"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.player != null && client.currentScreen == null) client.setScreen(new AndosikScreen());
            }
            while (toggleSprintKey.wasPressed()) toggleSprintEnabled = !toggleSprintEnabled;
            if (client.player != null && client.currentScreen == null) {
                if (toggleSprintEnabled) client.player.setSprinting(client.player.forwardSpeed > 0.0F);
                boolean zoomActive = zoomKey.isPressed();
                if (zoomActive && !zoomWasActive) {
                    previousFov = client.options.getFov().getValue();
                    client.options.getFov().setValue(30);
                } else if (!zoomActive && zoomWasActive) client.options.getFov().setValue(previousFov);
                zoomWasActive = zoomActive;
                boolean leftDown = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
                if (leftDown && !leftMouseWasDown) leftClicks.addLast(System.currentTimeMillis());
                leftMouseWasDown = leftDown;
            } else {
                if (zoomWasActive) client.options.getFov().setValue(previousFov);
                zoomWasActive = false;
                leftMouseWasDown = false;
            }
            long cutoff = System.currentTimeMillis() - 1000L;
            while (!leftClicks.isEmpty() && leftClicks.peekFirst() < cutoff) leftClicks.removeFirst();
        });

        HudRenderCallback.EVENT.register((DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) -> renderHud(context));
    }

    private static void renderHud(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int white = 0xFFFFFFFF;
        int blue = 0xFF75B9FF;
        int sw = mc.getWindow().getScaledWidth();

        if (AndosikConfig.brandX >= 0 || AndosikConfig.brandY >= 0) {
            drawText(context, mc, "ANDOSIK CLIENT", posX(AndosikConfig.brandX, 8), posY(AndosikConfig.brandY, 8), blue);
        } else {
            drawText(context, mc, "ANDOSIK CLIENT", 8, 8, blue);
        }

        int defaultY = 21;
        if (AndosikConfig.showFps) {
            String s = (AndosikConfig.fpsLabel ? "FPS: " : "") + mc.getCurrentFps();
            drawText(context, mc, s, posX(AndosikConfig.fpsX, 8), posY(AndosikConfig.fpsY, defaultY), white);
            defaultY += 12;
        }
        if (AndosikConfig.showCps) {
            String s = (AndosikConfig.cpsLabel ? "CPS: " : "") + leftClicks.size();
            drawText(context, mc, s, posX(AndosikConfig.cpsX, 8), posY(AndosikConfig.cpsY, defaultY), white);
            defaultY += 12;
        }
        if (AndosikConfig.showCoordinates) {
            String s = AndosikConfig.coordinateDecimals
                    ? String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ())
                    : String.format(java.util.Locale.ROOT, "XYZ: %d / %d / %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());
            drawText(context, mc, s, posX(AndosikConfig.coordinatesX, 8), posY(AndosikConfig.coordinatesY, defaultY), white);
            defaultY += 12;
        }
        var entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        if (AndosikConfig.showPing && entry != null) {
            String s = "PING: " + entry.getLatency() + (AndosikConfig.pingUnit ? " ms" : "");
            drawText(context, mc, s, posX(AndosikConfig.pingX, 8), posY(AndosikConfig.pingY, defaultY), white);
            defaultY += 12;
        }
        if (AndosikConfig.showClock) {
            String s = "TIME: " + LocalTime.now().format(DateTimeFormatter.ofPattern(AndosikConfig.clock24Hour ? "HH:mm" : "hh:mm a"));
            drawText(context, mc, s, posX(AndosikConfig.clockX, 8), posY(AndosikConfig.clockY, defaultY), white);
        }

        int rightX = sw - 112;
        int rightY = AndosikConfig.showArmor ? 62 : 8;
        if (AndosikConfig.showDirection) {
            float yaw = mc.player.getYaw();
            int dir = ((int) Math.floor(yaw / 90.0F + 0.5F)) & 3;
            String[] directions = {"S", "W", "N", "E"};
            drawText(context, mc, "DIR: " + directions[dir], rightX, rightY, white);
            rightY += 13;
        }
        if (AndosikConfig.showSpeed) {
            double speed = mc.player.getVelocity().horizontalLength() * 20.0;
            drawText(context, mc, String.format(java.util.Locale.ROOT, "SPEED: %.2f m/s", speed), rightX, rightY, white);
            rightY += 13;
        }
        if (AndosikConfig.showDurability) {
            var held = mc.player.getMainHandStack();
            if (!held.isEmpty() && held.isDamageable()) {
                int remaining = held.getMaxDamage() - held.getDamage();
                drawText(context, mc, "DURABILITY: " + remaining + "/" + held.getMaxDamage(), rightX, rightY, white);
                rightY += 13;
            }
        }
        if (AndosikConfig.showItemCount) {
            var held = mc.player.getMainHandStack();
            drawText(context, mc, "ITEMS: " + held.getCount(), rightX, rightY, white);
        }
        if (AndosikConfig.showArmor) {
            int armorY = 8;
            for (int slot = 3; slot >= 0; slot--) {
                var armor = mc.player.getInventory().getArmorStack(slot);
                if (!armor.isEmpty()) {
                    String armorText = armor.getName().getString();
                    if (armor.isDamageable()) {
                        int remaining = armor.getMaxDamage() - armor.getDamage();
                        armorText += "  " + remaining + "/" + armor.getMaxDamage();
                    }
                    int textWidth = mc.textRenderer.getWidth(armorText);
                    drawText(context, mc, armorText, sw - textWidth - 8, armorY, white);
                    armorY += 12;
                }
            }
        }
        if (AndosikConfig.showCrosshair && !mc.options.hudHidden) {
            int cx = mc.getWindow().getScaledWidth() / 2;
            int cy = mc.getWindow().getScaledHeight() / 2;
            context.fill(cx - 5, cy, cx - 2, cy + 1, 0xFFFFFFFF);
            context.fill(cx + 2, cy, cx + 5, cy + 1, 0xFFFFFFFF);
            context.fill(cx, cy - 5, cx + 1, cy - 2, 0xFFFFFFFF);
            context.fill(cx, cy + 2, cx + 1, cy + 5, 0xFFFFFFFF);
        }

        if (AndosikConfig.showKeystrokes) {
            int kx = AndosikConfig.keystrokesX < 0 ? sw - 86 : AndosikConfig.keystrokesX;
            int ky = AndosikConfig.keystrokesY;
            drawKey(context, mc, "W", mc.options.forwardKey, kx + 20, ky);
            drawKey(context, mc, "A", mc.options.leftKey, kx, ky + 18);
            drawKey(context, mc, "S", mc.options.backKey, kx + 20, ky + 18);
            drawKey(context, mc, "D", mc.options.rightKey, kx + 40, ky + 18);
            if (AndosikConfig.keystrokesJump) drawKey(context, mc, "JUMP", mc.options.jumpKey, kx, ky + 36);
        }
    }

    private static int posX(int saved, int fallback) { return saved < 0 ? fallback : saved; }
    private static int posY(int saved, int fallback) { return saved < 0 ? fallback : saved; }

    private static void drawText(DrawContext context, MinecraftClient mc, String text, int x, int y, int color) {
        context.drawText(mc.textRenderer, Text.literal(text), x, y, color, true);
    }

    private static void drawKey(DrawContext context, MinecraftClient mc, String label, KeyBinding key, int x, int y) {
        int background = key.isPressed() ? 0xFF1677D2 : 0xB0101725;
        int width = label.length() > 1 ? 60 : 18;
        context.fill(x, y, x + width, y + 16, background);
        int textWidth = mc.textRenderer.getWidth(label);
        context.drawText(mc.textRenderer, label, x + (width - textWidth) / 2, y + 4, 0xFFFFFFFF, true);
    }
}
