package pl.andosik.marketai;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AndosikMarketMod implements ClientModInitializer {
    private static KeyBinding openMarketAi;

    @Override
    public void onInitializeClient() {
        MarketDatabase.load();
        openMarketAi = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.andosikmarket.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "category.andosikmarket"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MarketObserver.tick(client);
            while (openMarketAi.wasPressed()) {
                if (client.player != null) {
                    if (client.currentScreen instanceof MarketAiScreen) client.setScreen(null);
                    else if (client.currentScreen == null) client.setScreen(new MarketAiScreen());
                }
            }
        });
    }
}
