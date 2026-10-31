package com.example.data.repository

import androidx.room.withTransaction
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

    // --- Authentication & Stored Credentials ---
    val storedUsernameFlow: Flow<String> = settingsDao.getSetting("auth_username")
        .map { it?.value ?: "111" }

    val storedPasswordFlow: Flow<String> = settingsDao.getSetting("auth_password")
        .map { it?.value ?: "111" }

    val rememberCredentialsFlow: Flow<Boolean> = settingsDao.getSetting("remember_credentials")
        .map { it?.value?.toBooleanStrictOrNull() ?: true }

    val savedUsernameFlow: Flow<String> = settingsDao.getSetting("saved_username")
        .map { it?.value ?: "111" }

    val savedPasswordFlow: Flow<String> = settingsDao.getSetting("saved_password")
        .map { it?.value ?: "111" }

    suspend fun getStoredUsername(): String =
        settingsDao.getSettingValueSync("auth_username") ?: "111"

    suspend fun getStoredPassword(): String =
        settingsDao.getSettingValueSync("auth_password") ?: "111"

    suspend fun isRememberCredentials(): Boolean =
        settingsDao.getSettingValueSync("remember_credentials")?.toBooleanStrictOrNull() ?: true

    suspend fun getSavedUsername(): String =
        settingsDao.getSettingValueSync("saved_username") ?: "111"

    suspend fun getSavedPassword(): String =
        settingsDao.getSettingValueSync("saved_password") ?: "111"

    suspend fun updateAuthCredentials(newUsername: String, newPassword: String) {
        settingsDao.insertOrUpdateSetting(UserSetting("auth_username", newUsername))
        settingsDao.insertOrUpdateSetting(UserSetting("auth_password", newPassword))
        if (isRememberCredentials()) {
            settingsDao.insertOrUpdateSetting(UserSetting("saved_username", newUsername))
            settingsDao.insertOrUpdateSetting(UserSetting("saved_password", newPassword))
        }
    }

    suspend fun setRememberCredentials(remember: Boolean, username: String, password: String) {
        settingsDao.insertOrUpdateSetting(UserSetting("remember_credentials", remember.toString()))
        if (remember) {
            settingsDao.insertOrUpdateSetting(UserSetting("saved_username", username))
            settingsDao.insertOrUpdateSetting(UserSetting("saved_password", password))
        } else {
            settingsDao.insertOrUpdateSetting(UserSetting("saved_username", ""))
            settingsDao.insertOrUpdateSetting(UserSetting("saved_password", ""))
        }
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

    // --- Backup & Restore (Export All / Import All) ---
    suspend fun exportBackupJson(): String {
        val root = org.json.JSONObject()
        root.put("appName", "DeskCraft")
        root.put("backupVersion", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val dataObj = org.json.JSONObject()
        val curr = settingsDao.getSettingValueSync("currency_symbol") ?: "₹"
        dataObj.put("currencySymbol", curr)

        // Month sheets
        val sheets = budgetDao.getAllMonthSheetsSync()
        val sheetsArray = org.json.JSONArray()
        sheets.forEach { s ->
            val o = org.json.JSONObject()
            o.put("id", s.id)
            o.put("name", s.name)
            o.put("year", s.year)
            o.put("month", s.month)
            o.put("targetBudget", s.targetBudget)
            sheetsArray.put(o)
        }
        dataObj.put("monthSheets", sheetsArray)

        // Expenses
        val expenses = budgetDao.getAllExpensesSync()
        val expensesArray = org.json.JSONArray()
        expenses.forEach { e ->
            val o = org.json.JSONObject()
            o.put("id", e.id)
            o.put("sheetId", e.sheetId)
            o.put("name", e.name)
            o.put("category", e.category)
            o.put("amount", e.amount)
            o.put("isPaid", e.isPaid)
            o.put("notes", e.notes)
            expensesArray.put(o)
        }
        dataObj.put("expenses", expensesArray)

        // Tasks
        val tasks = taskDao.getAllTasksSync()
        val tasksArray = org.json.JSONArray()
        tasks.forEach { t ->
            val o = org.json.JSONObject()
            o.put("id", t.id)
            o.put("title", t.title)
            o.put("notes", t.notes)
            o.put("dueDate", t.dueDate)
            o.put("dueTime", t.dueTime)
            o.put("dueTimestamp", t.dueTimestamp)
            o.put("isCompleted", t.isCompleted)
            o.put("reminderSet", t.reminderSet)
            tasksArray.put(o)
        }
        dataObj.put("tasks", tasksArray)

        // Investments
        val investments = investmentDao.getAllInvestmentsSync()
        val investmentsArray = org.json.JSONArray()
        investments.forEach { inv ->
            val o = org.json.JSONObject()
            o.put("id", inv.id)
            o.put("name", inv.name)
            o.put("description", inv.description)
            o.put("amount", inv.amount)
            o.put("createdDate", inv.createdDate)
            o.put("dueDate", inv.dueDate)
            o.put("dueTimestamp", inv.dueTimestamp)
            o.put("status", inv.status)
            o.put("investmentType", inv.investmentType)
            o.put("platform", inv.platform)
            o.put("accountOrFolioNumber", inv.accountOrFolioNumber)
            o.put("nomineeName", inv.nomineeName)
            o.put("notes", inv.notes)
            investmentsArray.put(o)
        }
        dataObj.put("investments", investmentsArray)

        // PNR Records
        val pnrRecords = pnrDao.getAllPnrSync()
        val pnrArray = org.json.JSONArray()
        pnrRecords.forEach { p ->
            val o = org.json.JSONObject()
            o.put("id", p.id)
            o.put("pnrNumber", p.pnrNumber)
            o.put("trainNumber", p.trainNumber)
            o.put("trainName", p.trainName)
            o.put("fromStation", p.fromStation)
            o.put("toStation", p.toStation)
            o.put("journeyDate", p.journeyDate)
            o.put("journeyTimestamp", p.journeyTimestamp)
            o.put("travelClass", p.travelClass)
            o.put("bookingStatus", p.bookingStatus)
            o.put("currentStatus", p.currentStatus)
            o.put("chartStatus", p.chartStatus)
            o.put("passengerCount", p.passengerCount)
            o.put("fetchedAt", p.fetchedAt)
            pnrArray.put(o)
        }
        dataObj.put("pnrRecords", pnrArray)

        // Templates
        val templates = budgetDao.getTemplateItemsSync()
        val templatesArray = org.json.JSONArray()
        templates.forEach { tmpl ->
            val o = org.json.JSONObject()
            o.put("id", tmpl.id)
            o.put("name", tmpl.name)
            o.put("category", tmpl.category)
            o.put("defaultAmount", tmpl.defaultAmount)
            o.put("sortOrder", tmpl.sortOrder)
            templatesArray.put(o)
        }
        dataObj.put("templateItems", templatesArray)

        dataObj.put("authUsername", getStoredUsername())
        dataObj.put("authPassword", getStoredPassword())

        root.put("data", dataObj)
        return root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Result<Int> {
        return try {
            val root = org.json.JSONObject(jsonString)
            if (!root.has("data")) {
                return Result.failure(IllegalArgumentException("Invalid DeskCraft backup file: Missing data object"))
            }
            val dataObj = root.getJSONObject("data")
            var restoredCount = 0

            database.withTransaction {
                // Restore settings & credentials
                if (dataObj.has("currencySymbol")) {
                    val curr = dataObj.getString("currencySymbol")
                    settingsDao.insertOrUpdateSetting(UserSetting("currency_symbol", curr))
                }
                if (dataObj.has("authUsername") && dataObj.has("authPassword")) {
                    val u = dataObj.getString("authUsername")
                    val p = dataObj.getString("authPassword")
                    settingsDao.insertOrUpdateSetting(UserSetting("auth_username", u))
                    settingsDao.insertOrUpdateSetting(UserSetting("auth_password", p))
                }

                // Restore sheets
                if (dataObj.has("monthSheets")) {
                    val arr = dataObj.getJSONArray("monthSheets")
                    val list = mutableListOf<MonthSheet>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        list.add(
                            MonthSheet(
                                id = o.optLong("id", 0L),
                                name = o.optString("name", "Month"),
                                year = o.optInt("year", 2026),
                                month = o.optInt("month", 1),
                                targetBudget = o.optDouble("targetBudget", 0.0)
                            )
                        )
                    }
                    if (list.isNotEmpty()) {
                        budgetDao.clearMonthSheets()
                        budgetDao.insertMonthSheets(list)
                        restoredCount += list.size
                    }
                }

                // Restore expenses
                if (dataObj.has("expenses")) {
                    val arr = dataObj.getJSONArray("expenses")
                    val list = mutableListOf<ExpenseItem>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        list.add(
                            ExpenseItem(
                                id = o.optLong("id", 0L),
                                sheetId = o.optLong("sheetId", 0L),
                                name = o.optString("name", "Expense"),
                                category = o.optString("category", "General"),
                                amount = o.optDouble("amount", 0.0),
                                isPaid = o.optBoolean("isPaid", false),
                                notes = o.optString("notes", "")
                            )
                        )
                    }
                    if (list.isNotEmpty()) {
                        budgetDao.clearExpenses()
                        budgetDao.insertExpenses(list)
                        restoredCount += list.size
                    }
                }

                // Restore tasks
                if (dataObj.has("tasks")) {
                    val arr = dataObj.getJSONArray("tasks")
                    val list = mutableListOf<TaskItem>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        list.add(
                            TaskItem(
                                id = o.optLong("id", 0L),
                                title = o.optString("title", "Task"),
                                notes = o.optString("notes", ""),
                                dueDate = o.optString("dueDate", ""),
                                dueTime = o.optString("dueTime", ""),
                                dueTimestamp = o.optLong("dueTimestamp", 0L),
                                isCompleted = o.optBoolean("isCompleted", false),
                                reminderSet = o.optBoolean("reminderSet", false)
                            )
                        )
                    }
                    if (list.isNotEmpty()) {
                        taskDao.clearTasks()
                        taskDao.insertTasks(list)
                        restoredCount += list.size
                    }
                }

                // Restore investments
                if (dataObj.has("investments")) {
                    val arr = dataObj.getJSONArray("investments")
                    val list = mutableListOf<InvestmentItem>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        list.add(
                            InvestmentItem(
                                id = o.optLong("id", 0L),
                                name = o.optString("name", "Investment"),
                                description = o.optString("description", ""),
                                amount = o.optDouble("amount", 0.0),
                                createdDate = o.optString("createdDate", ""),
                                dueDate = o.optString("dueDate", ""),
                                dueTimestamp = o.optLong("dueTimestamp", 0L),
                                status = o.optString("status", "Active"),
                                investmentType = o.optString("investmentType", "General"),
                                platform = o.optString("platform", ""),
                                accountOrFolioNumber = o.optString("accountOrFolioNumber", ""),
                                nomineeName = o.optString("nomineeName", ""),
                                notes = o.optString("notes", "")
                            )
                        )
                    }
                    if (list.isNotEmpty()) {
                        investmentDao.clearInvestments()
                        investmentDao.insertInvestments(list)
                        restoredCount += list.size
                    }
                }

                // Restore PNR
                if (dataObj.has("pnrRecords")) {
                    val arr = dataObj.getJSONArray("pnrRecords")
                    val list = mutableListOf<PnrRecord>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        list.add(
                            PnrRecord(
                                id = o.optLong("id", 0L),
                                pnrNumber = o.optString("pnrNumber", ""),
                                trainNumber = o.optString("trainNumber", ""),
                                trainName = o.optString("trainName", ""),
                                fromStation = o.optString("fromStation", ""),
                                toStation = o.optString("toStation", ""),
                                journeyDate = o.optString("journeyDate", ""),
                                journeyTimestamp = o.optLong("journeyTimestamp", 0L),
                                travelClass = o.optString("travelClass", "SL"),
                                bookingStatus = o.optString("bookingStatus", ""),
                                currentStatus = o.optString("currentStatus", ""),
                                chartStatus = o.optString("chartStatus", "Chart Prepared"),
                                passengerCount = o.optInt("passengerCount", 1),
                                fetchedAt = o.optLong("fetchedAt", System.currentTimeMillis())
                            )
                        )
                    }
                    if (list.isNotEmpty()) {
                        pnrDao.clearPnrRecords()
                        pnrDao.insertPnrRecords(list)
                        restoredCount += list.size
                    }
                }

                // Restore templates
                if (dataObj.has("templateItems")) {
                    val arr = dataObj.getJSONArray("templateItems")
                    val list = mutableListOf<DefaultTemplateItem>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        list.add(
                            DefaultTemplateItem(
                                id = o.optLong("id", 0L),
                                name = o.optString("name", "Template"),
                                category = o.optString("category", "General"),
                                defaultAmount = o.optDouble("defaultAmount", 0.0),
                                sortOrder = o.optInt("sortOrder", 0)
                            )
                        )
                    }
                    if (list.isNotEmpty()) {
                        budgetDao.clearTemplateItems()
                        budgetDao.insertTemplateItems(list)
                        restoredCount += list.size
                    }
                }
            }

            Result.success(restoredCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
