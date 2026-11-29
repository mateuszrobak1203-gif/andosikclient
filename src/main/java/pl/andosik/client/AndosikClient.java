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
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new AndosikScreen());
                }
            }
            while (toggleSprintKey.wasPressed()) {
                toggleSprintEnabled = !toggleSprintEnabled;
            }
            if (client.player != null && client.currentScreen == null) {
                if (toggleSprintEnabled) {
                    client.player.setSprinting(client.player.forwardSpeed > 0.0F);
                }
                boolean zoomActive = zoomKey.isPressed();
                if (zoomActive && !zoomWasActive) {
                    previousFov = client.options.getFov().getValue();
                    client.options.getFov().setValue(30);
                } else if (!zoomActive && zoomWasActive) {
                    client.options.getFov().setValue(previousFov);
                }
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

        HudRenderCallback.EVENT.register((DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;

            int x = 8;
            int y = 8;
            int white = 0xFFFFFFFF;
            int blue = 0xFF75B9FF;
            context.drawText(mc.textRenderer, Text.literal("ANDOSIK CLIENT"), x, y, blue, true);
            y += 13;

            if (AndosikConfig.showFps) {
                context.drawText(mc.textRenderer, Text.literal((AndosikConfig.fpsLabel ? "FPS: " : "") + mc.getCurrentFps()), x, y, white, true);
                y += 12;
            }
            if (AndosikConfig.showCps) {
                context.drawText(mc.textRenderer, Text.literal((AndosikConfig.cpsLabel ? "CPS: " : "") + leftClicks.size()), x, y, white, true);
                y += 12;
            }
            if (AndosikConfig.showCoordinates) {
                String coords = AndosikConfig.coordinateDecimals ? String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                        mc.player.getX(), mc.player.getY(), mc.player.getZ()) : String.format(java.util.Locale.ROOT, "XYZ: %d / %d / %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());
                context.drawText(mc.textRenderer, Text.literal(coords), x, y, white, true);
                y += 12;
            }
            if (AndosikConfig.showPing) {
                var entry = mc.getNetworkHandler() == null ? null
                        : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) {
                    context.drawText(mc.textRenderer, Text.literal("PING: " + entry.getLatency() + (AndosikConfig.pingUnit ? " ms" : "")), x, y, white, true);
                    y += 12;
                }
            }
            if (AndosikConfig.showClock) {
                context.drawText(mc.textRenderer, Text.literal("TIME: " + LocalTime.now().format(DateTimeFormatter.ofPattern(AndosikConfig.clock24Hour ? "HH:mm" : "hh:mm a"))), x, y, white, true);
            }

            if (AndosikConfig.showKeystrokes) {
                int kx = AndosikConfig.keystrokesX < 0
                        ? mc.getWindow().getScaledWidth() - 86 : AndosikConfig.keystrokesX;
                int ky = AndosikConfig.keystrokesY;
                drawKey(context, mc, "W", mc.options.forwardKey, kx + 20, ky);
                drawKey(context, mc, "A", mc.options.leftKey, kx, ky + 18);
                drawKey(context, mc, "S", mc.options.backKey, kx + 20, ky + 18);
                drawKey(context, mc, "D", mc.options.rightKey, kx + 40, ky + 18);
                if (AndosikConfig.keystrokesJump) drawKey(context, mc, "JUMP", mc.options.jumpKey, kx, ky + 36);
            }
        });
    }

    private static void drawKey(DrawContext context, MinecraftClient mc, String label, KeyBinding key, int x, int y) {
        int background = key.isPressed() ? 0xFF1677D2 : 0xB0101725;
        int width = label.length() > 1 ? 60 : 18;
        context.fill(x, y, x + width, y + 16, background);
        int textWidth = mc.textRenderer.getWidth(label);
        context.drawText(mc.textRenderer, label, x + (width - textWidth) / 2, y + 4, 0xFFFFFFFF, true);
    }
}