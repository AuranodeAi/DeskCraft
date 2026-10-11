# BudgetWise - Personal Budget, Task & Investment Manager

BudgetWise is an offline-first, executive personal finance and productivity Android app built with Kotlin, Jetpack Compose (Material 3), and Room Database. It delivers monthly expense sheets with real-time budget tracking, task scheduling with persistent alarm notifications, and portfolio investment monitoring styled with a luxury fintech visual aesthetic.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> The following user preferences were confirmed during Phase 1 clarification:
> - **Layout Preference**: Modern luxury fintech cards and organized category sections, preserving the financial summary intelligence (Total, Paid, Remaining, Progress) seen in the reference spreadsheet.
> - **Budget Model**: Planned expenses vs. paid expenses with an optional monthly budget/income ceiling to dynamically compute remaining disposable balance.
> - **Default Currency**: Indian Rupee (`₹`) default with quick currency switching (`$`, `€`, `£`, `₹`) via Settings.

---

## 1. Overview & Core Concept

- **What It Does**: BudgetWise brings together monthly expense planning, task deadline reminders, and wealth investment tracking in a unified, local-first mobile dashboard.
- **Target Audience**: Working professionals, investors, and organized individuals who want full privacy, zero cloud dependency, and effortless financial discipline.
- **Key Value**: Immediate clarity on monthly cash outflows (Paid vs. Unpaid), zero missed bill or task deadlines via alarm notifications, and a quick bird's-eye view of upcoming investment maturities.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **Budget Management Flow**:
   - The user opens the **Budget** tab and sees the active month's sheet (e.g. "October 2026") or creates a new month via the `+` action.
   - Creating a sheet automatically seeds our comprehensive default template: Housing, Food, Transport, Bills, Lifestyle, and Savings categories.
   - The executive **Summary Card** at the top displays:
     - Total Planned Expenses (Champagne Gold / Deep Navy)
     - Total Paid (Emerald Green)
     - Total Unpaid / Remaining (Crimson)
     - Real-time animated progress bar showing percentage of expenses fulfilled.
   - Tapping an expense checkbox immediately marks it as Paid/Unpaid, updating totals and progress seamlessly.
   - Users can add custom expenses, edit amounts/names/categories, or customize the master default template via the Settings sheet.

2. **Task & Reminders Flow**:
   - The **Tasks** tab displays tasks categorized into **Overdue**, **Today**, and **Upcoming**.
   - Creating a task prompts for Title, Notes, Date, and Time.
   - Setting a time schedules a device `AlarmManager` exact reminder notification that survives phone reboots (`RECEIVE_BOOT_COMPLETED`).
   - Tapping complete strikes through the task; users can filter, edit, or delete with confirmation.

3. **Investment Tracker Flow**:
   - The **Investment** tab displays a headline card showing **Total Portfolio Invested**.
   - Below, a 2-column grid displays investment cards (Fixed Deposit, Mutual Funds, Stocks, Gold, Real Estate, etc.) with name, invested amount, created date, maturity/due date, and status chips (`Active`, `Due Soon`, or `Matured`).
   - Floating Action Button (FAB) opens an "Add Investment" modal with intuitive date pickers and currency input.

### Visual Identity & Theme

- **Aesthetic Direction**: High-end luxury fintech, inspired by private banking and high-yield wealth management interfaces.
- **Color Palette**:
  - Primary Base: Deep Navy (`#0B1D3A`) & Obsidian Charcoal (`#121620`)
  - Accent Highlight: Champagne Gold (`#C9A24D`) & Warm Gold (`#E0BE6C`)
  - Light Background: Ivory / Warm Off-White (`#F7F5F0`) & Pure White cards (`#FFFFFF`)
  - Positive / Paid: Emerald (`#1F8A5B`)
  - Alert / Unpaid / Overdue: Crimson (`#C0392B`)
- **Typography & Layout**:
  - High-contrast figures with bold tabular numbers for financial figures.
  - Generous card padding (16–20dp), rounded corners (16–24dp), and subtle tonal elevations.
  - Smooth bottom navigation indicator with animated transitions.
  - Light and Dark Theme support with deep contrast.

---

## 3. Key Product Decisions & Trade-Offs

- **Room Database for Local Storage**:
  - *Chosen Approach*: Multi-entity Room schema with foreign keys and reactive `Flow` emissions for instant UI reactivity without any network lag or external account requirements.
  - *Why*: User data is private, offline-accessible, fast, and resilient across app restarts.
- **AlarmManager + BroadcastReceiver for Notifications**:
  - *Chosen Approach*: Use `AlarmManager.setExactAndAllowWhileIdle` paired with `TaskReminderReceiver` and `BootReceiver`.
  - *Why*: Ensures exact time-sensitive alarms fire reliably even in Doze mode, and automatically reschedule when the device reboots.
- **Template System Architecture**:
  - *Chosen Approach*: Separate template table in Room initialized with default categories and items. When creating a new monthly sheet, entries are cloned from the current template into the sheet's expense items table.
  - *Why*: Enables users to customize their default template at any time in Settings without corrupting previously logged months.

---

## 4. Technical Architecture & Data Strategy

```
┌────────────────────────────────────────────────────────────────────────┐
│                          Jetpack Compose UI                            │
│  ┌──────────────────────┬──────────────────────┬────────────────────┐  │
│  │     BudgetScreen     │      TaskScreen      │  InvestmentScreen  │  │
│  └──────────┬───────────┴──────────┬───────────┴──────────┬─────────┘  │
│             │                      │                      │            │
│             ▼                      ▼                      ▼            │
│  ┌──────────────────────┬──────────────────────┬────────────────────┐  │
│  │   BudgetViewModel    │    TaskViewModel     │InvestmentViewModel │  │
│  └──────────┬───────────┴──────────┬───────────┴──────────┬─────────┘  │
└─────────────┼──────────────────────┼──────────────────────┼────────────┘
              │                      │                      │
              ▼                      ▼                      ▼
┌────────────────────────────────────────────────────────────────────────┐
│                        BudgetWise Repository                           │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                    Room SQLite Database (AppDatabase)                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌─────────────┐ │
│  │ MonthSheet   │  │ ExpenseItem  │  │ TaskEntity   │  │ Investment  │ │
│  └──────────────┘  └──────────────┘  └──────────────┘  └─────────────┘ │
│  ┌──────────────┐  ┌──────────────┐                                    │
│  │ TemplateItem │  │ UserSettings │                                    │
│  └──────────────┘  └──────────────┘                                    │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                   System Notifications & Alarms                        │
│   AlarmManager  ──►  TaskReminderReceiver  ──►  NotificationManager    │
│   BootReceiver (RECEIVE_BOOT_COMPLETED) ──► Reschedules pending tasks  │
└────────────────────────────────────────────────────────────────────────┘
```

### Deliverables Plan
1. **Full Application Source Code**:
   - Entities, DAOs, Database, and Repository
   - ViewModels (`BudgetViewModel`, `TaskViewModel`, `InvestmentViewModel`, `SettingsViewModel`)
   - Complete Jetpack Compose UI Screens (`BudgetScreen`, `TaskScreen`, `InvestmentScreen`, `SettingsDialog`, `Navigation`)
   - Luxury Fintech Theme (`Color.kt`, `Theme.kt`, `Type.kt`)
   - `TaskReminderReceiver` and `BootReceiver` with notification channels
   - Manifest permissions (`POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`)
   - Custom Vector App Icon and branding
2. **Step-by-step APK Build Instructions**:
   - Detailed Gradle build command (`gradle assembleRelease` / `gradle assembleDebug`)
   - Exact APK output directory location (`app/build/outputs/apk/...`)
   - How to build directly in Android Studio (`Build > Build Bundle(s) / APK(s) > Build APK(s)`)
   - AI Studio streaming emulator instant-test and export guidance.
