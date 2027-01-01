<div align="center">
  <img src="docs/images/stockledger_logo.jpg" alt="StockLedger Logo" width="84" height="84" />

  <h1>StockLedger</h1>

  <p>Offline purchase ledger for Android. Track supplier orders, item QTY &times; Rate, expenses, discounts, and local JSON backups.</p>

  <p>
    <img src="https://img.shields.io/badge/v1.0.0-0F172A?style=flat-square" alt="v1.0.0" />
    <img src="https://img.shields.io/badge/Android-7.0%2B-2563EB?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+" />
    <img src="https://img.shields.io/badge/Kotlin-Compose-38BDF8?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin & Compose" />
    <img src="https://img.shields.io/badge/Offline-No%20Login-047857?style=flat-square" alt="Offline" />
  </p>

  <p>
    <a href="../../releases/latest/download/StockLedger-v1.0.0.apk"><strong>Download APK</strong></a> &middot;
    <a href="../../archive/refs/heads/main.zip"><strong>Source ZIP</strong></a> &middot;
    <a href="../../releases"><strong>Releases</strong></a>
  </p>
</div>

---

## Features

- **100% Offline** — Local Room SQLite storage, no login, no `INTERNET` permission
- **Exact Purchase Math**:
  - Line Total: `মোট = QTY × দর`
  - Total Quantity: `মোট সংখ্যা = সব আইটেমের QTY এর যোগফল`
  - Weighted Average Rate: `গড় দর = মালের মোট ÷ মোট সংখ্যা`
  - Net Total: `নিট সর্বমোট = মালের মোট + অন্যান্য খরচ − ছাড়`
- **Bengali & English Digits** — Accepts both `123` and `১২৩` in QTY, rate, expense, and discount inputs
- **Reports** — Overview, Suppliers rollup, and Rate History (`MIN`, `MAX`, `AVG`, `LAST`)
- **Local JSON Backup** — Automatically saves to `Documents/StockLedger/` with Import (Replace / Merge), Export, Share, and Auto Backup
- **Menu Drawer &amp; Three-Dot Menu** — Settings, FAQ, About, Terms &amp; Policy, Light/Dark theme, Accent colors, Compact rows, and Currency (`৳`, `₹`, `$`)
- **Recycle Bin** — Restore deleted entries or remove permanently

---

## Automatic APK Release

Pushing to `main` runs `.github/workflows/android-apk-release.yml`, which automatically builds and attaches **`StockLedger-v1.0.0.apk`** to the latest GitHub Release so **Download APK** starts downloading immediately.

---

## Backup Folder

```text
Internal Storage/Documents/StockLedger/
├── stockledger_latest.json
└── stockledger_backup_YYYYMMDD_HHmmss.json
```

---

## Install

1. Tap [**Download APK**](../../releases/latest/download/StockLedger-v1.0.0.apk).
2. Open the downloaded file on Android 7.0+ and tap **Install**.
3. Package ID: `com.stock.ledger`.
