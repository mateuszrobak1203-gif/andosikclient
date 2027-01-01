package pl.andosik.marketai;

import net.minecraft.client.MinecraftClient;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

import java.util.Locale;

public final class MarketObserver {
    private static boolean paused;
    private static long lastScan;

    private MarketObserver() {}

    public static void tick(MinecraftClient client) {
        if (paused || client.player == null) return;
        if (System.currentTimeMillis() - lastScan < 350L) return;
        lastScan = System.currentTimeMillis();

        ScreenHandler handler = client.player.currentScreenHandler;
        if (handler == null || client.currentScreen == null) return;
        String title = client.currentScreen.getTitle().getString().trim().toLowerCase(Locale.ROOT);
        // BoxPvP recording uses "Market (page/total)", while Anarchia uses "Rynek".
        if (!(title.startsWith("market") || title.startsWith("rynek"))) return;

        for (Slot slot : handler.slots) {
            MarketListing listing = MarketParser.parse(slot.getStack());
            if (listing != null) MarketDatabase.record(listing);
        }
    }

    public static boolean isPaused() { return paused; }
    public static void togglePaused() { paused = !paused; }
}
