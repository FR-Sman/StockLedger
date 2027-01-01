<div align="center">
  <img src="docs/images/stockledger_logo.jpg" alt="StockLedger Logo" width="88" height="88" />

  <h1>StockLedger</h1>

  <p>Offline purchase ledger for Android. Track supplier orders, item rates, expenses, and local JSON backups.</p>

  <p>
    <img src="https://img.shields.io/badge/v1.0.0-0F172A?style=flat-square" alt="v1.0.0" />
    <img src="https://img.shields.io/badge/Android-7.0%2B-2563EB?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+" />
    <img src="https://img.shields.io/badge/Kotlin-Compose-38BDF8?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin & Compose" />
    <img src="https://img.shields.io/badge/Offline-No%20Login-047857?style=flat-square" alt="Offline" />
  </p>

  <p>
    <a href="../../releases/latest"><strong>Download APK</strong></a> &middot;
    <a href="../../archive/refs/heads/main.zip"><strong>Source ZIP</strong></a> &middot;
    <a href="../../releases"><strong>Releases</strong></a>
  </p>
</div>

---

## Previews

| Ledger | Reports | Backup |
| :---: | :---: | :---: |
| <img src="docs/images/ledger_panel.jpg" alt="Ledger" width="250" /> | <img src="docs/images/reports_panel.jpg" alt="Reports" width="250" /> | <img src="docs/images/backup_panel.jpg" alt="Backup" width="250" /> |

---

## Features

- Offline local storage (Room SQLite) with zero login and no `INTERNET` permission
- Purchase ledger with supplier autocomplete, date picker, item QTY × Rate calculation, expenses, and discounts
- Reports with Overview, Suppliers, and Rate History (Min / Max / Avg / Last)
- Local JSON backup saved directly to `Documents/StockLedger/` with Import (Replace or Merge), Export, Share, and Auto Backup
- Navigation Drawer and 3-dot overflow menu with Settings, FAQ, About, and Terms & Policy
- Recycle Bin with restore and permanent delete
- Light / Dark theme, Cobalt / Slate / Teal accents, compact row density, and currency options (`৳`, `₹`, `$`)

---

## Backup Location

```text
Internal Storage/Documents/StockLedger/
├── stockledger_latest.json
└── stockledger_backup_YYYYMMDD_HHmmss.json
```

---

## Install

1. Download the APK from [**Releases**](../../releases/latest).
2. Install on Android 7.0+.
3. Package ID: `com.stock.ledger`.
