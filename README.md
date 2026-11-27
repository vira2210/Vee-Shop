# Vee's Shop - POS & Inventory Android App

A native Android Point-of-Sale (POS), Inventory Management, Financial Ledger, and Public Store Catalog app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **CameraX + ML Kit Barcode Scanning**, and **Coil**, rewritten from the original web application (`vira2210/Shop`).

## Features

- **Splash & PIN Authentication**: Animated brand splash screen with Owner quick-fill (`vee3yah` / PIN `1234`) and active Staff login (`Rina Kasir` / PIN `5678`).
- **Kasir (POS)**: Search & category filters, product grid with pcs & carton breakdown, variant/carton quantity selector, live CameraX + ML Kit barcode scanner and barcode simulator, cart sheet with custom/preset discounts, payment method (Offline/Online) and status (Lunas/Hutang), quick cash & change calculation, thermal-style receipt preview with Android `PrintManager` printing and share sheet.
- **Barang (Inventory)**: Filter by All, Low Stock, or Category; add/edit products with Android Photo Picker (`PickVisualMedia`), dynamic product variants with individual images, pcs/carton stock, barcodes (plus camera scan), and product sharing cards.
- **Keuangan (Finance & Customer Debt)**: Period-filtered cashflow ledger (`Hari Ini`, `Minggu Ini`, `Bulan Ini`, `Tahun Ini`, `Semua`), printable financial reports via `PrintManager`, manual & auto cashflow tracking, and customer debt (`Hutang Pelanggan`) recording & settlement.
- **Pengaturan (Settings & Backup)**: Active user badge, full JSON Backup & Restore via Android Storage Access Framework, Owner-locked Store Profile & PIN settings, Staff CRUD management, and local Sync Room info.
- **Katalog Publik (Public Storefront)**: Customer catalog preview with highlighted shared items, category/search filter, cart checkout, and WhatsApp order formatting.

## Persistence Note

All store data, products, variants, transactions, cashflow entries, customer debts, and staff accounts are stored locally on-device using **Room (`vees_shop_pos.db`)**, with full **JSON Backup & Restore** for cross-device data transfer.