package pl.andosik.marketai;

public record MarketListing(
        long timestamp,
        String itemKey,
        String itemName,
        int count,
        double price,
        String seller,
        String details,
        boolean bargain
) {}
