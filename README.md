# DeskCraft

**DeskCraft** is a privacy-first, offline-capable personal productivity and finance Android application built with **Kotlin**, **Jetpack Compose**, and **Material Design 3**. It unifies daily scheduling, monthly budget & expense tracking, investment portfolio management, and Indian Railway PNR status tracking inside an **AES-256-GCM encrypted local vault**.

---

## Table of Contents

1. [Overview](#1-overview)
2. [Key Features](#2-key-features)
   - [Today's Dashboard & Interactive Calendar](#21-todays-dashboard--interactive-calendar)
   - [Monthly Budget Ledger & Interactive Analytics](#22-monthly-budget-ledger--interactive-analytics)
   - [Task & Reminder Manager](#23-task--reminder-manager)
   - [Investment Portfolio Tracker](#24-investment-portfolio-tracker)
   - [Railway PNR Status Tracker](#25-railway-pnr-status-tracker)
   - [Voice-to-Text Input](#26-voice-to-text-input)
   - [Encrypted Backup & Restore Vault](#27-encrypted-backup--restore-vault)
3. [Security & Encryption Architecture](#3-security--encryption-architecture)
4. [Offline Capability & Internet Usage](#4-offline-capability--internet-usage)
5. [Tech Stack & Libraries](#5-tech-stack--libraries)
6. [Architecture & Project Structure](#6-architecture--project-structure)
7. [Database Schema](#7-database-schema)
8. [Permissions Overview](#8-permissions-overview)
9. [Getting Started & Build Instructions](#9-getting-started--build-instructions)
10. [Running Unit & Security Tests](#10-running-unit--security-tests)
11. [Default First-Launch Credentials](#11-default-first-launch-credentials)
12. [Roadmap & Future Enhancements](#12-roadmap--future-enhancements)

---

## 1. Overview

DeskCraft is engineered to keep sensitive personal and financial records strictly under the user's control on-device without requiring third-party cloud accounts. Its dark luxury Navy & Champagne Gold Material 3 theme is responsive across phones, foldables, and tablets, and includes an animated DeskCraft D-monogram orbital logo that respects Android's system accessibility animation settings.

---

## 2. Key Features

### 2.1 Today's Dashboard & Interactive Calendar
- **Today's Summary Header:** Displays live daily task completion progress, current month's spending, and total invested capital in tappable summary cards that jump directly to each module.
- **Interactive Monthly Calendar:** Positioned cleanly at the bottom of the Dashboard with current-date highlighting, month navigation, task-dot indicators on scheduled dates, and inline task previews for the selected date.

### 2.2 Monthly Budget Ledger & Interactive Analytics
- **Multi-Month Budget Sheets:** Create and switch between monthly sheets with customizable target limits and multi-currency display (`₹ INR`, `$ USD`, `€ EUR`, `£ GBP`).
- **Executive Summary Card:** Real-time totals for **Total**, **Paid**, **Pending**, **Dedicated Savings Allocation**, and an animated multi-segment allocation progress bar distinguishing Paid Living Expenses, Savings, Pending items, and Remaining Headroom.
- **Premium Financial Charts:**
  - **Yearly Spending Trend (Jan–Dec):** Interactive bar + smooth cubic trend curve across all 12 calendar months with year switcher (`< YYYY >`), compact Y-axis scale, stacked savings indicators, gold budget-limit caps, and exact-value tap tooltips.
  - **Category Allocation Donut Chart:** Animated interactive donut chart with tappable slices and category breakdown rows clearly separating Savings from living expense categories.
- **Set as Default Budget Template:** Save any active monthly sheet's budget limit and expense allocations as the default template for future months (with confirmation dialog and active default badge) without modifying historical budgets or transactions.
- **Budget Notifications:** Opt-in alerts (with Android 13+ runtime permission handling) for **50%, 75%, 90%, and 100%** consumption milestones, category-limit alerts, overspending warnings, and on-demand monthly budget summaries.

### 2.3 Task & Reminder Manager
- Create, edit, complete, and organize tasks and bill payment notes.
- **Material 3 Calendar Date Picker** alongside quick shortcuts (*Today*, *Tomorrow*, *In 7 Days*) and 24-hour time presets.
- **Persistent Alarm Reminders:** Scheduled via Android `AlarmManager` and automatically restored after device reboot (`BootReceiver`).

### 2.4 Investment Portfolio Tracker
- Track Mutual Funds, Fixed Deposits, Stocks, Gold / SGB, Bonds, Real Estate, and PF / PPF.
- Store asset name, platform/broker, account/folio number, invested amount, nominee name, created date, maturity/due date (with Material 3 calendar date pickers and 1/3/5-year quick chips), description, and notes.
- Automatic status classification (*Active*, *Due Soon*, *Matured*).

### 2.5 Railway PNR Status Tracker
- Lookup 10-digit Indian Railway PNR numbers via a hardened HTTPS gateway (`RailwayApiService`) with offline fallback.
- Paginated (10 records per page), horizontally scrollable 6-column table (**PNR**, **Date of Journey**, **Train**, **Boarding From - To**, **Status**, **Action**) with **Date of Journey** sorting, live table search/filtering, status badges (`CNF`, `RAC`, `WL`), one-tap refresh, detail dialog, and delete confirmation.

### 2.6 Voice-to-Text Input
- Built-in microphone buttons across **Expense**, **Task**, **Investment**, **PNR**, **Month Sheet**, **Master Template**, and **Username** fields.
- Powered by Android's zero-permission system speech intent (`RecognizerIntent.ACTION_RECOGNIZE_SPEECH`) with automatic spoken-number conversion (e.g., *"two four five six..."* → `2456...`) for amounts and 10-digit PNR fields.
- Intentionally omitted on password fields to preserve audio privacy.

### 2.7 Encrypted Backup & Restore Vault
- **Export All:** Bundles all budget sheets, expenses, templates, tasks, investments, PNR records, and safe preferences into a single portable archive with an embedded **SHA-256 integrity hash**. Supports optional **AES-256-GCM passphrase encryption** (`DCBACKUP:v1:`). Login passwords are never exported.
- **Import All:** Enforces a **5 MB** file size safety ceiling, verifies integrity hashes and decryption passphrases, sanitizes all fields, and restores records in a single atomic database transaction while re-encrypting everything under the device's local Keystore.

---

## 3. Security & Encryption Architecture

DeskCraft includes multi-layered defenses against both online and device-level threats:

| Security Layer | Implementation Details |
| :--- | :--- |
| **Internal Data-at-Rest Encryption** | Hardware-backed **Android Keystore AES-256-GCM** (`CryptoManager.kt`) with unique random 12-byte IVs per write (`ENC:v1:`). Automatically migrates legacy plaintext records in place on startup. |
| **Authentication Hardening** | Passwords are hashed with **PBKDF2-HMAC-SHA256** (120,000 iterations, random 16-byte salt) and verified in constant time (`MessageDigest.isEqual`). Includes persistent brute-force lockout (**5 failed attempts → 30-second cooldown**) and requires current-password verification before updating credentials. |
| **Network Transport Shield** | Global `network_security_config.xml` blocks cleartext HTTP (`cleartextTrafficPermitted="false"`) and trusts system CAs only. `RailwayApiService` enforces `ConnectionSpec.MODERN_TLS`, disables HTTP/SSL redirects, validates an explicit HTTPS host allowlist, caps responses at **256 KB**, and sanitizes untrusted JSON fields. |
| **Device & Runtime Defenses** | `WindowManager.LayoutParams.FLAG_SECURE` blocks screenshots, screen recording malware, and recent-apps previews; `filterTouchesWhenObscured = true` blocks overlay tapjacking; automatic vault lock triggers after **2 minutes** in the background. |
| **Backup Isolation** | `android:allowBackup="false"` plus strict `backup_rules.xml` and `data_extraction_rules.xml` exclusions prevent ADB or cloud extraction of local databases and preferences. |
| **Live Security Shield Panel** | `SecurityAuditor.kt` inspects active safeguards and root/tamper indicators (`su` binaries, `test-keys` tags) and displays a live security score inside **Settings → DeskCraft Security Shield**. |

---

## 4. Offline Capability & Internet Usage

- **100% Offline Modules:** Dashboard, Calendar, Budget Ledger, Charts, Default Templates, Budget & Task Notifications, Tasks, Investments, Local Authentication, AES-256 Encryption, and Backup/Restore all work completely offline with zero cloud servers or telemetry.
- **Optional Internet Usage:**
  1. **PNR Tab (`RailwayApiService`):** Uses HTTPS (`https://indianrailapi.com`) solely when fetching or refreshing live railway PNR statuses; falls back gracefully when offline.
  2. **Voice Input (`ACTION_RECOGNIZE_SPEECH`):** Uses Android's built-in speech recognizer (works offline if an on-device language pack is installed, or online otherwise).

---

## 5. Tech Stack & Libraries

- **Language:** Kotlin `2.2.10`
- **UI Framework:** Jetpack Compose (`compose-bom: 2024.09.00`), Material Design 3, Material Icons Extended, Custom Compose Canvas Charts
- **Architecture:** MVVM with `ViewModel`, Kotlin Coroutines, and `StateFlow` / `collectAsStateWithLifecycle`
- **Local Persistence:** Room Database `2.7.0` (with KSP `2.3.5`)
- **Cryptography:** Android Keystore (`AES/GCM/NoPadding`), `PBKDF2WithHmacSHA256`, `SHA-256`
- **Networking:** OkHttp `4.10.0` (Modern TLS, strict timeouts & size caps)
- **Testing:** JUnit 4, Robolectric `4.16.1`, Kotlin Coroutines Test
- **Android SDK:** `minSdk = 24` (Android 7.0), `targetSdk = 36`, `compileSdk = 36`
- **Build System:** Gradle Kotlin DSL (`AGP 9.1.1`, requires **Gradle 9.3.1+**, Java 11)

---

## 6. Architecture & Project Structure

```text
app/src/main/
├── AndroidManifest.xml
├── res/
│   ├── drawable/                 # Adaptive & animated DeskCraft launcher icons
│   ├── mipmap-anydpi-v26/        # Adaptive icon definitions
│   ├── values/                   # App strings, themes & colors
│   └── xml/
│       ├── network_security_config.xml
│       ├── backup_rules.xml
│       └── data_extraction_rules.xml
└── java/com/example/
    ├── BudgetWiseApplication.kt  # Room initialization, notification channels & seeding
    ├── MainActivity.kt           # Edge-to-edge host, FLAG_SECURE, tapjacking & auto-lock
    ├── data/
    │   ├── AppDatabase.kt        # Room DB (v3) & initial data seeder
    │   ├── dao/                  # BudgetDao, TaskDao, InvestmentDao, PnrDao, SettingsDao
    │   ├── model/                # Room entities
    │   ├── network/              # RailwayApiService (hardened HTTPS client)
    │   └── repository/           # BudgetWiseRepository (transparent encryption & backup)
    ├── receiver/
    │   ├── BudgetNotificationManager.kt
    │   ├── TaskReminderReceiver.kt
    │   └── BootReceiver.kt
    ├── security/
    │   ├── CryptoManager.kt      # AES-256-GCM, PBKDF2-SHA256, backup encryption
    │   ├── InputSanitizer.kt     # Input validation, URL allowlist, voice digit parser
    │   └── SecurityAuditor.kt    # Runtime security & root-check inspector
    └── ui/
        ├── auth/                 # WelcomeScreen (Vault sign-in & credential management)
        ├── budget/               # BudgetScreen, BudgetViewModel, dialogs & template editor
        ├── components/           # AnimatedDeskCraftIcon, Charts, DatePickerField, VoiceInputButton, SettingsSheet
        ├── dashboard/            # DashboardScreen (Today's summary + bottom monthly calendar)
        ├── investment/           # InvestmentScreen, InvestmentViewModel, AddInvestmentDialog
        ├── navigation/           # AppDestination & responsive navigation scaffolding
        ├── pnr/                  # PnrScreen & PnrViewModel
        ├── task/                 # TaskScreen, TaskViewModel, AddTaskDialog
        └── theme/                # Navy & Champagne Gold Material 3 theme
