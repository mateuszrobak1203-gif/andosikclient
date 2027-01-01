package pl.andosik.marketai;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MarketParser {
    private static final Pattern PRICE = Pattern.compile("\\$\\s*([0-9][0-9.,]*)([kKmM]?)");

    private MarketParser() {}

    public static MarketListing parse(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) return null;

        List<String> lines = new ArrayList<>();
        for (Text line : lore.lines()) {
            String value = line.getString().trim();
            if (!value.isEmpty()) lines.add(value);
        }

        double price = -1;
        String seller = "";
        List<String> details = new ArrayList<>();
        for (String line : lines) {
            Matcher matcher = PRICE.matcher(line);
            if (price < 0 && (line.toLowerCase(Locale.ROOT).contains("koszt") || line.contains("$")) && matcher.find()) {
                price = parsePrice(matcher.group(1), matcher.group(2));
            }
            int sellerAt = line.toLowerCase(Locale.ROOT).indexOf("wystawił");
            if (sellerAt >= 0) seller = line.substring(sellerAt + "wystawił".length()).replaceFirst("^[\\s»>]+", "").trim();

            String lower = line.toLowerCase(Locale.ROOT);
            if (!lower.contains("wystawił") && !lower.contains("koszt") && !lower.contains("wygaśnie")
                    && !lower.contains("wystawiono") && !lower.contains("kliknij lewym")
                    && !lower.startsWith("minecraft:") && !lower.startsWith("komponenty:")
                    && !lower.startsWith("kiedy ") && !lower.startsWith("trwałość:")) {
                details.add(line);
            }
        }
        if (price < 0 || seller.isBlank()) return null;

        String name = stack.getName().getString();
        String itemId = Registries.ITEM.getId(stack.getItem()).toString();
        String detailText = String.join(" | ", details);
        String key = itemId + "|" + detailText.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
        return new MarketListing(System.currentTimeMillis(), key, name, stack.getCount(), price,
                seller, detailText, false);
    }

    private static double parsePrice(String raw, String suffix) {
        String normalized = raw;
        if (normalized.contains(",") && normalized.contains(".")) normalized = normalized.replace(",", "");
        else if (normalized.contains(",")) normalized = normalized.replace(",", "");
        double value = Double.parseDouble(normalized);
        if (suffix.equalsIgnoreCase("k")) value *= 1_000.0;
        if (suffix.equalsIgnoreCase("m")) value *= 1_000_000.0;
        return value;
    }
}
