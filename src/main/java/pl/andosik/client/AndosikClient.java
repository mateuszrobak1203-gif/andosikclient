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

public class AndosikClient implements ClientModInitializer {
    private static KeyBinding openMenu;
    private static boolean menuOpen = false;
    @Override public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.andosikclient.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, "category.andosikclient"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.player != null && client.currentScreen == null && isShiftDown()) {
                    client.setScreen(new AndosikScreen());
                }
            }
        });
        HudRenderCallback.EVENT.register((DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            int x = 8, y = 8;
            context.drawText(mc.textRenderer, Text.literal("Andosik Client"), x, y, 0xFF75B9FF, true);
            context.drawText(mc.textRenderer, Text.literal("FPS: " + mc.getCurrentFps()), x, y + 12, 0xFFFFFFFF, true);
            context.drawText(mc.textRenderer, Text.literal("CPS: --"), x, y + 24, 0xFFFFFFFF, true);
        });
    }
    private boolean isShiftDown() { return GLFW.glfwGetKey(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS || GLFW.glfwGetKey(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS; }
}
