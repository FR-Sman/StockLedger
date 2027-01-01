<div align="center">

<img src="docs/images/kroykhata_logo.jpg" width="110" alt="KroyKhata Logo" style="border-radius: 24px;" />

# KroyKhata

**Smart wholesale buyer ledger for tracking suppliers, purchase orders, payments, dues & one-tap backup on Android.**  
Built with **Kotlin**, **Jetpack Compose Material 3**, **Room (Offline Phone Storage)** & **Firebase Firestore (Cloud Auto-Backup)**.

[![Release](https://img.shields.io/badge/Release-v1.0.0-F59E0B?style=flat-square)](https://github.com/YOUR_USERNAME/KroyKhata/releases/latest)
[![Android](https://img.shields.io/badge/Android-7.0%2B-10B981?style=flat-square&logo=android&logoColor=white)](https://github.com/YOUR_USERNAME/KroyKhata/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-38BDF8?style=flat-square)](https://developer.android.com/compose)
[![Backup](https://img.shields.io/badge/Backup-Phone%20%2B%20Cloud%20Sync-10B981?style=flat-square)](#backup--restore-system)

**[Download APK](https://github.com/YOUR_USERNAME/KroyKhata/releases/latest)** · **[Source ZIP](https://github.com/YOUR_USERNAME/KroyKhata/archive/refs/heads/main.zip)** · **[Releases](https://github.com/YOUR_USERNAME/KroyKhata/releases)** · **[Features](#features)** · **[Install Guide](#install-guide)**

<br/>

<img src="docs/images/dashboard_preview.jpg" width="320" alt="KroyKhata Dashboard Preview" />
&nbsp;&nbsp;&nbsp;&nbsp;
<img src="docs/images/backup_preview.jpg" width="320" alt="KroyKhata Backup and Sync Preview" />

</div>

---

## Banner

<div align="center">
  <img src="docs/images/kroykhata_hero.jpg" width="100%" alt="KroyKhata Hero Banner" />
</div>

---

## Why KroyKhata?

Built specifically for **buyers (*khoriddar*)** who purchase wholesale goods from companies, distributors, and factories. Keep every memo, partial payment, due balance, and supplier contact cleanly organized on your phone — with **automatic dual backup** so switching phones never loses a single entry.

## Features

- **Executive Buyer Dashboard**: Live summary of *Total Purchased*, *Paid*, and *Total Due* with animated progress bar, quick actions, top due companies, and a 6-month purchase activity chart.
- **Company / Supplier Directory**: Searchable, category-filterable supplier ledger with per-company total bought, paid, and due rollups plus one-tap Order and Pay shortcuts.
- **Purchase Orders & Invoices**: Record memos with invoice number, goods summary, quantity, total, and paid amount. Filter by *All / Due / Partial / Paid* and settle dues in one tap.
- **Payment History Ledger**: Log *Cash*, *bKash*, *Nagad*, *Bank*, and *Cheque* payments linked directly to due invoices or general supplier balances.
- **Mobile-First Adaptive UI**: Obsidian dark fintech theme (with optional light mode toggle), tabular `JetBrains Mono` currency figures, `Plus Jakarta Sans` typography, bottom navigation on phones, and navigation rail on tablets.
- **Zero Broad Storage Permissions**: Uses Android Storage Access Framework (SAF) for portable JSON backup export/import and `FileProvider` for sharing.

## Backup & Restore System

KroyKhata protects your ledger in **three ways**:

1. **Always Saved on Your Phone (Room SQLite + Auto JSON Snapshot)**: Every supplier, order, and payment is stored locally in Room and automatically snapshotted to app-private `backups/kroykhata_auto_backup.json`.
2. **One-Tap Cloud Auto-Backup & Cross-Phone Sync**: Tap **Backup Now** (or leave **Auto-Backup** enabled). When you sign in with the same Google account on a **new phone**, KroyKhata automatically restores your entire ledger.
3. **Portable JSON File Export / Import / Share**: Export a `.json` backup to Downloads/Drive, share via WhatsApp/Telegram/Email, or import it on another phone with zero storage permissions.

## Download Links

> Replace `YOUR_USERNAME/KroyKhata` with your GitHub repository path after pushing via the AI Studio **GitHub** button.

| Package | Link |
| :--- | :--- |
| **Android APK (Latest Release)** | [Download APK](https://github.com/YOUR_USERNAME/KroyKhata/releases/latest) |
| **Full Source Code (ZIP)** | [Download Source ZIP](https://github.com/YOUR_USERNAME/KroyKhata/archive/refs/heads/main.zip) |
| **All Releases & Changelog** | [View Releases](https://github.com/YOUR_USERNAME/KroyKhata/releases) |

## Install Guide

### Option 1: Install APK on Android Phone
1. Open the [Latest Release](https://github.com/YOUR_USERNAME/KroyKhata/releases/latest) and download `KroyKhata-v1.0.0.apk`.
2. Tap the downloaded APK and allow **Install unknown apps** if prompted.
3. Open **KroyKhata**, sign in with Google to enable cloud auto-backup, and start recording purchases.

### Option 2: Build from Source ZIP
1. Download the [Source ZIP](https://github.com/YOUR_USERNAME/KroyKhata/archive/refs/heads/main.zip) and extract it.
2. Open the folder in **Android Studio**.
3. Let Gradle sync, then run `./gradlew :app:assembleDebug` or click **Run**.

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material 3, Edge-to-Edge
- **Typography**: Plus Jakarta Sans & JetBrains Mono (bundled locally in `res/font/`)
- **Local Storage**: Room (SQLite), DataStore Preferences, Moshi JSON Snapshots
- **Cloud Backup & Auth**: Firebase Firestore (user-isolated security rules) & Google Sign-In via Jetpack Credential Manager
- **Images**: Coil Compose

## Security Rules & Testing

Cloud data is strictly isolated per authenticated buyer under `/users/{userId}/...` with hardened validation in `firestore.rules`. Run the local emulator rules suite:

```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

<div align="center">
  <sub>Made for wholesale buyers who need a fast, clean, backup-proof purchase ledger on Android.</sub>
</div>
