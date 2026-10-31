package com.example.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.DefaultTemplateItem
import com.example.data.model.ExpenseItem
import com.example.data.model.MonthSheet
import com.example.data.repository.BudgetWiseRepository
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
class BudgetViewModel(private val repository: BudgetWiseRepository) : ViewModel() {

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

    val storedPassword: StateFlow<String> = repository.storedPasswordFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "111")

    fun updateCredentials(username: String, password: String) {
        viewModelScope.launch {
            repository.updateAuthCredentials(username, password)
        }
    }

    val allSheets: StateFlow<List<MonthSheet>> = repository.allMonthSheets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSheetId = MutableStateFlow<Long?>(null)
    val selectedSheetId: StateFlow<Long?> = _selectedSheetId.asStateFlow()

    val currentSheet: StateFlow<MonthSheet?> = combine(allSheets, selectedSheetId) { sheets, selectedId ->
        if (sheets.isEmpty()) null
        else sheets.find { it.id == selectedId } ?: sheets.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _selectedYear = MutableStateFlow(java.time.LocalDate.now().year)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    fun setYear(year: Int) {
        _selectedYear.value = year
    }

    val currentExpenses: StateFlow<List<ExpenseItem>> = currentSheet.flatMapLatest { sheet ->
        if (sheet != null) {
            repository.getExpensesForSheet(sheet.id)
        } else {
            flowOf(emptyList())
        }
    }.map { list ->
        // Required sorting priority:
        // 1. Unpaid Expenses (descending by amount)
        // 2. Paid Expenses (descending by amount)
        val unpaid = list.filter { !it.isPaid }.sortedByDescending { it.amount }
        val paid = list.filter { it.isPaid }.sortedByDescending { it.amount }
        unpaid + paid
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val masterTemplates: StateFlow<List<DefaultTemplateItem>> = repository.allTemplateItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 4.2 Monthly Spending Trend - Yearly Calculation across all 12 calendar months (Jan - Dec)
    val spendingTrends: StateFlow<List<MonthlySpendingTrendPoint>> = combine(allSheets, repository.allExpenses, selectedYear) { sheets, expenses, year ->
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

            // Aggregate all expenses for this month in the selected year
            val spent = if (sheet != null) {
                expenses.filter { it.sheetId == sheet.id }.sumOf { it.amount }
            } else {
                0.0
            }

            MonthlySpendingTrendPoint(
                sheetId = sheetId,
                monthName = fullName,
                shortName = shortName,
                totalSpent = spent,
                targetBudget = targetBudget
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectSheet(sheetId: Long) {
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
        }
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
        }
    }

    fun updateExpense(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun toggleExpensePaid(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.toggleExpensePaid(expense)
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

    suspend fun exportAllData(): String {
        return repository.exportBackupJson()
    }

    suspend fun importAllData(json: String): Result<Int> {
        return repository.importBackupJson(json)
    }

    companion object {
        fun provideFactory(repository: BudgetWiseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BudgetViewModel(repository) as T
                }
            }
    }
}

data class MonthlySpendingTrendPoint(
    val sheetId: Long,
    val monthName: String,
    val shortName: String,
    val totalSpent: Double,
    val targetBudget: Double
)

