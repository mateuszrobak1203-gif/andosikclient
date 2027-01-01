# Andosik Market AI — Minecraft 1.21.4

Independent client-side Fabric mod for Minecraft Java 1.21.4 (Java 21). The Fabric mod id is `andosikmarketai` and the built JAR is named `AndosikMarketAI`.

## BoxPvP market observer

The market observer is adapted to the supplied BoxPvP recording. It recognizes inventory titles beginning with `Market` as well as `Rynek`, and inspects visible item stacks while the market screen is open.

It reads tooltip/lore data where available:
- item name and stack count;
- enchantments and custom item attributes preserved in lore;
- seller name;
- listing price (including common `$k` and `$MLN` forms);
- listing date in the displayed `dd-MM-yyyy, HH:mm:ss` format.

Press **M** to open the Andosik Market AI catalog. The current catalog can be sorted by newest, oldest, most expensive, cheapest, most profitable estimate and least profitable estimate. The observer checks the open market approximately every 350 ms and stores observations locally in `.minecraft/config/andosik-market-ai.tsv`.

## Important limitations

This is a market reader and price-history prototype, not a fully autonomous trading bot. It does not automatically click purchase buttons, confirm transactions, list items, change pages or bypass server protections. It only sees offers loaded into the open client GUI. It cannot build a complete server-wide catalog without visiting/loading the relevant market pages.

Profitability is an estimate based on observed prices for the same parsed item signature. It becomes more useful as more comparable listings are collected; it is not a guarantee of resale profit. Enchantments and custom attributes are retained as tooltip text; a reliable independent price model for each enchantment still needs more sample data and server-specific calibration.

Automatic transactions should only be considered if the server rules explicitly permit them. The mod must not bypass anti-cheat, rate limits or confirmation protections.

## Build

Install Java 21 and Gradle, then run:

```bash
gradle build
```

The JAR is created in `build/libs`. GitHub Actions also builds the project on pushes to `main`.
