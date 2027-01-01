# Andosik Market AI — Minecraft 1.21.4

Client-side Fabric mod for Minecraft Java 1.21.4 (Java 21). The original Andosik Client HUD remains included.

## First implementation: market observer

The first profile is based on the Anarchia.gg market shown in the supplied gameplay recording.

- Open the server market with `/rynek`.
- The observer recognizes a market screen whose title begins with `Rynek`.
- It inspects visible item stacks and their lore for seller, listed price, item name, quantity and item details.
- Observations are stored locally in `.minecraft/config/andosik-market-ai.tsv`.
- The local history groups observations by item ID and parsed lore details.
- After at least five earlier observations for the same item signature, an offer at or below 75% of the observed median is marked as a possible bargain. This is only a statistical signal, not a guarantee of market value.
- Press **M** to open the Andosik Market AI panel. It shows recent observations and scan status.
- The panel has a pause/resume control.

## Current limitations

This is an initial observer, not the finished trading bot. It does not automatically buy, list, click through confirmation dialogs, or bypass server protections. It only records information exposed in the client-side item lore while the market screen is open. The market UI may change, and the parser will need adjustments if Anarchia changes its lore format.

Enchantments and extra attributes are currently stored as a combined item signature. Reliable separate valuation of each enchantment requires collecting enough comparable offers and building a more advanced pricing model. The first release intentionally avoids automatic transactions; use automation only if the server rules explicitly permit it.

## Build

Install Java 21 and Gradle, then run:

```bash
gradle build
```

The JAR is created in `build/libs`. GitHub Actions also builds the project on pushes to `main`; download the artifact from the repository's Actions tab after a successful run.
