package com.example.data.repository

import com.example.data.AppDatabase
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetWiseRepository(private val database: AppDatabase) {

    private val budgetDao: BudgetDao = database.budgetDao()
    private val taskDao: TaskDao = database.taskDao()
    private val investmentDao: InvestmentDao = database.investmentDao()
    private val settingsDao: SettingsDao = database.settingsDao()
    private val pnrDao: PnrDao = database.pnrDao()

    // --- PNR Railway Records ---
    val allPnrAscending: Flow<List<PnrRecord>> = pnrDao.getAllPnrAscending()
    val allPnrDescending: Flow<List<PnrRecord>> = pnrDao.getAllPnrDescending()

    suspend fun getPnrByNumber(pnrNumber: String): PnrRecord? = pnrDao.getPnrByNumber(pnrNumber)

    suspend fun savePnrRecord(record: PnrRecord): Long = pnrDao.insertPnr(record)

    suspend fun updatePnrRecord(record: PnrRecord) = pnrDao.updatePnr(record)

    suspend fun deletePnrRecord(record: PnrRecord) = pnrDao.deletePnr(record)

    suspend fun deletePnrById(id: Long) = pnrDao.deletePnrById(id)

    // --- Currency & Settings ---
    val currencySymbol: Flow<String> = settingsDao.getSetting("currency_symbol")
        .map { it?.value ?: "₹" }

    suspend fun setCurrencySymbol(symbol: String) {
        settingsDao.insertOrUpdateSetting(UserSetting("currency_symbol", symbol))
    }

    val isAuthenticated: Flow<Boolean> = settingsDao.getSetting("is_authenticated")
        .map { it?.value == "true" }

    suspend fun setAuthenticated(isAuth: Boolean) {
        settingsDao.insertOrUpdateSetting(UserSetting("is_authenticated", if (isAuth) "true" else "false"))
    }

    // --- Month Sheets & Expenses ---
    val allMonthSheets: Flow<List<MonthSheet>> = budgetDao.getAllMonthSheets()
    val allExpenses: Flow<List<ExpenseItem>> = budgetDao.getAllExpenses()

    fun getExpensesForSheet(sheetId: Long): Flow<List<ExpenseItem>> {
        return budgetDao.getExpensesForSheet(sheetId)
    }

    suspend fun createMonthSheetWithTemplate(
        name: String,
        year: Int,
        month: Int,
        targetBudget: Double
    ): Long {
        val sheet = MonthSheet(
            name = name,
            year = year,
            month = month,
            targetBudget = targetBudget
        )
        val sheetId = budgetDao.insertMonthSheet(sheet)

        // Clone current default templates into this sheet
        val templates = budgetDao.getTemplateItemsSync()
        val clonedExpenses = templates.map { template ->
            ExpenseItem(
                sheetId = sheetId,
                name = template.name,
                category = template.category,
                amount = template.defaultAmount,
                isPaid = false
            )
        }
        if (clonedExpenses.isNotEmpty()) {
            budgetDao.insertExpenses(clonedExpenses)
        }
        return sheetId
    }

    suspend fun updateMonthSheet(sheet: MonthSheet) {
        budgetDao.updateMonthSheet(sheet)
    }

    suspend fun deleteMonthSheet(sheet: MonthSheet) {
        budgetDao.deleteMonthSheet(sheet)
    }

    suspend fun addExpense(item: ExpenseItem): Long {
        return budgetDao.insertExpense(item)
    }

    suspend fun updateExpense(item: ExpenseItem) {
        budgetDao.updateExpense(item)
    }

    suspend fun toggleExpensePaid(item: ExpenseItem) {
        budgetDao.updateExpense(item.copy(isPaid = !item.isPaid))
    }

    suspend fun deleteExpense(item: ExpenseItem) {
        budgetDao.deleteExpense(item)
    }

    // --- Master Templates ---
    val allTemplateItems: Flow<List<DefaultTemplateItem>> = budgetDao.getAllTemplateItems()

    suspend fun addTemplateItem(item: DefaultTemplateItem): Long {
        return budgetDao.insertTemplateItem(item)
    }

    suspend fun updateTemplateItem(item: DefaultTemplateItem) {
        budgetDao.updateTemplateItem(item)
    }

    suspend fun deleteTemplateItem(item: DefaultTemplateItem) {
        budgetDao.deleteTemplateItem(item)
    }

    suspend fun resetDefaultTemplates() {
        budgetDao.clearTemplateItems()
        AppDatabase.seedInitialData(database)
    }

    // --- Tasks & Reminders ---
    val allTasks: Flow<List<TaskItem>> = taskDao.getAllTasks()

    suspend fun addTask(task: TaskItem): Long {
        return taskDao.insertTask(task)
    }

    suspend fun updateTask(task: TaskItem) {
        taskDao.updateTask(task)
    }

    suspend fun toggleTaskCompleted(task: TaskItem) {
        taskDao.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    suspend fun deleteTask(task: TaskItem) {
        taskDao.deleteTask(task)
    }

    suspend fun getPendingTasksForAlarm(now: Long): List<TaskItem> {
        return taskDao.getPendingTasksForAlarmSync(now)
    }

    // --- Investments ---
    val allInvestments: Flow<List<InvestmentItem>> = investmentDao.getAllInvestments()

    suspend fun addInvestment(investment: InvestmentItem): Long {
        return investmentDao.insertInvestment(investment)
    }

    suspend fun updateInvestment(investment: InvestmentItem) {
        investmentDao.updateInvestment(investment)
    }

    suspend fun deleteInvestment(investment: InvestmentItem) {
        investmentDao.deleteInvestment(investment)
    }

    suspend fun ensureDatabaseSeeded() {
        if (budgetDao.getMonthSheetCount() == 0) {
            AppDatabase.seedInitialData(database)
        }
    }
}
