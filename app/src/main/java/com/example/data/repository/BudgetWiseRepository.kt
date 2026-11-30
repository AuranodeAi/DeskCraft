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
import com.example.security.CryptoManager
import com.example.security.InputSanitizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetWiseRepository(private val database: AppDatabase) {

    private val budgetDao: BudgetDao = database.budgetDao()
    private val taskDao: TaskDao = database.taskDao()
    private val investmentDao: InvestmentDao = database.investmentDao()
    private val settingsDao: SettingsDao = database.settingsDao()
    private val pnrDao: PnrDao = database.pnrDao()

    // --- Transparent Internal Field-Level AES-256-GCM Encryption Helpers ---
    private fun ExpenseItem.toEncrypted(): ExpenseItem = copy(
        name = CryptoManager.encrypt(InputSanitizer.sanitizeText(name)),
        category = InputSanitizer.sanitizeText(category, InputSanitizer.MAX_SHORT_FIELD_LENGTH).ifBlank { "Other" },
        amount = InputSanitizer.sanitizeAmount(amount),
        notes = CryptoManager.encrypt(InputSanitizer.sanitizeNotes(notes))
    )

    private fun ExpenseItem.toDecrypted(): ExpenseItem = copy(
        name = CryptoManager.decrypt(name),
        notes = CryptoManager.decrypt(notes)
    )

    private fun DefaultTemplateItem.toEncrypted(): DefaultTemplateItem = copy(
        name = CryptoManager.encrypt(InputSanitizer.sanitizeText(name)),
        category = InputSanitizer.sanitizeText(category, InputSanitizer.MAX_SHORT_FIELD_LENGTH).ifBlank { "Other" },
        defaultAmount = InputSanitizer.sanitizeAmount(defaultAmount)
    )

    private fun DefaultTemplateItem.toDecrypted(): DefaultTemplateItem = copy(
        name = CryptoManager.decrypt(name)
    )

    private fun TaskItem.toEncrypted(): TaskItem = copy(
        title = CryptoManager.encrypt(InputSanitizer.sanitizeText(title)),
        notes = CryptoManager.encrypt(InputSanitizer.sanitizeNotes(notes)),
        dueDate = InputSanitizer.sanitizeText(dueDate, 16),
        dueTime = InputSanitizer.sanitizeText(dueTime, 16)
    )

    private fun TaskItem.toDecrypted(): TaskItem = copy(
        title = CryptoManager.decrypt(title),
        notes = CryptoManager.decrypt(notes)
    )

    private fun InvestmentItem.toEncrypted(): InvestmentItem = copy(
        name = CryptoManager.encrypt(InputSanitizer.sanitizeText(name)),
        description = CryptoManager.encrypt(InputSanitizer.sanitizeNotes(description)),
        amount = InputSanitizer.sanitizeAmount(amount),
        platform = CryptoManager.encrypt(InputSanitizer.sanitizeText(platform, InputSanitizer.MAX_SHORT_FIELD_LENGTH)),
        accountOrFolioNumber = CryptoManager.encrypt(InputSanitizer.sanitizeText(accountOrFolioNumber, InputSanitizer.MAX_SHORT_FIELD_LENGTH)),
        nomineeName = CryptoManager.encrypt(InputSanitizer.sanitizeText(nomineeName, InputSanitizer.MAX_SHORT_FIELD_LENGTH)),
        notes = CryptoManager.encrypt(InputSanitizer.sanitizeNotes(notes))
    )

    private fun InvestmentItem.toDecrypted(): InvestmentItem = copy(
        name = CryptoManager.decrypt(name),
        description = CryptoManager.decrypt(description),
        platform = CryptoManager.decrypt(platform),
        accountOrFolioNumber = CryptoManager.decrypt(accountOrFolioNumber),
        nomineeName = CryptoManager.decrypt(nomineeName),
        notes = CryptoManager.decrypt(notes)
    )

    private fun PnrRecord.toEncrypted(): PnrRecord = copy(
        pnrNumber = CryptoManager.encrypt(InputSanitizer.sanitizeText(pnrNumber, 20)),
        trainNumber = InputSanitizer.sanitizeText(trainNumber, 16),
        trainName = CryptoManager.encrypt(InputSanitizer.sanitizeText(trainName, 64)),
        fromStation = CryptoManager.encrypt(InputSanitizer.sanitizeText(fromStation, 64)),
        toStation = CryptoManager.encrypt(InputSanitizer.sanitizeText(toStation, 64)),
        bookingStatus = CryptoManager.encrypt(InputSanitizer.sanitizeText(bookingStatus, 32)),
        currentStatus = CryptoManager.encrypt(InputSanitizer.sanitizeText(currentStatus, 32))
    )

    private fun PnrRecord.toDecrypted(): PnrRecord = copy(
        pnrNumber = CryptoManager.decrypt(pnrNumber),
        trainName = CryptoManager.decrypt(trainName),
        fromStation = CryptoManager.decrypt(fromStation),
        toStation = CryptoManager.decrypt(toStation),
        bookingStatus = CryptoManager.decrypt(bookingStatus),
        currentStatus = CryptoManager.decrypt(currentStatus)
    )

    // --- PNR Railway Records ---
    val allPnrAscending: Flow<List<PnrRecord>> = pnrDao.getAllPnrAscending()
        .map { list -> list.map { it.toDecrypted() } }

    val allPnrDescending: Flow<List<PnrRecord>> = pnrDao.getAllPnrDescending()
        .map { list -> list.map { it.toDecrypted() } }

    suspend fun getPnrByNumber(pnrNumber: String): PnrRecord? {
        val clean = pnrNumber.trim()
        return pnrDao.getAllPnrSync()
            .map { it.toDecrypted() }
            .firstOrNull { it.pnrNumber == clean }
    }

    suspend fun savePnrRecord(record: PnrRecord): Long = pnrDao.insertPnr(record.toEncrypted())

    suspend fun updatePnrRecord(record: PnrRecord) = pnrDao.updatePnr(record.toEncrypted())

    suspend fun deletePnrRecord(record: PnrRecord) = pnrDao.deletePnrById(record.id)

    suspend fun deletePnrById(id: Long) = pnrDao.deletePnrById(id)

    // --- Currency & Settings ---
    val currencySymbol: Flow<String> = settingsDao.getSetting("currency_symbol")
        .map { it?.value ?: "₹" }

    suspend fun setCurrencySymbol(symbol: String) {
        val safe = InputSanitizer.sanitizeText(symbol, 4).ifBlank { "₹" }
        settingsDao.insertOrUpdateSetting(UserSetting("currency_symbol", safe))
    }

    val isAuthenticated: Flow<Boolean> = settingsDao.getSetting("is_authenticated")
        .map { it?.value == "true" }

    suspend fun setAuthenticated(isAuth: Boolean) {
        settingsDao.insertOrUpdateSetting(UserSetting("is_authenticated", if (isAuth) "true" else "false"))
    }

    // --- Default Budget Template Metadata ---
    val defaultTemplateSourceSheetId: Flow<Long?> = settingsDao.getSetting("default_template_source_sheet_id")
        .map { it?.value?.toLongOrNull() }

    val defaultTemplateTargetBudget: Flow<Double> = settingsDao.getSetting("default_template_target_budget")
        .map { it?.value?.toDoubleOrNull() ?: 150000.0 }

    suspend fun getDefaultTemplateTargetBudgetSync(): Double =
        settingsDao.getSettingValueSync("default_template_target_budget")?.toDoubleOrNull() ?: 150000.0

    // --- Budget Notifications Settings & Deduplication ---
    val budgetNotificationsEnabled: Flow<Boolean> = settingsDao.getSetting("budget_notifications_enabled")
        .map { it?.value?.toBooleanStrictOrNull() ?: false }

    suspend fun isBudgetNotificationsEnabledSync(): Boolean =
        settingsDao.getSettingValueSync("budget_notifications_enabled")?.toBooleanStrictOrNull() ?: false

    suspend fun setBudgetNotificationsEnabled(enabled: Boolean) {
        settingsDao.insertOrUpdateSetting(UserSetting("budget_notifications_enabled", enabled.toString()))
    }

    suspend fun hasNotificationKeyBeenSent(key: String): Boolean =
        settingsDao.getSettingValueSync(key) == "true"

    suspend fun markNotificationKeySent(key: String) {
        settingsDao.insertOrUpdateSetting(UserSetting(key, "true"))
    }

    suspend fun getSettingValue(key: String): String? =
        settingsDao.getSettingValueSync(key)

    suspend fun setSettingValue(key: String, value: String) {
        settingsDao.insertOrUpdateSetting(UserSetting(key, value))
    }

    // --- Authentication, PBKDF2 Hashing & Brute-Force Protection ---
    val storedUsernameFlow: Flow<String> = settingsDao.getSetting("auth_username")
        .map { setting ->
            val raw = setting?.value
            if (raw.isNullOrBlank()) "111" else CryptoManager.decrypt(raw).ifBlank { "111" }
        }

    val rememberCredentialsFlow: Flow<Boolean> = settingsDao.getSetting("remember_credentials")
        .map { it?.value?.toBooleanStrictOrNull() ?: true }

    suspend fun getStoredUsername(): String {
        val raw = settingsDao.getSettingValueSync("auth_username")
        return if (raw.isNullOrBlank()) "111" else CryptoManager.decrypt(raw).ifBlank { "111" }
    }

    private suspend fun getStoredPasswordRaw(): String {
        return settingsDao.getSettingValueSync("auth_password") ?: "111"
    }

    suspend fun isRememberCredentials(): Boolean =
        settingsDao.getSettingValueSync("remember_credentials")?.toBooleanStrictOrNull() ?: true

    suspend fun getSavedUsername(): String {
        val raw = settingsDao.getSettingValueSync("saved_username") ?: return ""
        return CryptoManager.decrypt(raw)
    }

    suspend fun getSavedPassword(): String {
        val raw = settingsDao.getSettingValueSync("saved_password") ?: return ""
        return CryptoManager.decrypt(raw)
    }

    suspend fun isUsingDefaultCredentials(): Boolean {
        val user = getStoredUsername()
        val storedPass = getStoredPasswordRaw()
        return user == "111" && CryptoManager.verifyPassword("111", storedPass)
    }

    /**
     * Verifies user credentials using constant-time PBKDF2-HMAC-SHA256 comparison
     * and enforces persistent brute-force lockout after 5 consecutive failures.
     */
    suspend fun verifyCredentials(candidateUser: String, candidatePassword: String): Boolean {
        val expectedUser = getStoredUsername()
        val storedPass = getStoredPasswordRaw()

        val userMatches = candidateUser.trim() == expectedUser
        val passMatches = CryptoManager.verifyPassword(candidatePassword.trim(), storedPass)

        if (userMatches && passMatches) {
            // Seamlessly upgrade any legacy plaintext password to PBKDF2 hash
            if (!CryptoManager.isPasswordHashed(storedPass)) {
                settingsDao.insertOrUpdateSetting(
                    UserSetting("auth_password", CryptoManager.hashPassword(candidatePassword.trim()))
                )
            }
            resetFailedLoginAttempts()
            return true
        }
        recordFailedLoginAttempt()
        return false
    }

    suspend fun verifyCurrentPasswordOnly(candidatePassword: String): Boolean {
        val storedPass = getStoredPasswordRaw()
        return CryptoManager.verifyPassword(candidatePassword.trim(), storedPass)
    }

    suspend fun getRemainingLockoutSeconds(): Long {
        val untilMs = settingsDao.getSettingValueSync("login_lockout_until_ms")?.toLongOrNull() ?: 0L
        val diff = untilMs - System.currentTimeMillis()
        return if (diff > 0L) (diff / 1000L) + 1L else 0L
    }

    private suspend fun recordFailedLoginAttempt() {
        val current = (settingsDao.getSettingValueSync("failed_login_attempts")?.toIntOrNull() ?: 0) + 1
        settingsDao.insertOrUpdateSetting(UserSetting("failed_login_attempts", current.toString()))
        if (current >= MAX_FAILED_LOGIN_ATTEMPTS) {
            val lockoutMs = System.currentTimeMillis() + LOCKOUT_DURATION_MS
            settingsDao.insertOrUpdateSetting(UserSetting("login_lockout_until_ms", lockoutMs.toString()))
        }
    }

    private suspend fun resetFailedLoginAttempts() {
        settingsDao.insertOrUpdateSetting(UserSetting("failed_login_attempts", "0"))
        settingsDao.insertOrUpdateSetting(UserSetting("login_lockout_until_ms", "0"))
    }

    suspend fun updateAuthCredentials(newUsername: String, newPassword: String) {
        val cleanUser = InputSanitizer.sanitizeText(newUsername, InputSanitizer.MAX_SHORT_FIELD_LENGTH)
        val cleanPass = newPassword.trim()
        require(cleanUser.isNotBlank()) { "Username cannot be empty." }
        require(cleanPass.isNotBlank()) { "Password cannot be empty." }

        val encryptedUser = CryptoManager.encrypt(cleanUser)
        val hashedPass = CryptoManager.hashPassword(cleanPass)

        settingsDao.insertOrUpdateSetting(UserSetting("auth_username", encryptedUser))
        settingsDao.insertOrUpdateSetting(UserSetting("auth_password", hashedPass))
        if (isRememberCredentials()) {
            settingsDao.insertOrUpdateSetting(UserSetting("saved_username", CryptoManager.encrypt(cleanUser)))
            settingsDao.insertOrUpdateSetting(UserSetting("saved_password", CryptoManager.encrypt(cleanPass)))
        }
        resetFailedLoginAttempts()
    }

    suspend fun setRememberCredentials(remember: Boolean, username: String, password: String) {
        settingsDao.insertOrUpdateSetting(UserSetting("remember_credentials", remember.toString()))
        if (remember) {
            settingsDao.insertOrUpdateSetting(UserSetting("saved_username", CryptoManager.encrypt(username.trim())))
            settingsDao.insertOrUpdateSetting(UserSetting("saved_password", CryptoManager.encrypt(password.trim())))
        } else {
            settingsDao.insertOrUpdateSetting(UserSetting("saved_username", ""))
            settingsDao.insertOrUpdateSetting(UserSetting("saved_password", ""))
        }
    }

    // --- Month Sheets & Expenses ---
    val allMonthSheets: Flow<List<MonthSheet>> = budgetDao.getAllMonthSheets()

    val allExpenses: Flow<List<ExpenseItem>> = budgetDao.getAllExpenses()
        .map { list -> list.map { it.toDecrypted() } }

    fun getExpensesForSheet(sheetId: Long): Flow<List<ExpenseItem>> {
        return budgetDao.getExpensesForSheet(sheetId)
            .map { list -> list.map { it.toDecrypted() } }
    }

    suspend fun createMonthSheetWithTemplate(
        name: String,
        year: Int,
        month: Int,
        targetBudget: Double
    ): Long {
        val sheet = MonthSheet(
            name = InputSanitizer.sanitizeText(name, InputSanitizer.MAX_SHORT_FIELD_LENGTH).ifBlank { "Month $year" },
            year = year.coerceIn(2000, 2100),
            month = month.coerceIn(1, 12),
            targetBudget = InputSanitizer.sanitizeAmount(targetBudget)
        )
        val sheetId = budgetDao.insertMonthSheet(sheet)

        // Clone current default templates into this sheet (encrypted at rest)
        val templates = budgetDao.getTemplateItemsSync().map { it.toDecrypted() }
        val clonedExpenses = templates.map { template ->
            ExpenseItem(
                sheetId = sheetId,
                name = template.name,
                category = template.category,
                amount = template.defaultAmount,
                isPaid = false
            ).toEncrypted()
        }
        if (clonedExpenses.isNotEmpty()) {
            budgetDao.insertExpenses(clonedExpenses)
        }
        return sheetId
    }

    suspend fun updateMonthSheet(sheet: MonthSheet) {
        budgetDao.updateMonthSheet(
            sheet.copy(
                name = InputSanitizer.sanitizeText(sheet.name, InputSanitizer.MAX_SHORT_FIELD_LENGTH),
                targetBudget = InputSanitizer.sanitizeAmount(sheet.targetBudget)
            )
        )
    }

    suspend fun deleteMonthSheet(sheet: MonthSheet) {
        budgetDao.deleteMonthSheet(sheet)
    }

    suspend fun addExpense(item: ExpenseItem): Long {
        return budgetDao.insertExpense(item.toEncrypted())
    }

    suspend fun updateExpense(item: ExpenseItem) {
        budgetDao.updateExpense(item.toEncrypted())
    }

    suspend fun toggleExpensePaid(item: ExpenseItem) {
        budgetDao.updateExpense(item.copy(isPaid = !item.isPaid).toEncrypted())
    }

    suspend fun deleteExpense(item: ExpenseItem) {
        budgetDao.deleteExpenseById(item.id)
    }

    // --- Master Templates ---
    val allTemplateItems: Flow<List<DefaultTemplateItem>> = budgetDao.getAllTemplateItems()
        .map { list -> list.map { it.toDecrypted() } }

    suspend fun addTemplateItem(item: DefaultTemplateItem): Long {
        return budgetDao.insertTemplateItem(item.toEncrypted())
    }

    suspend fun updateTemplateItem(item: DefaultTemplateItem) {
        budgetDao.updateTemplateItem(item.toEncrypted())
    }

    suspend fun deleteTemplateItem(item: DefaultTemplateItem) {
        budgetDao.deleteTemplateItemById(item.id)
    }

    suspend fun resetDefaultTemplates() {
        budgetDao.clearTemplateItems()
        settingsDao.insertOrUpdateSetting(UserSetting("default_template_source_sheet_id", ""))
        AppDatabase.seedInitialData(database)
        encryptExistingPlaintextData()
    }

    /**
     * Saves the selected monthly sheet's budget ceiling and expense allocations
     * as the default template for future months, without altering any existing
     * monthly sheets or historical transaction statuses.
     */
    suspend fun saveSheetAsDefaultTemplate(sheet: MonthSheet): Result<Int> {
        return try {
            var templateCount = 0
            database.withTransaction {
                val sheetExpenses = budgetDao.getExpensesForSheetSync(sheet.id).map { it.toDecrypted() }
                val newTemplates = sheetExpenses.mapIndexed { index, expense ->
                    DefaultTemplateItem(
                        name = expense.name,
                        category = expense.category,
                        defaultAmount = expense.amount,
                        sortOrder = index + 1
                    ).toEncrypted()
                }
                budgetDao.clearTemplateItems()
                if (newTemplates.isNotEmpty()) {
                    budgetDao.insertTemplateItems(newTemplates)
                }
                settingsDao.insertOrUpdateSetting(
                    UserSetting("default_template_source_sheet_id", sheet.id.toString())
                )
                settingsDao.insertOrUpdateSetting(
                    UserSetting("default_template_target_budget", sheet.targetBudget.toString())
                )
                templateCount = newTemplates.size
            }
            Result.success(templateCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSheetByIdSync(sheetId: Long): MonthSheet? = budgetDao.getMonthSheetByIdSync(sheetId)

    suspend fun getExpensesForSheetSync(sheetId: Long): List<ExpenseItem> =
        budgetDao.getExpensesForSheetSync(sheetId).map { it.toDecrypted() }

    suspend fun getTemplateItemsSync(): List<DefaultTemplateItem> =
        budgetDao.getTemplateItemsSync().map { it.toDecrypted() }

    suspend fun getCurrencySymbolSync(): String = settingsDao.getSettingValueSync("currency_symbol") ?: "₹"

    // --- Tasks & Reminders ---
    val allTasks: Flow<List<TaskItem>> = taskDao.getAllTasks()
        .map { list -> list.map { it.toDecrypted() } }

    suspend fun addTask(task: TaskItem): Long {
        return taskDao.insertTask(task.toEncrypted())
    }

    suspend fun updateTask(task: TaskItem) {
        taskDao.updateTask(task.toEncrypted())
    }

    suspend fun toggleTaskCompleted(task: TaskItem) {
        taskDao.updateTask(task.copy(isCompleted = !task.isCompleted).toEncrypted())
    }

    suspend fun deleteTask(task: TaskItem) {
        taskDao.deleteTaskById(task.id)
    }

    suspend fun getPendingTasksForAlarm(now: Long): List<TaskItem> {
        return taskDao.getPendingTasksForAlarmSync(now).map { it.toDecrypted() }
    }

    // --- Investments ---
    val allInvestments: Flow<List<InvestmentItem>> = investmentDao.getAllInvestments()
        .map { list -> list.map { it.toDecrypted() } }

    suspend fun addInvestment(investment: InvestmentItem): Long {
        return investmentDao.insertInvestment(investment.toEncrypted())
    }

    suspend fun updateInvestment(investment: InvestmentItem) {
        investmentDao.updateInvestment(investment.toEncrypted())
    }

    suspend fun deleteInvestment(investment: InvestmentItem) {
        investmentDao.deleteInvestmentById(investment.id)
    }

    suspend fun ensureDatabaseSeeded() {
        if (budgetDao.getMonthSheetCount() == 0) {
            AppDatabase.seedInitialData(database)
        }
        // Automatically encrypt any legacy or freshly seeded plaintext records in-place
        encryptExistingPlaintextData()
    }

    /**
     * Upgrades any unencrypted database rows and plaintext credentials in-place to
     * Android Keystore AES-256-GCM and PBKDF2-HMAC-SHA256 without losing user data.
     */
    suspend fun encryptExistingPlaintextData() {
        database.withTransaction {
            // 1. Upgrade credentials if stored plaintext
            val rawPass = settingsDao.getSettingValueSync("auth_password")
            if (rawPass != null && !CryptoManager.isPasswordHashed(rawPass)) {
                settingsDao.insertOrUpdateSetting(
                    UserSetting("auth_password", CryptoManager.hashPassword(rawPass))
                )
            }
            val rawUser = settingsDao.getSettingValueSync("auth_username")
            if (!rawUser.isNullOrBlank() && !CryptoManager.isEncrypted(rawUser)) {
                settingsDao.insertOrUpdateSetting(UserSetting("auth_username", CryptoManager.encrypt(rawUser)))
            }
            val rawSavedPass = settingsDao.getSettingValueSync("saved_password")
            if (!rawSavedPass.isNullOrBlank() && !CryptoManager.isEncrypted(rawSavedPass)) {
                settingsDao.insertOrUpdateSetting(UserSetting("saved_password", CryptoManager.encrypt(rawSavedPass)))
            }
            val rawSavedUser = settingsDao.getSettingValueSync("saved_username")
            if (!rawSavedUser.isNullOrBlank() && !CryptoManager.isEncrypted(rawSavedUser)) {
                settingsDao.insertOrUpdateSetting(UserSetting("saved_username", CryptoManager.encrypt(rawSavedUser)))
            }

            // 2. Encrypt plaintext expenses
            val rawExpenses = budgetDao.getAllExpensesSync()
            val needsEncExpenses = rawExpenses.filter {
                (it.name.isNotEmpty() && !CryptoManager.isEncrypted(it.name)) ||
                    (it.notes.isNotEmpty() && !CryptoManager.isEncrypted(it.notes))
            }
            if (needsEncExpenses.isNotEmpty()) {
                budgetDao.insertExpenses(needsEncExpenses.map { it.toDecrypted().toEncrypted() })
            }

            // 3. Encrypt plaintext templates
            val rawTemplates = budgetDao.getTemplateItemsSync()
            val needsEncTemplates = rawTemplates.filter { it.name.isNotEmpty() && !CryptoManager.isEncrypted(it.name) }
            if (needsEncTemplates.isNotEmpty()) {
                budgetDao.insertTemplateItems(needsEncTemplates.map { it.toDecrypted().toEncrypted() })
            }

            // 4. Encrypt plaintext tasks
            val rawTasks = taskDao.getAllTasksSync()
            val needsEncTasks = rawTasks.filter {
                (it.title.isNotEmpty() && !CryptoManager.isEncrypted(it.title)) ||
                    (it.notes.isNotEmpty() && !CryptoManager.isEncrypted(it.notes))
            }
            if (needsEncTasks.isNotEmpty()) {
                taskDao.insertTasks(needsEncTasks.map { it.toDecrypted().toEncrypted() })
            }

            // 5. Encrypt plaintext investments
            val rawInvestments = investmentDao.getAllInvestmentsSync()
            val needsEncInv = rawInvestments.filter {
                (it.name.isNotEmpty() && !CryptoManager.isEncrypted(it.name)) ||
                    (it.accountOrFolioNumber.isNotEmpty() && !CryptoManager.isEncrypted(it.accountOrFolioNumber)) ||
                    (it.nomineeName.isNotEmpty() && !CryptoManager.isEncrypted(it.nomineeName))
            }
            if (needsEncInv.isNotEmpty()) {
                investmentDao.insertInvestments(needsEncInv.map { it.toDecrypted().toEncrypted() })
            }

            // 6. Encrypt plaintext PNR records
            val rawPnrs = pnrDao.getAllPnrSync()
            val needsEncPnrs = rawPnrs.filter {
                (it.pnrNumber.isNotEmpty() && !CryptoManager.isEncrypted(it.pnrNumber)) ||
                    (it.trainName.isNotEmpty() && !CryptoManager.isEncrypted(it.trainName))
            }
            if (needsEncPnrs.isNotEmpty()) {
                pnrDao.insertPnrRecords(needsEncPnrs.map { it.toDecrypted().toEncrypted() })
            }
        }
    }

    // --- Hardened Backup & Restore (Optional AES-256-GCM Passphrase Encryption, No Raw Passwords) ---
    suspend fun exportBackupJson(passphrase: String? = null): String {
        val root = org.json.JSONObject()
        root.put("appName", "DeskCraft")
        root.put("backupVersion", 2)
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

        // Expenses (decrypted into structured archive; never include raw login passwords)
        val expenses = budgetDao.getAllExpensesSync().map { it.toDecrypted() }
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
        val tasks = taskDao.getAllTasksSync().map { it.toDecrypted() }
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
        val investments = investmentDao.getAllInvestmentsSync().map { it.toDecrypted() }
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
        val pnrRecords = pnrDao.getAllPnrSync().map { it.toDecrypted() }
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
        val templates = budgetDao.getTemplateItemsSync().map { it.toDecrypted() }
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

        // Safe non-secret preferences only (NEVER export raw login passwords!)
        dataObj.put("budgetNotificationsEnabled", isBudgetNotificationsEnabledSync())
        dataObj.put("defaultTemplateTargetBudget", getDefaultTemplateTargetBudgetSync())
        dataObj.put("defaultTemplateSourceSheetId", settingsDao.getSettingValueSync("default_template_source_sheet_id") ?: "")

        val dataCompact = dataObj.toString()
        root.put("integritySha256", CryptoManager.sha256Hex(dataCompact))
        root.put("data", dataObj)

        val plainJson = root.toString(2)
        return if (!passphrase.isNullOrBlank()) {
            CryptoManager.encryptBackupWithPassphrase(plainJson, passphrase)
        } else {
            plainJson
        }
    }

    suspend fun importBackupJson(rawPayload: String, passphrase: String? = null): Result<Int> {
        return try {
            if (rawPayload.toByteArray().size > InputSanitizer.MAX_BACKUP_FILE_BYTES) {
                return Result.failure(IllegalArgumentException("Backup file exceeds the 5 MB safety limit."))
            }

            val jsonString = if (CryptoManager.isEncryptedBackup(rawPayload)) {
                if (passphrase.isNullOrBlank()) {
                    return Result.failure(SecurityException("This backup is AES-256 encrypted. Please enter your backup passphrase."))
                }
                val decrypted = CryptoManager.decryptBackupWithPassphrase(rawPayload, passphrase)
                decrypted.getOrElse { return Result.failure(it) }
            } else {
                rawPayload
            }

            val root = org.json.JSONObject(jsonString)
            if (!root.has("data")) {
                return Result.failure(IllegalArgumentException("Invalid DeskCraft backup file: Missing data object"))
            }
            val dataObj = root.getJSONObject("data")

            // Verify SHA-256 integrity tag if present in v2+ backups
            if (root.has("integritySha256")) {
                val expectedHash = root.optString("integritySha256", "")
                val actualHash = CryptoManager.sha256Hex(dataObj.toString())
                if (expectedHash.isNotBlank() && !expectedHash.equals(actualHash, ignoreCase = true)) {
                    return Result.failure(SecurityException("Backup integrity check failed. The file may have been tampered with."))
                }
            }

            var restoredCount = 0

            database.withTransaction {
                // Restore safe preferences only (never accept untrusted credential overwrites from external files)
                if (dataObj.has("currencySymbol")) {
                    val curr = InputSanitizer.sanitizeText(dataObj.optString("currencySymbol", "₹"), 4).ifBlank { "₹" }
                    settingsDao.insertOrUpdateSetting(UserSetting("currency_symbol", curr))
                }
                if (dataObj.has("budgetNotificationsEnabled")) {
                    settingsDao.insertOrUpdateSetting(
                        UserSetting("budget_notifications_enabled", dataObj.optBoolean("budgetNotificationsEnabled", false).toString())
                    )
                }
                if (dataObj.has("defaultTemplateTargetBudget")) {
                    val safeBudget = InputSanitizer.sanitizeAmount(dataObj.optDouble("defaultTemplateTargetBudget", 150000.0))
                    settingsDao.insertOrUpdateSetting(
                        UserSetting("default_template_target_budget", safeBudget.toString())
                    )
                }
                if (dataObj.has("defaultTemplateSourceSheetId")) {
                    val safeId = dataObj.optString("defaultTemplateSourceSheetId", "").filter { it.isDigit() }
                    settingsDao.insertOrUpdateSetting(
                        UserSetting("default_template_source_sheet_id", safeId)
                    )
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
                                name = InputSanitizer.sanitizeText(o.optString("name", "Month"), InputSanitizer.MAX_SHORT_FIELD_LENGTH),
                                year = o.optInt("year", 2026).coerceIn(2000, 2100),
                                month = o.optInt("month", 1).coerceIn(1, 12),
                                targetBudget = InputSanitizer.sanitizeAmount(o.optDouble("targetBudget", 0.0))
                            )
                        )
                    }
                    if (list.isNotEmpty()) {
                        budgetDao.clearMonthSheets()
                        budgetDao.insertMonthSheets(list)
                        restoredCount += list.size
                    }
                }

                // Restore expenses (re-encrypted internally via Keystore AES-256-GCM)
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
                            ).toEncrypted()
                        )
                    }
                    if (list.isNotEmpty()) {
                        budgetDao.clearExpenses()
                        budgetDao.insertExpenses(list)
                        restoredCount += list.size
                    }
                }

                // Restore tasks (encrypted)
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
                            ).toEncrypted()
                        )
                    }
                    if (list.isNotEmpty()) {
                        taskDao.clearTasks()
                        taskDao.insertTasks(list)
                        restoredCount += list.size
                    }
                }

                // Restore investments (encrypted)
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
                                createdDate = InputSanitizer.sanitizeText(o.optString("createdDate", ""), 16),
                                dueDate = InputSanitizer.sanitizeText(o.optString("dueDate", ""), 16),
                                dueTimestamp = o.optLong("dueTimestamp", 0L),
                                status = InputSanitizer.sanitizeText(o.optString("status", "Active"), 24),
                                investmentType = InputSanitizer.sanitizeText(o.optString("investmentType", "General"), 32),
                                platform = o.optString("platform", ""),
                                accountOrFolioNumber = o.optString("accountOrFolioNumber", ""),
                                nomineeName = o.optString("nomineeName", ""),
                                notes = o.optString("notes", "")
                            ).toEncrypted()
                        )
                    }
                    if (list.isNotEmpty()) {
                        investmentDao.clearInvestments()
                        investmentDao.insertInvestments(list)
                        restoredCount += list.size
                    }
                }

                // Restore PNR (encrypted)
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
                                journeyDate = InputSanitizer.sanitizeText(o.optString("journeyDate", ""), 16),
                                journeyTimestamp = o.optLong("journeyTimestamp", 0L),
                                travelClass = InputSanitizer.sanitizeText(o.optString("travelClass", "SL"), 12),
                                bookingStatus = o.optString("bookingStatus", ""),
                                currentStatus = o.optString("currentStatus", ""),
                                chartStatus = InputSanitizer.sanitizeText(o.optString("chartStatus", "Chart Prepared"), 32),
                                passengerCount = o.optInt("passengerCount", 1).coerceIn(1, 20),
                                fetchedAt = o.optLong("fetchedAt", System.currentTimeMillis())
                            ).toEncrypted()
                        )
                    }
                    if (list.isNotEmpty()) {
                        pnrDao.clearPnrRecords()
                        pnrDao.insertPnrRecords(list)
                        restoredCount += list.size
                    }
                }

                // Restore templates (encrypted)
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
                            ).toEncrypted()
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

    companion object {
        private const val MAX_FAILED_LOGIN_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MS = 30_000L
    }
}
