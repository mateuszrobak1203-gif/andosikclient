package pl.andosik.marketai;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MarketDatabase {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("andosik-market-ai.tsv");
    private static final Deque<MarketListing> RECENT = new ArrayDeque<>();
    private static final Map<String, List<Double>> PRICES = new HashMap<>();
    private static final Map<String, Long> LAST_SEEN = new HashMap<>();
    private static int totalObservations;

    private MarketDatabase() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] p = line.split("\\t", -1);
                if (p.length != 7) continue;
                try {
                    long time = Long.parseLong(p[0]);
                    double price = Double.parseDouble(p[1]);
                    String key = dec(p[2]), name = dec(p[3]), seller = dec(p[4]), details = dec(p[5]);
                    int count = Integer.parseInt(p[6]);
                    addToMemory(new MarketListing(time, key, name, count, price, seller, details, false));
                } catch (RuntimeException ignored) {}
            }
        } catch (IOException ignored) {}
    }

    public static synchronized boolean record(MarketListing raw) {
        long now = System.currentTimeMillis();
        String fingerprint = raw.itemKey() + "|" + raw.price() + "|" + raw.seller() + "|" + raw.count();
        Long last = LAST_SEEN.get(fingerprint);
        if (last != null && now - last < 15_000L) return false;
        LAST_SEEN.put(fingerprint, now);

        List<Double> old = PRICES.getOrDefault(raw.itemKey(), List.of());
        boolean bargain = old.size() >= 5 && raw.price() <= median(old) * 0.75;
        MarketListing listing = new MarketListing(raw.timestamp(), raw.itemKey(), raw.itemName(),
                raw.count(), raw.price(), raw.seller(), raw.details(), bargain);
        addToMemory(listing);
        append(listing);
        return true;
    }

    private static void addToMemory(MarketListing listing) {
        RECENT.addFirst(listing);
        while (RECENT.size() > 2500) RECENT.removeLast();
        List<Double> values = PRICES.computeIfAbsent(listing.itemKey(), k -> new ArrayList<>());
        values.add(listing.price());
        while (values.size() > 250) values.remove(0);
        totalObservations++;
    }

    private static void append(MarketListing l) {
        String row = l.timestamp() + "\t" + l.price() + "\t" + enc(l.itemKey()) + "\t"
                + enc(l.itemName()) + "\t" + enc(l.seller()) + "\t" + enc(l.details()) + "\t" + l.count()
                + System.lineSeparator();
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, row, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {}
    }

    private static String enc(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String dec(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private static double median(List<Double> values) {
        List<Double> sorted = new ArrayList<>(values);
        sorted.sort(Double::compareTo);
        int middle = sorted.size() / 2;
        return sorted.size() % 2 == 0
                ? (sorted.get(middle - 1) + sorted.get(middle)) / 2.0
                : sorted.get(middle);
    }

    public static synchronized List<MarketListing> recent() {
        return List.copyOf(RECENT);
    }

    // One latest visible listing per item signature, sorted for the catalog screen.
    public static synchronized List<MarketListing> catalog(int sortMode) {
        Map<String, MarketListing> latest = new LinkedHashMap<>();
        for (MarketListing listing : RECENT) latest.putIfAbsent(listing.itemKey(), listing);
        List<MarketListing> result = new ArrayList<>(latest.values());
        Comparator<MarketListing> comparator = switch (sortMode) {
            case 1 -> Comparator.comparingLong(MarketListing::timestamp);
            case 2 -> Comparator.comparingDouble(MarketListing::price).reversed();
            case 3 -> Comparator.comparingDouble(MarketListing::price);
            case 4 -> Comparator.comparingDouble(l -> dealRatio(l));
            case 5 -> Comparator.<MarketListing>comparingDouble(l -> dealRatio(l)).reversed();
            default -> Comparator.comparingLong(MarketListing::timestamp).reversed();
        };
        result.sort(comparator);
        return result;
    }

    private static double dealRatio(MarketListing listing) {
        List<Double> values = PRICES.get(listing.itemKey());
        if (values == null || values.size() < 2) return 1.0;
        return listing.price() / median(values);
    }

    public static synchronized int totalObservations() { return totalObservations; }
    public static synchronized int uniqueItems() { return PRICES.size(); }
    public static synchronized long bargainCount() { return RECENT.stream().filter(MarketListing::bargain).count(); }
}
