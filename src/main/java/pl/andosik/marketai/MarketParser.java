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
    // Accepts common forms such as $12500, $12.5k, 12 500$, and "Cena: 12500".
    private static final Pattern MONEY = Pattern.compile(
            "(?i)(?:\\$\\s*([0-9][0-9\\s.,]*)([kKmM]?)|([0-9][0-9\\s.,]*)\\s*([kKmM]?)\\s*(?:\\$|coins?\\b|monet(?:a|y)?\\b))");
    private static final Pattern SELLER = Pattern.compile("(?i)wystawi[łl]\\s*[:»>-]?\\s*(.+)$");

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
            String lower = line.toLowerCase(Locale.ROOT);
            Matcher money = MONEY.matcher(line);
            if (price < 0 && money.find() && (lower.contains("cena") || lower.contains("koszt")
                    || lower.contains("$") || lower.contains("coin") || lower.contains("monet"))) {
                String number = money.group(1) != null ? money.group(1) : money.group(3);
                String suffix = money.group(2) != null ? money.group(2) : money.group(4);
                try {
                    price = parsePrice(number, suffix);
                } catch (NumberFormatException ignored) {
                    price = -1;
                }
            }

            Matcher sellerMatch = SELLER.matcher(line);
            if (sellerMatch.find()) seller = sellerMatch.group(1).trim();

            if (!lower.contains("wystawi") && !lower.contains("koszt") && !lower.contains("cena")
                    && !lower.contains("wygaśnie") && !lower.contains("wystawiono")
                    && !lower.contains("kliknij lewym") && !lower.startsWith("minecraft:")
                    && !lower.startsWith("komponenty:") && !lower.startsWith("kiedy ")
                    && !lower.startsWith("trwałość:")) {
                details.add(line);
            }
        }
        if (!(price >= 0) || !Double.isFinite(price) || seller.isBlank()) return null;

        String name = stack.getName().getString();
        String itemId = Registries.ITEM.getId(stack.getItem()).toString();
        String detailText = String.join(" | ", details);
        String key = itemId + "|" + detailText.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
        return new MarketListing(System.currentTimeMillis(), key, name, stack.getCount(), price,
                seller, detailText, false);
    }

    private static double parsePrice(String raw, String suffix) {
        String normalized = raw.replaceAll("\\s+", "");
        // Dots/commas followed by exactly three digits are treated as thousands separators.
        normalized = normalized.replaceAll("[.,](?=\\d{3}(?:$))", "");
        normalized = normalized.replace(',', '.');
        double value = Double.parseDouble(normalized);
        if (suffix.equalsIgnoreCase("k")) value *= 1_000.0;
        if (suffix.equalsIgnoreCase("m")) value *= 1_000_000.0;
        return value;
    }
}
