package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.BudgetDao
import com.example.data.dao.InvestmentDao
import com.example.data.dao.PnrDao
import com.example.data.dao.SettingsDao
import com.example.data.dao.TaskDao
import com.example.data.model.DefaultTemplateItem
import com.example.data.model.ExpenseItem
import com.example.data.model.InvestmentItem
import com.example.data.model.MonthSheet
import com.example.data.model.PnrRecord
import com.example.data.model.TaskItem
import com.example.data.model.UserSetting
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MonthSheet::class,
        ExpenseItem::class,
        DefaultTemplateItem::class,
        TaskItem::class,
        InvestmentItem::class,
        UserSetting::class,
        PnrRecord::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun budgetDao(): BudgetDao
    abstract fun taskDao(): TaskDao
    abstract fun investmentDao(): InvestmentDao
    abstract fun settingsDao(): SettingsDao
    abstract fun pnrDao(): PnrDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "budgetwise_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedInitialData(database: AppDatabase) {
            val budgetDao = database.budgetDao()
            val taskDao = database.taskDao()
            val investmentDao = database.investmentDao()
            val settingsDao = database.settingsDao()

            // Default Currency
            settingsDao.insertOrUpdateSetting(UserSetting("currency_symbol", "₹"))

            // Seed Master Default Templates
            val templates = listOf(
                // Housing
                DefaultTemplateItem(name = "RENT (UPI)", category = "Housing", defaultAmount = 17000.0, sortOrder = 1),
                DefaultTemplateItem(name = "ELEC (UPI)", category = "Housing", defaultAmount = 4000.0, sortOrder = 2),
                DefaultTemplateItem(name = "Maintenance", category = "Housing", defaultAmount = 6000.0, sortOrder = 3),
                DefaultTemplateItem(name = "Water", category = "Housing", defaultAmount = 500.0, sortOrder = 4),
                DefaultTemplateItem(name = "Internet & WiFi", category = "Housing", defaultAmount = 1000.0, sortOrder = 5),

                // Food
                DefaultTemplateItem(name = "Grocery", category = "Food", defaultAmount = 16000.0, sortOrder = 6),
                DefaultTemplateItem(name = "MILK (UPI)", category = "Food", defaultAmount = 2877.0, sortOrder = 7),
                DefaultTemplateItem(name = "Dining Out", category = "Food", defaultAmount = 3000.0, sortOrder = 8),

                // Transport
                DefaultTemplateItem(name = "Travel (UPI)", category = "Transport", defaultAmount = 2500.0, sortOrder = 9),
                DefaultTemplateItem(name = "Public Transport", category = "Transport", defaultAmount = 1500.0, sortOrder = 10),

                // Bills
                DefaultTemplateItem(name = "Rech / Mobile (UPI)", category = "Bills", defaultAmount = 1600.0, sortOrder = 11),
                DefaultTemplateItem(name = "Loan (UPI)", category = "Bills", defaultAmount = 7500.0, sortOrder = 12),
                DefaultTemplateItem(name = "Credit Card", category = "Bills", defaultAmount = 5000.0, sortOrder = 13),
                DefaultTemplateItem(name = "Insurance", category = "Bills", defaultAmount = 2000.0, sortOrder = 14),

                // Lifestyle
                DefaultTemplateItem(name = "MAID (Cash)", category = "Lifestyle", defaultAmount = 1500.0, sortOrder = 15),
                DefaultTemplateItem(name = "Flower (UPI)", category = "Lifestyle", defaultAmount = 200.0, sortOrder = 16),
                DefaultTemplateItem(name = "Shopping", category = "Lifestyle", defaultAmount = 4000.0, sortOrder = 17),
                DefaultTemplateItem(name = "Entertainment & Subs", category = "Lifestyle", defaultAmount = 2000.0, sortOrder = 18),

                // Savings & Growth
                DefaultTemplateItem(name = "M.F (UPI)", category = "Savings", defaultAmount = 10000.0, sortOrder = 19),
                DefaultTemplateItem(name = "Gold", category = "Savings", defaultAmount = 10000.0, sortOrder = 20),
                DefaultTemplateItem(name = "School / Education", category = "Savings", defaultAmount = 10000.0, sortOrder = 21),
                DefaultTemplateItem(name = "Emergency Fund", category = "Savings", defaultAmount = 10000.0, sortOrder = 22)
            )
            budgetDao.insertTemplateItems(templates)

            // Seed Previous Months for Trend Analysis
            val augSheetId = budgetDao.insertMonthSheet(
                MonthSheet(name = "August 2026", year = 2026, month = 8, targetBudget = 160000.0)
            )
            budgetDao.insertExpenses(listOf(
                ExpenseItem(sheetId = augSheetId, name = "RENT (UPI)", category = "Housing", amount = 17000.0, isPaid = true),
                ExpenseItem(sheetId = augSheetId, name = "Grocery", category = "Food", amount = 14500.0, isPaid = true),
                ExpenseItem(sheetId = augSheetId, name = "Bills & Loans", category = "Bills", amount = 22000.0, isPaid = true),
                ExpenseItem(sheetId = augSheetId, name = "Investments & SIP", category = "Savings", amount = 30000.0, isPaid = true),
                ExpenseItem(sheetId = augSheetId, name = "Lifestyle & Dining", category = "Lifestyle", amount = 12500.0, isPaid = true)
            ))

            val sepSheetId = budgetDao.insertMonthSheet(
                MonthSheet(name = "September 2026", year = 2026, month = 9, targetBudget = 175000.0)
            )
            budgetDao.insertExpenses(listOf(
                ExpenseItem(sheetId = sepSheetId, name = "RENT (UPI)", category = "Housing", amount = 17000.0, isPaid = true),
                ExpenseItem(sheetId = sepSheetId, name = "Grocery", category = "Food", amount = 15800.0, isPaid = true),
                ExpenseItem(sheetId = sepSheetId, name = "Bills & Loans", category = "Bills", amount = 24500.0, isPaid = true),
                ExpenseItem(sheetId = sepSheetId, name = "Investments & SIP", category = "Savings", amount = 35000.0, isPaid = true),
                ExpenseItem(sheetId = sepSheetId, name = "Travel & Lifestyle", category = "Transport", amount = 16200.0, isPaid = true)
            ))

            // Seed Active Month Sheet: "October 2026"
            val initialSheetId = budgetDao.insertMonthSheet(
                MonthSheet(
                    name = "October 2026",
                    year = 2026,
                    month = 10,
                    targetBudget = 180000.0
                )
            )

            // Seed initial expenses corresponding to user's spreadsheet
            val initialExpenses = listOf(
                ExpenseItem(sheetId = initialSheetId, name = "RENT (UPI)", category = "Housing", amount = 17000.0, isPaid = true),
                ExpenseItem(sheetId = initialSheetId, name = "Grocery", category = "Food", amount = 16000.0, isPaid = false),
                ExpenseItem(sheetId = initialSheetId, name = "MILK (UPI)", category = "Food", amount = 2877.0, isPaid = true),
                ExpenseItem(sheetId = initialSheetId, name = "Loan (UPI)", category = "Bills", amount = 7500.0, isPaid = true),
                ExpenseItem(sheetId = initialSheetId, name = "M.F (UPI)", category = "Savings", amount = 10000.0, isPaid = true),
                ExpenseItem(sheetId = initialSheetId, name = "MAID (Cash)", category = "Lifestyle", amount = 1500.0, isPaid = true),
                ExpenseItem(sheetId = initialSheetId, name = "ELEC (UPI)", category = "Housing", amount = 4000.0, isPaid = true),
                ExpenseItem(sheetId = initialSheetId, name = "Flower (UPI)", category = "Lifestyle", amount = 200.0, isPaid = true),
                ExpenseItem(sheetId = initialSheetId, name = "Travel (UPI)", category = "Transport", amount = 2500.0, isPaid = false),
                ExpenseItem(sheetId = initialSheetId, name = "Rech (UPI)", category = "Bills", amount = 1600.0, isPaid = false),
                ExpenseItem(sheetId = initialSheetId, name = "Maintenance", category = "Housing", amount = 6000.0, isPaid = true),
                ExpenseItem(sheetId = initialSheetId, name = "Credit Card", category = "Bills", amount = 5000.0, isPaid = true),
                ExpenseItem(sheetId = initialSheetId, name = "Gold", category = "Savings", amount = 10000.0, isPaid = true),
                ExpenseItem(sheetId = initialSheetId, name = "School", category = "Savings", amount = 10000.0, isPaid = true)
            )
            budgetDao.insertExpenses(initialExpenses)

            // Seed Initial Tasks
            val now = System.currentTimeMillis()
            val dayMillis = 24 * 60 * 60 * 1000L
            taskDao.insertTask(
                TaskItem(
                    title = "Pay Electricity Bill via UPI",
                    notes = "Bill due today, consumer ID #89218",
                    dueDate = "2026-10-11",
                    dueTime = "18:00",
                    dueTimestamp = now + (2 * 60 * 60 * 1000L),
                    isCompleted = false,
                    reminderSet = true
                )
            )
            taskDao.insertTask(
                TaskItem(
                    title = "Review Q3 Mutual Fund Portfolio",
                    notes = "Rebalance large-cap and index allocations",
                    dueDate = "2026-10-15",
                    dueTime = "10:30",
                    dueTimestamp = now + (4 * dayMillis),
                    isCompleted = false,
                    reminderSet = true
                )
            )
            taskDao.insertTask(
                TaskItem(
                    title = "Pay Credit Card Statement",
                    notes = "Minimum due: ₹1,500, Full: ₹5,000",
                    dueDate = "2026-10-09",
                    dueTime = "20:00",
                    dueTimestamp = now - (2 * dayMillis),
                    isCompleted = true,
                    reminderSet = false
                )
            )

            // Seed Initial Investments
            investmentDao.insertInvestment(
                InvestmentItem(
                    name = "HDFC Bank FD",
                    description = "7.25% fixed interest deposit, auto-renew",
                    amount = 250000.0,
                    createdDate = "2025-10-15",
                    dueDate = "2026-10-15",
                    dueTimestamp = now + (4 * dayMillis),
                    status = "Due Soon",
                    investmentType = "Fixed Deposit",
                    platform = "HDFC NetBanking",
                    accountOrFolioNumber = "FD-9842189",
                    nomineeName = "Priya Sharma",
                    notes = "Quarterly interest compounding payout"
                )
            )
            investmentDao.insertInvestment(
                InvestmentItem(
                    name = "Nifty 50 Index SIP",
                    description = "Monthly passive equity investment",
                    amount = 180000.0,
                    createdDate = "2024-06-01",
                    dueDate = "2029-06-01",
                    dueTimestamp = now + (900 * dayMillis),
                    status = "Active",
                    investmentType = "Mutual Fund",
                    platform = "Groww",
                    accountOrFolioNumber = "10492817/44",
                    nomineeName = "Aarav Sharma",
                    notes = "SIP debited on 5th of every month"
                )
            )
            investmentDao.insertInvestment(
                InvestmentItem(
                    name = "Sovereign Gold Bond",
                    description = "Tranche 2021-22 Series IV, 2.5% semi-annual coupon",
                    amount = 120000.0,
                    createdDate = "2021-11-01",
                    dueDate = "2029-11-01",
                    dueTimestamp = now + (1100 * dayMillis),
                    status = "Active",
                    investmentType = "Gold / SGB",
                    platform = "Zerodha Coin",
                    accountOrFolioNumber = "IN300126-789012",
                    nomineeName = "Priya Sharma",
                    notes = "Tax-free capital gains on maturity"
                )
            )
            investmentDao.insertInvestment(
                InvestmentItem(
                    name = "Senior Corporate Bond",
                    description = "Triple-A rated 8.1% interest bond",
                    amount = 100000.0,
                    createdDate = "2023-09-01",
                    dueDate = "2026-09-01",
                    dueTimestamp = now - (40 * dayMillis),
                    status = "Matured",
                    investmentType = "Bonds",
                    platform = "GoldenPi",
                    accountOrFolioNumber = "BND-44021",
                    nomineeName = "Kavita Sharma",
                    notes = "Principal and final coupon credited"
                )
            )

            val pnrDao = database.pnrDao()
            pnrDao.insertPnr(
                PnrRecord(
                    pnrNumber = "2456789012",
                    trainNumber = "12951",
                    trainName = "Mumbai Rajdhani",
                    fromStation = "NDLS (New Delhi)",
                    toStation = "MMCT (Mumbai Central)",
                    journeyDate = "2026-10-18",
                    journeyTimestamp = now + (6 * dayMillis),
                    travelClass = "3A",
                    bookingStatus = "CNF B2/34",
                    currentStatus = "CNF B2/34",
                    chartStatus = "Chart Prepared",
                    passengerCount = 2
                )
            )
            pnrDao.insertPnr(
                PnrRecord(
                    pnrNumber = "8374659102",
                    trainNumber = "22436",
                    trainName = "Vande Bharat Express",
                    fromStation = "NDLS (New Delhi)",
                    toStation = "BSB (Varanasi)",
                    journeyDate = "2026-10-24",
                    journeyTimestamp = now + (12 * dayMillis),
                    travelClass = "CC",
                    bookingStatus = "CNF C4/18",
                    currentStatus = "CNF C4/18",
                    chartStatus = "Chart Prepared",
                    passengerCount = 1
                )
            )
            pnrDao.insertPnr(
                PnrRecord(
                    pnrNumber = "6182930415",
                    trainNumber = "12002",
                    trainName = "Bhopal Shatabdi",
                    fromStation = "NDLS (New Delhi)",
                    toStation = "BPL (Bhopal)",
                    journeyDate = "2026-11-02",
                    journeyTimestamp = now + (21 * dayMillis),
                    travelClass = "EC",
                    bookingStatus = "WL 12",
                    currentStatus = "RAC 4",
                    chartStatus = "Chart Not Prepared",
                    passengerCount = 1
                )
            )
        }
    }
}
