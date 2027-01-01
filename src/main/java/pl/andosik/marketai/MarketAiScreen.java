package pl.andosik.marketai;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Locale;

public class MarketAiScreen extends Screen {
    public MarketAiScreen() {
        super(Text.literal("Andosik Market AI"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        addDrawableChild(ButtonWidget.builder(
                Text.literal(MarketObserver.isPaused() ? "Wznów skanowanie" : "Wstrzymaj skanowanie"),
                button -> {
                    MarketObserver.togglePaused();
                    button.setMessage(Text.literal(MarketObserver.isPaused() ? "Wznów skanowanie" : "Wstrzymaj skanowanie"));
                }).dimensions(center - 154, height - 34, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), button -> close())
                .dimensions(center + 4, height - 34, 150, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = Math.max(12, width / 2 - 210);
        int top = Math.max(12, height / 2 - 145);
        int right = Math.min(width - 12, left + 420);
        int bottom = Math.min(height - 48, top + 290);
        context.fill(left, top, right, bottom, 0xEE101522);
        context.fill(left, top, right, top + 2, 0xFF49A6FF);

        context.drawTextWithShadow(textRenderer, Text.literal("ANDOSIK MARKET AI"), left + 14, top + 12, 0xFF75B9FF);
        context.drawTextWithShadow(textRenderer, Text.literal("Profil: ANARCHIA.GG / rynek graczy"), left + 14, top + 30, 0xFFB7C7DA);
        context.drawTextWithShadow(textRenderer, Text.literal("Skanowanie: " + (MarketObserver.isPaused() ? "WSTRZYMANE" : "AKTYWNE")),
                left + 14, top + 48, MarketObserver.isPaused() ? 0xFFFFB45C : 0xFF65E69A);
        context.drawTextWithShadow(textRenderer, Text.literal("Zapisane obserwacje: " + MarketDatabase.totalObservations()
                + "    Unikalne kombinacje: " + MarketDatabase.uniqueItems()
                + "    Okazje: " + MarketDatabase.bargainCount()), left + 14, top + 64, 0xFFE6EAF0);

        context.drawTextWithShadow(textRenderer, Text.literal("OSTATNIO ZAUWAŻONE OFERTY"), left + 14, top + 88, 0xFFFFD166);
        List<MarketListing> recent = MarketDatabase.recent();
        int y = top + 106;
        int shown = 0;
        for (MarketListing listing : recent) {
            if (shown++ >= 8 || y > bottom - 12) break;
            String name = trim(listing.itemName(), 23);
            String details = trim(listing.details(), 35);
            String line = name + " x" + listing.count() + "  |  $" + format(listing.price());
            context.drawTextWithShadow(textRenderer, Text.literal(line), left + 14, y,
                    listing.bargain() ? 0xFF65E69A : 0xFFFFFFFF);
            y += 12;
            if (!details.isBlank()) {
                context.drawTextWithShadow(textRenderer, Text.literal(details), left + 24, y, 0xFF9AA9BB);
                y += 12;
            }
        }
        if (recent.isEmpty()) {
            context.drawTextWithShadow(textRenderer,
                    Text.literal("Otwórz /rynek na serwerze, aby rozpocząć zbieranie danych."),
                    left + 14, y, 0xFFB7C7DA);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    private static String trim(String value, int max) {
        if (value == null || value.length() <= max) return value == null ? "" : value;
        return value.substring(0, Math.max(0, max - 1)) + "…";
    }

    private static String format(double value) {
        if (value >= 1_000_000) return String.format(Locale.US, "%.2fm", value / 1_000_000);
        if (value >= 1_000) return String.format(Locale.US, "%.2fk", value / 1_000);
        return String.format(Locale.US, "%.0f", value);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(null);
    }
}
