<div align="center">
  <img src="docs/images/stockledger_logo.jpg" alt="StockLedger Logo" width="96" height="96" />

  <h1>StockLedger</h1>

  <p><strong>মাল কেনার খাতা — 100% Offline Buyer &amp; Wholesale Purchase Ledger for Android.</strong><br/>
  Built with Kotlin &amp; Jetpack Compose. No login, no ads, no internet required.</p>

  <p>
    <img src="https://img.shields.io/badge/Release-v1.0.0-0F5132?style=flat-square" alt="Release v1.0.0" />
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+" />
    <img src="https://img.shields.io/badge/Kotlin-Compose%20M3-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin & Compose" />
    <img src="https://img.shields.io/badge/Network-100%25%20Offline-15803D?style=flat-square" alt="100% Offline" />
    <img src="https://img.shields.io/badge/Backup-Local%20JSON-B45309?style=flat-square" alt="Local JSON Backup" />
  </p>

  <p>
    <a href="../../releases/latest"><strong>Download APK</strong></a> &middot;
    <a href="../../archive/refs/heads/main.zip"><strong>Source ZIP</strong></a> &middot;
    <a href="../../releases"><strong>Releases</strong></a> &middot;
    <a href="#features"><strong>Features</strong></a> &middot;
    <a href="#install-guide"><strong>Install Guide</strong></a>
  </p>
</div>

---

## App Panel Previews

| Purchase Ledger (`ক্রয় খাতা`) | Reports &amp; Rate History (`রিপোর্ট`) | Offline JSON Backup (`Documents/StockLedger/`) |
| :---: | :---: | :---: |
| <img src="docs/images/ledger_panel.jpg" alt="StockLedger Purchase Ledger Panel" width="260" /> | <img src="docs/images/reports_panel.jpg" alt="StockLedger Reports & Rate History Panel" width="260" /> | <img src="docs/images/backup_panel.jpg" alt="StockLedger Offline JSON Backup Panel" width="260" /> |

---

## Features

- **100% Offline &amp; Zero Login** — No account, no cloud server, no `INTERNET` permission. All purchase records stay safely on your phone in a local Room SQLite database.
- **Smart Purchase Ledger (`ক্রয় খাতা`)** — Track entries (`#001`, `#002`, ...) with editable supplier/company name (with autocomplete suggestions), editable date, expandable view/edit accordion, Duplicate/Copy button, and live total formula:
  - **`নিট সর্বমোট = মালের মোট + অন্যান্য খরচ − ছাড়`**
- **Quick-Add Presets** — One-tap item chips (`টুকরা`, `ইনটেক`, `পেড`, `ডালাই`) with live `QTY × দর = মোট` calculation, dynamic expenses (`গাড়ি ভাড়া`, `লেবার ভাড়া`, `অন্যান্য খরচ`), and flat discount (`ছাড় / কম`).
- **Search, Filter &amp; Multi-Select** — Search by company, item, expense, `#number`, date, or total. Long-press or tap `Select` to bulk-move entries to the Recycle Bin.
- **Recycle Bin (`Trash`)** — Restore deleted entries anytime (auto-renumbers if needed and marks with a `Restored` badge) or permanently remove them.
- **Reports &amp; Rate History (`রিপোর্ট`)** — Filter by `All Time`, `1 Day`, `7 Days`, `30 Days`, `1 Year`, or `Custom Date`:
  - **`হিসাব` (Overview)** — Goods vs. Expense stacked bar chart, item totals, expense totals, discount, and net total.
  - **`কোম্পানি` (Companies)** — Per-supplier totals with one-tap jump filter to view that company's entries.
  - **`দরের ইতিহাস` (Rate History)** — Expandable rate tracker showing `Min`, `Max`, `Avg`, `Last`, and chronological purchase logs.
- **Documents Folder JSON Backup** — Saves backups directly inside **`Documents/StockLedger/`** on your phone:
  - `stockledger_latest.json` (auto-updated when **Auto JSON Backup** is enabled)
  - Timestamped snapshots `stockledger_backup_YYYYMMDD_HHmmss.json`
  - Import from `Documents/StockLedger/` with one tap (**Replace All** or **Merge**)
  - Pick any `.json` file from another phone via **Browse Any JSON File**, save a copy anywhere, or share directly.
- **Customizable Appearance** — Paper Light &amp; Midnight Dark themes, Accent Ink swatches (`Forest`, `Indigo`, `Clay`), `Comfy`/`Compact` density, currency symbol (`৳`, `₹`, `$`), and custom shop name.

---

## Offline Backup Folder

Backups are saved locally to:

```text
Internal Storage/Documents/StockLedger/
├── stockledger_latest.json
└── stockledger_backup_20270101_120000.json
```

To move your ledger to a new phone:
1. Open **Backup** tab &rarr; tap **Save JSON Backup Now** (or **Share JSON**).
2. Copy the `.json` file from `Documents/StockLedger/` to the new phone.
3. Open **StockLedger** on the new phone &rarr; **Backup** &rarr; **Browse Any JSON File (Import)** &rarr; choose **Replace All** or **Merge**.

---

## Download &amp; Install Guide

1. Go to [**Releases**](../../releases/latest) and download the latest `StockLedger-v1.0.0.apk`.
2. Open the downloaded APK on your Android phone (Android 7.0+).
3. Allow **Install unknown apps** if prompted, then tap **Install**.
4. Or download the [**Source ZIP**](../../archive/refs/heads/main.zip) and build in Android Studio (`applicationId: com.stock.ledger`).

---

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3 (Adaptive `NavigationBar` / `NavigationRail`)
- **Local Storage:** Room SQLite + DataStore Preferences
- **JSON Serialization:** Moshi
- **Storage API:** Android `MediaStore.Files` (`Documents/StockLedger/`) + Storage Access Framework
