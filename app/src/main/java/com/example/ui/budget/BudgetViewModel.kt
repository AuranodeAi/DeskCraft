package com.example.ui.budget

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.DefaultTemplateItem
import com.example.data.model.ExpenseItem
import com.example.data.model.MonthSheet
import com.example.data.repository.BudgetWiseRepository
import com.example.receiver.BudgetNotificationManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetViewModel(
    private val application: Application,
    private val repository: BudgetWiseRepository
) : ViewModel() {

    val currencySymbol: StateFlow<String> = repository.currencySymbol
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "₹")

    val isAuthenticated: StateFlow<Boolean> = repository.isAuthenticated
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setAuthenticated(isAuth: Boolean) {
        viewModelScope.launch {
            repository.setAuthenticated(isAuth)
        }
    }

    val storedUsername: StateFlow<String> = repository.storedUsernameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "111")

    val budgetNotificationsEnabled: StateFlow<Boolean> = repository.budgetNotificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val defaultTemplateSourceSheetId: StateFlow<Long?> = repository.defaultTemplateSourceSheetId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val defaultTemplateTargetBudget: StateFlow<Double> = repository.defaultTemplateTargetBudget
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 150000.0)

    suspend fun updateCredentialsWithVerification(
        currentPassword: String,
        newUsername: String,
        newPassword: String
    ): Result<Unit> {
        return try {
            if (!repository.verifyCurrentPasswordOnly(currentPassword)) {
                return Result.failure(SecurityException("Current password is incorrect."))
            }
            repository.updateAuthCredentials(newUsername, newPassword)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun setBudgetNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBudgetNotificationsEnabled(enabled)
            if (enabled) {
                val activeSheetId = currentSheet.value?.id ?: allSheets.value.firstOrNull()?.id
                if (activeSheetId != null) {
                    BudgetNotificationManager.evaluateAndNotifyForSheet(application, repository, activeSheetId)
                    BudgetNotificationManager.sendMonthlyBudgetSummary(application, repository, activeSheetId, forceSend = false)
                }
            }
        }
    }

    suspend fun sendBudgetSummaryNotificationNow(): Boolean {
        val activeSheetId = currentSheet.value?.id ?: allSheets.value.firstOrNull()?.id ?: return false
        BudgetNotificationManager.evaluateAndNotifyForSheet(application, repository, activeSheetId)
        return BudgetNotificationManager.sendMonthlyBudgetSummary(application, repository, activeSheetId, forceSend = true)
    }

    val allSheets: StateFlow<List<MonthSheet>> = repository.allMonthSheets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSheetId = MutableStateFlow<Long?>(null)
    val selectedSheetId: StateFlow<Long?> = _selectedSheetId.asStateFlow()

    val currentSheet: StateFlow<MonthSheet?> = combine(allSheets, selectedSheetId) { sheets, selectedId ->
        if (sheets.isEmpty()) null
        else sheets.find { it.id == selectedId } ?: sheets.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isCurrentSheetDefaultTemplate: StateFlow<Boolean> =
        combine(currentSheet, defaultTemplateSourceSheetId) { sheet, sourceId ->
            sheet != null && sourceId != null && sheet.id == sourceId
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _selectedYear = MutableStateFlow(java.time.LocalDate.now().year)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    fun setYear(year: Int) {
        _selectedYear.value = year.coerceIn(2000, 2100)
    }

    val currentExpenses: StateFlow<List<ExpenseItem>> = currentSheet.flatMapLatest { sheet ->
        if (sheet != null) {
            repository.getExpensesForSheet(sheet.id)
        } else {
            flowOf(emptyList())
        }
    }.map { list ->
        val unpaid = list.filter { !it.isPaid }.sortedByDescending { it.amount }
        val paid = list.filter { it.isPaid }.sortedByDescending { it.amount }
        unpaid + paid
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val masterTemplates: StateFlow<List<DefaultTemplateItem>> = repository.allTemplateItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Monthly Spending Trend - Yearly Calculation across all 12 calendar months (Jan - Dec)
    val spendingTrends: StateFlow<List<MonthlySpendingTrendPoint>> =
        combine(allSheets, repository.allExpenses, selectedYear) { sheets, expenses, year ->
            val monthNames = listOf(
                "January" to "Jan",
                "February" to "Feb",
                "March" to "Mar",
                "April" to "Apr",
                "May" to "May",
                "June" to "Jun",
                "July" to "Jul",
                "August" to "Aug",
                "September" to "Sep",
                "October" to "Oct",
                "November" to "Nov",
                "December" to "Dec"
            )

            val yearSheets = sheets.filter { it.year == year }
            val sheetMap = yearSheets.associateBy { it.month }

            (1..12).map { monthNum ->
                val (fullName, shortName) = monthNames[monthNum - 1]
                val sheet = sheetMap[monthNum]
                val sheetId = sheet?.id ?: -1L
                val targetBudget = sheet?.targetBudget ?: 0.0

                val monthExpenses = if (sheet != null) {
                    expenses.filter { it.sheetId == sheet.id }
                } else {
                    emptyList()
                }

                val spent = monthExpenses.sumOf { it.amount }
                val paid = monthExpenses.filter { it.isPaid }.sumOf { it.amount }
                val unpaid = monthExpenses.filter { !it.isPaid }.sumOf { it.amount }
                val savings = monthExpenses
                    .filter { it.category.equals("Savings", ignoreCase = true) }
                    .sumOf { it.amount }

                MonthlySpendingTrendPoint(
                    sheetId = sheetId,
                    year = year,
                    monthName = fullName,
                    shortName = shortName,
                    totalSpent = spent,
                    paidAmount = paid,
                    unpaidAmount = unpaid,
                    savingsAmount = savings,
                    targetBudget = targetBudget
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectSheet(sheetId: Long) {
        if (sheetId <= 0L) return
        _selectedSheetId.value = sheetId
        val sheet = allSheets.value.find { it.id == sheetId }
        if (sheet != null) {
            _selectedYear.value = sheet.year
        }
    }

    fun createMonthSheet(name: String, year: Int, month: Int, targetBudget: Double) {
        viewModelScope.launch {
            val newId = repository.createMonthSheetWithTemplate(name, year, month, targetBudget)
            _selectedSheetId.value = newId
            _selectedYear.value = year
            BudgetNotificationManager.evaluateAndNotifyForSheet(application, repository, newId)
        }
    }

    suspend fun setCurrentSheetAsDefaultTemplate(): Result<Int> {
        val sheet = currentSheet.value
            ?: return Result.failure(IllegalStateException("No active monthly budget sheet selected."))
        return repository.saveSheetAsDefaultTemplate(sheet)
    }

    fun deleteMonthSheet(sheet: MonthSheet) {
        viewModelScope.launch {
            repository.deleteMonthSheet(sheet)
            _selectedSheetId.value = null
        }
    }

    fun addExpense(sheetId: Long, name: String, category: String, amount: Double, isPaid: Boolean, notes: String = "") {
        viewModelScope.launch {
            repository.addExpense(
                ExpenseItem(
                    sheetId = sheetId,
                    name = name,
                    category = category,
                    amount = amount,
                    isPaid = isPaid,
                    notes = notes
                )
            )
            BudgetNotificationManager.evaluateAndNotifyForSheet(application, repository, sheetId)
        }
    }

    fun updateExpense(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.updateExpense(expense)
            BudgetNotificationManager.evaluateAndNotifyForSheet(application, repository, expense.sheetId)
        }
    }

    fun toggleExpensePaid(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.toggleExpensePaid(expense)
            BudgetNotificationManager.evaluateAndNotifyForSheet(application, repository, expense.sheetId)
        }
    }

    fun deleteExpense(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun setCurrency(symbol: String) {
        viewModelScope.launch {
            repository.setCurrencySymbol(symbol)
        }
    }

    fun addTemplateItem(name: String, category: String, amount: Double) {
        viewModelScope.launch {
            repository.addTemplateItem(
                DefaultTemplateItem(
                    name = name,
                    category = category,
                    defaultAmount = amount
                )
            )
        }
    }

    fun updateTemplateItem(item: DefaultTemplateItem) {
        viewModelScope.launch {
            repository.updateTemplateItem(item)
        }
    }

    fun deleteTemplateItem(item: DefaultTemplateItem) {
        viewModelScope.launch {
            repository.deleteTemplateItem(item)
        }
    }

    fun resetMasterTemplates() {
        viewModelScope.launch {
            repository.resetDefaultTemplates()
        }
    }

    suspend fun exportAllData(passphrase: String? = null): String {
        return repository.exportBackupJson(passphrase)
    }

    suspend fun importAllData(json: String, passphrase: String? = null): Result<Int> {
        return repository.importBackupJson(json, passphrase)
    }

    companion object {
        fun provideFactory(
            application: Application,
            repository: BudgetWiseRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BudgetViewModel(application, repository) as T
                }
            }
    }
}

data class MonthlySpendingTrendPoint(
    val sheetId: Long,
    val year: Int,
    val monthName: String,
    val shortName: String,
    val totalSpent: Double,
    val paidAmount: Double,
    val unpaidAmount: Double,
    val savingsAmount: Double,
    val targetBudget: Double
)
