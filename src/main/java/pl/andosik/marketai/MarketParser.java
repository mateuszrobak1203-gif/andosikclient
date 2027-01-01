package pl.andosik.marketai;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MarketParser {
    private static final Pattern MONEY = Pattern.compile("(?i)\\$\\s*([0-9][0-9.,]*)(MLN|M|K)?");
    private static final Pattern SELLER = Pattern.compile("(?i)wystawi[łl]\\s+(.+)$");
    private static final DateTimeFormatter LISTING_DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy, HH:mm:ss");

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
        long listedAt = System.currentTimeMillis();
        List<String> details = new ArrayList<>();
        for (String line : lines) {
            String lower = line.toLowerCase(Locale.ROOT);
            if (price < 0 && (lower.contains("koszt") || lower.contains("cena"))) {
                Matcher money = MONEY.matcher(line);
                if (money.find()) {
                    try {
                        price = parsePrice(money.group(1), money.group(2));
                    } catch (NumberFormatException ignored) {
                        price = -1;
                    }
                }
            }

            Matcher sellerMatch = SELLER.matcher(line);
            if (sellerMatch.find()) seller = sellerMatch.group(1).trim();

            if (lower.startsWith("» wystawiono") || lower.startsWith("wystawiono")) {
                String date = line.substring(line.toLowerCase(Locale.ROOT).indexOf("wystawiono") + "wystawiono".length()).trim();
                try {
                    listedAt = LocalDateTime.parse(date, LISTING_DATE).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                } catch (RuntimeException ignored) {}
            }

            if (!lower.contains("wystawił") && !lower.contains("wystawil")
                    && !lower.contains("koszt") && !lower.contains("cena")
                    && !lower.contains("wystawiono") && !lower.contains("kliknij lewym")
                    && !lower.startsWith("minecraft:") && !lower.startsWith("komponenty:")
                    && !lower.startsWith("kiedy ") && !lower.startsWith("trwałość:")) {
                details.add(line);
            }
        }
        if (!(price >= 0) || !Double.isFinite(price) || seller.isBlank()) return null;

        String name = stack.getName().getString();
        String itemId = Registries.ITEM.getId(stack.getItem()).toString();
        String detailText = String.join(" | ", details);
        String key = itemId + "|" + name.toLowerCase(Locale.ROOT) + "|"
                + detailText.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
        return new MarketListing(listedAt, key, name, stack.getCount(), price, seller, detailText, false);
    }

    private static double parsePrice(String raw, String suffix) {
        String normalized = raw.replace(",", "");
        double value = Double.parseDouble(normalized);
        if (suffix == null) return value;
        if (suffix.equalsIgnoreCase("k")) return value * 1_000.0;
        if (suffix.equalsIgnoreCase("m") || suffix.equalsIgnoreCase("mln")) return value * 1_000_000.0;
        return value;
    }
}
