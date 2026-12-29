# XboxCompare

Native Android app built with **Kotlin**, **Jetpack Compose**, and **Material 3** to search any 2 Xbox Store games and compare their public store specs side by side.

## Features
- Live public Xbox Store search (`displaycatalog.mp.microsoft.com/v7.0/productFamilies/autosuggest`) & product lookup (`v7.0/products`) with `IN` / `US` market switch
- Live **Store Price & Discounts** (`INR ₹` / `USD $`) with strikethrough MSRP, `% OFF` badge, and sale end date
- **Game Pass Inclusion** tiers (`Ultimate`, `Console`, `PC`, `Premium`, `Essential`, `EA Play`) from Display Catalog remediations & public Game Pass SIGL catalogs
- Cloud Gaming availability check via Microsoft's public Game Pass Cloud Gaming catalog (`catalog.gamepass.com/sigls/v2`)
- Smart linked-edition install size resolution (`Parent` / `Extends` / `BundledSkus`)
- Built-in offline cache of 6 popular titles so the app still launches and works when offline or rate-limited
- Side-by-side comparison grid with winner highlights for Price, Game Pass, Storage Required, Cloud Gaming Support, Max Graphics & FPS capabilities, and Store User Rating
- **Show differences only** toggle, expandable **More Details**, Swap & Reset actions, and retry error banner

## Install on Android
Download the latest `.apk` from the **Releases** page, tap it on your phone, allow **Install from unknown sources** if prompted, and install.
